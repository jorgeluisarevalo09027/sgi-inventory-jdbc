package com.sgi.inventory;

import com.sgi.inventory.config.DatabaseConnection;
import com.sgi.inventory.dao.jdbc.JdbcCategoryDao;
import com.sgi.inventory.exception.DataAccessException;
import com.sgi.inventory.service.CategoryService;
import com.sgi.inventory.ui.CategoryMenu;
import com.sgi.inventory.ui.ConsoleInput;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.NoSuchElementException;

/**
 * Entry point of the SGI Inventory console application.
 */
public final class Main {

    private Main() {
    }

    /**
     * Starts the application: verifies the database connection and opens the menus.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("=== SGI Inventory ===");
        try {
            DatabaseConnection databaseConnection = new DatabaseConnection();
            verifyConnection(databaseConnection);

            ConsoleInput input = new ConsoleInput();
            CategoryService categoryService = new CategoryService(new JdbcCategoryDao(databaseConnection));
            new CategoryMenu(categoryService, input).show();
        } catch (DataAccessException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        } catch (NoSuchElementException e) {
            System.out.println("Entrada finalizada.");
        }
    }

    private static void verifyConnection(DatabaseConnection databaseConnection) {
        try (Connection connection = databaseConnection.getConnection()) {
            System.out.println("Conexión exitosa a la base de datos: " + connection.getCatalog());
        } catch (SQLException e) {
            throw new DataAccessException("Error al cerrar la conexión.", e);
        }
    }
}
