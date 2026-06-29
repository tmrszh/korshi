package com.korshi.dao.impl;

import com.korshi.dao.CategoryDao;
import com.korshi.dao.pool.ConnectionPool;
import com.korshi.exception.DaoException;
import com.korshi.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcCategoryDao implements CategoryDao {

    private final ConnectionPool pool;

    public JdbcCategoryDao(ConnectionPool pool) {
        this.pool = pool;
    }

    @Override
    public List<Category> findAll() {
        String sql = "SELECT * FROM categories ORDER BY name";
        List<Category> categories = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                categories.add(new Category(rs.getLong("category_id"), rs.getString("name")));
            }
            return categories;
        } catch (SQLException e) {
            throw new DaoException("Failed to list categories", e);
        }
    }
}
