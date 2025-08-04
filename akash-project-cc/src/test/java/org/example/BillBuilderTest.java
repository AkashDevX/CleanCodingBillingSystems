package org.example;

import org.example.builder.BillBuilder;
import org.example.model.Bill;
import org.example.model.Item;
import org.junit.Test;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class BillBuilderTest {

    @Test
    public void testBillBuilder() {
        // Create some sample items
        Item item1 = new Item(1, "Item 1", 10.0, 2, new Date(), new Date());
        Item item2 = new Item(2, "Item 2", 20.0, 1, new Date(), new Date());
        List<Item> items = Arrays.asList(item1, item2);

        // Set up builder values
        int id = 123;
        String customerName = "John Doe";
        Date date = new Date();
        double totalAmount = 40.0;
        double cashTendered = 50.0;
        double change = 10.0;

        // Build the Bill using BillBuilder
        Bill bill = new BillBuilder()
                .setId(id)
                .setCustomerName(customerName)
                .setDate(date)
                .setItems(items)
                .setTotalAmount(totalAmount)
                .setCashTendered(cashTendered)
                .setChange(change)
                .build();

        // Assertions to verify the Bill object
        assertEquals(id, bill.getId());
        assertEquals(customerName, bill.getCustomerName());
        assertEquals(date, bill.getDate());
        assertEquals(items, bill.getItems());
        assertEquals(totalAmount, bill.getTotalAmount(), 0.001);
        assertEquals(cashTendered, bill.getCashTendered(), 0.001);
        assertEquals(change, bill.getChange(), 0.001);
    }
}
