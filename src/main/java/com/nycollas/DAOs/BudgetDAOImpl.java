package com.nycollas.DAOs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.nycollas.database.ConnectionFactory;
import com.nycollas.models.Budget;
import com.nycollas.models.interfaces.BudgetDAO;

public class BudgetDAOImpl implements BudgetDAO {
    private static Connection connection;

    public BudgetDAOImpl() {
        connection = ConnectionFactory.getInstancia().getConexao();
    }

    @Override
    public void createBudget(Budget budget) {
        try {
            String sql = "INSERT INTO TCA_cashmetrics_Budgets (description, limit_value, period, start_date, end_date, id_account_fk, id_category_fk, id_user_fk) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstm = connection.prepareStatement(sql);

            pstm.setString(1, budget.getDescription());
            pstm.setFloat(2, budget.getLimitValue());
            
            if (budget.getPeriod() != null) {
                pstm.setString(3, budget.getPeriod().name().toLowerCase());
            } else {
                pstm.setNull(3, java.sql.Types.VARCHAR);
            }

            pstm.setDate(4, java.sql.Date.valueOf(budget.getStartDate()));
            
            if (budget.getEndDate() != null) {
                pstm.setDate(5, java.sql.Date.valueOf(budget.getEndDate()));
            } else {
                pstm.setNull(5, java.sql.Types.DATE);
            }
            
            pstm.setInt(6, budget.getAccountId());
            pstm.setInt(7, budget.getCategoryId());
            pstm.setInt(8, budget.getUserId());

            pstm.execute();

            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
