package com.sgi.inventory.ui;

/**
 * Main menu of the application. It opens the menu of each module.
 */
public class MainMenu {

    private static final int OPTION_PRODUCTS = 1;
    private static final int OPTION_CATEGORIES = 2;
    private static final int OPTION_SUPPLIERS = 3;
    private static final int OPTION_EXIT = 0;

    private final ProductMenu productMenu;
    private final CategoryMenu categoryMenu;
    private final SupplierMenu supplierMenu;
    private final ConsoleInput input;

    /**
     * Creates the main menu.
     *
     * @param productMenu  menu of the product module
     * @param categoryMenu menu of the category module
     * @param supplierMenu menu of the supplier module
     * @param input        keyboard reader
     */
    public MainMenu(ProductMenu productMenu, CategoryMenu categoryMenu, SupplierMenu supplierMenu,
                    ConsoleInput input) {
        this.productMenu = productMenu;
        this.categoryMenu = categoryMenu;
        this.supplierMenu = supplierMenu;
        this.input = input;
    }

    /**
     * Shows the menu until the user chooses to exit.
     */
    public void show() {
        int option;
        do {
            System.out.println();
            System.out.println("=== Menú principal ===");
            System.out.println("1. Productos");
            System.out.println("2. Categorías");
            System.out.println("3. Proveedores");
            System.out.println("0. Salir");
            option = input.readInt("Opción: ");
            switch (option) {
                case OPTION_PRODUCTS -> productMenu.show();
                case OPTION_CATEGORIES -> categoryMenu.show();
                case OPTION_SUPPLIERS -> supplierMenu.show();
                case OPTION_EXIT -> System.out.println("Hasta pronto.");
                default -> System.out.println("Opción no válida.");
            }
        } while (option != OPTION_EXIT);
    }
}
