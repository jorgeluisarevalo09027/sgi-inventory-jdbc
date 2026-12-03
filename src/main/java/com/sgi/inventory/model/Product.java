package com.sgi.inventory.model;

import java.math.BigDecimal;

/**
 * A product of the inventory. Maps to the table {@code producto}.
 *
 * <p>The fields {@code categoryName} and {@code supplierName} are read-only
 * conveniences filled by queries that join the related tables. They are not
 * stored.</p>
 */
public class Product {

    private int productId;
    private String sku;
    private String name;
    private String description;
    private int categoryId;
    private int supplierId;
    private BigDecimal unitPrice;
    private int currentStock;
    private int minimumStock;
    private String categoryName;
    private String supplierName;

    /**
     * Creates an empty product.
     */
    public Product() {
    }

    /**
     * Creates a product that has not been stored yet.
     *
     * @param sku          unique stock keeping unit code (required)
     * @param name         product name (required)
     * @param description  optional description, may be {@code null}
     * @param categoryId   identifier of an existing category
     * @param supplierId   identifier of an existing supplier
     * @param unitPrice    price per unit, not negative
     * @param currentStock units available, not negative
     * @param minimumStock stock level that triggers a restock alert, not negative
     */
    public Product(String sku, String name, String description, int categoryId, int supplierId,
                   BigDecimal unitPrice, int currentStock, int minimumStock) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        this.unitPrice = unitPrice;
        this.currentStock = currentStock;
        this.minimumStock = minimumStock;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getCurrentStock() {
        return currentStock;
    }

    public void setCurrentStock(int currentStock) {
        this.currentStock = currentStock;
    }

    public int getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(int minimumStock) {
        this.minimumStock = minimumStock;
    }

    /**
     * Returns the category name when the product was loaded with a join.
     *
     * @return the category name, or {@code null} if it was not loaded
     */
    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * Returns the supplier name when the product was loaded with a join.
     *
     * @return the supplier name, or {@code null} if it was not loaded
     */
    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    @Override
    public String toString() {
        return "Product{productId=" + productId + ", sku='" + sku + "', name='" + name + "', categoryId="
                + categoryId + ", supplierId=" + supplierId + ", unitPrice=" + unitPrice
                + ", currentStock=" + currentStock + ", minimumStock=" + minimumStock + "}";
    }
}
