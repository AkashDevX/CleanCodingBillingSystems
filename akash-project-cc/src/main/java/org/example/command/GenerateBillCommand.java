package org.example.command;

import org.example.model.Bill;
import org.example.model.Item;
import org.example.dao.ItemDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class GenerateBillCommand {
    private Connection connection;
    private ItemDAO itemDAO;

    public GenerateBillCommand(Connection connection) throws SQLException {
        this.connection = connection;
        this.itemDAO = new ItemDAO(connection);
    }

    public void execute(Bill bill) {
        try {
            connection.setAutoCommit(false);

            String insertBillSQL = "INSERT INTO bill (customer_id, date, total_amount, cash_tendered, change_amount) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement billStatement = connection.prepareStatement(insertBillSQL, PreparedStatement.RETURN_GENERATED_KEYS);
            billStatement.setInt(1, bill.getId());
            billStatement.setDate(2, new java.sql.Date(bill.getDate().getTime()));
            billStatement.setDouble(3, bill.getTotalAmount());
            billStatement.setDouble(4, bill.getCashTendered());
            billStatement.setDouble(5, bill.getChange());
            billStatement.executeUpdate();

            // Get generated bill id
            int billId = 0;
            var rs = billStatement.getGeneratedKeys();
            if (rs.next()) {
                billId = rs.getInt(1);
            }
            rs.close();

            String insertBillItemSQL = "INSERT INTO bill_items (bill_id, item_code, quantity, price) VALUES (?, ?, ?, ?)";
            PreparedStatement billItemStatement = connection.prepareStatement(insertBillItemSQL);

            for (Item item : bill.getItems()) {
                billItemStatement.setInt(1, billId);
                billItemStatement.setInt(2, item.getCode());
                billItemStatement.setInt(3, item.getQuantity());
                billItemStatement.setDouble(4, item.getPrice());
                billItemStatement.executeUpdate();

                // Update item_batches table
               // itemDAO.reduceStock(item.getCode(), item.getQuantity());

                // Update items table
                //itemDAO.updateItemQuantity(item.getCode(), item.getQuantity());
            }

            connection.commit();
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}
