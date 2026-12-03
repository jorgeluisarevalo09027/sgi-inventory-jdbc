package com.sgi.inventory.ui;

import com.sgi.inventory.exception.DataAccessException;
import com.sgi.inventory.exception.NotFoundException;
import com.sgi.inventory.exception.ValidationException;
import com.sgi.inventory.model.Product;
import com.sgi.inventory.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

/**
 * Console menu to manage products.
 */
public class ProductMenu {

    private static final int OPTION_CREATE = 1;
    private static final int OPTION_LIST = 2;
    private static final int OPTION_FIND_BY_ID = 3;
    private static final int OPTION_FIND_BY_SKU = 4;
    private static final int OPTION_FILTER_BY_CATEGORY = 5;
    private static final int OPTION_UPDATE = 6;
    private static final int OPTION_DELETE = 7;
    private static final int OPTION_LOW_STOCK = 8;
    private static final int OPTION_BACK = 0;

    private static final String TABLE_FORMAT = "%-5s %-12s %-36s %-24s %-38s %14s %7s %7s%n";

    private final ProductService productService;
    private final ConsoleInput input;

    /**
     * Creates the menu.
     *
     * @param productService service with the business rules
     * @param input          keyboard reader
     */
    public ProductMenu(ProductService productService, ConsoleInput input) {
        this.productService = productService;
        this.input = input;
    }

    /**
     * Shows the menu until the user chooses to go back.
     */
    public void show() {
        int option;
        do {
            printOptions();
            option = input.readInt("Opción: ");
            execute(option);
        } while (option != OPTION_BACK);
    }

    private void printOptions() {
        System.out.println();
        System.out.println("--- Productos ---");
        System.out.println("1. Registrar");
        System.out.println("2. Listar");
        System.out.println("3. Buscar por ID");
        System.out.println("4. Buscar por SKU");
        System.out.println("5. Filtrar por categoría");
        System.out.println("6. Modificar");
        System.out.println("7. Eliminar");
        System.out.println("8. Ver productos con stock bajo");
        System.out.println("0. Volver");
    }

    private void execute(int option) {
        try {
            switch (option) {
                case OPTION_CREATE -> create();
                case OPTION_LIST -> printList(productService.findAll(), "No hay productos registrados.");
                case OPTION_FIND_BY_ID -> printOne(productService.findById(input.readInt("ID del producto: ")));
                case OPTION_FIND_BY_SKU -> printOne(productService.findBySku(input.readText("SKU: ")));
                case OPTION_FILTER_BY_CATEGORY -> filterByCategory();
                case OPTION_UPDATE -> update();
                case OPTION_DELETE -> delete();
                case OPTION_LOW_STOCK -> printList(productService.findLowStock(),
                        "Ningún producto tiene el stock en el mínimo o por debajo.");
                case OPTION_BACK -> { }
                default -> System.out.println("Opción no válida.");
            }
        } catch (ValidationException | NotFoundException | DataAccessException e) {
            System.out.println("No se pudo completar la operación: " + e.getMessage());
        }
    }

    private void create() {
        String sku = input.readText("SKU: ");
        String name = input.readText("Nombre: ");
        String description = emptyToNull(input.readText("Descripción (opcional): "));
        int categoryId = input.readInt("ID de la categoría: ");
        int supplierId = input.readInt("ID del proveedor: ");
        BigDecimal unitPrice = input.readDecimal("Precio unitario: ");
        int currentStock = input.readInt("Stock actual: ");
        int minimumStock = input.readInt("Stock mínimo: ");
        Product product = new Product(sku, name, description, categoryId, supplierId,
                unitPrice, currentStock, minimumStock);
        int productId = productService.create(product);
        System.out.println("Producto registrado con ID " + productId + ".");
    }

    private void filterByCategory() {
        int categoryId = input.readInt("ID de la categoría: ");
        printList(productService.findByCategory(categoryId), "La categoría no tiene productos.");
    }

    private void update() {
        int productId = input.readInt("ID del producto a modificar: ");
        Product product = productService.findById(productId);
        product.setSku(input.readTextKeepingCurrent("SKU", product.getSku()));
        product.setName(input.readTextKeepingCurrent("Nombre", product.getName()));
        product.setDescription(input.readTextKeepingCurrent("Descripción", product.getDescription()));
        product.setCategoryId(input.readIntKeepingCurrent("ID de la categoría", product.getCategoryId()));
        product.setSupplierId(input.readIntKeepingCurrent("ID del proveedor", product.getSupplierId()));
        product.setUnitPrice(input.readDecimalKeepingCurrent("Precio unitario", product.getUnitPrice()));
        product.setCurrentStock(input.readIntKeepingCurrent("Stock actual", product.getCurrentStock()));
        product.setMinimumStock(input.readIntKeepingCurrent("Stock mínimo", product.getMinimumStock()));
        productService.update(product);
        System.out.println("Producto actualizado.");
    }

    private void delete() {
        int productId = input.readInt("ID del producto a eliminar: ");
        Product product = productService.findById(productId);
        if (input.confirm("¿Eliminar el producto \"" + product.getName() + "\" (SKU " + product.getSku() + ")?")) {
            productService.delete(productId);
            System.out.println("Producto eliminado.");
        } else {
            System.out.println("Operación cancelada.");
        }
    }

    private void printList(List<Product> products, String emptyMessage) {
        if (products.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        printHeader();
        for (Product product : products) {
            printRow(product);
        }
        System.out.println(products.size() + " producto(s).");
    }

    private void printOne(Product product) {
        printHeader();
        printRow(product);
        if (product.getDescription() != null) {
            System.out.println("Descripción: " + product.getDescription());
        }
    }

    private void printHeader() {
        System.out.printf(TABLE_FORMAT, "ID", "SKU", "Nombre", "Categoría", "Proveedor", "Precio", "Stock", "Mínimo");
    }

    private void printRow(Product product) {
        System.out.printf(TABLE_FORMAT,
                product.getProductId(),
                product.getSku(),
                product.getName(),
                product.getCategoryName(),
                product.getSupplierName(),
                product.getUnitPrice().toPlainString(),
                product.getCurrentStock(),
                product.getMinimumStock());
    }

    private String emptyToNull(String text) {
        return text.isEmpty() ? null : text;
    }
}
