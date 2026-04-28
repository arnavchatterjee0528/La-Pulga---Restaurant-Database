package com.restaurant.model;

import java.math.BigDecimal;

/**
 * Row from MENU.
 */
public class MenuItem {

    private final int itemId;
    private final String itemName;
    private final BigDecimal price;
    private final int stockQty;

    public MenuItem(int itemId, String itemName, BigDecimal price, int stockQty) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.price = price;
        this.stockQty = stockQty;
    }

    public int getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStockQty() {
        return stockQty;
    }
}
