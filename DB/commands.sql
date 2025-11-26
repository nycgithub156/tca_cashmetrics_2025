DROP TABLE IF EXISTS TCA_cashmetrics_Users;
DROP TABLE IF EXISTS TCA_cashmetrics_Accounts;
DROP TABLE IF EXISTS TCA_cashmetrics_Transactions;
DROP TABLE IF EXISTS TCA_cashmetrics_Categories;

CREATE TABLE TCA_cashmetrics_Users(
    id_user_pk INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(50) NOT NULL,
    password VARCHAR(50) NOT NULL
);

CREATE TABLE TCA_cashmetrics_Accounts(
    id_account_pk INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    current_balance FLOAT NOT NULL DEFAULT 0,
    is_default TINYINT(1) NOT NULL DEFAULT 0,
    id_user_fk INT NOT NULL,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (id_user_fk) REFERENCES TCA_cashmetrics_Users(id_user_pk)
);

CREATE TABLE TCA_cashmetrics_Categories(
    id_category_pk INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50),
    is_default TINYINT(1) NOT NULL,
    type ENUM('expense', 'income') NOT NULL,
    id_account_fk INT NULL,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (id_account_fk) REFERENCES TCA_cashmetrics_Accounts(id_account_pk)
);

CREATE TABLE TCA_cashmetrics_Transactions(
    id_transaction_pk INT AUTO_INCREMENT PRIMARY KEY,
    description VARCHAR(50) NOT NULL,
    date DATE NOT NULL,
    value FLOAT NOT NULL,
    id_category_fk INT NOT NULL,
    id_account_fk INT NOT NULL,
    id_user_fk INT NOT NULL,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (id_category_fk) REFERENCES TCA_cashmetrics_Categories(id_category_pk),
    FOREIGN KEY (id_account_fk) REFERENCES TCA_cashmetrics_Accounts(id_account_pk),
    FOREIGN KEY (id_user_fk) REFERENCES TCA_cashmetrics_Users(id_user_pk)
);

INSERT INTO TCA_cashmetrics_Categories (name, is_default, type, id_account_fk) VALUES
('Housing', 1, 'expense', NULL),
('Food', 1, 'expense', NULL),
('Health', 1, 'expense', NULL),
('Entertainment', 1, 'expense', NULL),
('Salary', 1, 'income', NULL),
('Transportation', 1, 'expense', NULL);

INSERT INTO TCA_cashmetrics_Transactions 
(description, date, value, id_category_fk, id_account_fk, id_user_fk)
VALUES
('Pagamento de aluguel', '2025-10-01', 1200.00, 1, 1, 1),
('Conta de energia elétrica', '2025-10-05', 230.75, 1, 1, 1),

('Supermercado - compras do mês', '2025-10-07', 560.40, 2, 1, 1),
('Restaurante com amigos', '2025-10-14', 85.90, 2, 1, 1),
('Café da manhã na padaria', '2025-10-18', 22.50, 2, 1, 1),

('Consulta médica', '2025-10-10', 150.00, 3, 1, 1),
('Farmácia - medicamentos', '2025-10-12', 78.20, 3, 1, 1),

('Cinema', '2025-10-15', 45.00, 4, 1, 1),
('Assinatura Netflix', '2025-10-02', 39.90, 4, 1, 1),
('Show musical', '2025-10-20', 120.00, 4, 1, 1),

('Salário mensal', '2025-10-01', 3500.00, 5, 1, 1),
('Bônus de desempenho', '2025-10-25', 500.00, 5, 1, 1),

('Abastecimento de combustível', '2025-10-08', 250.00, 6, 1, 1),
('Passagem de ônibus', '2025-10-11', 12.00, 6, 1, 1),
('Estacionamento', '2025-10-19', 18.50, 6, 1, 1);

INSERT INTO TCA_cashmetrics_Transactions (description, date, value, id_category_fk, id_account_fk, id_user_fk)
VALUES
('Supermercado', '2025-11-01', 230.75, 1, 2, 2),
('Restaurante', '2025-11-02', 85.40, 2, 2, 2),
('Transporte - Uber', '2025-11-03', 32.50, 3, 2, 2),
('Assinatura Netflix', '2025-11-04', 55.90, 4, 2, 2),
('Compra de Roupas', '2025-11-05', 310.00, 5, 2, 2),
('Depósito Salário', '2025-11-06', 4500.00, 6, 2, 2),
('Farmácia', '2025-11-06', 48.20, 1, 2, 2),
('Café e Lanches', '2025-11-07', 22.80, 2, 2, 2);

--Triggers: trg_<tabela>_<momento>_<ação>_<descrição>
--Functions: func_<descricao>

DELIMITER //

CREATE TRIGGER trg_accounts_after_update_delete_transactions
AFTER UPDATE ON TCA_cashmetrics_Accounts
FOR EACH ROW
BEGIN
    IF OLD.is_deleted = 0 AND NEW.is_deleted = 1 THEN
        UPDATE TCA_cashmetrics_Transactions 
        SET is_deleted = 1 
        WHERE id_account_fk = NEW.id_account_pk
        AND is_deleted = 0;
    END IF;
END //

DELIMITER ;

DELIMITER //

CREATE TRIGGER trg_transactions_after_insert_update_balance
AFTER INSERT ON TCA_cashmetrics_Transactions
FOR EACH ROW
BEGIN
    DECLARE cat_type ENUM('expense', 'income');

    SELECT type INTO cat_type
    FROM TCA_cashmetrics_Categories
    WHERE id_category_pk = NEW.id_category_fk;

    IF cat_type = 'income' THEN
        UPDATE TCA_cashmetrics_Accounts
        SET current_balance = current_balance + NEW.value
        WHERE id_account_pk = NEW.id_account_fk;
    ELSEIF cat_type = 'expense' THEN
        UPDATE TCA_cashmetrics_Accounts
        SET current_balance = current_balance - NEW.value
        WHERE id_account_pk = NEW.id_account_fk;
    END IF;
END //

DELIMITER ;

--filtrar transações por período
SELECT 
    t.id_transaction_pk,
    t.description,
    t.date,
    t.value,
    c.name AS category_name,
    c.type AS category_type
FROM TCA_cashmetrics_Transactions t
JOIN TCA_cashmetrics_Categories c 
    ON t.id_category_fk = c.id_category_pk
WHERE 
    t.id_user_fk = ?
    AND t.id_account_fk = ?
    AND t.is_deleted = 0
    AND c.is_deleted = 0
    AND t.date >= DATE_SUB(CURDATE(), INTERVAL ? MONTH)
ORDER BY t.date DESC;


CREATE TABLE TCA_cashmetrics_Goals (
    id_goal_pk INT AUTO_INCREMENT PRIMARY KEY,
    description VARCHAR(100) NOT NULL,
    target_value FLOAT NOT NULL,
    current_value FLOAT NOT NULL DEFAULT 0,
    due_date DATE NULL, 
    status ENUM('active', 'completed', 'paused') DEFAULT 'active',
    created_at DATE NOT NULL DEFAULT (CURRENT_DATE),
    id_account_fk INT NOT NULL,
    id_user_fk INT NOT NULL,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (id_account_fk) REFERENCES TCA_cashmetrics_Accounts(id_account_pk),
    FOREIGN KEY (id_user_fk) REFERENCES TCA_cashmetrics_Users(id_user_pk)
);

CREATE TABLE TCA_cashmetrics_Budgets (
    id_budget_pk INT AUTO_INCREMENT PRIMARY KEY,
    description VARCHAR(100) NOT NULL,
    limit_value FLOAT NOT NULL, 
    spent_value FLOAT NOT NULL DEFAULT 0, 
    period ENUM('daily', 'weekly', 'monthly', 'yearly'),
    status ENUM('active', 'expired', 'exceeded') DEFAULT 'active', 
    start_date DATE NOT NULL,
    end_date DATE NULL,
    id_account_fk INT NOT NULL,
    id_category_fk INT NOT NULL,
    id_user_fk INT NOT NULL,
    created_at DATE NOT NULL DEFAULT (CURRENT_DATE),
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    FOREIGN KEY (id_account_fk) REFERENCES TCA_cashmetrics_Accounts(id_account_pk),
    FOREIGN KEY (id_category_fk) REFERENCES TCA_cashmetrics_Categories(id_category_pk),
    FOREIGN KEY (id_user_fk) REFERENCES TCA_cashmetrics_Users(id_user_pk)
);

--deletters

DELETE FROM TCA_cashmetrics_Categories
WHERE is_deleted = 1;

DELETE FROM TCA_cashmetrics_Transactions
WHERE is_deleted = 1;

DELETE FROM TCA_cashmetrics_Accounts
WHERE is_deleted = 1;

DELIMITER $$

CREATE PROCEDURE get_category_distribution(
    IN p_user_id INT,
    IN p_account_id INT
)
BEGIN
    SELECT 
        c.name AS category,
        SUM(t.value) AS total_categoria,
        (SUM(t.value) / (
            SELECT COALESCE(SUM(tt.value), 0)
            FROM TCA_cashmetrics_Transactions tt
            JOIN TCA_cashmetrics_Categories cc 
              ON tt.id_category_fk = cc.id_category_pk
            WHERE tt.id_user_fk = p_user_id
              AND tt.id_account_fk = p_account_id
              AND cc.type = 'expense'
              AND tt.is_deleted = 0
              AND cc.is_deleted = 0
        )) * 100 AS percentual
    FROM TCA_cashmetrics_Transactions t
    JOIN TCA_cashmetrics_Categories c 
      ON t.id_category_fk = c.id_category_pk
    WHERE t.id_user_fk = p_user_id
      AND t.id_account_fk = p_account_id
      AND c.type = 'expense'
      AND t.is_deleted = 0
      AND c.is_deleted = 0
    GROUP BY c.name;
END $$

DELIMITER ;

DELIMITER $$

CREATE PROCEDURE get_expense_distribution_percentage(
    IN p_user_id INT,
    IN p_account_id INT,
    IN p_months INT
)
BEGIN
    WITH total_expense AS (
        SELECT SUM(t.value) AS total
        FROM TCA_cashmetrics_Transactions t
        JOIN TCA_cashmetrics_Categories c 
            ON t.id_category_fk = c.id_category_pk
        WHERE 
            t.id_user_fk = p_user_id
            AND t.id_account_fk = p_account_id
            AND t.is_deleted = 0
            AND c.is_deleted = 0
            AND c.type = 'expense'
            AND t.date >= DATE_SUB(CURDATE(), INTERVAL p_months MONTH)
    )

    SELECT
        c.name AS category_name,
        SUM(t.value) AS total_spent,
        ROUND((SUM(t.value) / te.total) * 100, 2) AS percentage
    FROM TCA_cashmetrics_Transactions t
    JOIN TCA_cashmetrics_Categories c 
        ON t.id_category_fk = c.id_category_pk
    JOIN total_expense te
    WHERE 
        t.id_user_fk = p_user_id
        AND t.id_account_fk = p_account_id
        AND t.is_deleted = 0
        AND c.is_deleted = 0
        AND c.type = 'expense'
        AND t.date >= DATE_SUB(CURDATE(), INTERVAL p_months MONTH)
    GROUP BY c.id_category_pk, c.name, te.total
    ORDER BY percentage DESC;
END $$

DELIMITER ;

INSERT INTO TCA_cashmetrics_Users (name, email, password) VALUES (?, ?, ?)

SELECT COUNT(*) FROM TCA_cashmetrics_Users WHERE email = ?

SELECT id_user_pk, name, email, password FROM TCA_cashmetrics_Users WHERE email = ?

SELECT * FROM TCA_cashmetrics_Users WHERE id_user_pk = ?

UPDATE TCA_cashmetrics_Users SET name = ?, email = ?, password = ? WHERE id_user_pk = ?

SELECT COALESCE(SUM(t.value), 0) AS total
FROM TCA_cashmetrics_Transactions t
JOIN TCA_cashmetrics_Categories c ON t.id_category_fk = c.id_category_pk
WHERE t.id_user_fk = ?
    AND t.id_account_fk = ?
    AND c.type = ?
    AND t.is_deleted = 0
    AND c.is_deleted = 0

                    SELECT
                        t.id_transaction_pk,
                        t.description,
                        t.date,
                        t.value,
                        c.name AS category_name,
                        c.type
                    FROM TCA_cashmetrics_Transactions t
                    JOIN TCA_cashmetrics_Categories c ON t.id_category_fk = c.id_category_pk
                    WHERE t.id_user_fk = ?
                      AND t.id_account_fk = ?
                      AND t.is_deleted = 0
                      AND c.is_deleted = 0
                    ORDER BY t.date DESC
                    LIMIT ?

INSERT INTO TCA_cashmetrics_Transactions (description, date, value, id_category_fk, id_account_fk, id_user_fk) VALUES (?, ?, ?, ?, ?, ?)

                SELECT
                    t.id_transaction_pk,
                    t.description,
                    t.date,
                    t.value,
                    c.name AS category_name,
                    c.type AS category_type
                FROM TCA_cashmetrics_Transactions t
                JOIN TCA_cashmetrics_Categories c
                    ON t.id_category_fk = c.id_category_pk
                WHERE
                    t.id_user_fk = ?
                    AND t.id_account_fk = ?
                    AND t.is_deleted = 0
                    AND c.is_deleted = 0
                    AND t.date >= DATE_SUB(CURDATE(), INTERVAL ? MONTH)
                ORDER BY t.date DESC;

SELECT * FROM TCA_cashmetrics_Users WHERE id_user_pk = ?

