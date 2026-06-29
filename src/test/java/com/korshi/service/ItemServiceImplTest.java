package com.korshi.service;

import com.korshi.dao.CategoryDao;
import com.korshi.dao.ItemCopyDao;
import com.korshi.dao.ItemDao;
import com.korshi.exception.NotFoundException;
import com.korshi.model.Item;
import com.korshi.model.ItemCopy;
import com.korshi.service.impl.ItemServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock private ItemDao itemDao;
    @Mock private ItemCopyDao itemCopyDao;
    @Mock private CategoryDao categoryDao;

    private ItemServiceImpl itemService;

    @BeforeEach
    void setUp() {
        itemService = new ItemServiceImpl(itemDao, itemCopyDao, categoryDao);
    }

    @Test
    void createItem_savesItemAndAllCopies() {
        when(itemDao.save(any(Item.class))).thenAnswer(invocation -> {
            Item i = invocation.getArgument(0);
            i.setItemId(1L);
            return i;
        });
        when(itemCopyDao.save(any(ItemCopy.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Item result = itemService.createItem(1L, 2L, "Drill", "<b>desc</b>",
                BigDecimal.TEN, BigDecimal.ONE, List.of("DRL-1", "DRL-2"), null);

        assertEquals(1L, result.getItemId());
        assertFalse(result.getDescription().contains("<b>"));
        verify(itemCopyDao, times(2)).save(any(ItemCopy.class));
    }

    @Test
    void getItem_throwsWhenMissing() {
        when(itemDao.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> itemService.getItem(99L));
    }

    @Test
    void getPage_computesOffsetFromPageNumber() {
        when(itemDao.findPage(10, 5, null)).thenReturn(List.of());

        itemService.getPage(3, 5, null);

        verify(itemDao).findPage(10, 5, null);
    }

    @Test
    void search_blankQueryDelegatesToFindPage() {
        when(itemDao.findPage(0, 6, null)).thenReturn(List.of());

        itemService.search("  ", null, 1, 6);

        verify(itemDao).findPage(0, 6, null);
        verify(itemDao, never()).search(any(), any(), anyInt(), anyInt());
    }

    @Test
    void search_nonBlankQueryDelegatesToSearch() {
        when(itemDao.search("drill", 3L, 0, 6)).thenReturn(List.of());

        itemService.search("  drill  ", 3L, 1, 6);

        verify(itemDao).search("drill", 3L, 0, 6);
    }

    @Test
    void countSearch_blankQueryDelegatesToCount() {
        when(itemDao.count(null)).thenReturn(5L);

        assertEquals(5L, itemService.countSearch(null, null));
        verify(itemDao, never()).countSearch(any(), any());
    }

    @Test
    void countSearch_nonBlankQueryDelegatesToCountSearch() {
        when(itemDao.countSearch("bike", null)).thenReturn(2L);

        assertEquals(2L, itemService.countSearch("bike", null));
    }
}
