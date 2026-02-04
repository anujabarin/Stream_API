package com.salesanalytics.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * Immutable record representing a sales transaction.
 * 
 * <p>This record stores all relevant information about a single sale,
 * including the transaction details, salesperson, product category,
 * and financial information.</p>
 * 
 * <p>All instances are immutable and validated upon creation.</p>
 * 
 * @param transactionId Unique identifier for the transaction
 * @param date Date of the transaction
 * @param region Geographic region where the sale occurred
 * @param salesperson Name of the salesperson who made the sale
 * @param productCategory Category of the product sold
 * @param quantity Number of units sold (must be positive)
 * @param unitPrice Price per unit (must be non-negative)
 * @param totalAmount Total sale amount (must be non-negative)
 *
 * @author Anuja
 */
public record SaleRecord(
        String transactionId,
        LocalDate date,
        String region,
        String salesperson,
        String productCategory,
        int quantity,
        double unitPrice,
        double totalAmount
) {
    
    /**
     * Compact constructor with validation.
     * Validates that all required fields are present and values are within acceptable ranges.
     * 
     * @throws IllegalArgumentException if any validation fails
     */
    public SaleRecord {
        // Validate non-empty strings
        Objects.requireNonNull(transactionId, "Transaction ID cannot be null");
        Objects.requireNonNull(date, "Date cannot be null");
        Objects.requireNonNull(region, "Region cannot be null");
        Objects.requireNonNull(salesperson, "Salesperson cannot be null");
        Objects.requireNonNull(productCategory, "Product category cannot be null");
        
        if (transactionId.isBlank()) {
            throw new IllegalArgumentException("Transaction ID cannot be empty");
        }
        if (region.isBlank()) {
            throw new IllegalArgumentException("Region cannot be empty");
        }
        if (salesperson.isBlank()) {
            throw new IllegalArgumentException("Salesperson cannot be empty");
        }
        if (productCategory.isBlank()) {
            throw new IllegalArgumentException("Product category cannot be empty");
        }
        
        // Validate numeric values
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive, got: " + quantity);
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative, got: " + unitPrice);
        }
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative, got: " + totalAmount);
        }
    }
    
    /**
     * Creates a SaleRecord from an array of CSV field values.
     * 
     * <p>Expected field order:</p>
     * <ol>
     *   <li>transactionId (String)</li>
     *   <li>date (String in YYYY-MM-DD format)</li>
     *   <li>region (String)</li>
     *   <li>salesperson (String)</li>
     *   <li>productCategory (String)</li>
     *   <li>quantity (int)</li>
     *   <li>unitPrice (double)</li>
     *   <li>totalAmount (double)</li>
     * </ol>
     * 
     * @param fields Array of string values from a CSV row
     * @return A new SaleRecord instance
     * @throws IllegalArgumentException if the array doesn't have exactly 8 elements
     *         or if any field value is invalid
     * @throws DateTimeParseException if the date field is not in valid format
     * @throws NumberFormatException if numeric fields cannot be parsed
     */
    public static SaleRecord fromCSVLine(String[] fields) {
        if (fields == null) {
            throw new IllegalArgumentException("Fields array cannot be null");
        }
        if (fields.length != 8) {
            throw new IllegalArgumentException(
                    "Expected 8 fields, got " + fields.length + ": " + String.join(",", fields)
            );
        }
        
        String transactionId = fields[0].trim();
        LocalDate date = LocalDate.parse(fields[1].trim());
        String region = fields[2].trim();
        String salesperson = fields[3].trim();
        String productCategory = fields[4].trim();
        int quantity = Integer.parseInt(fields[5].trim());
        double unitPrice = Double.parseDouble(fields[6].trim());
        double totalAmount = Double.parseDouble(fields[7].trim());
        
        return new SaleRecord(
                transactionId,
                date,
                region,
                salesperson,
                productCategory,
                quantity,
                unitPrice,
                totalAmount
        );
    }
    
    /**
     * Returns a formatted string representation of this sale record.
     * 
     * @return A human-readable string with all field values
     */
    @Override
    public String toString() {
        return String.format(
                "SaleRecord[id=%s, date=%s, region=%s, salesperson=%s, category=%s, qty=%d, price=%.2f, total=%.2f]",
                transactionId, date, region, salesperson, productCategory, quantity, unitPrice, totalAmount
        );
    }
}

