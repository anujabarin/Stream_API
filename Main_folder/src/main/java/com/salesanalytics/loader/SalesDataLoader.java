package com.salesanalytics.loader;

import com.salesanalytics.exception.EmptyFileException;
import com.salesanalytics.exception.InvalidDataException;
import com.salesanalytics.exception.MalformedCSVException;
import com.salesanalytics.model.SaleRecord;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads and parses sales data from CSV files.
 * 
 * <p>This class handles reading CSV files, parsing each row into SaleRecord objects,
 * and collecting any errors encountered during parsing. It supports both fail-fast
 * and skip-and-continue error handling modes.</p>
 * 
 * <p>Expected CSV format:</p>
 * <pre>
 * transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount
 * TXN001,2024-01-15,North,Alice Johnson,Electronics,5,299.99,1499.95
 * </pre>
 *
 * @author Anuja
 */
public class SalesDataLoader {
    
    private static final int EXPECTED_COLUMN_COUNT = 8;
    private static final String DELIMITER = ",";
    
    private final Path filePath;
    private final boolean failFast;
    
    /**
     * Result of loading a CSV file, containing both successfully parsed records and any errors.
     * 
     * @param records List of successfully parsed SaleRecord objects
     * @param errors List of error messages for rows that failed to parse
     * @param totalRows Total number of data rows in the file (excluding header)
     * @param skippedRows Number of rows that were skipped due to errors
     */
    public record LoadResult(
            List<SaleRecord> records,
            List<String> errors,
            int totalRows,
            int skippedRows
    ) {
        /**
         * Returns true if any errors occurred during loading.
         *
         * @return true if the {@code errors} list is not empty; otherwise false
         */
        public boolean hasErrors() {
            return !errors.isEmpty();
        }
        
        /**
         * Returns the number of successfully parsed rows.
         *
         * @return number of successfully parsed rows (totalRows - skippedRows)
         */
        public int successfulRows() {
            return totalRows - skippedRows;
        }
    }
    
    /**
     * Constructs a SalesDataLoader for the specified file path.
     * Uses skip-and-continue mode by default.
     * 
     * @param filePath Path to the CSV file (as String)
     */
    public SalesDataLoader(String filePath) {
        this(Path.of(filePath), false);
    }
    
    /**
     * Constructs a SalesDataLoader for the specified file path.
     * Uses skip-and-continue mode by default.
     * 
     * @param filePath Path to the CSV file
     */
    public SalesDataLoader(Path filePath) {
        this(filePath, false);
    }
    
    /**
     * Constructs a SalesDataLoader with specified error handling mode.
     * 
     * @param filePath Path to the CSV file
     * @param failFast If true, throws exception on first error; if false, collects errors and continues
     */
    public SalesDataLoader(Path filePath, boolean failFast) {
        if (filePath == null) {
            throw new IllegalArgumentException("File path cannot be null");
        }
        this.filePath = filePath;
        this.failFast = failFast;
    }
    
    /**
     * Constructs a SalesDataLoader with specified error handling mode.
     * 
     * @param filePath Path to the CSV file (as String)
     * @param failFast If true, throws exception on first error; if false, collects errors and continues
     */
    public SalesDataLoader(String filePath, boolean failFast) {
        this(Path.of(filePath), failFast);
    }
    
    /**
     * Loads and parses the CSV file into SaleRecord objects.
     * 
     * @return LoadResult containing the parsed records and any errors
     * @throws FileNotFoundException if the file does not exist
     * @throws EmptyFileException if the file is empty or contains only a header
     * @throws MalformedCSVException if failFast is true and a malformed row is encountered
     * @throws InvalidDataException if failFast is true and invalid data is encountered
     */
    public LoadResult load() throws FileNotFoundException {
        // Check if file exists
        if (!Files.exists(filePath)) {
            throw new FileNotFoundException(
                    String.format("CSV file not found: '%s'", filePath.toAbsolutePath())
            );
        }
        
        List<SaleRecord> records = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        int totalRows = 0;
        int skippedRows = 0;
        
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            // Read and skip header line
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.isBlank()) {
                throw new EmptyFileException(filePath.toString());
            }
            
            // Read data rows
            String line;
            int lineNumber = 1; // Line 1 is header, data starts at line 2
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                
                // Skip empty lines
                if (line.isBlank()) {
                    continue;
                }
                
                totalRows++;
                
                try {
                    SaleRecord record = parseLine(line, lineNumber);
                    records.add(record);
                } catch (MalformedCSVException | InvalidDataException | 
                         NumberFormatException | DateTimeParseException e) {
                    if (failFast) {
                        throw e;
                    }
                    skippedRows++;
                    errors.add(formatError(lineNumber, line, e));
                }
            }
            
            // Check if we got any data rows
            if (totalRows == 0) {
                throw new EmptyFileException(filePath.toString(), true);
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Error reading file: " + filePath, e);
        }
        
        return new LoadResult(records, errors, totalRows, skippedRows);
    }
    
    /**
     * Parses a single CSV line into a SaleRecord.
     * 
     * @param line The CSV line to parse
     * @param lineNumber The line number for error reporting
     * @return A SaleRecord parsed from the line
     * @throws MalformedCSVException if the line has wrong number of columns
     * @throws InvalidDataException if any field value is invalid
     */
    private SaleRecord parseLine(String line, int lineNumber) {
        String[] fields = line.split(DELIMITER, -1); // -1 to keep trailing empty strings
        
        if (fields.length != EXPECTED_COLUMN_COUNT) {
            throw new MalformedCSVException(
                    String.format("Expected %d columns, found %d", EXPECTED_COLUMN_COUNT, fields.length),
                    lineNumber,
                    line
            );
        }
        
        try {
            return SaleRecord.fromCSVLine(fields);
        } catch (DateTimeParseException e) {
            throw new InvalidDataException("Invalid date format", lineNumber, "date", fields[1], e);
        } catch (NumberFormatException e) {
            // Determine which field caused the error
            String fieldName = determineNumericField(fields);
            String fieldValue = getFieldValue(fields, fieldName);
            throw new InvalidDataException("Invalid number format", lineNumber, fieldName, fieldValue, e);
        } catch (IllegalArgumentException e) {
            throw new InvalidDataException(e.getMessage(), lineNumber, "unknown");
        }
    }
    
    /**
     * Determines which numeric field caused a NumberFormatException.
     */
    private String determineNumericField(String[] fields) {
        // Check quantity (index 5)
        try {
            Integer.parseInt(fields[5].trim());
        } catch (NumberFormatException e) {
            return "quantity";
        }
        
        // Check unitPrice (index 6)
        try {
            Double.parseDouble(fields[6].trim());
        } catch (NumberFormatException e) {
            return "unitPrice";
        }
        
        // Check totalAmount (index 7)
        try {
            Double.parseDouble(fields[7].trim());
        } catch (NumberFormatException e) {
            return "totalAmount";
        }
        
        return "numeric field";
    }
    
    /**
     * Gets the field value by field name.
     */
    private String getFieldValue(String[] fields, String fieldName) {
        return switch (fieldName) {
            case "quantity" -> fields[5];
            case "unitPrice" -> fields[6];
            case "totalAmount" -> fields[7];
            default -> "unknown";
        };
    }
    
    /**
     * Formats an error message for a failed row.
     */
    private String formatError(int lineNumber, String line, Exception e) {
        return String.format("Line %d: %s | Content: '%s'", 
                lineNumber, 
                e.getMessage(), 
                truncate(line, 60));
    }
    
    /**
     * Truncates a string to a maximum length.
     */
    private String truncate(String str, int maxLength) {
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }
    
    /**
     * Returns the file path being loaded.
     *
     * @return CSV file path
     */
    public Path getFilePath() {
        return filePath;
    }
    
    /**
     * Returns whether fail-fast mode is enabled.
     *
     * @return true if fail-fast is enabled; otherwise false
     */
    public boolean isFailFast() {
        return failFast;
    }
}

