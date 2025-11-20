package com.nycollas.DAOs;

import com.nycollas.models.Goal;
import com.nycollas.models.interfaces.GoalDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.nycollas.database.ConnectionFactory;

public class GoalDAOImpl implements GoalDAO {
    private static Connection connection;

    public GoalDAOImpl() {
        connection = ConnectionFactory.getInstancia().getConexao();
    }

    @Override
    public void createGoal(Goal goal) {
        try {
            String sql = "INSERT INTO TCA_cashmetrics_Goals (description, target_value, due_date, id_account_fk, id_user_fk) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pstm = connection.prepareStatement(sql);

            pstm.setString(1, goal.getDescription());
            pstm.setFloat(2, goal.getTargetValue());

            if (goal.getDueDate() != null) {
                pstm.setDate(3, java.sql.Date.valueOf(goal.getDueDate()));
            } else {
                pstm.setNull(3, java.sql.Types.DATE);
            }

            pstm.setInt(4, goal.getAccountId());
            pstm.setInt(5, goal.getUserId());

            pstm.execute();

            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}