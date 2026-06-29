package com.korshi.service;

import com.korshi.model.Category;
import com.korshi.model.Item;
import com.korshi.model.ItemCopy;

import java.math.BigDecimal;
import java.util.List;

public interface ItemService {

    /**
     * Creates a new item listing together with its initial copies.
     *
     * @param ownerId        id of the owner publishing the item
     * @param categoryId     category the item belongs to
     * @param title          item title
     * @param description    free-text description
     * @param pricePerDay    daily rental price
     * @param depositAmount  refundable deposit amount
     * @param inventoryNumbers unique inventory numbers, one per physical copy
     * @param imagePath      public path to the item's photo (already validated and stored), may be null
     * @return the persisted item
     */
    Item createItem(Long ownerId, Long categoryId, String title, String description,
                     BigDecimal pricePerDay, BigDecimal depositAmount, List<String> inventoryNumbers,
                     String imagePath);

    Item getItem(Long itemId);

    List<Item> getPage(int page, int pageSize, Long categoryId);

    long countItems(Long categoryId);

    /**
     * Searches items by a "contains" match on the title, optionally narrowed to a category.
     * A blank or null query is equivalent to {@link #getPage}.
     */
    List<Item> search(String titleQuery, Long categoryId, int page, int pageSize);

    long countSearch(String titleQuery, Long categoryId);

    List<Item> getByOwner(Long ownerId);

    List<ItemCopy> getCopies(Long itemId);

    List<Category> getCategories();

    void updateItem(Item item);

    void deleteItem(Long itemId);
}
