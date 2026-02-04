package com.salesanalytics.exception;

/**
 * Exception thrown when a CSV file is empty or contains only a header row.
 * 
 * <p>This exception indicates that the file was successfully opened and read,
 * but contains no data rows to process. This is distinct from a file not found
 * error or a malformed CSV error.</p>
 *
 * @author Anuja
 */
public class EmptyFileException extends RuntimeException {
    
    private final String filePath;
    private final boolean hasHeader;
    
    /**
     * Constructs a new EmptyFileException for a completely empty file.
     * 
     * @param filePath The path to the empty file
     */
    public EmptyFileException(String filePath) {
        super(String.format("File is empty: '%s'", filePath));
        this.filePath = filePath;
        this.hasHeader = false;
    }
    
    /**
     * Constructs a new EmptyFileException with header information.
     * 
     * @param filePath The path to the file
     * @param hasHeader true if the file has a header row but no data rows
     */
    public EmptyFileException(String filePath, boolean hasHeader) {
        super(hasHeader 
                ? String.format("File contains only a header row with no data: '%s'", filePath)
                : String.format("File is empty: '%s'", filePath));
        this.filePath = filePath;
        this.hasHeader = hasHeader;
    }
    
    /**
     * Constructs a new EmptyFileException with a custom message.
     * 
     * @param message Custom error message
     * @param filePath The path to the file
     */
    public EmptyFileException(String message, String filePath) {
        super(message);
        this.filePath = filePath;
        this.hasHeader = false;
    }
    
    /**
     * Returns the path to the empty file.
     * 
     * @return The file path
     */
    public String getFilePath() {
        return filePath;
    }
    
    /**
     * Returns whether the file had a header row.
     * 
     * @return true if the file had a header row but no data rows
     */
    public boolean hasHeader() {
        return hasHeader;
    }
}

