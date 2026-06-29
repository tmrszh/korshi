package com.korshi.service.impl;

import com.korshi.dao.CategoryDao;
import com.korshi.dao.ItemCopyDao;
import com.korshi.dao.ItemDao;
import com.korshi.exception.NotFoundException;
import com.korshi.model.Category;
import com.korshi.model.Item;
import com.korshi.model.ItemCopy;
import com.korshi.model.enums.CopyStatus;
import com.korshi.service.ItemService;
import com.korshi.util.InputSanitizer;

import java.math.BigDecimal;
import java.util.List;

public class ItemServiceImpl implements ItemService {

    private final ItemDao itemDao;
    private final ItemCopyDao itemCopyDao;
    private final CategoryDao categoryDao;

    public ItemServiceImpl(ItemDao itemDao, ItemCopyDao itemCopyDao, CategoryDao categoryDao) {
        this.itemDao = itemDao;
        this.itemCopyDao = itemCopyDao;
        this.categoryDao = categoryDao;
    }

    @Override
    public Item createItem(Long ownerId, Long categoryId, String title, String description,
                            BigDecimal pricePerDay, BigDecimal depositAmount, List<String> inventoryNumbers,
                            String imagePath) {
        Item item = new Item();
        item.setOwnerId(ownerId);
        item.setCategoryId(categoryId);
        item.setTitle(InputSanitizer.escapeHtml(title));
        item.setDescription(InputSanitizer.escapeHtml(description));
        item.setPricePerDay(pricePerDay);
        item.setDepositAmount(depositAmount);
        item.setImagePath(imagePath);
        Item saved = itemDao.save(item);

        for (String inventoryNumber : inventoryNumbers) {
            ItemCopy copy = new ItemCopy();
            copy.setItemId(saved.getItemId());
            copy.setInventoryNumber(inventoryNumber);
            copy.setStatus(CopyStatus.AVAILABLE);
            itemCopyDao.save(copy);
        }
        return saved;
    }

    @Override
    public Item getItem(Long itemId) {
        return itemDao.findById(itemId).orElseThrow(() -> new NotFoundException("Item not found: " + itemId));
    }

    @Override
    public List<Item> getPage(int page, int pageSize, Long categoryId) {
        int offset = Math.max(0, (page - 1) * pageSize);
        return itemDao.findPage(offset, pageSize, categoryId);
    }

    @Override
    public long countItems(Long categoryId) {
        return itemDao.count(categoryId);
    }

    @Override
    public List<Item> search(String titleQuery, Long categoryId, int page, int pageSize) {
        int offset = Math.max(0, (page - 1) * pageSize);
        if (titleQuery == null || titleQuery.isBlank()) {
            return itemDao.findPage(offset, pageSize, categoryId);
        }
        return itemDao.search(titleQuery.trim(), categoryId, offset, pageSize);
    }

    @Override
    public long countSearch(String titleQuery, Long categoryId) {
        if (titleQuery == null || titleQuery.isBlank()) {
            return itemDao.count(categoryId);
        }
        return itemDao.countSearch(titleQuery.trim(), categoryId);
    }

    @Override
    public List<Item> getByOwner(Long ownerId) {
        return itemDao.findByOwner(ownerId);
    }

    @Override
    public List<ItemCopy> getCopies(Long itemId) {
        return itemCopyDao.findByItem(itemId);
    }

    @Override
    public List<Category> getCategories() {
        return categoryDao.findAll();
    }

    @Override
    public void updateItem(Item item) {
        itemDao.update(item);
    }

    @Override
    public void deleteItem(Long itemId) {
        itemDao.delete(itemId);
    }
}
