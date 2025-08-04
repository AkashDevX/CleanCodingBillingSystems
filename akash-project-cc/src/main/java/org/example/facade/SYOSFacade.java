package org.example.facade;

import org.example.dao.ItemDAO;
import org.example.model.Bill;
import org.example.model.Item;
import org.example.model.ItemBatch;
import org.example.model.SalesReportItem;
import org.example.system.BillingSystem;

import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class SYOSFacade {
    private ItemDAO itemDAO;
    private BillingSystem billingSystem;

    public SYOSFacade(Connection connection) throws SQLException {
        this.itemDAO = new ItemDAO(connection);
        this.billingSystem = new BillingSystem(itemDAO);
    }

    public void addItem(Item item) throws SQLException {
        itemDAO.saveItem(item);
    }
    public Bill generateBill(List<Item> items, double cashTendered, String customerName, double discountRate) throws SQLException {
        double totalAmount = items.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
        double change = cashTendered - totalAmount;

        int customerId = itemDAO.saveCustomer(customerName);
        int billId = itemDAO.saveBill(customerId, totalAmount, cashTendered, change);

        for (Item item : items) {
            // Ensure that the item is available in the requested quantity
            if (!isItemAvailable(item.getCode(), item.getQuantity())) {
                System.out.println("Item " + item.getName() + " is not available in the requested quantity.");
                return null; // or handle this case appropriately
            }

            // Reduce the stock and save the bill item
            reduceStock(item.getCode(), item.getQuantity());
            itemDAO.saveBillItem(billId, item,item.getQuantity());

            billingSystem.generateBill(items, cashTendered, customerName, discountRate);
        }

        return new Bill(billId, customerName, new java.util.Date(), items, totalAmount, cashTendered, change);
    }

    protected boolean isItemAvailable(int itemCode, int requestedQuantity) throws SQLException {
        int availableQuantity = 0;
        List<ItemBatch> batches = itemDAO.getItemBatchesByExpiryDate(itemCode);

        for (ItemBatch batch : batches) {
            availableQuantity += batch.getQuantity();
        }

        return availableQuantity >= requestedQuantity;
    }

    public void reduceStock(int itemCode, int quantity) throws SQLException {
        itemDAO.reduceStock(itemCode, quantity);
        //itemDAO.updateItemQuantity(itemCode, quantity);
    }

    public int getTotalAvailableQuantity(int itemCode) throws SQLException {
        return itemDAO.getTotalAvailableQuantity(itemCode);
    }

    public void addItemBatch(int itemCode, Date purchaseDate, int quantity, Date expiryDate) throws SQLException {
        itemDAO.addItemBatch(itemCode,quantity, purchaseDate, expiryDate);
    }

    public void addNewItemWithBatch(double code,String name, double price, int quantity, Date purchaseDate, Date expiryDate) throws SQLException {
        int itemCode = itemDAO.addNewItem(code,name, price,quantity,purchaseDate,expiryDate);
        itemDAO.addItemBatch(code, quantity, purchaseDate, expiryDate);
    }

    public List<Item> getAllItems() throws SQLException {
        return itemDAO.getAllItems();
    }

    public Item getItemByCode(int code) throws SQLException {
        return itemDAO.getItemByCode(code);
    }

    public void updateItem(int itemCode, String name, double price, int quantity) throws SQLException {
        itemDAO.updateItem(itemCode, name, price, quantity);
    }



    public List<SalesReportItem> getSalesReportByDate(java.sql.Date date) throws SQLException {
        return itemDAO.getSalesReportByDate(date);
    }

    public List<Item> getReshelveReport() throws SQLException {
        return itemDAO.getReshelveReport();
    }

    public List<Item> getReorderReport() throws SQLException {
        return itemDAO.getReorderReport();
    }

    public List<Item> getStockReport() throws SQLException {
        return itemDAO.getStockReport();
    }

    public List<Bill> getBillReport() throws SQLException {
        return itemDAO.getBillReport();
    }
}
