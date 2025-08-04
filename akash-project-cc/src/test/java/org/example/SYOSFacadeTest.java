package org.example;

import org.example.facade.SYOSFacade;
import org.example.model.Item;
import org.junit.jupiter.api.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class SYOSFacadeTest {

    private SYOSFacade syosFacade;
    private Connection connection;

    @BeforeEach
    public void setup() throws SQLException {
        // Connect to your MySQL database (adjust URL, username, and password as necessary)
        String jdbcUrl = "jdbc:mysql://localhost:3306/syos";
        String username = "root";
        String password = "";

        connection = DriverManager.getConnection(jdbcUrl, username, password);
        syosFacade = new SYOSFacade(connection);

        // Start transaction
        connection.setAutoCommit(false);
    }

    @AfterEach
    public void cleanup() throws SQLException {
        // Rollback transaction to revert changes made during the test
        connection.rollback();
        // Reset auto-commit mode
        connection.setAutoCommit(true);
    }

    @Test
    public void testAddItem() throws SQLException {
        // Create a new item
        Date dummyDate = new Date();
        Item item = new Item(3, "Test Item", 10.0, 5, dummyDate, dummyDate);

        // Add the item using SYOSFacade
        syosFacade.addItem(item);

        // Retrieve the item by code to verify it was added
        Item retrievedItem = syosFacade.getItemByCode(3);

        // Assert that the retrieved item is not null
        assertNotNull(retrievedItem);
        // Assert that the retrieved item has the expected properties
        assertEquals("Test Item", retrievedItem.getName());
        assertEquals(10.0, retrievedItem.getPrice());
        assertEquals(5, retrievedItem.getQuantity());
    }



}
