package org.example.model;

import java.util.Date;

public class ItemBatch {
    private int itemCode;
    private Date purchaseDate;
    private int quantity;
    private Date expiryDate;

    public ItemBatch(int itemCode, Date purchaseDate, int quantity, Date expiryDate) {
        this.itemCode = itemCode;
        this.purchaseDate = purchaseDate;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public ItemBatch(int itemCode, String date, int quantity) {

    }

    public int getItemCode() {
        return itemCode;
    }

    public Date getPurchaseDate() {
        return purchaseDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public java.sql.Date getExpiryDate() {
        return (java.sql.Date) expiryDate;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
