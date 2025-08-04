package org.example;

import org.example.controller.SYOSController;
import org.example.dao.ItemDAO;
import org.example.facade.SYOSFacade;
import org.example.view.ConsoleView;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws SQLException {


            // Create a connection to the database
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/syos", "root", "");

            // Initialize DAO with the connection
            ItemDAO itemDAO = new ItemDAO(connection);

            // Initialize View
            ConsoleView view = new ConsoleView();

            // Initialize Controller with Facade (which integrates other subsystems)
            SYOSFacade syosFacade = new SYOSFacade(connection);
            SYOSController controller = new SYOSController(syosFacade, view);

            // Now you can use syosFacade to interact with your system
            // For example, you can call syosFacade.addItem(new Item(...));



        Scanner scanner = new Scanner(System.in);
        boolean exit = false;

        while (!exit) {
            System.out.println("=================================================");
            System.out.println("               Synex Outlet Store (SYOS)          ");
            System.out.println("=================================================");
            System.out.println("\t\t\t\t1. Manage Items");
            System.out.println("\t\t\t\t2. View Reports");
            System.out.println("\t\t\t\t3. Generate Bill");
            System.out.println("\t\t\t\t4. Exit");
            System.out.println("=================================================");
            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    // Add New Items
                    controller.manageItems(scanner);
                    break;

                case 2:
                    // View Reports
                    controller.viewReports(scanner);
                    break;

                case 3:
                    // Generate Bill
                    controller.generateBill(scanner);
                    break;

                case 4:
                    // Exit
                    exit = true;
                    break;

                default:
                    System.out.println("\t\t\t\t Invalid option. Please try again.");
            }
        }

        scanner.close();
    }
}
