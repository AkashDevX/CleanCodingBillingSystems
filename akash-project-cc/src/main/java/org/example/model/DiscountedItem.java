package org.example.model;

public class DiscountedItem extends Item {
    private double discount;

    public DiscountedItem(Item item, double discount) {
        super(item.getCode(), item.getName(), item.getPrice(), item.getQuantity(),item.getPurchaseDate(),item.getExpiryDate());
        this.discount = discount;
    }

    @Override
    public double getPrice() {
        return super.getPrice() * (1 - discount);
    }
}
