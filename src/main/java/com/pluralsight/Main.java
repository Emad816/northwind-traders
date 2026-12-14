package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.*;
import java.util.Scanner;

public class Main {

    static Scanner scanner = new Scanner(System.in);
    static BasicDataSource dataSource = new BasicDataSource();

    public static void main(String[] args) {

        // Setup DataSource
        dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
        dataSource.setUsername("root");
        dataSource.setPassword("yearup26");

        homeScreen();
    }

    //---------- Home screen ----------
    public static void homeScreen() {

        boolean running = true;
        while (running) {
            System.out.print("What do you want to do?\n" +
                    "1) Display all products\n" +
                    "2) Display all customers\n" +
                    "3) Display all categories\n" +
                    "0) Exit\n" +
                    "Select an option: ");

            String answer = scanner.nextLine().trim();
            switch (answer) {
                case "1" -> displayAllProducts();
                case "2" -> displayAllCustomers();
                case "3" -> {
                    displayAllCategories();
                    displayProductsByCategory();
                }
                case "0" -> {
                    System.out.println("Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    public static void displayAllProducts() {

        String sql = "SELECT ProductID, ProductName, UnitPrice, UnitsInStock FROM products";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            printProducts(resultSet);

        } catch (SQLException e) {
            System.err.println("DB error: " + e.getMessage());
        }
    }

    public static void displayAllCustomers() {

        String sql = "SELECT ContactName, CompanyName, City, Country, Phone FROM customers ORDER BY Country";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            // Header
            System.out.printf("\n%-24s %-40s %-26s %-16s %-16s\n",
                    "Contact name", "Company name", "City", "Country", "Phone");
            System.out.printf("%-24s %-40s %-26s %-16s %-16s\n", "-".repeat(24), "-".repeat(40),
                    "-".repeat(26), "-".repeat(16), "-".repeat(16));

            while (resultSet.next()) {
                String contactName = resultSet.getString("ContactName");
                String companyName = resultSet.getString("CompanyName");
                String city = resultSet.getString("City");
                String country = resultSet.getString("Country");
                String phone = resultSet.getString("Phone");
                System.out.printf("%-24s %-40s %-26s %-16s %-16s\n\n", contactName, companyName, city, country, phone);
            }

        } catch (SQLException e) {
            System.err.println("DB error: " + e.getMessage());
        }
    }

    public static void displayAllCategories() {

        String sql = "SELECT CategoryID, CategoryName FROM  categories ORDER BY CategoryID";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            // Header
            System.out.printf("\n%-11s %-40s\n",
                    "Category ID", "Category Name");
            System.out.printf("%-11s %-40s\n", "-".repeat(11), "-".repeat(40));

            while (resultSet.next()) {
                int CategoryID = resultSet.getInt("CategoryID");
                String CategoryName = resultSet.getString("CategoryName");
                System.out.printf("%-11s %-40s\n\n", CategoryID, CategoryName);
            }

        } catch (SQLException e) {
            System.err.println("DB error: " + e.getMessage());
        }
    }

    public static void  displayProductsByCategory() {

        System.out.print("Enter a category ID to see its products: ");

        while (!scanner.hasNextInt()) {
            System.out.println("Invalid numbers. Try again.");
            scanner.nextLine(); //eats leftover

            System.out.print("Enter a category ID to see its products: ");

        }

        int categoryID = scanner.nextInt();
        scanner.nextLine();

        String sql = "SELECT ProductID, ProductName, UnitPrice, UnitsInStock FROM products WHERE CategoryID = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, categoryID);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
               printProducts(resultSet);
            }
        } catch (SQLException e) {
            System.err.println("DB error: " + e.getMessage());
        }
    }

    // Helper method to get all products
    public static void printProducts(ResultSet resultSet) throws SQLException {
        // Header
        System.out.printf("\n%-8s %-40s %-9s %-8s\n", "Id", "Name", "Price", "Stock");
        System.out.printf("%-8s %-40s %-9s %-8s\n", "-".repeat(8), "-".repeat(40),
                "-".repeat(9), "-".repeat(8));

        boolean found = false;

        while (resultSet.next()) {
            found = true;
            int id = resultSet.getInt("ProductID");
            String name = resultSet.getString("ProductName");
            double price = resultSet.getDouble("UnitPrice");
            int stock = resultSet.getInt("UnitsInStock");
            System.out.printf("%-8s %-40s $%-8.2f %-8s\n\n", id, name, price, stock);
        }
        if (!found) {
            System.out.println("No products found.");
        }
    }

}
