package com.nycollas.DAOs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.nycollas.database.ConnectionFactory;
import com.nycollas.models.Transaction;
import com.nycollas.models.interfaces.TransactionDAO;

public class TransactionDAOImpl implements TransactionDAO {
    private static Connection connection;

    public TransactionDAOImpl() {
        connection = ConnectionFactory.getInstancia().getConexao();
    }

    @Override
    public float sumByType(int userId, int accountId, String type) {
        float total = 0;
        try {
            String sql = """
                        SELECT COALESCE(SUM(t.value), 0) AS total
                        FROM TCA_cashmetrics_Transactions t
                        JOIN TCA_cashmetrics_Categories c ON t.id_category_fk = c.id_category_pk
                        WHERE t.id_user_fk = ?
                          AND t.id_account_fk = ?
                          AND c.type = ?
                          AND t.is_deleted = 0
                          AND c.is_deleted = 0
                    """;
            PreparedStatement pstm = connection.prepareStatement(sql);
            pstm.setInt(1, userId);
            pstm.setInt(2, accountId);
            pstm.setString(3, type);

            ResultSet rs = pstm.executeQuery();
            if (rs.next())
                total = rs.getFloat("total");

            rs.close();
            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return total;
    }

    @Override
    public List<Transaction> findLastTransactionsByUserAndAccount(int userId, int accountId, int limit) {
        List<Transaction> transactions = new ArrayList<>();

        try {
            String sql = """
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
                    """;
            PreparedStatement pstm = connection.prepareStatement(sql);
            pstm.setInt(1, userId);
            pstm.setInt(2, accountId);
            pstm.setInt(3, limit);

            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                Transaction t = new Transaction();
                t.setId(rs.getInt("id_transaction_pk"));
                t.setDescription(rs.getString("description"));
                t.setDate(rs.getDate("date").toLocalDate());
                t.setValue(rs.getFloat("value"));
                t.setCategoryName(rs.getString("category_name"));
                t.setType(rs.getString("type"));
                transactions.add(t);
            }

            rs.close();
            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return transactions;
    }

    @Override
    public void registerTransaction(Transaction transaction) {
        try {
            String sql = "INSERT INTO TCA_cashmetrics_Transactions (description, date, value, id_category_fk, id_account_fk, id_user_fk) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstm = connection.prepareStatement(sql);

            pstm.setString(1, transaction.getDescription());
            pstm.setDate(2, java.sql.Date.valueOf(transaction.getDate()));
            pstm.setFloat(3, transaction.getValue());
            pstm.setInt(4, transaction.getCategoryId());
            pstm.setInt(5, transaction.getAccountId());
            pstm.setInt(6, transaction.getUserId());

            pstm.execute();

            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public List<Transaction> findTransactionsFromTheLastNMonths(int userId, int accountId, int N) {
        List<Transaction> transactions = new ArrayList<>();

        try {
            String sql = """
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
                    """;
            PreparedStatement pstm = connection.prepareStatement(sql);
            pstm.setInt(1, userId);
            pstm.setInt(2, accountId);
            pstm.setInt(3, N);

            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                Transaction t = new Transaction();
                t.setId(rs.getInt("id_transaction_pk"));
                t.setDescription(rs.getString("description"));
                t.setDate(rs.getDate("date").toLocalDate());
                t.setValue(rs.getFloat("value"));
                t.setCategoryName(rs.getString("category_name"));
                t.setType(rs.getString("category_type"));
                transactions.add(t);
            }

            rs.close();
            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return transactions;
    }
}