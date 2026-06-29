package com.korshi.dao.impl;

import com.korshi.dao.ItemDao;
import com.korshi.dao.pool.ConnectionPool;
import com.korshi.exception.DaoException;
import com.korshi.model.Item;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcItemDao implements ItemDao {

    private final ConnectionPool pool;

    public JdbcItemDao(ConnectionPool pool) {
        this.pool = pool;
    }

    @Override
    public Item save(Item item) {
        String sql = "INSERT INTO items (owner_id, category_id, title, description, price_per_day, deposit_amount, image_path) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, item.getOwnerId());
            statement.setLong(2, item.getCategoryId());
            statement.setString(3, item.getTitle());
            statement.setString(4, item.getDescription());
            statement.setBigDecimal(5, item.getPricePerDay());
            statement.setBigDecimal(6, item.getDepositAmount());
            statement.setString(7, item.getImagePath());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    item.setItemId(keys.getLong(1));
                }
            }
            return item;
        } catch (SQLException e) {
            throw new DaoException("Failed to save item", e);
        }
    }

    @Override
    public Optional<Item> findById(Long itemId) {
        String sql = "SELECT * FROM items WHERE item_id = ?";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, itemId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find item by id", e);
        }
    }

    @Override
    public List<Item> findPage(int offset, int limit, Long categoryId) {
        String sql = categoryId == null
                ? "SELECT * FROM items ORDER BY item_id LIMIT ? OFFSET ?"
                : "SELECT * FROM items WHERE category_id = ? ORDER BY item_id LIMIT ? OFFSET ?";
        List<Item> items = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            int idx = 1;
            if (categoryId != null) {
                statement.setLong(idx++, categoryId);
            }
            statement.setInt(idx++, limit);
            statement.setInt(idx, offset);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    items.add(map(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new DaoException("Failed to list items", e);
        }
    }

    @Override
    public long count(Long categoryId) {
        String sql = categoryId == null
                ? "SELECT COUNT(*) FROM items"
                : "SELECT COUNT(*) FROM items WHERE category_id = ?";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (categoryId != null) {
                statement.setLong(1, categoryId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to count items", e);
        }
    }

    @Override
    public List<Item> findByOwner(Long ownerId) {
        String sql = "SELECT * FROM items WHERE owner_id = ? ORDER BY item_id";
        List<Item> items = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, ownerId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    items.add(map(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new DaoException("Failed to find items by owner", e);
        }
    }

    @Override
    public void update(Item item) {
        String sql = "UPDATE items SET category_id = ?, title = ?, description = ?, price_per_day = ?, " +
                "deposit_amount = ?, image_path = ? WHERE item_id = ?";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, item.getCategoryId());
            statement.setString(2, item.getTitle());
            statement.setString(3, item.getDescription());
            statement.setBigDecimal(4, item.getPricePerDay());
            statement.setBigDecimal(5, item.getDepositAmount());
            statement.setString(6, item.getImagePath());
            statement.setLong(7, item.getItemId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to update item", e);
        }
    }

    @Override
    public void delete(Long itemId) {
        String sql = "DELETE FROM items WHERE item_id = ?";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, itemId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to delete item", e);
        }
    }

    @Override
    public List<Item> search(String titleQuery, Long categoryId, int offset, int limit) {
        StringBuilder sql = new StringBuilder("SELECT * FROM items WHERE title ILIKE ?");
        if (categoryId != null) {
            sql.append(" AND category_id = ?");
        }
        sql.append(" ORDER BY item_id LIMIT ? OFFSET ?");
        List<Item> items = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int idx = 1;
            statement.setString(idx++, "%" + titleQuery + "%");
            if (categoryId != null) {
                statement.setLong(idx++, categoryId);
            }
            statement.setInt(idx++, limit);
            statement.setInt(idx, offset);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    items.add(map(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new DaoException("Failed to search items", e);
        }
    }

    @Override
    public long countSearch(String titleQuery, Long categoryId) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM items WHERE title ILIKE ?");
        if (categoryId != null) {
            sql.append(" AND category_id = ?");
        }
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            statement.setString(1, "%" + titleQuery + "%");
            if (categoryId != null) {
                statement.setLong(2, categoryId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to count search results", e);
        }
    }

    private Item map(ResultSet rs) throws SQLException {
        Item item = new Item();
        item.setItemId(rs.getLong("item_id"));
        item.setOwnerId(rs.getLong("owner_id"));
        item.setCategoryId(rs.getLong("category_id"));
        item.setTitle(rs.getString("title"));
        item.setDescription(rs.getString("description"));
        item.setPricePerDay(rs.getBigDecimal("price_per_day"));
        item.setDepositAmount(rs.getBigDecimal("deposit_amount"));
        item.setImagePath(rs.getString("image_path"));
        if (rs.getTimestamp("created_at") != null) {
            item.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        return item;
    }
}
