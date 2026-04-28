package com.restaurant.model;

/**
 * Row from CUSTOMER.
 */
public class Customer {

    private final int customerId;
    private final String name;
    private final String phone;

    public Customer(int customerId, String name, String phone) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }
}
