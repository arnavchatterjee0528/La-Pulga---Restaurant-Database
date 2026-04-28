package com.restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Order header joined with customer + bill for list screens.
 */
public class OrderSummary {

    private final int orderId;
    private final int customerId;
    private final String customerName;
    private final LocalDateTime orderDate;
    private final int billId;
    private final BigDecimal totalAmount;

    public OrderSummary(
            int orderId,
            int customerId,
            String customerName,
            LocalDateTime orderDate,
            int billId,
            BigDecimal totalAmount) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.billId = billId;
        this.totalAmount = totalAmount;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public int getBillId() {
        return billId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}
