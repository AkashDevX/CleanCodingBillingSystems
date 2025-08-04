package org.example.model;

import java.util.Date;
import java.util.List;

public class Bill {
    private int id;
    private String customerName;
    private Date date;
    private List<Item> items;
    private double totalAmount;
    private double cashTendered;
    private double changeAmount;

    public Bill(int id, String customerName, Date date, List<Item> items, double totalAmount, double cashTendered, double changeAmount) {
        this.id = id;
        this.customerName = customerName;
        this.date = date;
        this.items = items;
        this.totalAmount = totalAmount;
        this.cashTendered = cashTendered;
        this.changeAmount = changeAmount;
    }

    public int getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Date getDate() {
        return date;
    }

    public List<Item> getItems() {
        return items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public double getCashTendered() {
        return cashTendered;
    }

    public double getChange() {
        return changeAmount;
    }
}
