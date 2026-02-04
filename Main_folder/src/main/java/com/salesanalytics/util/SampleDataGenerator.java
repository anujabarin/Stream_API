package com.salesanalytics.util;

import com.salesanalytics.model.SaleRecord;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Utility class to generate realistic sample sales data for testing and demonstration.
 * 
 * <p>This class generates random but realistic sales records with proper
 * distribution of dates, regions, salespersons, categories, and prices.</p>
 *
 * @author Anuja
 */
public class SampleDataGenerator {
    
    // Sample regions
    private static final String[] REGIONS = {
            "North", "South", "East", "West"
    };
    
    // Sample salesperson names (10+)
    private static final String[] SALESPERSONS = {
            "Alice Johnson", "Bob Smith", "Carol Davis", "David Wilson",
            "Emma Brown", "Frank Miller", "Grace Lee", "Henry Garcia",
            "Isabella Martinez", "Jack Thompson", "Karen White", "Leo Harris"
    };
    
    // Sample product categories with typical price ranges
    private static final String[] CATEGORIES = {
            "Electronics", "Clothing", "Home", "Sports", "Books"
    };
    
    // Price ranges by category (min, max)
    private static final double[][] PRICE_RANGES = {
            {50.0, 500.0},   // Electronics
            {20.0, 150.0},   // Clothing
            {30.0, 300.0},   // Home
            {25.0, 200.0},   // Sports
            {10.0, 50.0}     // Books
    };
    
    // Quantity ranges by category (min, max)
    private static final int[][] QUANTITY_RANGES = {
            {1, 5},    // Electronics
            {1, 10},   // Clothing
            {1, 8},    // Home
            {1, 6},    // Sports
            {1, 15}    // Books
    };
    
    private static final String CSV_HEADER = 
            "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount";
    
    private final Random random;
    
    /**
     * Constructs a SampleDataGenerator with a random seed.
     */
    public SampleDataGenerator() {
        this.random = new Random();
    }
    
    /**
     * Constructs a SampleDataGenerator with a specific seed for reproducible results.
     * 
     * @param seed The random seed
     */
    public SampleDataGenerator(long seed) {
        this.random = new Random(seed);
    }
    
    /**
     * Generates a list of random sales records.
     * 
     * @param recordCount Number of records to generate
     * @return List of generated SaleRecord objects
     */
    public List<SaleRecord> generate(int recordCount) {
        return generate(recordCount, LocalDate.now().minusMonths(12), LocalDate.now());
    }
    
    /**
     * Generates a list of random sales records within a date range.
     * 
     * @param recordCount Number of records to generate
     * @param startDate Start date for transactions
     * @param endDate End date for transactions
     * @return List of generated SaleRecord objects
     */
    public List<SaleRecord> generate(int recordCount, LocalDate startDate, LocalDate endDate) {
        List<SaleRecord> records = new ArrayList<>();
        
        long daysBetween = endDate.toEpochDay() - startDate.toEpochDay();
        
        for (int i = 1; i <= recordCount; i++) {
            String transactionId = String.format("TXN%05d", i);
            
            // Random date within range
            long randomDays = (long) (random.nextDouble() * daysBetween);
            LocalDate date = startDate.plusDays(randomDays);
            
            // Random region
            String region = REGIONS[random.nextInt(REGIONS.length)];
            
            // Random salesperson
            String salesperson = SALESPERSONS[random.nextInt(SALESPERSONS.length)];
            
            // Random category with corresponding price and quantity ranges
            int categoryIndex = random.nextInt(CATEGORIES.length);
            String category = CATEGORIES[categoryIndex];
            
            // Random quantity based on category
            int minQty = QUANTITY_RANGES[categoryIndex][0];
            int maxQty = QUANTITY_RANGES[categoryIndex][1];
            int quantity = minQty + random.nextInt(maxQty - minQty + 1);
            
            // Random unit price based on category
            double minPrice = PRICE_RANGES[categoryIndex][0];
            double maxPrice = PRICE_RANGES[categoryIndex][1];
            double unitPrice = minPrice + random.nextDouble() * (maxPrice - minPrice);
            unitPrice = Math.round(unitPrice * 100.0) / 100.0; // Round to 2 decimal places
            
            double totalAmount = Math.round(quantity * unitPrice * 100.0) / 100.0;
            
            records.add(new SaleRecord(
                    transactionId, date, region, salesperson, 
                    category, quantity, unitPrice, totalAmount
            ));
        }
        
        return records;
    }
    
    /**
     * Writes sales records to a CSV file.
     * 
     * @param records List of SaleRecord to write
     * @param filename Path to the output file
     * @throws IOException if file cannot be written
     */
    public static void writeToCSV(List<SaleRecord> records, String filename) throws IOException {
        writeToCSV(records, Path.of(filename));
    }
    
    /**
     * Writes sales records to a CSV file.
     * 
     * @param records List of SaleRecord to write
     * @param path Path to the output file
     * @throws IOException if file cannot be written
     */
    public static void writeToCSV(List<SaleRecord> records, Path path) throws IOException {
        // Ensure parent directory exists
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            // Write header
            writer.write(CSV_HEADER);
            writer.newLine();
            
            // Write records
            for (SaleRecord record : records) {
                writer.write(formatCSVLine(record));
                writer.newLine();
            }
        }
    }
    
    /**
     * Formats a SaleRecord as a CSV line.
     */
    private static String formatCSVLine(SaleRecord record) {
        return String.format("%s,%s,%s,%s,%s,%d,%.2f,%.2f",
                record.transactionId(),
                record.date(),
                record.region(),
                record.salesperson(),
                record.productCategory(),
                record.quantity(),
                record.unitPrice(),
                record.totalAmount()
        );
    }
    
    /**
     * Generates and writes sample data to a CSV file.
     * 
     * @param recordCount Number of records to generate
     * @param filename Output filename
     * @throws IOException if file cannot be written
     */
    public void generateAndSave(int recordCount, String filename) throws IOException {
        List<SaleRecord> records = generate(recordCount);
        writeToCSV(records, filename);
        System.out.printf("Generated %d records and saved to: %s%n", recordCount, filename);
    }
    
    /**
     * Creates a CSV file with intentional errors for testing error handling.
     * 
     * @param filename Output filename
     * @throws IOException if file cannot be written
     */
    public static void createErrorTestFile(String filename) throws IOException {
        createErrorTestFile(Path.of(filename));
    }
    
    /**
     * Creates a CSV file with intentional errors for testing error handling.
     * 
     * @param path Output path
     * @throws IOException if file cannot be written
     */
    public static void createErrorTestFile(Path path) throws IOException {
        // Ensure parent directory exists
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            // Header
            writer.write(CSV_HEADER);
            writer.newLine();
            
            // Valid row
            writer.write("TXN001,2024-01-15,North,Alice Johnson,Electronics,5,299.99,1499.95");
            writer.newLine();
            
            // Error: Missing fields (only 4 columns)
            writer.write("TXN002,2024-01-16,South,Bob Smith");
            writer.newLine();
            
            // Valid row
            writer.write("TXN003,2024-01-17,East,Carol Davis,Clothing,10,49.99,499.90");
            writer.newLine();
            
            // Error: Invalid date format
            writer.write("TXN004,15-01-2024,North,David Wilson,Home,3,100.00,300.00");
            writer.newLine();
            
            // Error: Invalid date (impossible date)
            writer.write("TXN005,2024-13-45,South,Emma Brown,Sports,2,50.00,100.00");
            writer.newLine();
            
            // Valid row
            writer.write("TXN006,2024-01-18,West,Frank Miller,Books,8,25.00,200.00");
            writer.newLine();
            
            // Error: Negative quantity
            writer.write("TXN007,2024-01-19,North,Grace Lee,Electronics,-5,100.00,-500.00");
            writer.newLine();
            
            // Error: Non-numeric quantity
            writer.write("TXN008,2024-01-20,South,Henry Garcia,Clothing,abc,30.00,0.00");
            writer.newLine();
            
            // Valid row
            writer.write("TXN009,2024-01-21,East,Isabella Martinez,Home,4,75.00,300.00");
            writer.newLine();
            
            // Error: Non-numeric price
            writer.write("TXN010,2024-01-22,West,Jack Thompson,Sports,3,invalid,150.00");
            writer.newLine();
            
            // Error: Empty row (blank line)
            writer.newLine();
            
            // Error: Too many columns
            writer.write("TXN011,2024-01-23,North,Karen White,Books,5,20.00,100.00,extra,columns");
            writer.newLine();
            
            // Valid row
            writer.write("TXN012,2024-01-24,South,Leo Harris,Electronics,2,150.00,300.00");
            writer.newLine();
            
            // Error: Empty required field
            writer.write("TXN013,2024-01-25,,Alice Johnson,Clothing,4,40.00,160.00");
            writer.newLine();
            
            // Valid row (last)
            writer.write("TXN014,2024-01-26,East,Bob Smith,Home,6,80.00,480.00");
            writer.newLine();
        }
        
        System.out.println("Created error test file: " + path.toAbsolutePath());
    }
    
    /**
     * Main method to generate sample data files.
     *
     * @param args command-line arguments (unused)
     * @throws IOException if writing the sample CSV files fails
     */
    public static void main(String[] args) throws IOException {
        SampleDataGenerator generator = new SampleDataGenerator(42); // Fixed seed for reproducibility
        
        // Generate main sample data (100+ records)
        generator.generateAndSave(150, "data/sales_data.csv");
        
        // Generate error test file
        createErrorTestFile("data/sales_data_errors.csv");
        
        System.out.println("Sample data generation complete!");
    }
}

