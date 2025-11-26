package com.nycollas.DAOs;

import com.nycollas.models.Goal;
import com.nycollas.models.enums.GoalStatus;
import com.nycollas.models.interfaces.GoalDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.nycollas.database.ConnectionFactory;

public class GoalDAOImpl implements GoalDAO {
    private static Connection connection;

    public GoalDAOImpl() {
        connection = ConnectionFactory.getInstancia().getConexao();
    }

    @Override
    public void createGoal(Goal goal) {
        String sql = "INSERT INTO TCA_cashmetrics_Goals (description, target_value, due_date, id_account_fk, id_user_fk) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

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

    @Override
    public List<Goal> findGoalsByUserAndAccount(int userId, int accountId) {
        List<Goal> goals = new ArrayList<>();

        String sql = """
                    SELECT
                        id_goal_pk,
                        description,
                        target_value,
                        current_value,
                        due_date,
                        status,
                        created_at,
                        id_account_fk,
                        id_user_fk
                    FROM TCA_cashmetrics_Goals
                    WHERE id_user_fk = ?
                      AND id_account_fk = ?
                      AND is_deleted = 0
                    ORDER BY created_at DESC
                """;

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {
            pstm.setInt(1, userId);
            pstm.setInt(2, accountId);

            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                Goal goal = new Goal(
                        rs.getInt("id_goal_pk"),
                        rs.getString("description"),
                        rs.getFloat("target_value"),
                        rs.getFloat("current_value"),
                        (rs.getDate("due_date") != null ? rs.getDate("due_date").toLocalDate() : null),
                        GoalStatus.valueOf(rs.getString("status")),
                        rs.getDate("created_at").toLocalDate(),
                        rs.getInt("id_account_fk"),
                        rs.getInt("id_user_fk"));

                goals.add(goal);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return goals;
    }
}