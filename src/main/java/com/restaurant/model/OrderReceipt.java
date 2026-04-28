package com.restaurant.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * Full receipt for one order (header + line items) for bill modal / API.
 */
public class OrderReceipt {

    private final int orderId;
    private final int billId;
    private final LocalDateTime orderDate;
    private final String customerName;
    private final String customerPhone;
    private final BigDecimal totalAmount;
    private final List<OrderReceiptLine> lines;

    public OrderReceipt(
            int orderId,
            int billId,
            LocalDateTime orderDate,
            String customerName,
            String customerPhone,
            BigDecimal totalAmount,
            List<OrderReceiptLine> lines) {
        this.orderId = orderId;
        this.billId = billId;
        this.orderDate = orderDate;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.totalAmount = totalAmount == null ? BigDecimal.ZERO : totalAmount;
        this.lines = lines == null ? Collections.emptyList() : Collections.unmodifiableList(lines);
    }

    public int getOrderId() {
        return orderId;
    }

    public int getBillId() {
        return billId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public List<OrderReceiptLine> getLines() {
        return lines;
    }
}
