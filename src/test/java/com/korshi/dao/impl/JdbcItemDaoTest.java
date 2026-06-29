package com.korshi.dao.impl;

import com.korshi.dao.pool.ConnectionPool;
import com.korshi.model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JdbcItemDaoTest {

    @Mock private ConnectionPool pool;
    @Mock private Connection connection;
    @Mock private PreparedStatement statement;
    @Mock private ResultSet resultSet;
    @Mock private ResultSet generatedKeys;

    private JdbcItemDao itemDao;

    @BeforeEach
    void setUp() {
        itemDao = new JdbcItemDao(pool);
        when(pool.getConnection()).thenReturn(connection);
    }

    @Test
    void save_setsGeneratedItemId() throws SQLException {
        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(statement);
        when(statement.getGeneratedKeys()).thenReturn(generatedKeys);
        when(generatedKeys.next()).thenReturn(true);
        when(generatedKeys.getLong(1)).thenReturn(10L);

        Item item = new Item();
        item.setOwnerId(1L);
        item.setCategoryId(2L);
        item.setTitle("Drill");
        item.setPricePerDay(BigDecimal.TEN);
        item.setDepositAmount(BigDecimal.ONE);

        Item saved = itemDao.save(item);

        assertEquals(10L, saved.getItemId());
    }

    @Test
    void findById_mapsRow() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong("item_id")).thenReturn(1L);
        when(resultSet.getLong("owner_id")).thenReturn(2L);
        when(resultSet.getLong("category_id")).thenReturn(3L);
        when(resultSet.getString("title")).thenReturn("Drill");
        when(resultSet.getString("description")).thenReturn("desc");
        when(resultSet.getBigDecimal("price_per_day")).thenReturn(BigDecimal.TEN);
        when(resultSet.getBigDecimal("deposit_amount")).thenReturn(BigDecimal.ONE);
        when(resultSet.getTimestamp("created_at")).thenReturn(null);

        Item item = itemDao.findById(1L).orElseThrow();

        assertEquals("Drill", item.getTitle());
        assertEquals(2L, item.getOwnerId());
    }

    @Test
    void findById_returnsEmptyWhenMissing() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        assertTrue(itemDao.findById(99L).isEmpty());
    }

    @Test
    void findPage_withCategoryFilter_bindsCategoryIdFirst() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        itemDao.findPage(0, 10, 5L);

        verify(statement).setLong(1, 5L);
        verify(statement).setInt(2, 10);
        verify(statement).setInt(3, 0);
    }

    @Test
    void findPage_withoutCategory_bindsOnlyLimitAndOffset() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        itemDao.findPage(0, 10, null);

        verify(statement).setInt(1, 10);
        verify(statement).setInt(2, 0);
    }

    @Test
    void count_withoutCategory_returnsTotal() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong(1)).thenReturn(3L);

        assertEquals(3L, itemDao.count(null));
    }

    @Test
    void update_executesUpdateStatement() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);

        Item item = new Item();
        item.setItemId(1L);
        item.setCategoryId(2L);
        item.setTitle("Drill v2");
        item.setDescription("d");
        item.setPricePerDay(BigDecimal.TEN);
        item.setDepositAmount(BigDecimal.ONE);

        itemDao.update(item);

        verify(statement).executeUpdate();
    }

    @Test
    void delete_executesDeleteStatement() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);

        itemDao.delete(1L);

        verify(statement).setLong(1, 1L);
        verify(statement).executeUpdate();
    }

    @Test
    void findByOwner_mapsMultipleItems() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getLong("item_id")).thenReturn(1L, 2L);
        when(resultSet.getLong("owner_id")).thenReturn(9L, 9L);
        when(resultSet.getLong("category_id")).thenReturn(1L, 1L);
        when(resultSet.getString("title")).thenReturn("A", "B");
        when(resultSet.getBigDecimal("price_per_day")).thenReturn(BigDecimal.ONE);
        when(resultSet.getBigDecimal("deposit_amount")).thenReturn(BigDecimal.ZERO);

        List<Item> items = itemDao.findByOwner(9L);

        assertEquals(2, items.size());
    }

    @Test
    void search_withCategory_bindsTitlePatternThenCategoryThenLimitOffset() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        itemDao.search("drill", 5L, 0, 6);

        verify(statement).setString(1, "%drill%");
        verify(statement).setLong(2, 5L);
        verify(statement).setInt(3, 6);
        verify(statement).setInt(4, 0);
    }

    @Test
    void search_withoutCategory_bindsOnlyTitlePatternAndPaging() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        itemDao.search("bike", null, 0, 6);

        verify(statement).setString(1, "%bike%");
        verify(statement).setInt(2, 6);
        verify(statement).setInt(3, 0);
    }

    @Test
    void countSearch_withCategory_returnsMatchCount() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong(1)).thenReturn(2L);

        assertEquals(2L, itemDao.countSearch("drill", 5L));
    }
}
