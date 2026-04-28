package com.restaurant.dao;

/**
 * Raised when requested quantity exceeds available stock for any menu item.
 */
public class InsufficientStockException extends Exception {

    private final int itemId;
    private final String itemName;
    private final int requestedQty;
    private final int availableQty;

    public InsufficientStockException(int itemId, String itemName, int requestedQty, int availableQty) {
        super("Insufficient stock for item " + itemId + ": requested " + requestedQty + ", available " + availableQty);
        this.itemId = itemId;
        this.itemName = itemName;
        this.requestedQty = requestedQty;
        this.availableQty = availableQty;
    }

    public int getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public int getRequestedQty() {
        return requestedQty;
    }

    public int getAvailableQty() {
        return availableQty;
    }
}
