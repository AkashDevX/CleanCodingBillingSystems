package org.example.view;

import org.example.model.Bill;
import org.example.model.Item;
import org.example.model.SalesReportItem;

import java.util.List;

public class ConsoleView {
    public void displayBill(Bill bill) {
        if (bill != null) {
            System.out.println("Bill:");
            for (Item item : bill.getItems()) {
                System.out.println(item.getName() + " - " + item.getQuantity() + " x " + item.getPrice());
            }
            System.out.println("Total Amount: " + bill.getTotalAmount());
            System.out.println("Cash Tendered: " + bill.getCashTendered());
            System.out.println("Change: " + bill.getChange());
        } else {
            System.out.println("No bill to display.");
        }
    }


    public void displayItems(List<Item> items) {
        System.out.println("Current Stock:");
        for (Item item : items) {
            System.out.println("Code: " + item.getCode() + ", Name: " + item.getName() + ", Price: " + item.getPrice() + ", Quantity: " + item.getQuantity());
        }
    }

    public void displaySalesReport(List<SalesReportItem> reportItems) {
        System.out.println("=================================================");
        System.out.println("\t\t\tSales Report for the Given Day:");
        System.out.println("=================================================");
        System.out.println("Item Code\t\t\tItem Name\t\t\tTotal Quantity\t\t\tTotal Revenue");
        for (SalesReportItem item : reportItems) {
            System.out.printf("%d\t\t\t\t\t%s\t\t\t\t%d\t\t\t\t\t%.2f\n", item.getCode(), item.getName(), item.getTotalQuantity(), item.getTotalRevenue());
        }
    }

    public void displayReshelveReport(List<Item> items) {
        System.out.println("=================================================");
        System.out.println("\t\t\tReshelve Report:");
        System.out.println("=================================================");
        for (Item item : items) {
            System.out.println("Code: " + item.getCode() + ", \tName: " + item.getName() + ", \tQuantity: " + item.getQuantity());
        }
    }

    public void displayReorderReport(List<Item> items) {
        System.out.println("=================================================");
        System.out.println("\t\t\tReorder Report:");
        System.out.println("=================================================");
        for (Item item : items) {
            System.out.println("Code: " + item.getCode() + ", \tName: " + item.getName() + ", \tQuantity: " + item.getQuantity());
        }
    }

    public void displayStockReport(List<Item> items) {
        System.out.println("=================================================");
        System.out.println("\t\t\tStock Report:");
        System.out.println("=================================================");
        for (Item item : items) {
            System.out.println("Code: " + item.getCode() + ", \tName: " + item.getName() + ", \tPrice: " + item.getPrice() + ", \tQuantity: " + item.getQuantity());
        }
    }

    public void displayBillReport(List<Bill> bills) {
        System.out.println("=================================================");
        System.out.println("\t\t\tBill Report:");
        System.out.println("=================================================");
        for (Bill bill : bills) {
            System.out.println("Bill ID: " + bill.getId() + ", \tCustomer: " + bill.getCustomerName() + ", " +
                    "\tDate: " + bill.getDate() + ",\t Total Amount: " + bill.getTotalAmount() +
                    ",\t Cash Tendered: " + bill.getCashTendered() + ", \tChange: " + bill.getChange());
        }
    }
}
