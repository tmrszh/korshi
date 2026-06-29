package com.korshi.dao;

import com.korshi.model.ItemCopy;
import com.korshi.model.enums.CopyStatus;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface ItemCopyDao {

    ItemCopy save(ItemCopy copy);

    Optional<ItemCopy> findById(Long copyId);

    List<ItemCopy> findByItem(Long itemId);

    /** Finds the first available copy for the given item using the supplied transactional connection. */
    Optional<ItemCopy> findFirstAvailableForUpdate(Connection connection, Long itemId);

    void updateStatus(Connection connection, Long copyId, CopyStatus status);

    void delete(Long copyId);
}
