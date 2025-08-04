package org.example.factory;

import org.example.model.Item;

import java.util.Date;

// ItemFactory.java
public class ItemFactory {
    public static Item createItem(int code, String name, double price, int quantity, Date purchaseDate, Date expiryDate) {
        return new Item(code, name, price, quantity,purchaseDate,expiryDate);
    }
}
