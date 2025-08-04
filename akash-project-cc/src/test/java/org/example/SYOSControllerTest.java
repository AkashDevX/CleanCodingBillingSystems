package org.example;

import static org.junit.Assert.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.example.controller.SYOSController;
import org.example.facade.SYOSFacade;
import org.example.model.Item;
import org.example.view.ConsoleView;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

public class SYOSControllerTest {
    private static Connection connection;

    // Setup method to establish connection before tests
    @BeforeClass
    public static void setup() {
        String jdbcUrl = "jdbc:mysql://localhost:3306/syos";
        String username = "root";
        String password = "";

        try {
            // Load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish connection
            connection = DriverManager.getConnection(jdbcUrl, username, password);
            System.out.println("Connected to MySQL database.");

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            fail("Failed to connect to MySQL database.");
        }
    }

    // Test case to validate adding a new item
    @Test
    public void testAddNewItem() throws SQLException {
        SYOSFacade facade = new SYOSFacade(connection);
        SYOSController controller = new SYOSController(facade, new ConsoleView());

        // Replace with valid item details for your test
        int itemCode = 12345;
        String itemName = "Test Item";
        double itemPrice = 50.0;
        int itemQuantity = 10;
        String purchaseDate = "2024-06-15";
        String expiryDate = "2025-06-15";

        // Add new item batch using SYOSFacade
        try {
            facade.addNewItemWithBatch(itemCode, itemName, itemPrice, itemQuantity,
                    java.sql.Date.valueOf(purchaseDate), java.sql.Date.valueOf(expiryDate));
        } catch (SQLException e) {
            e.printStackTrace();
            fail("Failed to add new item with batch.");
        }

        // Additional assertions if needed
        // For example, verify that the item was added correctly
        Item addedItem = facade.getItemByCode(itemCode);
        assertNotNull("Item should not be null after adding.", addedItem);
        assertEquals("Item name should match.", itemName, addedItem.getName());
        assertEquals("Item price should match.", itemPrice, addedItem.getPrice(), 0.001);
        assertEquals("Item quantity should match.", itemQuantity, addedItem.getQuantity());
    }

    // Tear down method to close connection after tests
    @AfterClass
    public static void teardown() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Connection to MySQL database closed.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
