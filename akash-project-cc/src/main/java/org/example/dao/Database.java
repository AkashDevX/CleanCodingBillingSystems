package org.example.dao;// Database.java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/syos";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static Database instance;
    private Connection connection;

    private Database() throws SQLException {
        connection = DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static Database getInstance() throws SQLException {
        if (instance == null) {
            synchronized (Database.class) {
                if (instance == null) {
                    instance = new Database();
                }
            }
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}
