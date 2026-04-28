package com.restaurant.model;

/**
 * One line on an order (item + quantity).
 */
public class OrderLine {

    private final int itemId;
    private final int quantity;

    public OrderLine(int itemId, int quantity) {
        this.itemId = itemId;
        this.quantity = quantity;
    }

    public int getItemId() {
        return itemId;
    }

    public int getQuantity() {
        return quantity;
    }
}
