package com.pluralsight;

import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.*;

public class Main {
    public static void main(String[] args) {
        // Setup DataSource
        BasicDataSource dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://localhost:3306/northwind");
        dataSource.setUsername("root");
        dataSource.setPassword("yearup26");

        // Query the database
        String sql = "SELECT ProductID, ProductName, UnitPrice, UnitsInStock FROM products";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            // Header
            System.out.printf("%-8s %-40s %-8s %-8s\n", "Id", "Name", "Price", "Stock");
            System.out.printf("%-8s %-40s %-8s %-8s\n", "--------", "----------------------------------------",
                    "--------", "--------");

            while (resultSet.next()) {
                int id = resultSet.getInt("ProductID");
                String name = resultSet.getString("ProductName");
                double price = resultSet.getDouble("UnitPrice");
                int stock = resultSet.getInt("UnitsInStock");
                System.out.printf("%-8s %-40s %-8s %-8s\n", id, name, price, stock);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
