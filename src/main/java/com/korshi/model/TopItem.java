package com.korshi.model;

/** Lightweight projection used for "most requested items" widgets (sidebar, admin dashboard). */
public class TopItem {

    private final Long itemId;
    private final String title;
    private final long bookingCount;

    public TopItem(Long itemId, String title, long bookingCount) {
        this.itemId = itemId;
        this.title = title;
        this.bookingCount = bookingCount;
    }

    public Long getItemId() { return itemId; }
    public String getTitle() { return title; }
    public long getBookingCount() { return bookingCount; }
}
