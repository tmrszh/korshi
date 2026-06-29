package com.korshi.dao.impl;

import com.korshi.dao.ItemCopyDao;
import com.korshi.dao.pool.ConnectionPool;
import com.korshi.exception.DaoException;
import com.korshi.model.ItemCopy;
import com.korshi.model.enums.CopyStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcItemCopyDao implements ItemCopyDao {

    private final ConnectionPool pool;

    public JdbcItemCopyDao(ConnectionPool pool) {
        this.pool = pool;
    }

    @Override
    public ItemCopy save(ItemCopy copy) {
        String sql = "INSERT INTO item_copies (item_id, inventory_number, status) VALUES (?, ?, ?)";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, copy.getItemId());
            statement.setString(2, copy.getInventoryNumber());
            statement.setString(3, copy.getStatus().name());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    copy.setCopyId(keys.getLong(1));
                }
            }
            return copy;
        } catch (SQLException e) {
            throw new DaoException("Failed to save item copy", e);
        }
    }

    @Override
    public Optional<ItemCopy> findById(Long copyId) {
        String sql = "SELECT * FROM item_copies WHERE copy_id = ?";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, copyId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find item copy", e);
        }
    }

    @Override
    public List<ItemCopy> findByItem(Long itemId) {
        String sql = "SELECT * FROM item_copies WHERE item_id = ? ORDER BY copy_id";
        List<ItemCopy> copies = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, itemId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    copies.add(map(rs));
                }
            }
            return copies;
        } catch (SQLException e) {
            throw new DaoException("Failed to find copies by item", e);
        }
    }

    @Override
    public Optional<ItemCopy> findFirstAvailableForUpdate(Connection connection, Long itemId) {
        String sql = "SELECT * FROM item_copies WHERE item_id = ? AND status = 'AVAILABLE' " +
                "ORDER BY copy_id LIMIT 1 FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, itemId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to lock an available item copy", e);
        }
    }

    @Override
    public void updateStatus(Connection connection, Long copyId, CopyStatus status) {
        String sql = "UPDATE item_copies SET status = ? WHERE copy_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setLong(2, copyId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to update item copy status", e);
        }
    }

    @Override
    public void delete(Long copyId) {
        String sql = "DELETE FROM item_copies WHERE copy_id = ?";
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, copyId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Failed to delete item copy", e);
        }
    }

    private ItemCopy map(ResultSet rs) throws SQLException {
        ItemCopy copy = new ItemCopy();
        copy.setCopyId(rs.getLong("copy_id"));
        copy.setItemId(rs.getLong("item_id"));
        copy.setInventoryNumber(rs.getString("inventory_number"));
        copy.setStatus(CopyStatus.valueOf(rs.getString("status")));
        return copy;
    }
}
