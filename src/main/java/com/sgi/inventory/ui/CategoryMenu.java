package com.sgi.inventory.ui;

import com.sgi.inventory.exception.DataAccessException;
import com.sgi.inventory.exception.NotFoundException;
import com.sgi.inventory.exception.ValidationException;
import com.sgi.inventory.model.Category;
import com.sgi.inventory.service.CategoryService;

import java.util.List;

/**
 * Console menu to manage categories.
 */
public class CategoryMenu {

    private static final int OPTION_CREATE = 1;
    private static final int OPTION_LIST = 2;
    private static final int OPTION_FIND = 3;
    private static final int OPTION_UPDATE = 4;
    private static final int OPTION_DELETE = 5;
    private static final int OPTION_BACK = 0;

    private final CategoryService categoryService;
    private final ConsoleInput input;

    /**
     * Creates the menu.
     *
     * @param categoryService service with the business rules
     * @param input           keyboard reader
     */
    public CategoryMenu(CategoryService categoryService, ConsoleInput input) {
        this.categoryService = categoryService;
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
        System.out.println("--- Categorías ---");
        System.out.println("1. Registrar");
        System.out.println("2. Listar");
        System.out.println("3. Buscar por ID");
        System.out.println("4. Modificar");
        System.out.println("5. Eliminar");
        System.out.println("0. Volver");
    }

    private void execute(int option) {
        try {
            switch (option) {
                case OPTION_CREATE -> create();
                case OPTION_LIST -> list();
                case OPTION_FIND -> find();
                case OPTION_UPDATE -> update();
                case OPTION_DELETE -> delete();
                case OPTION_BACK -> { }
                default -> System.out.println("Opción no válida.");
            }
        } catch (ValidationException | NotFoundException | DataAccessException e) {
            System.out.println("No se pudo completar la operación: " + e.getMessage());
        }
    }

    private void create() {
        String name = input.readText("Nombre: ");
        String description = emptyToNull(input.readText("Descripción (opcional): "));
        int categoryId = categoryService.create(new Category(name, description));
        System.out.println("Categoría registrada con ID " + categoryId + ".");
    }

    private void list() {
        List<Category> categories = categoryService.findAll();
        if (categories.isEmpty()) {
            System.out.println("No hay categorías registradas.");
            return;
        }
        System.out.printf("%-5s %-30s %s%n", "ID", "Nombre", "Descripción");
        for (Category category : categories) {
            print(category);
        }
    }

    private void find() {
        int categoryId = input.readInt("ID de la categoría: ");
        Category category = categoryService.findById(categoryId);
        System.out.printf("%-5s %-30s %s%n", "ID", "Nombre", "Descripción");
        print(category);
    }

    private void update() {
        int categoryId = input.readInt("ID de la categoría a modificar: ");
        Category category = categoryService.findById(categoryId);
        String newName = input.readTextKeepingCurrent("Nombre", category.getName());
        category.setName(newName);
        category.setDescription(input.readTextKeepingCurrent("Descripción", category.getDescription()));
        categoryService.update(category);
        System.out.println("Categoría actualizada.");
    }

    private void delete() {
        int categoryId = input.readInt("ID de la categoría a eliminar: ");
        Category category = categoryService.findById(categoryId);
        if (input.confirm("¿Eliminar la categoría \"" + category.getName() + "\"?")) {
            categoryService.delete(categoryId);
            System.out.println("Categoría eliminada.");
        } else {
            System.out.println("Operación cancelada.");
        }
    }

    private void print(Category category) {
        String description = category.getDescription() == null ? "" : category.getDescription();
        System.out.printf("%-5d %-30s %s%n", category.getCategoryId(), category.getName(), description);
    }

    private String emptyToNull(String text) {
        return text.isEmpty() ? null : text;
    }
}
