package com.salesanalytics.loader;

import com.salesanalytics.exception.EmptyFileException;
import com.salesanalytics.exception.InvalidDataException;
import com.salesanalytics.exception.MalformedCSVException;
import com.salesanalytics.model.SaleRecord;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the SalesDataLoader class.
 */
@DisplayName("SalesDataLoader Tests")
class SalesDataLoaderTest {

    @TempDir
    Path tempDir;

    private static final String HEADER = "transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount";
    
    private static final String VALID_ROW_1 = "TXN001,2024-01-15,North,Alice Johnson,Electronics,5,299.99,1499.95";
    private static final String VALID_ROW_2 = "TXN002,2024-02-20,South,Bob Smith,Clothing,10,49.99,499.90";
    private static final String VALID_ROW_3 = "TXN003,2024-03-10,East,Carol Davis,Home,3,150.00,450.00";

    /**
     * Creates a temporary CSV file with the given content.
     */
    private Path createTempCSV(String filename, String... lines) throws IOException {
        Path file = tempDir.resolve(filename);
        Files.writeString(file, String.join("\n", lines));
        return file;
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should accept String path")
        void shouldAcceptStringPath() throws IOException {
            Path file = createTempCSV("test.csv", HEADER, VALID_ROW_1);
            
            assertDoesNotThrow(() -> new SalesDataLoader(file.toString()));
        }

        @Test
        @DisplayName("Should accept Path object")
        void shouldAcceptPathObject() throws IOException {
            Path file = createTempCSV("test.csv", HEADER, VALID_ROW_1);
            
            assertDoesNotThrow(() -> new SalesDataLoader(file));
        }

        @Test
        @DisplayName("Should throw exception for null path")
        void shouldRejectNullPath() {
            assertThrows(IllegalArgumentException.class, () -> 
                    new SalesDataLoader((Path) null));
        }

        @Test
        @DisplayName("Should accept failFast parameter")
        void shouldAcceptFailFastParameter() throws IOException {
            Path file = createTempCSV("test.csv", HEADER, VALID_ROW_1);
            
            SalesDataLoader loader = new SalesDataLoader(file, true);
            assertTrue(loader.isFailFast());
            
            SalesDataLoader loader2 = new SalesDataLoader(file, false);
            assertFalse(loader2.isFailFast());
        }
    }

    @Nested
    @DisplayName("Valid CSV Loading")
    class ValidCSVLoading {

        @Test
        @DisplayName("Should load single valid row")
        void shouldLoadSingleValidRow() throws IOException, FileNotFoundException {
            Path file = createTempCSV("single.csv", HEADER, VALID_ROW_1);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(1, result.records().size());
            assertEquals(1, result.totalRows());
            assertEquals(0, result.skippedRows());
            assertFalse(result.hasErrors());
        }

        @Test
        @DisplayName("Should load multiple valid rows")
        void shouldLoadMultipleValidRows() throws IOException, FileNotFoundException {
            Path file = createTempCSV("multiple.csv", HEADER, VALID_ROW_1, VALID_ROW_2, VALID_ROW_3);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(3, result.records().size());
            assertEquals(3, result.totalRows());
            assertEquals(0, result.skippedRows());
            assertEquals(3, result.successfulRows());
        }

        @Test
        @DisplayName("Should parse fields correctly")
        void shouldParseFieldsCorrectly() throws IOException, FileNotFoundException {
            Path file = createTempCSV("fields.csv", HEADER, VALID_ROW_1);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            SaleRecord record = result.records().get(0);
            
            assertAll("Field values",
                    () -> assertEquals("TXN001", record.transactionId()),
                    () -> assertEquals(LocalDate.of(2024, 1, 15), record.date()),
                    () -> assertEquals("North", record.region()),
                    () -> assertEquals("Alice Johnson", record.salesperson()),
                    () -> assertEquals("Electronics", record.productCategory()),
                    () -> assertEquals(5, record.quantity()),
                    () -> assertEquals(299.99, record.unitPrice()),
                    () -> assertEquals(1499.95, record.totalAmount())
            );
        }

        @Test
        @DisplayName("Should skip empty lines in data")
        void shouldSkipEmptyLines() throws IOException, FileNotFoundException {
            Path file = createTempCSV("empty_lines.csv", 
                    HEADER, 
                    VALID_ROW_1, 
                    "",  // Empty line
                    VALID_ROW_2,
                    "   ",  // Whitespace only
                    VALID_ROW_3);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(3, result.records().size());
            assertEquals(3, result.totalRows());  // Empty lines not counted
        }
    }

    @Nested
    @DisplayName("File Not Found")
    class FileNotFoundTests {

        @Test
        @DisplayName("Should throw FileNotFoundException for missing file")
        void shouldThrowFileNotFoundException() {
            SalesDataLoader loader = new SalesDataLoader("nonexistent_file.csv");
            
            FileNotFoundException ex = assertThrows(FileNotFoundException.class, loader::load);
            assertTrue(ex.getMessage().contains("nonexistent_file.csv"));
        }

        @Test
        @DisplayName("Should include absolute path in error message")
        void shouldIncludeAbsolutePathInError() {
            Path missingFile = tempDir.resolve("missing.csv");
            SalesDataLoader loader = new SalesDataLoader(missingFile);
            
            FileNotFoundException ex = assertThrows(FileNotFoundException.class, loader::load);
            assertTrue(ex.getMessage().contains("missing.csv"));
        }
    }

    @Nested
    @DisplayName("Empty File Handling")
    class EmptyFileTests {

        @Test
        @DisplayName("Should throw EmptyFileException for completely empty file")
        void shouldThrowForEmptyFile() throws IOException {
            Path file = createTempCSV("empty.csv", "");
            SalesDataLoader loader = new SalesDataLoader(file);
            
            assertThrows(EmptyFileException.class, loader::load);
        }

        @Test
        @DisplayName("Should throw EmptyFileException for header-only file")
        void shouldThrowForHeaderOnlyFile() throws IOException {
            Path file = createTempCSV("header_only.csv", HEADER);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            EmptyFileException ex = assertThrows(EmptyFileException.class, loader::load);
            assertTrue(ex.hasHeader());
        }
    }

    @Nested
    @DisplayName("Malformed Row Handling (Skip Mode)")
    class MalformedRowSkipMode {

        @Test
        @DisplayName("Should skip rows with wrong column count")
        void shouldSkipWrongColumnCount() throws IOException, FileNotFoundException {
            String badRow = "TXN001,2024-01-15,North,Alice";  // Only 4 columns
            Path file = createTempCSV("wrong_columns.csv", HEADER, VALID_ROW_1, badRow, VALID_ROW_2);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(2, result.records().size());
            assertEquals(3, result.totalRows());
            assertEquals(1, result.skippedRows());
            assertTrue(result.hasErrors());
            assertEquals(1, result.errors().size());
        }

        @Test
        @DisplayName("Should skip rows with too many columns")
        void shouldSkipTooManyColumns() throws IOException, FileNotFoundException {
            String badRow = "TXN001,2024-01-15,North,Alice,Electronics,5,299.99,1499.95,extra";
            Path file = createTempCSV("too_many.csv", HEADER, VALID_ROW_1, badRow);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(1, result.records().size());
            assertEquals(1, result.skippedRows());
        }
    }

    @Nested
    @DisplayName("Invalid Data Handling (Skip Mode)")
    class InvalidDataSkipMode {

        @Test
        @DisplayName("Should skip rows with invalid date format")
        void shouldSkipInvalidDate() throws IOException, FileNotFoundException {
            String badRow = "TXN002,15-01-2024,North,Alice Johnson,Electronics,5,299.99,1499.95";
            Path file = createTempCSV("bad_date.csv", HEADER, VALID_ROW_1, badRow);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(1, result.records().size());
            assertEquals(1, result.skippedRows());
            assertTrue(result.errors().get(0).contains("date") || 
                       result.errors().get(0).contains("Line 3"));
        }

        @Test
        @DisplayName("Should skip rows with non-numeric quantity")
        void shouldSkipNonNumericQuantity() throws IOException, FileNotFoundException {
            String badRow = "TXN002,2024-01-15,North,Alice Johnson,Electronics,abc,299.99,1499.95";
            Path file = createTempCSV("bad_quantity.csv", HEADER, VALID_ROW_1, badRow);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(1, result.records().size());
            assertEquals(1, result.skippedRows());
        }

        @Test
        @DisplayName("Should skip rows with negative quantity")
        void shouldSkipNegativeQuantity() throws IOException, FileNotFoundException {
            String badRow = "TXN002,2024-01-15,North,Alice Johnson,Electronics,-5,299.99,-1499.95";
            Path file = createTempCSV("negative_qty.csv", HEADER, VALID_ROW_1, badRow);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(1, result.records().size());
            assertEquals(1, result.skippedRows());
        }

        @Test
        @DisplayName("Should skip rows with non-numeric price")
        void shouldSkipNonNumericPrice() throws IOException, FileNotFoundException {
            String badRow = "TXN002,2024-01-15,North,Alice Johnson,Electronics,5,invalid,1499.95";
            Path file = createTempCSV("bad_price.csv", HEADER, VALID_ROW_1, badRow);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(1, result.records().size());
            assertEquals(1, result.skippedRows());
        }
    }

    @Nested
    @DisplayName("Fail-Fast Mode")
    class FailFastMode {

        @Test
        @DisplayName("Should throw exception on first malformed row")
        void shouldThrowOnFirstMalformedRow() throws IOException {
            String badRow = "TXN001,2024-01-15,North";  // Too few columns
            Path file = createTempCSV("fail_fast.csv", HEADER, badRow, VALID_ROW_1);
            SalesDataLoader loader = new SalesDataLoader(file, true);
            
            assertThrows(MalformedCSVException.class, loader::load);
        }

        @Test
        @DisplayName("Should throw exception on first invalid data")
        void shouldThrowOnFirstInvalidData() throws IOException {
            String badRow = "TXN001,invalid-date,North,Alice,Electronics,5,299.99,1499.95";
            Path file = createTempCSV("fail_fast_data.csv", HEADER, badRow, VALID_ROW_1);
            SalesDataLoader loader = new SalesDataLoader(file, true);
            
            assertThrows(InvalidDataException.class, loader::load);
        }
    }

    @Nested
    @DisplayName("Mixed Valid and Invalid Rows")
    class MixedRows {

        @Test
        @DisplayName("Should process mixed file correctly")
        void shouldProcessMixedFile() throws IOException, FileNotFoundException {
            Path file = createTempCSV("mixed.csv", 
                    HEADER,
                    VALID_ROW_1,                    // Valid
                    "BAD,row,too,few",              // Malformed
                    VALID_ROW_2,                    // Valid
                    "TXN004,bad-date,N,A,E,1,1,1",  // Invalid date
                    VALID_ROW_3,                    // Valid
                    "TXN005,2024-01-01,N,A,E,x,1,1" // Invalid quantity
            );
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(3, result.records().size());
            assertEquals(6, result.totalRows());
            assertEquals(3, result.skippedRows());
            assertEquals(3, result.errors().size());
        }

        @Test
        @DisplayName("Should collect all error messages")
        void shouldCollectAllErrors() throws IOException, FileNotFoundException {
            Path file = createTempCSV("errors.csv",
                    HEADER,
                    "bad1",                         // Line 2
                    VALID_ROW_1,
                    "bad2,too,short",               // Line 4
                    VALID_ROW_2
            );
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(2, result.errors().size());
            assertTrue(result.errors().stream().anyMatch(e -> e.contains("Line 2")));
            assertTrue(result.errors().stream().anyMatch(e -> e.contains("Line 4")));
        }
    }

    @Nested
    @DisplayName("LoadResult Tests")
    class LoadResultTests {

        @Test
        @DisplayName("hasErrors should return false when no errors")
        void hasErrorsShouldReturnFalseWhenNoErrors() throws IOException, FileNotFoundException {
            Path file = createTempCSV("no_errors.csv", HEADER, VALID_ROW_1);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertFalse(result.hasErrors());
        }

        @Test
        @DisplayName("hasErrors should return true when errors exist")
        void hasErrorsShouldReturnTrueWhenErrors() throws IOException, FileNotFoundException {
            Path file = createTempCSV("has_errors.csv", HEADER, VALID_ROW_1, "bad,row");
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertTrue(result.hasErrors());
        }

        @Test
        @DisplayName("successfulRows should return correct count")
        void successfulRowsShouldReturnCorrectCount() throws IOException, FileNotFoundException {
            Path file = createTempCSV("success.csv", HEADER, VALID_ROW_1, "bad", VALID_ROW_2);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(2, result.successfulRows());
            assertEquals(3, result.totalRows());
            assertEquals(1, result.skippedRows());
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should handle fields with spaces")
        void shouldHandleFieldsWithSpaces() throws IOException, FileNotFoundException {
            String rowWithSpaces = "TXN001, 2024-01-15 , North , Alice Johnson , Electronics , 5 , 299.99 , 1499.95 ";
            Path file = createTempCSV("spaces.csv", HEADER, rowWithSpaces);
            SalesDataLoader loader = new SalesDataLoader(file);
            
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(1, result.records().size());
            assertEquals("TXN001", result.records().get(0).transactionId());
        }

        @Test
        @DisplayName("Should handle large file")
        void shouldHandleLargeFile() throws IOException, FileNotFoundException {
            StringBuilder content = new StringBuilder(HEADER);
            for (int i = 1; i <= 1000; i++) {
                content.append("\n").append(String.format(
                        "TXN%04d,2024-01-15,North,Alice Johnson,Electronics,%d,%.2f,%.2f",
                        i, i, i * 10.0, i * 10.0 * i
                ));
            }
            Path file = tempDir.resolve("large.csv");
            Files.writeString(file, content.toString());
            
            SalesDataLoader loader = new SalesDataLoader(file);
            SalesDataLoader.LoadResult result = loader.load();
            
            assertEquals(1000, result.records().size());
            assertEquals(0, result.skippedRows());
        }
    }
}

