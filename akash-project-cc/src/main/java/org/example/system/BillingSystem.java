package org.example.system;

import org.example.dao.ItemDAO;
import org.example.model.Item;
import org.example.model.ItemBatch;

import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class BillingSystem {
    private ItemDAO itemDAO;

    public BillingSystem(ItemDAO itemDAO) {
        this.itemDAO = itemDAO;
    }

    public void generateBill(List<Item> items, double cashTendered, String customerName, double discountRate) throws SQLException {
        double total = 0;
        double discountedAmount = 0;

        // Check availability of each item before proceeding
        for (Item item : items) {
            if (!isItemAvailable(item.getCode(), item.getQuantity())) {
                System.out.println("\t\t\tItem " + item.getName() + " is not available in the requested quantity.");
                return;
            }
        }

        // Calculate total and reduce stock
        for (Item item : items) {
            total += item.getPrice() * item.getQuantity();
            //reduceStock(item.getCode(), item.getQuantity());
        }
        discountedAmount= total*discountRate;
        total = total * (1 - discountRate);

        double changeAmount = cashTendered - total;
        // Format total and change amount to two decimal places
        DecimalFormat df = new DecimalFormat("#.00");
        String formattedTotal = df.format(total);
        String formattedChange = df.format(changeAmount);
        String formattedDiscountedAmount = df.format(discountedAmount);


        System.out.println("=================================================");
        //System.out.println("Bill ID: " + billId);
        System.out.println("                      Bill        ");
        System.out.println("=================================================");
        System.out.println("\t\t\tCustomer Name: " + customerName);
        System.out.println("\t\t\tPurchased Items:");
        System.out.println("\t\t\t----------------");

        // Print each item and its details
        for (Item item : items) {
            String itemName = item.getName();
            int itemQuantity = item.getQuantity();
            double itemPrice = item.getPrice();
            double itemTotal = itemQuantity * itemPrice;
            String formattedItemTotal = df.format(itemTotal);

            System.out.println("\t\t\t" + itemName + " - " + itemQuantity + " @ " + itemPrice + " each = " + formattedItemTotal);
        }

        System.out.println("=================================================");
        System.out.println("\t\t\tDiscounted Amount: " + formattedDiscountedAmount);
        System.out.println("\t\t\tTotal Amount: " + formattedTotal);
        System.out.println("\t\t\tCash Tendered: " + cashTendered);
        System.out.println("\t\t\tChange: " + formattedChange);
        System.out.println("=================================================");
        String currentDateTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        System.out.println(currentDateTime);
    }
    private double getDiscountRate() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("\t\t\tEnter discount rate (as a whole number, e.g., 10 for 10%): ");
        double discountRate = scanner.nextDouble();
        return discountRate / 100;  // Convert to decimal
    }

    private void reduceStock(int itemCode, int quantity) throws SQLException {
        List<ItemBatch> batches = itemDAO.getItemBatchesByExpiryDate(itemCode);

        for (ItemBatch batch : batches) {
            if (quantity <= 0) break;

                itemDAO.updateBatchQuantity(itemCode, batch.getExpiryDate(), quantity);
                quantity = 0;

        }
    }

    private boolean isItemAvailable(int itemCode, int requestedQuantity) throws SQLException {
        int availableQuantity = 0;
        List<ItemBatch> batches = itemDAO.getItemBatchesByExpiryDate(itemCode);

        for (ItemBatch batch : batches) {
            availableQuantity += batch.getQuantity();
        }

        return availableQuantity >= requestedQuantity;
    }
}
