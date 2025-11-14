package com.nycollas.DAOs;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.nycollas.models.interfaces.CategoryDAO;
import com.nycollas.models.Category;
import com.nycollas.models.enums.TransactionType;

import com.nycollas.database.ConnectionFactory;

public class CategoryDAOImpl implements CategoryDAO {
    private static Connection connection;

    public CategoryDAOImpl() {
        connection = ConnectionFactory.getInstancia().getConexao();
    }

    @Override
    public void createCategory(Category category) {
        try {
            String sql = "INSERT INTO TCA_cashmetrics_Categories (name, is_default, type, id_account_fk) VALUES (?, ?, ?, ?)";
            PreparedStatement pstm = connection.prepareStatement(sql);
            pstm.setString(1, category.getName());
            pstm.setBoolean(2, category.isDefault());
            pstm.setString(3, category.getType().name().toLowerCase());
            pstm.setInt(4, category.getAccountId());

            pstm.execute();

            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public List<Category> findCategoriesByAccountId(int accountId) {
        List<Category> categories = new ArrayList<>();

        try {
            String sql = """
                    SELECT *
                    FROM TCA_cashmetrics_Categories
                    WHERE (is_default = 1 OR id_account_fk = ?)
                    AND is_deleted = 0;
                    """;
            PreparedStatement pstm = connection.prepareStatement(sql);
            pstm.setInt(1, accountId);

            ResultSet rs = pstm.executeQuery();

            while (rs.next()) {
                Category c = new Category(
                        rs.getInt("id_category_pk"),
                        rs.getString("name"),
                        rs.getBoolean("is_default"),
                        TransactionType.valueOf(rs.getString("type").toUpperCase()),
                        rs.getInt("id_account_fk"));

                categories.add(c);
            }

            rs.close();
            pstm.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return categories;
    }
}