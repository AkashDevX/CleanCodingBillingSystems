package org.example.model;

import java.util.Date;

public class Item {
    private int code;
    private String name;
    private double price;
    private int quantity;
    private Date purchaseDate;
    private Date expiryDate;

    public Item(int code, String name, double price, int quantity, Date purchaseDate,Date expiryDate) {
        this.code = code;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.purchaseDate = purchaseDate;
        this.expiryDate=expiryDate;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
    public java.sql.Date getPurchaseDate() { return (java.sql.Date) purchaseDate; }
    public java.sql.Date getExpiryDate(){return (java.sql.Date) expiryDate;}

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }


    @Override
    public String toString() {
        return "Item{" +
                "code=" + code +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                '}';
    }
}
