package com.salesanalytics.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the SaleRecord class.
 */
@DisplayName("SaleRecord Tests")
class SaleRecordTest {

    // Test data constants
    private static final String VALID_ID = "TXN001";
    private static final LocalDate VALID_DATE = LocalDate.of(2024, 1, 15);
    private static final String VALID_REGION = "North";
    private static final String VALID_SALESPERSON = "Alice Johnson";
    private static final String VALID_CATEGORY = "Electronics";
    private static final int VALID_QUANTITY = 5;
    private static final double VALID_UNIT_PRICE = 299.99;
    private static final double VALID_TOTAL = 1499.95;

    /**
     * Helper method to create a valid SaleRecord for testing.
     */
    private SaleRecord createValidRecord() {
        return new SaleRecord(
                VALID_ID,
                VALID_DATE,
                VALID_REGION,
                VALID_SALESPERSON,
                VALID_CATEGORY,
                VALID_QUANTITY,
                VALID_UNIT_PRICE,
                VALID_TOTAL
        );
    }

    @Nested
    @DisplayName("Valid Record Creation")
    class ValidRecordCreation {

        @Test
        @DisplayName("Should create record with valid values")
        void shouldCreateRecordWithValidValues() {
            SaleRecord record = createValidRecord();

            assertAll("Valid record fields",
                    () -> assertEquals(VALID_ID, record.transactionId()),
                    () -> assertEquals(VALID_DATE, record.date()),
                    () -> assertEquals(VALID_REGION, record.region()),
                    () -> assertEquals(VALID_SALESPERSON, record.salesperson()),
                    () -> assertEquals(VALID_CATEGORY, record.productCategory()),
                    () -> assertEquals(VALID_QUANTITY, record.quantity()),
                    () -> assertEquals(VALID_UNIT_PRICE, record.unitPrice()),
                    () -> assertEquals(VALID_TOTAL, record.totalAmount())
            );
        }

        @Test
        @DisplayName("Should allow zero unit price")
        void shouldAllowZeroUnitPrice() {
            SaleRecord record = new SaleRecord(
                    VALID_ID, VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                    VALID_CATEGORY, VALID_QUANTITY, 0.0, 0.0
            );

            assertEquals(0.0, record.unitPrice());
            assertEquals(0.0, record.totalAmount());
        }

        @Test
        @DisplayName("Should allow quantity of 1")
        void shouldAllowMinimumQuantity() {
            SaleRecord record = new SaleRecord(
                    VALID_ID, VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                    VALID_CATEGORY, 1, VALID_UNIT_PRICE, VALID_UNIT_PRICE
            );

            assertEquals(1, record.quantity());
        }
    }

    @Nested
    @DisplayName("Validation Failures - Null Values")
    class NullValueValidation {

        @Test
        @DisplayName("Should throw exception for null transaction ID")
        void shouldRejectNullTransactionId() {
            assertThrows(NullPointerException.class, () ->
                    new SaleRecord(null, VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                            VALID_CATEGORY, VALID_QUANTITY, VALID_UNIT_PRICE, VALID_TOTAL)
            );
        }

        @Test
        @DisplayName("Should throw exception for null date")
        void shouldRejectNullDate() {
            assertThrows(NullPointerException.class, () ->
                    new SaleRecord(VALID_ID, null, VALID_REGION, VALID_SALESPERSON,
                            VALID_CATEGORY, VALID_QUANTITY, VALID_UNIT_PRICE, VALID_TOTAL)
            );
        }

        @Test
        @DisplayName("Should throw exception for null region")
        void shouldRejectNullRegion() {
            assertThrows(NullPointerException.class, () ->
                    new SaleRecord(VALID_ID, VALID_DATE, null, VALID_SALESPERSON,
                            VALID_CATEGORY, VALID_QUANTITY, VALID_UNIT_PRICE, VALID_TOTAL)
            );
        }

        @Test
        @DisplayName("Should throw exception for null salesperson")
        void shouldRejectNullSalesperson() {
            assertThrows(NullPointerException.class, () ->
                    new SaleRecord(VALID_ID, VALID_DATE, VALID_REGION, null,
                            VALID_CATEGORY, VALID_QUANTITY, VALID_UNIT_PRICE, VALID_TOTAL)
            );
        }

        @Test
        @DisplayName("Should throw exception for null product category")
        void shouldRejectNullProductCategory() {
            assertThrows(NullPointerException.class, () ->
                    new SaleRecord(VALID_ID, VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                            null, VALID_QUANTITY, VALID_UNIT_PRICE, VALID_TOTAL)
            );
        }
    }

    @Nested
    @DisplayName("Validation Failures - Empty Strings")
    class EmptyStringValidation {

        @Test
        @DisplayName("Should throw exception for empty transaction ID")
        void shouldRejectEmptyTransactionId() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                    new SaleRecord("", VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                            VALID_CATEGORY, VALID_QUANTITY, VALID_UNIT_PRICE, VALID_TOTAL)
            );
            assertTrue(ex.getMessage().contains("Transaction ID"));
        }

        @Test
        @DisplayName("Should throw exception for blank transaction ID")
        void shouldRejectBlankTransactionId() {
            assertThrows(IllegalArgumentException.class, () ->
                    new SaleRecord("   ", VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                            VALID_CATEGORY, VALID_QUANTITY, VALID_UNIT_PRICE, VALID_TOTAL)
            );
        }

        @Test
        @DisplayName("Should throw exception for empty region")
        void shouldRejectEmptyRegion() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                    new SaleRecord(VALID_ID, VALID_DATE, "", VALID_SALESPERSON,
                            VALID_CATEGORY, VALID_QUANTITY, VALID_UNIT_PRICE, VALID_TOTAL)
            );
            assertTrue(ex.getMessage().contains("Region"));
        }

        @Test
        @DisplayName("Should throw exception for empty salesperson")
        void shouldRejectEmptySalesperson() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                    new SaleRecord(VALID_ID, VALID_DATE, VALID_REGION, "",
                            VALID_CATEGORY, VALID_QUANTITY, VALID_UNIT_PRICE, VALID_TOTAL)
            );
            assertTrue(ex.getMessage().contains("Salesperson"));
        }

        @Test
        @DisplayName("Should throw exception for empty product category")
        void shouldRejectEmptyProductCategory() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                    new SaleRecord(VALID_ID, VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                            "", VALID_QUANTITY, VALID_UNIT_PRICE, VALID_TOTAL)
            );
            assertTrue(ex.getMessage().contains("Product category"));
        }
    }

    @Nested
    @DisplayName("Validation Failures - Invalid Numeric Values")
    class NumericValueValidation {

        @Test
        @DisplayName("Should throw exception for zero quantity")
        void shouldRejectZeroQuantity() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                    new SaleRecord(VALID_ID, VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                            VALID_CATEGORY, 0, VALID_UNIT_PRICE, VALID_TOTAL)
            );
            assertTrue(ex.getMessage().contains("Quantity"));
        }

        @Test
        @DisplayName("Should throw exception for negative quantity")
        void shouldRejectNegativeQuantity() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                    new SaleRecord(VALID_ID, VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                            VALID_CATEGORY, -5, VALID_UNIT_PRICE, VALID_TOTAL)
            );
            assertTrue(ex.getMessage().contains("Quantity"));
        }

        @Test
        @DisplayName("Should throw exception for negative unit price")
        void shouldRejectNegativeUnitPrice() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                    new SaleRecord(VALID_ID, VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                            VALID_CATEGORY, VALID_QUANTITY, -10.0, VALID_TOTAL)
            );
            assertTrue(ex.getMessage().contains("Unit price"));
        }

        @Test
        @DisplayName("Should throw exception for negative total amount")
        void shouldRejectNegativeTotalAmount() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                    new SaleRecord(VALID_ID, VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                            VALID_CATEGORY, VALID_QUANTITY, VALID_UNIT_PRICE, -100.0)
            );
            assertTrue(ex.getMessage().contains("Total amount"));
        }
    }

    @Nested
    @DisplayName("fromCSVLine Factory Method")
    class FromCSVLineTests {

        @Test
        @DisplayName("Should parse valid CSV line")
        void shouldParseValidCSVLine() {
            String[] fields = {"TXN001", "2024-01-15", "North", "Alice Johnson",
                    "Electronics", "5", "299.99", "1499.95"};

            SaleRecord record = SaleRecord.fromCSVLine(fields);

            assertAll("Parsed record fields",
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
        @DisplayName("Should handle fields with whitespace")
        void shouldTrimWhitespace() {
            String[] fields = {"  TXN001  ", " 2024-01-15 ", " North ", " Alice Johnson ",
                    " Electronics ", " 5 ", " 299.99 ", " 1499.95 "};

            SaleRecord record = SaleRecord.fromCSVLine(fields);

            assertEquals("TXN001", record.transactionId());
            assertEquals("North", record.region());
        }

        @Test
        @DisplayName("Should throw exception for null fields array")
        void shouldRejectNullFieldsArray() {
            assertThrows(IllegalArgumentException.class, () ->
                    SaleRecord.fromCSVLine(null)
            );
        }

        @Test
        @DisplayName("Should throw exception for wrong number of fields")
        void shouldRejectWrongFieldCount() {
            String[] tooFew = {"TXN001", "2024-01-15", "North"};
            String[] tooMany = {"TXN001", "2024-01-15", "North", "Alice", "Electronics",
                    "5", "299.99", "1499.95", "extra"};

            assertAll("Wrong field counts",
                    () -> assertThrows(IllegalArgumentException.class, () ->
                            SaleRecord.fromCSVLine(tooFew)),
                    () -> assertThrows(IllegalArgumentException.class, () ->
                            SaleRecord.fromCSVLine(tooMany))
            );
        }

        @Test
        @DisplayName("Should throw exception for invalid date format")
        void shouldRejectInvalidDateFormat() {
            String[] fields = {"TXN001", "15-01-2024", "North", "Alice Johnson",
                    "Electronics", "5", "299.99", "1499.95"};

            assertThrows(DateTimeParseException.class, () ->
                    SaleRecord.fromCSVLine(fields)
            );
        }

        @Test
        @DisplayName("Should throw exception for non-numeric quantity")
        void shouldRejectNonNumericQuantity() {
            String[] fields = {"TXN001", "2024-01-15", "North", "Alice Johnson",
                    "Electronics", "abc", "299.99", "1499.95"};

            assertThrows(NumberFormatException.class, () ->
                    SaleRecord.fromCSVLine(fields)
            );
        }

        @Test
        @DisplayName("Should throw exception for non-numeric price")
        void shouldRejectNonNumericPrice() {
            String[] fields = {"TXN001", "2024-01-15", "North", "Alice Johnson",
                    "Electronics", "5", "invalid", "1499.95"};

            assertThrows(NumberFormatException.class, () ->
                    SaleRecord.fromCSVLine(fields)
            );
        }
    }

    @Nested
    @DisplayName("Equals and HashCode")
    class EqualsAndHashCode {

        @Test
        @DisplayName("Equal records should be equal")
        void equalRecordsShouldBeEqual() {
            SaleRecord record1 = createValidRecord();
            SaleRecord record2 = createValidRecord();

            assertEquals(record1, record2);
            assertEquals(record1.hashCode(), record2.hashCode());
        }

        @Test
        @DisplayName("Different records should not be equal")
        void differentRecordsShouldNotBeEqual() {
            SaleRecord record1 = createValidRecord();
            SaleRecord record2 = new SaleRecord(
                    "TXN002", VALID_DATE, VALID_REGION, VALID_SALESPERSON,
                    VALID_CATEGORY, VALID_QUANTITY, VALID_UNIT_PRICE, VALID_TOTAL
            );

            assertNotEquals(record1, record2);
        }

        @Test
        @DisplayName("Record should equal itself")
        void recordShouldEqualItself() {
            SaleRecord record = createValidRecord();

            assertEquals(record, record);
        }

        @Test
        @DisplayName("Record should not equal null")
        void recordShouldNotEqualNull() {
            SaleRecord record = createValidRecord();

            assertNotEquals(null, record);
        }
    }

    @Nested
    @DisplayName("ToString")
    class ToStringTests {

        @Test
        @DisplayName("toString should contain all field values")
        void toStringShouldContainAllFields() {
            SaleRecord record = createValidRecord();
            String str = record.toString();

            assertAll("toString contains fields",
                    () -> assertTrue(str.contains(VALID_ID)),
                    () -> assertTrue(str.contains(VALID_DATE.toString())),
                    () -> assertTrue(str.contains(VALID_REGION)),
                    () -> assertTrue(str.contains(VALID_SALESPERSON)),
                    () -> assertTrue(str.contains(VALID_CATEGORY)),
                    () -> assertTrue(str.contains(String.valueOf(VALID_QUANTITY)))
            );
        }

        @Test
        @DisplayName("toString should be formatted properly")
        void toStringShouldBeFormatted() {
            SaleRecord record = createValidRecord();
            String str = record.toString();

            assertTrue(str.startsWith("SaleRecord["));
            assertTrue(str.endsWith("]"));
        }
    }

    @Nested
    @DisplayName("Immutability")
    class ImmutabilityTests {

        @Test
        @DisplayName("Record fields should be accessible via getters")
        void recordFieldsShouldBeAccessible() {
            SaleRecord record = createValidRecord();

            // Records automatically generate accessor methods
            assertDoesNotThrow(() -> {
                record.transactionId();
                record.date();
                record.region();
                record.salesperson();
                record.productCategory();
                record.quantity();
                record.unitPrice();
                record.totalAmount();
            });
        }
    }
}

