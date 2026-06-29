package com.korshi.dao;

import com.korshi.model.Item;

import java.util.List;
import java.util.Optional;

public interface ItemDao {

    Item save(Item item);

    Optional<Item> findById(Long itemId);

    List<Item> findPage(int offset, int limit, Long categoryId);

    long count(Long categoryId);

    /** Title search combined with an optional category filter (autocomplete-style "contains" match). */
    List<Item> search(String titleQuery, Long categoryId, int offset, int limit);

    long countSearch(String titleQuery, Long categoryId);

    List<Item> findByOwner(Long ownerId);

    void update(Item item);

    void delete(Long itemId);
}
