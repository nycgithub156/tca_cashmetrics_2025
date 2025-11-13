package com.nycollas.DAOs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.nycollas.models.Account;
import com.nycollas.models.interfaces.AccountDAO;

import com.nycollas.database.ConnectionFactory;

public class AccountDAOImpl implements AccountDAO {
    private static Connection connection;

    public AccountDAOImpl() {
        connection = ConnectionFactory.getInstancia().getConexao();
    }

    @Override
    public void createAccount(Account account) {
        try {
            String sql = "INSERT INTO TCA_cashmetrics_Accounts (name, current_balance, is_default, id_user_fk) VALUES (?, ?, ?, ?)";
            PreparedStatement pstm = connection.prepareStatement(sql);

            pstm.setString(1, account.getName());
            pstm.setFloat(2, account.getCurrentBalance());
            pstm.setBoolean(3, account.isDefault());
            pstm.setInt(4, account.getUserId());

            pstm.execute();

            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public Account findDefaultAccountByUser(int userId) {
        Account account = null;
        try {
            String sql = """
                        SELECT *
                        FROM TCA_cashmetrics_Accounts
                        WHERE id_user_fk = ?
                          AND is_default = 1
                          AND is_deleted = 0
                        LIMIT 1
                    """;
            PreparedStatement pstm = connection.prepareStatement(sql);
            pstm.setInt(1, userId);
            ResultSet rs = pstm.executeQuery();

            if (rs.next()) {
                account = new Account();
                account.setId(rs.getInt("id_account_pk"));
                account.setName(rs.getString("name"));
                account.setCurrentBalance(rs.getFloat("current_balance"));
                account.setDefault(rs.getBoolean("is_default"));
                account.setUserId(rs.getInt("id_user_fk"));
            }

            rs.close();
            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return account;
    }

    @Override
    public Account findAccountById(int accountId) {
        try {
            String sql = """
                        SELECT * FROM TCA_cashmetrics_Accounts
                        WHERE id_account_pk = ?
                          AND is_deleted = 0
                    """;
            PreparedStatement pstm = connection.prepareStatement(sql);
            pstm.setInt(1, accountId);
            ResultSet rs = pstm.executeQuery();

            if (rs.next()) {
                Account account = new Account();
                account.setId(rs.getInt("id_account_pk"));
                account.setName(rs.getString("name"));
                account.setCurrentBalance(rs.getFloat("current_balance"));
                account.setUserId(rs.getInt("id_user_fk"));
                return account;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }

    @Override
    public List<Account> findAccountsByUser(int userId) {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT id_account_pk, name, current_balance, is_default, id_user_fk FROM TCA_cashmetrics_Accounts WHERE id_user_fk = ? AND is_deleted = 0";

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {
            pstm.setInt(1, userId);
            ResultSet rs = pstm.executeQuery();

            while (rs.next()) {
                Account acc = new Account();
                acc.setId(rs.getInt("id_account_pk"));
                acc.setName(rs.getString("name"));
                acc.setCurrentBalance(rs.getFloat("current_balance"));
                acc.setDefault(rs.getBoolean("is_default"));
                acc.setUserId(rs.getInt("id_user_fk"));
                accounts.add(acc);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return accounts;
    }

    @Override
    public void softDeleteAccount(int accountId, int userId) {
        String sql = "UPDATE TCA_cashmetrics_Accounts SET is_deleted = 1 WHERE id_account_pk = ? AND id_user_fk = ? AND is_default != 1";
        try (PreparedStatement pstm = connection.prepareStatement(sql)) {
            pstm.setInt(1, accountId);
            pstm.setInt(2, userId);

            pstm.execute();

            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}