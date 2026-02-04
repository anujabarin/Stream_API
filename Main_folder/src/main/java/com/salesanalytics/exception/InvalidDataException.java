package com.salesanalytics.exception;

/**
 * Exception thrown when a CSV row contains invalid data values.
 * 
 * <p>This exception is used to indicate issues such as:</p>
 * <ul>
 *   <li>Invalid date format</li>
 *   <li>Negative quantity or price values</li>
 *   <li>Non-numeric values in numeric fields</li>
 *   <li>Empty required fields</li>
 * </ul>
 * 
 * <p>The exception includes details about which field failed validation,
 * what value was provided, and the line number for debugging.</p>
 *
 * @author Anuja
 */
public class InvalidDataException extends RuntimeException {
    
    private final int lineNumber;
    private final String fieldName;
    private final String invalidValue;
    
    /**
     * Constructs a new InvalidDataException with the specified details.
     * 
     * @param message Description of the validation error
     * @param lineNumber The line number in the CSV file where the error occurred (1-based)
     * @param fieldName The name of the field that contains invalid data
     * @param invalidValue The invalid value that was provided
     */
    public InvalidDataException(String message, int lineNumber, String fieldName, String invalidValue) {
        super(String.format("Line %d, field '%s': %s (value: '%s')", 
                lineNumber, fieldName, message, truncate(invalidValue, 30)));
        this.lineNumber = lineNumber;
        this.fieldName = fieldName;
        this.invalidValue = invalidValue;
    }
    
    /**
     * Constructs a new InvalidDataException without the invalid value.
     * 
     * @param message Description of the validation error
     * @param lineNumber The line number in the CSV file where the error occurred (1-based)
     * @param fieldName The name of the field that contains invalid data
     */
    public InvalidDataException(String message, int lineNumber, String fieldName) {
        super(String.format("Line %d, field '%s': %s", lineNumber, fieldName, message));
        this.lineNumber = lineNumber;
        this.fieldName = fieldName;
        this.invalidValue = null;
    }
    
    /**
     * Constructs a new InvalidDataException with a cause.
     * 
     * @param message Description of the validation error
     * @param lineNumber The line number in the CSV file where the error occurred (1-based)
     * @param fieldName The name of the field that contains invalid data
     * @param invalidValue The invalid value that was provided
     * @param cause The underlying cause of the exception
     */
    public InvalidDataException(String message, int lineNumber, String fieldName, 
                                 String invalidValue, Throwable cause) {
        super(String.format("Line %d, field '%s': %s (value: '%s')", 
                lineNumber, fieldName, message, truncate(invalidValue, 30)), cause);
        this.lineNumber = lineNumber;
        this.fieldName = fieldName;
        this.invalidValue = invalidValue;
    }
    
    /**
     * Returns the line number where the invalid data was found.
     * 
     * @return The 1-based line number
     */
    public int getLineNumber() {
        return lineNumber;
    }
    
    /**
     * Returns the name of the field that contains invalid data.
     * 
     * @return The field name
     */
    public String getFieldName() {
        return fieldName;
    }
    
    /**
     * Returns the invalid value that was provided.
     * 
     * @return The invalid value, or null if not provided
     */
    public String getInvalidValue() {
        return invalidValue;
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

