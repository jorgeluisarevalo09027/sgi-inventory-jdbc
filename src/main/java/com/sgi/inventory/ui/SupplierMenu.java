package com.sgi.inventory.ui;

import com.sgi.inventory.exception.DataAccessException;
import com.sgi.inventory.exception.NotFoundException;
import com.sgi.inventory.exception.ValidationException;
import com.sgi.inventory.model.Supplier;
import com.sgi.inventory.service.SupplierService;

import java.util.List;

/**
 * Console menu to manage suppliers.
 */
public class SupplierMenu {

    private static final int OPTION_CREATE = 1;
    private static final int OPTION_LIST = 2;
    private static final int OPTION_FIND = 3;
    private static final int OPTION_UPDATE = 4;
    private static final int OPTION_DELETE = 5;
    private static final int OPTION_BACK = 0;

    private static final String TABLE_FORMAT = "%-5s %-38s %-14s %-12s %-28s %s%n";

    private final SupplierService supplierService;
    private final ConsoleInput input;

    /**
     * Creates the menu.
     *
     * @param supplierService service with the business rules
     * @param input           keyboard reader
     */
    public SupplierMenu(SupplierService supplierService, ConsoleInput input) {
        this.supplierService = supplierService;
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
        System.out.println("--- Proveedores ---");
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
        String companyName = input.readText("Nombre de la empresa: ");
        String taxId = input.readText("NIT: ");
        String phone = emptyToNull(input.readText("Teléfono (opcional): "));
        String email = emptyToNull(input.readText("Correo (opcional): "));
        String address = emptyToNull(input.readText("Dirección (opcional): "));
        int supplierId = supplierService.create(new Supplier(companyName, taxId, phone, email, address));
        System.out.println("Proveedor registrado con ID " + supplierId + ".");
    }

    private void list() {
        List<Supplier> suppliers = supplierService.findAll();
        if (suppliers.isEmpty()) {
            System.out.println("No hay proveedores registrados.");
            return;
        }
        printHeader();
        for (Supplier supplier : suppliers) {
            print(supplier);
        }
    }

    private void find() {
        int supplierId = input.readInt("ID del proveedor: ");
        Supplier supplier = supplierService.findById(supplierId);
        printHeader();
        print(supplier);
    }

    private void update() {
        int supplierId = input.readInt("ID del proveedor a modificar: ");
        Supplier supplier = supplierService.findById(supplierId);
        supplier.setCompanyName(input.readTextKeepingCurrent("Nombre de la empresa", supplier.getCompanyName()));
        supplier.setTaxId(input.readTextKeepingCurrent("NIT", supplier.getTaxId()));
        supplier.setPhone(input.readTextKeepingCurrent("Teléfono", supplier.getPhone()));
        supplier.setEmail(input.readTextKeepingCurrent("Correo", supplier.getEmail()));
        supplier.setAddress(input.readTextKeepingCurrent("Dirección", supplier.getAddress()));
        supplierService.update(supplier);
        System.out.println("Proveedor actualizado.");
    }

    private void delete() {
        int supplierId = input.readInt("ID del proveedor a eliminar: ");
        Supplier supplier = supplierService.findById(supplierId);
        if (input.confirm("¿Eliminar al proveedor \"" + supplier.getCompanyName() + "\"?")) {
            supplierService.delete(supplierId);
            System.out.println("Proveedor eliminado.");
        } else {
            System.out.println("Operación cancelada.");
        }
    }

    private void printHeader() {
        System.out.printf(TABLE_FORMAT, "ID", "Empresa", "NIT", "Teléfono", "Correo", "Dirección");
    }

    private void print(Supplier supplier) {
        System.out.printf(TABLE_FORMAT,
                supplier.getSupplierId(),
                supplier.getCompanyName(),
                supplier.getTaxId(),
                nullToEmpty(supplier.getPhone()),
                nullToEmpty(supplier.getEmail()),
                nullToEmpty(supplier.getAddress()));
    }

    private String emptyToNull(String text) {
        return text.isEmpty() ? null : text;
    }

    private String nullToEmpty(String text) {
        return text == null ? "" : text;
    }
}
