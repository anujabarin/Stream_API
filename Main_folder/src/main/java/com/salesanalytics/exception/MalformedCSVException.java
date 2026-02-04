package com.salesanalytics.exception;

/**
 * Exception thrown when a CSV file has invalid format.
 * 
 * <p>This exception is used to indicate issues such as:</p>
 * <ul>
 *   <li>Wrong number of columns in a row</li>
 *   <li>Missing delimiters</li>
 *   <li>Improperly quoted fields</li>
 * </ul>
 * 
 * <p>The exception includes the line number where the error occurred
 * to help with debugging and error reporting.</p>
 *
 * @author Anuja
 */
public class MalformedCSVException extends RuntimeException {
    
    private final int lineNumber;
    private final String lineContent;
    
    /**
     * Constructs a new MalformedCSVException with the specified details.
     * 
     * @param message Description of the CSV format error
     * @param lineNumber The line number in the CSV file where the error occurred (1-based)
     */
    public MalformedCSVException(String message, int lineNumber) {
        super(String.format("Line %d: %s", lineNumber, message));
        this.lineNumber = lineNumber;
        this.lineContent = null;
    }
    
    /**
     * Constructs a new MalformedCSVException with line content included.
     * 
     * @param message Description of the CSV format error
     * @param lineNumber The line number in the CSV file where the error occurred (1-based)
     * @param lineContent The actual content of the malformed line
     */
    public MalformedCSVException(String message, int lineNumber, String lineContent) {
        super(String.format("Line %d: %s - Content: '%s'", lineNumber, message, 
                truncate(lineContent, 50)));
        this.lineNumber = lineNumber;
        this.lineContent = lineContent;
    }
    
    /**
     * Constructs a new MalformedCSVException with a cause.
     * 
     * @param message Description of the CSV format error
     * @param lineNumber The line number in the CSV file where the error occurred (1-based)
     * @param cause The underlying cause of the exception
     */
    public MalformedCSVException(String message, int lineNumber, Throwable cause) {
        super(String.format("Line %d: %s", lineNumber, message), cause);
        this.lineNumber = lineNumber;
        this.lineContent = null;
    }
    
    /**
     * Returns the line number where the CSV format error occurred.
     * 
     * @return The 1-based line number
     */
    public int getLineNumber() {
        return lineNumber;
    }
    
    /**
     * Returns the content of the malformed line, if available.
     * 
     * @return The line content, or null if not provided
     */
    public String getLineContent() {
        return lineContent;
    }
    
    /**
     * Truncates a string to a maximum length, adding ellipsis if truncated.
     * 
     * @param str The string to truncate
     * @param maxLength The maximum length
     * @return The truncated string
     */
    private static String truncate(String str, int maxLength) {
        if (str == null) {
            return "null";
        }
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }
}

