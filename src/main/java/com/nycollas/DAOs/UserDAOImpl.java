package com.nycollas.DAOs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.nycollas.database.ConnectionFactory;

import com.nycollas.models.User;
import com.nycollas.models.interfaces.UserDAO;

public class UserDAOImpl implements UserDAO {
    private static Connection connection;

    public UserDAOImpl() {
        connection = ConnectionFactory.getInstancia().getConexao();
    }

    @Override
    public void createUser(User user) {
        try {
            String sql = "INSERT INTO TCA_cashmetrics_Users (name, email, password) VALUES (?, ?, ?)";
            PreparedStatement pstm = connection.prepareStatement(sql);

            pstm.setString(1, user.getName());
            pstm.setString(2, user.getEmail());
            pstm.setString(3, user.getPassword());

            pstm.execute();

            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public boolean emailExists(String email) {
        try {
            String sql = "SELECT COUNT(*) FROM TCA_cashmetrics_Users WHERE email = ?";
            PreparedStatement pstm = connection.prepareStatement(sql);
            pstm.setString(1, email);

            var rs = pstm.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

            rs.close();
            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }

    @Override
    public User findUserByEmail(String email) {
        User user = null;

        try {
            String sql = "SELECT id_user_pk, name, email, password FROM TCA_cashmetrics_Users WHERE email = ?";
            PreparedStatement pstm = connection.prepareStatement(sql);
            pstm.setString(1, email);

            var rs = pstm.executeQuery();

            if (rs.next()) {
                user = new User();
                user.setId(rs.getInt("id_user_pk"));
                user.setName(rs.getString("name"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
            }

            rs.close();
            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return user;
    }

    @Override
    public User findUserById(int id) {
        try {
            String sql = "SELECT * FROM TCA_cashmetrics_Users WHERE id_user_pk = ?";
            PreparedStatement pstm = connection.prepareStatement(sql);
            pstm.setInt(1, id);
            ResultSet rs = pstm.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("id_user_pk"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    @Override
    public void updateUser(User user) {
        try {
            String sql = "UPDATE TCA_cashmetrics_Users SET name = ?, email = ?, password = ? WHERE id_user_pk = ?";
            PreparedStatement pstm = connection.prepareStatement(sql);

            pstm.setString(1, user.getName());
            pstm.setString(2, user.getEmail());
            pstm.setString(3, user.getPassword());
            pstm.setInt(4, user.getId());

            pstm.executeUpdate();
            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
