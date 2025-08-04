package org.example;// DatabaseTest.java
import org.example.dao.Database;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseTest {
    private static Database databaseInstance;

    @BeforeAll
    public static void setUp() throws SQLException {
        // Initialize the Database instance before all tests
        databaseInstance = Database.getInstance();
    }

    @Test
    public void testSingletonInstance() throws SQLException {
        // Ensure that only one instance is created
        Database anotherInstance = Database.getInstance();
        assertSame(databaseInstance, anotherInstance, "Database instances are not the same");
    }

    @Test
    public void testConnection() throws SQLException {
        // Check that the connection is not null and is valid
        Connection connection = databaseInstance.getConnection();
        assertNotNull(connection, "Connection should not be null");
        assertTrue(connection.isValid(2), "Connection should be valid");
    }
}
