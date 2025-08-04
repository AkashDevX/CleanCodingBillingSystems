package org.example.builder;

import org.example.model.Bill;
import org.example.model.Item;

import java.util.Date;
import java.util.List;

public class BillBuilder {
    private int id;
    private String customerName;
    private Date date;
    private List<Item> items;
    private double totalAmount;
    private double cashTendered;
    private double change;

    public BillBuilder setId(int id) {
        this.id = id;
        return this;
    }

    public BillBuilder setCustomerName(String customerName) {
        this.customerName = customerName;
        return this;
    }

    public BillBuilder setDate(Date date) {
        this.date = date;
        return this;
    }

    public BillBuilder setItems(List<Item> items) {
        this.items = items;
        return this;
    }

    public BillBuilder setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
        return this;
    }

    public BillBuilder setCashTendered(double cashTendered) {
        this.cashTendered = cashTendered;
        return this;
    }

    public BillBuilder setChange(double change) {
        this.change = change;
        return this;
    }

    public Bill build() {
        return new Bill(id, customerName, date, items, totalAmount, cashTendered, change);
    }
}
