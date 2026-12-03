package com.sgi.inventory;

import com.sgi.inventory.config.DatabaseConnection;
import com.sgi.inventory.exception.DataAccessException;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Entry point of the SGI Inventory console application.
 */
public final class Main {

    private Main() {
    }

    /**
     * Starts the application and verifies the database connection.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("=== SGI Inventory ===");
        try {
            DatabaseConnection databaseConnection = new DatabaseConnection();
            try (Connection connection = databaseConnection.getConnection()) {
                System.out.println("Conexión exitosa a la base de datos: " + connection.getCatalog());
            }
        } catch (DataAccessException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        } catch (SQLException e) {
            System.err.println("Error al cerrar la conexión.");
            System.exit(1);
        }
    }
}
