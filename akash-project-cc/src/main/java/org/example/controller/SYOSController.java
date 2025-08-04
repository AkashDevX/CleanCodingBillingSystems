package org.example.controller;

import org.example.facade.SYOSFacade;
import org.example.model.Bill;
import org.example.model.Item;
import org.example.model.SalesReportItem;
import org.example.view.ConsoleView;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class SYOSController {
    private final Scanner scanner;
    private SYOSFacade facade;
    private ConsoleView view;

    public SYOSController(SYOSFacade facade, ConsoleView view) {
        this.facade = facade;
        this.view = view;
        this.scanner = new Scanner(System.in);
    }
    private void addNewItemBatch(Scanner scanner) throws SQLException {
        System.out.println("\t\t\tEnter item code:");
        int itemCode = scanner.nextInt();
        System.out.println("\t\t\tEnter purchase date (yyyy-mm-dd):");
        String purchaseDateString = scanner.next();
        java.sql.Date purchaseDate = java.sql.Date.valueOf(purchaseDateString);
        System.out.println("\t\t\tEnter quantity:");
        int quantity = scanner.nextInt();
        System.out.println("\t\t\tEnter expiry date (yyyy-mm-dd):");
        String expiryDateString = scanner.next();
        java.sql.Date expiryDate = java.sql.Date.valueOf(expiryDateString);

        facade.addItemBatch(itemCode, (java.sql.Date) new Date(purchaseDate.getTime()), quantity, (java.sql.Date) new Date(expiryDate.getTime()));
        System.out.println("Batch added successfully.");
    }

    private void addNewItem() {
        System.out.println("\t\t\tEnter item code:");
        double code = scanner.nextDouble();
        System.out.println("\t\t\tEnter item name:");
        String name = scanner.next();
        System.out.println("\t\t\tEnter item price:");
        double price = scanner.nextDouble();
        System.out.println("\t\t\tEnter item quantity:");
        int quantity = scanner.nextInt();
        System.out.println("\t\t\tEnter purchase date (yyyy-mm-dd):");
        String purchaseDateString = scanner.next();
        java.sql.Date purchaseDate = java.sql.Date.valueOf(purchaseDateString); // Convert to java.sql.Date
        System.out.println("\t\t\tEnter expiry date (yyyy-mm-dd):");
        String expiryDateString = scanner.next();
        java.sql.Date expiryDate = java.sql.Date.valueOf(expiryDateString); // Convert to java.sql.Date


        // Logic to add the item and the batch details
        try {
            facade.addNewItemWithBatch(code,name, price, quantity, purchaseDate, expiryDate);
            System.out.println("\t\t\tItem and batch added successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\t\t\tFailed to add item.");
        }
    }
    private void updateExistingItem() throws SQLException {

        System.out.println("\t\t\tEnter item code to update:");
        int itemCode = scanner.nextInt();
        Item item = facade.getItemByCode(itemCode);
        if (item == null) {
            System.out.println("\t\t\tItem not found.");
            return;
        }

        System.out.println("\t\t\tEnter new name (current: " + item.getName() + "):");
        String name = scanner.next();
        System.out.println("\t\t\tEnter new price (current: " + item.getPrice() + "):");
        double price = scanner.nextDouble();
        System.out.println("\t\t\tEnter new quantity (current: " + item.getQuantity() + "):");
        int quantity = scanner.nextInt();

        // Logic to update the item, assuming you have a method in the facade to handle this
        try {
            facade.updateItem(itemCode, name, price, quantity);
            System.out.println("\t\t\tItem updated successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\t\t\tFailed to update item.");
        }
    }
//    public void addNewItem(Scanner scanner) throws SQLException {
//        System.out.println("Enter item code:");
//        int code = scanner.nextInt();
//        System.out.println("Enter item name:");
//        String name = scanner.next();
//        System.out.println("Enter item price:");
//        double price = scanner.nextDouble();
//        System.out.println("Enter item quantity:");
//        int quantity = scanner.nextInt();
//
//        Item item = new Item(code, name, price, quantity);
//        facade.addItem(item);
//
//        System.out.println("Item added successfully.");
//    }
    public void updateItem(Scanner scanner) throws SQLException {
        System.out.println("\t\t\tEnter item code to update:");
        int code = scanner.nextInt();
        Item item = facade.getItemByCode(code);
        if (item != null) {

            System.out.println("\t\t\tEnter new name (current: " + item.getName() + "):");
            String name = scanner.next();
            System.out.println("\t\t\tEnter new price (current: " + item.getPrice() + "):");
            double price = scanner.nextDouble();
            System.out.println("\t\t\tEnter new quantity (current: " + item.getQuantity() + "):");
            int quantity = scanner.nextInt();

            item.setName(name);
            item.setPrice(price);
            item.setQuantity(quantity);
            //facade.updateItem(item);
            System.out.println("\t\t\tItem updated successfully.");
        } else {
            System.out.println("\t\t\tItem not found.");
        }
    }


    public void viewReports(Scanner scanner) throws SQLException {
        System.out.println("\t\t\t\tSelect a report to view:");
        System.out.println("\t\t\ta. Total Sale for a Given Day");
        System.out.println("\t\t\tb. Re-shelf Report");
        System.out.println("\t\t\tc. Reorder Levels of Stock");
        System.out.println("\t\t\td. Stock Report");
        System.out.println("\t\t\te. Bill Report");
        char choice = scanner.next().charAt(0);

        switch (choice) {
            case 'a':
                System.out.println("\t\t\tEnter date (yyyy-mm-dd):");
                String dateString = scanner.next();
                java.sql.Date date = java.sql.Date.valueOf(dateString);
                List<SalesReportItem> salesReport = facade.getSalesReportByDate(date);
                view.displaySalesReport(salesReport);
                break;

            case 'b':
                List<Item> reshelveReport = facade.getReshelveReport();
                view.displayReshelveReport(reshelveReport);
                break;

            case 'c':
                List<Item> reorderReport = facade.getReorderReport();
                view.displayReorderReport(reorderReport);
                break;

            case 'd':
                List<Item> stockReport = facade.getStockReport();
                view.displayStockReport(stockReport);
                break;

            case 'e':
                List<Bill> billReport = facade.getBillReport();
                view.displayBillReport(billReport);
                break;

            default:
                System.out.println("\t\t\tInvalid option. Please try again.");
        }
    }


    public void generateBill(Scanner scanner) throws SQLException {
        List<Item> items = new ArrayList<>();
        boolean addingItems = true;

        System.out.println("\t\t\tEnter customer name:");
        String customerName = scanner.next();

        while (addingItems) {
            System.out.println("\t\t\tEnter item code to add to bill (or 0 to finish):");
            int code = scanner.nextInt();
            if (code == 0) {
                addingItems = false;
            } else {
                Item item = facade.getItemByCode(code);
                if (item != null) {
                    System.out.println("\t\t\tEnter quantity for " + item.getName() + ":");
                    int quantity = scanner.nextInt();
                    int availableQuantity = facade.getTotalAvailableQuantity(code);
                    if (quantity <= availableQuantity) {
                        items.add(new Item(item.getCode(), item.getName(), item.getPrice(), quantity,item.getPurchaseDate(),item.getExpiryDate()));
                        //facade.reduceStock(code, quantity);  // Ensure stock is reduced here
                    } else {
                        System.out.println("\t\t\tInsufficient stock for " + item.getName() + ". Available: " + availableQuantity);
                    }
                } else {
                    System.out.println("\t\t\tItem not found.");
                }
            }
        }

        double totalAmount = items.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
        System.out.println("\t\t\tTotal amount: " + totalAmount);

        double cashTendered;
        while (true) {
            System.out.println("\t\t\tEnter cash tendered:");
            cashTendered = scanner.nextDouble();
            if (cashTendered < totalAmount) {
                System.out.println("\t\t\tCash tendered must be greater than the total amount. Please enter again.");
            } else {
                break;
            }
        }

        System.out.print("\t\t\tEnter discount rate (as a whole number, e.g., 10 for 10%): ");
        double discountRate = scanner.nextDouble() / 100; // Convert to decimal

        // Generate the bill
        try {
            facade.generateBill(items, cashTendered, customerName, discountRate);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private double getDiscountRate() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("\t\t\tEnter discount rate (as a whole number, e.g., 10 for 10%): ");
        double discountRate = scanner.nextDouble();
        return discountRate / 100;  // Convert to decimal
    }

    public void manageItems(Scanner scanner) throws SQLException {
        System.out.println("\t\t\t\tManage Items:");
        System.out.println("\t\t\t1. Add New Item");
        System.out.println("\t\t\t2. Update Existing Item");
        int choice = scanner.nextInt();

        switch (choice) {
            case 1:
                addNewItem();
                break;
            case 2:
                updateExistingItem();
                break;
            default:
                System.out.println("\t\t\tInvalid choice. Please try again.");
        }
    }


}
