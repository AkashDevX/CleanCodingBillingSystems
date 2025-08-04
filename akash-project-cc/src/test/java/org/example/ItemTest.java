package org.example;

import org.example.model.Item;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

public class ItemTest {

    @Test
    public void testItem() throws NoSuchFieldException, IllegalAccessException {
        // Create a Date object for testing
        Date purchaseDate = new Date();
        Date expiryDate = new Date();

        // Create an Item object using reflection to set private fields
        Item item = new Item(1, "Item1", 10.5, 5, purchaseDate, expiryDate);

        // Use reflection to access private fields
        Field purchaseDateField = Item.class.getDeclaredField("purchaseDate");
        purchaseDateField.setAccessible(true);
        Date actualPurchaseDate = (Date) purchaseDateField.get(item);

        Field expiryDateField = Item.class.getDeclaredField("expiryDate");
        expiryDateField.setAccessible(true);
        Date actualExpiryDate = (Date) expiryDateField.get(item);

        // Test getters
        assertEquals(1, item.getCode());
        assertEquals("Item1", item.getName());
        assertEquals(10.5, item.getPrice(), 0.001); // Double comparison with delta
        assertEquals(5, item.getQuantity());
        assertEquals(purchaseDate, actualPurchaseDate); // Verify date equality
        assertEquals(expiryDate, actualExpiryDate); // Verify date equality

        // Test setters
        item.setName("NewName");
        item.setPrice(15.75);
        item.setQuantity(10);

        assertEquals("NewName", item.getName());
        assertEquals(15.75, item.getPrice(), 0.001); // Double comparison with delta
        assertEquals(10, item.getQuantity());

        // Test toString() method
        String expectedToString = "Item{code=1, name='NewName', price=15.75, quantity=10}";
        assertEquals(expectedToString, item.toString());
    }
}
