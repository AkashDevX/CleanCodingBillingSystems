package org.example.dao;

import org.example.model.Bill;
import org.example.model.Item;
import org.example.model.ItemBatch;
import org.example.model.SalesReportItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {
    private Connection connection;

    public ItemDAO(Connection connection) {
        this.connection = connection;
    }

    public void saveItem(Item item) throws SQLException {
        String query = "INSERT INTO items (code, name, price, quantity) VALUES (?, ?, ?, ?)";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1, item.getCode());
        statement.setString(2, item.getName());
        statement.setDouble(3, item.getPrice());
        statement.setInt(4, item.getQuantity());
        statement.executeUpdate();
    }

    public List<Item> getAllItems() throws SQLException {
        List<Item> items = new ArrayList<>();
        String query = "SELECT i.code, i.name, i.price, SUM(ib.quantity) as quantity,i.purchase_date,ib.expiry_date " +
                "FROM items i " +
                "JOIN item_batches ib ON i.code = ib.item_code " +
                "GROUP BY i.code, i.name, i.price";
        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(query);
        while (resultSet.next()) {
            Item item = new Item(
                    resultSet.getInt("code"),
                    resultSet.getString("name"),
                    resultSet.getDouble("price"),
                    resultSet.getInt("quantity"),
                    resultSet.getDate("purchase_date"),
                    resultSet.getDate("expiry_date")
            );
            items.add(item);
        }
        return items;
    }


    public Item getItemByCode(int code) throws SQLException {
        String query = " SELECT name, code, expiry_date,price,quantity,purchase_date FROM (SELECT name, code, expiry_date, price,quantity,purchase_date,ROW_NUMBER() OVER (PARTITION BY code ORDER BY expiry_date ASC) AS row_num FROM items) AS subquery WHERE row_num = 1 and code=?" ;
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1, code);
        ResultSet resultSet = statement.executeQuery();
        if (resultSet.next()) {
            return new Item(
                    resultSet.getInt("code"),
                    resultSet.getString("name"),
                    resultSet.getDouble("price"),
                    resultSet.getInt("quantity"),
                    resultSet.getDate("purchase_date"),
                    resultSet.getDate("expiry_date")
            );
        }
        return null;

    }

    public List<ItemBatch> getItemBatchesByExpiryDate(int itemCode) throws SQLException {
        String query = "SELECT expiry_date, quantity,purchase_date FROM items WHERE code = ? ORDER BY expiry_date";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1, itemCode);
        ResultSet resultSet = statement.executeQuery();

        List<ItemBatch> batches = new ArrayList<>();
        while (resultSet.next()) {
            Date expiryDate = resultSet.getDate("expiry_date");
            int quantity = resultSet.getInt("quantity");
            Date purchaseDate = resultSet.getDate("purchase_date");
            batches.add(new ItemBatch(itemCode,expiryDate, quantity,purchaseDate));
        }

        return batches;
    }

    public void updateBatchQuantity(int itemCode, Date expiryDate, int newQuantity) throws SQLException {
        String query = "UPDATE items SET quantity = quantity - ? WHERE code = ? AND expiry_date =(SELECT expiry_date FROM ( SELECT name, code, expiry_date, ROW_NUMBER() OVER (PARTITION BY code ORDER BY expiry_date ASC) AS row_num FROM items) AS subquery   WHERE row_num = 1 AND code = ?)";

        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1, newQuantity);
        statement.setInt(2, itemCode);
        statement.setInt(3,itemCode);
        statement.executeUpdate();

//        String query1 = "UPDATE items SET quantity = ? WHERE code = ? ";
//        PreparedStatement statement1 = connection.prepareStatement(query1);
//        statement1.setInt(1, newQuantity);
//        statement1.setInt(2, itemCode);
//        statement1.executeUpdate();
    }


    public int getTotalAvailableQuantity(int itemCode) throws SQLException {
        String query = "SELECT SUM(quantity) AS total_quantity FROM items WHERE code = ?";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1, itemCode);
        ResultSet resultSet = statement.executeQuery();

        int totalQuantity = 0;
        if (resultSet.next()) {
            totalQuantity = resultSet.getInt("total_quantity");
        }

        resultSet.close();
        statement.close();

        return totalQuantity;
    }

    public void updateItemQuantity(int itemCode, int soldQuantity) throws SQLException {

//        String sql = "UPDATE items SET quantity = (quantity - ?) WHERE code = ?";
//        PreparedStatement statement = connection.prepareStatement(sql);
//        statement.setInt(1, soldQuantity);
//        statement.setInt(2, itemCode);
//        statement.executeUpdate();
    }
//    public void updateItem(Item item) throws SQLException {
//        String query = "UPDATE items SET name = ?, price = ?, quantity = ? WHERE code = ?";
//        PreparedStatement statement = connection.prepareStatement(query);
//        statement.setString(1, item.getName());
//        statement.setDouble(2, item.getPrice());
//        statement.setInt(3, item.getQuantity());
//        statement.setInt(4, item.getCode());
//        statement.executeUpdate();
//    }

    public void addItemBatch(double itemCode, int quantity, Date purchaseDate, Date expiryDate) throws SQLException {
        String insertBatchSQL = "INSERT INTO item_batches (item_code, quantity, purchase_date, expiry_date) VALUES (?, ?, ?, ?)";
        PreparedStatement batchStmt = connection.prepareStatement(insertBatchSQL);
        batchStmt.setDouble(1, itemCode);
        batchStmt.setInt(2, quantity);
        batchStmt.setDate(3, new java.sql.Date(purchaseDate.getTime()));
        batchStmt.setDate(4, new java.sql.Date(expiryDate.getTime()));
        batchStmt.executeUpdate();
    }

    public int saveCustomer(String customerName) throws SQLException {
        String query = "INSERT INTO customers (name) VALUES (?)";
        PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
        statement.setString(1, customerName);
        statement.executeUpdate();

        ResultSet keys = statement.getGeneratedKeys();
        keys.next();
        return keys.getInt(1);
    }

    public int saveBill(int customerId, double totalAmount, double cashTendered, double changeAmount) throws SQLException {
        String query = "INSERT INTO bill (customer_id, total_amount, cash_tendered, change_amount) VALUES (?, ?, ?, ?)";
        PreparedStatement statement = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
        statement.setInt(1, customerId);
        statement.setDouble(2, totalAmount);
        statement.setDouble(3, cashTendered);
        statement.setDouble(4, changeAmount);
        statement.executeUpdate();

        ResultSet keys = statement.getGeneratedKeys();
        keys.next();
        return keys.getInt(1);
    }


    public void saveBillItem(int billId, Item item, int reducedQuantity) throws SQLException {
        String query = "INSERT INTO bill_items (bill_id, item_code, quantity, item_price, reduced_quantity) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1, billId);
        statement.setInt(2, item.getCode());
        statement.setInt(3, item.getQuantity());
        statement.setDouble(4, item.getPrice());
        statement.setInt(5, reducedQuantity);
        statement.executeUpdate();
    }

    public int addNewItem(double code ,String name, double price, int quantity, Date purchaseDate, Date expiryDate) throws SQLException {
        String insertItemSQL = "INSERT INTO items (code, name, price, quantity, purchase_date,expiry_date) VALUES (?, ?, ?, ?, ?,?)";
        PreparedStatement itemStmt = connection.prepareStatement(insertItemSQL);
        itemStmt.setDouble(1, code);
        itemStmt.setString(2, name);
        itemStmt.setDouble(3, price);
        itemStmt.setInt(4, quantity);
        itemStmt.setDate(5, purchaseDate);
        itemStmt.setDate(6,expiryDate);
        itemStmt.executeUpdate();
        return 0;
    }


    public void updateItem(int itemCode, String name, double price, int quantity) throws SQLException {
        String query = "UPDATE items SET name = ?, price = ?, quantity = ? WHERE code = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, name);
            statement.setDouble(2, price);
            statement.setInt(3, quantity);
            statement.setInt(4, itemCode);
            statement.executeUpdate();
        }
//        String query1 = "UPDATE item_batches SET  quantity = ? WHERE item_code = ?";
//        try (PreparedStatement statement1 = connection.prepareStatement(query1)) {
//            statement1.setInt(1, quantity);
//            statement1.setInt(2, itemCode);
//            statement1.executeUpdate();
//        }
    }

    public void addItemBatch(int itemCode, ItemBatch batch) throws SQLException {
        String insertBatchSQL = "INSERT INTO item_batches (item_code, quantity, purchase_date, expiry_date) VALUES (?, ?, ?, ?)";
        PreparedStatement batchStmt = connection.prepareStatement(insertBatchSQL);
        batchStmt.setInt(1, itemCode);
        batchStmt.setInt(2, batch.getQuantity());
        batchStmt.setDate(3, new java.sql.Date(batch.getPurchaseDate().getTime()));
        batchStmt.setDate(4, new java.sql.Date(batch.getExpiryDate().getTime()));
        batchStmt.executeUpdate();
    }
    public List<SalesReportItem> getSalesReportByDate(java.sql.Date date) throws SQLException {
        String query = "SELECT i.code, i.name, SUM(bi.quantity) AS total_quantity, SUM(bi.quantity * i.price) AS total_revenue " +
                "FROM bill_items bi " +
                "JOIN items i ON bi.item_code = i.code " +
                "JOIN bill b ON bi.bill_id = b.id " +
                "WHERE DATE(b.date) = ? " +
                "GROUP BY i.code, i.name";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setDate(1, date);
        ResultSet resultSet = statement.executeQuery();

        List<SalesReportItem> reportItems = new ArrayList<>();
        while (resultSet.next()) {
            SalesReportItem reportItem = new SalesReportItem(
                    resultSet.getInt("code"),
                    resultSet.getString("name"),
                    resultSet.getInt("total_quantity"),
                    resultSet.getDouble("total_revenue")
            );
            reportItems.add(reportItem);
        }
        return reportItems;
    }

    // Method to retrieve items by bill ID
    public List<Item> getItemsByBillId(int billId) throws SQLException {
        String query = "SELECT bi.item_code, i.name, bi.item_price, bi.quantity, i.purchase_date, i.expiry_date " +
                "FROM bill_items bi " +
                "JOIN items i ON bi.item_code = i.code " +
                "WHERE bi.bill_id = ?";
        PreparedStatement statement = connection.prepareStatement(query);
        statement.setInt(1, billId);
        ResultSet resultSet = statement.executeQuery();
        List<Item> items = new ArrayList<>();
        while (resultSet.next()) {
            Item item = new Item(
                    resultSet.getInt("item_code"),
                    resultSet.getString("name"),
                    resultSet.getDouble("item_price"),
                    resultSet.getInt("quantity"),
                    resultSet.getDate("purchase_date"),
                    resultSet.getDate("expiry_date")
            );
            items.add(item);
        }
        return items;
    }



    public List<Item> getReshelveReport() throws SQLException {
        List<Item> items = new ArrayList<>();
        String query = "SELECT i.code, i.name, SUM(bi.quantity) AS sold_quantity,i.purchase_date,i.expiry_date " +
                "FROM bill_items bi " +
                "JOIN items i ON bi.item_code = i.code " +
                "JOIN bill b ON bi.bill_id = b.id " +
                "WHERE DATE(b.date) = CURDATE() " +
                "GROUP BY i.code, i.name";
        PreparedStatement statement = connection.prepareStatement(query);
        ResultSet resultSet = statement.executeQuery();
        while (resultSet.next()) {
            Item item = new Item(
                    resultSet.getInt("code"),
                    resultSet.getString("name"),
                    0, // Price is not needed for reshelve report
                    resultSet.getInt("sold_quantity"),
                    resultSet.getDate("purchase_date"),
                    resultSet.getDate("expiry_date")
            );
            items.add(item);
        }
        return items;
    }



    public List<Item> getReorderReport() throws SQLException {
        List<Item> items = new ArrayList<>();
        String query = "SELECT CODE, name, SUM(quantity) AS total_quantity,purchase_date,expiry_date FROM items GROUP BY code, name HAVING SUM(quantity) < 50" ;
        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(query);
        while (resultSet.next()) {
            Item item = new Item(
                    resultSet.getInt("code"),
                    resultSet.getString("name"),
                    0, // Price is not needed for reorder report
                    resultSet.getInt("total_quantity"),
                    resultSet.getDate("purchase_date"),
                    resultSet.getDate("expiry_date")
            );
            items.add(item);
        }
        return items;
    }


    public List<Item> getStockReport() throws SQLException {
        List<Item> items = new ArrayList<>();
        String query = "SELECT i.code,name, i.price, SUM(i.quantity) AS quantity,i.purchase_date,i.expiry_date " +
                "FROM items i " +

                "GROUP BY i.code, i.name, i.price";
        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(query);
        while (resultSet.next()) {
            Item item = new Item(
                    resultSet.getInt("code"),
                    resultSet.getString("name"),
                    resultSet.getDouble("price"),
                    resultSet.getInt("quantity"),
                    resultSet.getDate("purchase_date"),
                    resultSet.getDate("expiry_date")
            );
            items.add(item);
        }
        return items;
    }

    public void reduceStock(int itemCode, int quantity) throws SQLException {
        String sql = " SELECT name, code, expiry_date,price,quantity,purchase_date FROM (SELECT name, code, expiry_date, price,quantity,purchase_date,ROW_NUMBER() OVER (PARTITION BY code ORDER BY expiry_date ASC) AS row_num FROM items) AS subquery WHERE row_num = 1 and code=?" ;
        PreparedStatement statement = connection.prepareStatement(sql);
        statement.setInt(1, itemCode);
        ResultSet resultSet = statement.executeQuery();

        while (resultSet.next() && quantity > 0) {
//            int batchId = resultSet.getInt("id");
//            int batchQuantity = resultSet.getInt("quantity");
//            int rowNum =resultSet.getInt("row_num");

                String updateBatchSQL = "UPDATE items SET quantity = quantity - ? WHERE code = ? AND expiry_date =(SELECT expiry_date FROM ( SELECT name, code, expiry_date, ROW_NUMBER() OVER (PARTITION BY code ORDER BY expiry_date ASC) AS row_num FROM items) AS subquery   WHERE row_num = 1 AND code = ?)";
                PreparedStatement updateBatchStatement = connection.prepareStatement(updateBatchSQL);
                updateBatchStatement.setInt(1, quantity);
                updateBatchStatement.setInt(2, itemCode);
                updateBatchStatement.setInt(3, itemCode);
                updateBatchStatement.executeUpdate();

        }


    }






    public List<Bill> getBillReport() throws SQLException {
        List<Bill> bills = new ArrayList<>();
        String query = "SELECT b.id, c.name, b.date, b.total_amount, b.cash_tendered, b.change_amount " +
                "FROM bill b " +
                "JOIN customers c ON b.customer_id = c.id";
        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(query);
        while (resultSet.next()) {
            List<Item> items = getItemsByBillId(resultSet.getInt("id"));  // Retrieve items for the bill
            Bill bill = new Bill(
                    resultSet.getInt("id"),
                    resultSet.getString("name"),
                    new java.util.Date(resultSet.getDate("date").getTime()),  // Convert java.sql.Date to java.util.Date
                    items,
                    resultSet.getDouble("total_amount"),
                    resultSet.getDouble("cash_tendered"),
                    resultSet.getDouble("change_amount")
            );
            bills.add(bill);
        }
        return bills;
    }
}
