package com.restaurant.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * One line on a receipt (item name, quantity, unit price from menu at order time via join).
 */
public class OrderReceiptLine {

    private final String itemName;
    private final int quantity;
    private final BigDecimal unitPrice;

    public OrderReceiptLine(String itemName, int quantity, BigDecimal unitPrice) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice == null ? BigDecimal.ZERO : unitPrice;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }
}
