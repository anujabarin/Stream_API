package com.salesanalytics.analyzer;

import com.salesanalytics.model.SaleRecord;
import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the SalesAnalyzer class.
 */
@DisplayName("SalesAnalyzer Tests")
class SalesAnalyzerTest {

    private List<SaleRecord> testRecords;
    private SalesAnalyzer analyzer;

    /**
     * Helper method to create a SaleRecord for testing.
     */
    private SaleRecord createRecord(String id, String dateStr, String region, 
                                     String salesperson, String category, 
                                     int qty, double price, double total) {
        return new SaleRecord(id, LocalDate.parse(dateStr), region, salesperson, 
                category, qty, price, total);
    }

    @BeforeEach
    void setUp() {
        // Create diverse test data
        testRecords = Arrays.asList(
                // North region - Electronics and Clothing
                createRecord("TXN001", "2024-01-15", "North", "Alice Johnson", "Electronics", 5, 100.0, 500.0),
                createRecord("TXN002", "2024-01-20", "North", "Alice Johnson", "Clothing", 10, 50.0, 500.0),
                createRecord("TXN003", "2024-02-10", "North", "Bob Smith", "Electronics", 3, 200.0, 600.0),
                
                // South region - Electronics and Home
                createRecord("TXN004", "2024-02-15", "South", "Carol Davis", "Electronics", 2, 300.0, 600.0),
                createRecord("TXN005", "2024-03-01", "South", "Carol Davis", "Home", 5, 80.0, 400.0),
                
                // East region - Clothing
                createRecord("TXN006", "2024-03-15", "East", "David Wilson", "Clothing", 8, 60.0, 480.0),
                createRecord("TXN007", "2024-03-20", "East", "David Wilson", "Clothing", 4, 70.0, 280.0),
                
                // West region - Electronics (high value)
                createRecord("TXN008", "2024-01-25", "West", "Emma Brown", "Electronics", 1, 1000.0, 1000.0),
                createRecord("TXN009", "2024-02-28", "West", "Emma Brown", "Electronics", 2, 500.0, 1000.0),
                
                // 2023 data for year-over-year comparison
                createRecord("TXN010", "2023-06-15", "North", "Alice Johnson", "Electronics", 4, 150.0, 600.0)
        );
        
        analyzer = new SalesAnalyzer(testRecords);
    }

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create analyzer with valid records")
        void shouldCreateAnalyzerWithValidRecords() {
            assertDoesNotThrow(() -> new SalesAnalyzer(testRecords));
            assertEquals(10, analyzer.getRecordCount());
        }

        @Test
        @DisplayName("Should throw exception for null records")
        void shouldRejectNullRecords() {
            assertThrows(IllegalArgumentException.class, () -> new SalesAnalyzer(null));
        }

        @Test
        @DisplayName("Should accept empty list")
        void shouldAcceptEmptyList() {
            SalesAnalyzer emptyAnalyzer = new SalesAnalyzer(Collections.emptyList());
            assertEquals(0, emptyAnalyzer.getRecordCount());
        }

        @Test
        @DisplayName("Should make defensive copy of records")
        void shouldMakeDefensiveCopy() {
            List<SaleRecord> mutableList = new ArrayList<>(testRecords);
            SalesAnalyzer localAnalyzer = new SalesAnalyzer(mutableList);
            
            mutableList.clear();
            
            assertEquals(10, localAnalyzer.getRecordCount()); // Should still have records
        }
    }

    @Nested
    @DisplayName("getTotalSalesByRegion Tests")
    class TotalSalesByRegionTests {

        @Test
        @DisplayName("Should calculate correct totals for multiple regions")
        void shouldCalculateTotalsForMultipleRegions() {
            Map<String, Double> result = analyzer.getTotalSalesByRegion();
            
            assertAll("Region totals",
                    () -> assertEquals(4, result.size()),
                    () -> assertEquals(2200.0, result.get("North"), 0.01),  // 500+500+600+600
                    () -> assertEquals(1000.0, result.get("South"), 0.01),  // 600+400
                    () -> assertEquals(760.0, result.get("East"), 0.01),    // 480+280
                    () -> assertEquals(2000.0, result.get("West"), 0.01)    // 1000+1000
            );
        }

        @Test
        @DisplayName("Should handle single region")
        void shouldHandleSingleRegion() {
            List<SaleRecord> singleRegion = List.of(
                    createRecord("T1", "2024-01-01", "North", "A", "E", 1, 100, 100),
                    createRecord("T2", "2024-01-02", "North", "B", "E", 1, 200, 200)
            );
            SalesAnalyzer singleAnalyzer = new SalesAnalyzer(singleRegion);
            
            Map<String, Double> result = singleAnalyzer.getTotalSalesByRegion();
            
            assertEquals(1, result.size());
            assertEquals(300.0, result.get("North"), 0.01);
        }

        @Test
        @DisplayName("Should return empty map for empty records")
        void shouldReturnEmptyMapForEmptyRecords() {
            SalesAnalyzer emptyAnalyzer = new SalesAnalyzer(Collections.emptyList());
            
            assertTrue(emptyAnalyzer.getTotalSalesByRegion().isEmpty());
        }
    }

    @Nested
    @DisplayName("getAverageSaleByCategory Tests")
    class AverageSaleByCategoryTests {

        @Test
        @DisplayName("Should calculate correct averages for categories")
        void shouldCalculateAveragesForCategories() {
            Map<String, Double> result = analyzer.getAverageSaleByCategory();
            
            // Electronics: (500+600+600+1000+1000+600)/6 = 716.67
            // Clothing: (500+480+280)/3 = 420
            // Home: 400/1 = 400
            assertAll("Category averages",
                    () -> assertEquals(3, result.size()),
                    () -> assertEquals(716.67, result.get("Electronics"), 0.01),
                    () -> assertEquals(420.0, result.get("Clothing"), 0.01),
                    () -> assertEquals(400.0, result.get("Home"), 0.01)
            );
        }

        @Test
        @DisplayName("Should handle single record per category")
        void shouldHandleSingleRecordPerCategory() {
            List<SaleRecord> singleRecords = List.of(
                    createRecord("T1", "2024-01-01", "N", "A", "Cat1", 1, 100, 100),
                    createRecord("T2", "2024-01-02", "N", "A", "Cat2", 1, 200, 200)
            );
            SalesAnalyzer singleAnalyzer = new SalesAnalyzer(singleRecords);
            
            Map<String, Double> result = singleAnalyzer.getAverageSaleByCategory();
            
            assertEquals(100.0, result.get("Cat1"), 0.01);
            assertEquals(200.0, result.get("Cat2"), 0.01);
        }
    }

    @Nested
    @DisplayName("getTopSalespersons Tests")
    class TopSalespersonsTests {

        @Test
        @DisplayName("Should return top N salespersons sorted by total sales")
        void shouldReturnTopNSortedByTotalSales() {
            List<Map.Entry<String, Double>> result = analyzer.getTopSalespersons(3);
            
            assertEquals(3, result.size());
            
            // Verify order: Emma (2000) > Alice (1600) > Carol (1000)
            assertEquals("Emma Brown", result.get(0).getKey());
            assertEquals(2000.0, result.get(0).getValue(), 0.01);
            
            assertEquals("Alice Johnson", result.get(1).getKey());
            assertEquals(1600.0, result.get(1).getValue(), 0.01);
            
            assertEquals("Carol Davis", result.get(2).getKey());
            assertEquals(1000.0, result.get(2).getValue(), 0.01);
        }

        @Test
        @DisplayName("Should handle n greater than total salespersons")
        void shouldHandleNGreaterThanTotal() {
            List<Map.Entry<String, Double>> result = analyzer.getTopSalespersons(100);
            
            assertEquals(5, result.size()); // Only 5 unique salespersons
        }

        @Test
        @DisplayName("Should throw exception for n less than 1")
        void shouldRejectInvalidN() {
            assertAll("Invalid n values",
                    () -> assertThrows(IllegalArgumentException.class, () -> analyzer.getTopSalespersons(0)),
                    () -> assertThrows(IllegalArgumentException.class, () -> analyzer.getTopSalespersons(-1))
            );
        }

        @Test
        @DisplayName("Should return single salesperson when n=1")
        void shouldReturnSingleSalesperson() {
            List<Map.Entry<String, Double>> result = analyzer.getTopSalespersons(1);
            
            assertEquals(1, result.size());
            assertEquals("Emma Brown", result.get(0).getKey());
        }
    }

    @Nested
    @DisplayName("getMonthlySalesTrend Tests")
    class MonthlySalesTrendTests {

        @Test
        @DisplayName("Should group sales by month in chronological order")
        void shouldGroupByMonthChronologically() {
            Map<YearMonth, Double> result = analyzer.getMonthlySalesTrend();
            
            // Convert to list to verify order
            List<YearMonth> months = new ArrayList<>(result.keySet());
            
            assertAll("Monthly trend",
                    () -> assertEquals(4, result.size()),
                    () -> assertEquals(YearMonth.of(2023, 6), months.get(0)),  // First month
                    () -> assertEquals(YearMonth.of(2024, 3), months.get(3)),  // Last month
                    () -> assertEquals(600.0, result.get(YearMonth.of(2023, 6)), 0.01),
                    () -> assertEquals(2000.0, result.get(YearMonth.of(2024, 1)), 0.01)  // Jan 2024
            );
        }

        @Test
        @DisplayName("Should sum multiple transactions in same month")
        void shouldSumMultipleTransactionsInMonth() {
            Map<YearMonth, Double> result = analyzer.getMonthlySalesTrend();
            
            // January 2024: 500 + 500 + 1000 = 2000
            assertEquals(2000.0, result.get(YearMonth.of(2024, 1)), 0.01);
            
            // February 2024: 600 + 600 + 1000 = 2200
            assertEquals(2200.0, result.get(YearMonth.of(2024, 2)), 0.01);
        }
    }

    @Nested
    @DisplayName("getSalesByDateRange Tests")
    class SalesByDateRangeTests {

        @Test
        @DisplayName("Should filter records within date range (inclusive)")
        void shouldFilterWithinDateRangeInclusive() {
            LocalDate start = LocalDate.of(2024, 2, 1);
            LocalDate end = LocalDate.of(2024, 2, 28);
            
            List<SaleRecord> result = analyzer.getSalesByDateRange(start, end);
            
            assertEquals(3, result.size());
            assertTrue(result.stream().allMatch(r -> 
                    !r.date().isBefore(start) && !r.date().isAfter(end)));
        }

        @Test
        @DisplayName("Should include boundary dates")
        void shouldIncludeBoundaryDates() {
            LocalDate start = LocalDate.of(2024, 1, 15);
            LocalDate end = LocalDate.of(2024, 1, 15);
            
            List<SaleRecord> result = analyzer.getSalesByDateRange(start, end);
            
            assertEquals(1, result.size());
            assertEquals("TXN001", result.get(0).transactionId());
        }

        @Test
        @DisplayName("Should handle null start date (no lower bound)")
        void shouldHandleNullStartDate() {
            List<SaleRecord> result = analyzer.getSalesByDateRange(null, LocalDate.of(2024, 1, 31));
            
            // All records before or on Jan 31, 2024: TXN001, TXN002, TXN008, TXN010
            assertEquals(4, result.size());
        }

        @Test
        @DisplayName("Should handle null end date (no upper bound)")
        void shouldHandleNullEndDate() {
            List<SaleRecord> result = analyzer.getSalesByDateRange(LocalDate.of(2024, 3, 1), null);
            
            // All records on or after Mar 1, 2024: TXN005, TXN006, TXN007
            assertEquals(3, result.size());
        }

        @Test
        @DisplayName("Should return all records when both dates are null")
        void shouldReturnAllWhenBothDatesNull() {
            List<SaleRecord> result = analyzer.getSalesByDateRange(null, null);
            
            assertEquals(10, result.size());
        }

        @Test
        @DisplayName("Should return empty list when no matches")
        void shouldReturnEmptyWhenNoMatches() {
            List<SaleRecord> result = analyzer.getSalesByDateRange(
                    LocalDate.of(2025, 1, 1), 
                    LocalDate.of(2025, 12, 31)
            );
            
            assertTrue(result.isEmpty());
        }

        @Test
        @DisplayName("Should throw exception when start is after end")
        void shouldRejectInvalidDateRange() {
            assertThrows(IllegalArgumentException.class, () ->
                    analyzer.getSalesByDateRange(
                            LocalDate.of(2024, 3, 1), 
                            LocalDate.of(2024, 1, 1)
                    )
            );
        }
    }

    @Nested
    @DisplayName("Filter Methods Tests")
    class FilterMethodsTests {

        @Test
        @DisplayName("filterByRegion should filter correctly")
        void filterByRegionShouldWork() {
            List<SaleRecord> result = analyzer.filterByRegion("North");
            
            assertEquals(4, result.size());  // Including 2023 record
            assertTrue(result.stream().allMatch(r -> r.region().equalsIgnoreCase("North")));
        }

        @Test
        @DisplayName("filterByRegion should be case insensitive")
        void filterByRegionCaseInsensitive() {
            assertEquals(4, analyzer.filterByRegion("north").size());
            assertEquals(4, analyzer.filterByRegion("NORTH").size());
        }

        @Test
        @DisplayName("filterByCategory should filter correctly")
        void filterByCategoryShouldWork() {
            List<SaleRecord> result = analyzer.filterByCategory("Electronics");
            
            assertEquals(6, result.size());
            assertTrue(result.stream().allMatch(r -> r.productCategory().equalsIgnoreCase("Electronics")));
        }

        @Test
        @DisplayName("filterBySalesperson should filter correctly")
        void filterBySalespersonShouldWork() {
            List<SaleRecord> result = analyzer.filterBySalesperson("Alice Johnson");
            
            assertEquals(3, result.size());
            assertTrue(result.stream().allMatch(r -> r.salesperson().equalsIgnoreCase("Alice Johnson")));
        }

        @Test
        @DisplayName("filterByMinAmount should filter correctly")
        void filterByMinAmountShouldWork() {
            List<SaleRecord> result = analyzer.filterByMinAmount(600.0);
            
            assertEquals(5, result.size());
            assertTrue(result.stream().allMatch(r -> r.totalAmount() >= 600.0));
        }

        @Test
        @DisplayName("filterCombined should apply all predicates")
        void filterCombinedShouldApplyAllPredicates() {
            Predicate<SaleRecord> regionPredicate = r -> r.region().equals("North");
            Predicate<SaleRecord> categoryPredicate = r -> r.productCategory().equals("Electronics");
            
            List<SaleRecord> result = analyzer.filterCombined(regionPredicate, categoryPredicate);
            
            assertEquals(3, result.size());  // TXN001, TXN003, TXN010
            assertTrue(result.stream().allMatch(r -> 
                    r.region().equals("North") && r.productCategory().equals("Electronics")));
        }

        @Test
        @DisplayName("filterCombined with no predicates should return all records")
        void filterCombinedNoPredicates() {
            List<SaleRecord> result = analyzer.filterCombined();
            
            assertEquals(10, result.size());
        }

        @Test
        @DisplayName("Filter should return empty list when no matches")
        void filterNoMatches() {
            List<SaleRecord> result = analyzer.filterByRegion("NonExistent");
            
            assertTrue(result.isEmpty());
        }
    }

    @Nested
    @DisplayName("Statistics Methods Tests")
    class StatisticsMethodsTests {

        @Test
        @DisplayName("getSalesStatistics should return correct values")
        void getSalesStatisticsShouldWork() {
            DoubleSummaryStatistics stats = analyzer.getSalesStatistics();
            
            assertAll("Sales statistics",
                    () -> assertEquals(10, stats.getCount()),
                    () -> assertEquals(5960.0, stats.getSum(), 0.01),
                    () -> assertEquals(280.0, stats.getMin(), 0.01),
                    () -> assertEquals(1000.0, stats.getMax(), 0.01),
                    () -> assertEquals(596.0, stats.getAverage(), 0.01)
            );
        }

        @Test
        @DisplayName("getQuantityStatistics should return correct values")
        void getQuantityStatisticsShouldWork() {
            IntSummaryStatistics stats = analyzer.getQuantityStatistics();
            
            assertAll("Quantity statistics",
                    () -> assertEquals(10, stats.getCount()),
                    () -> assertEquals(44, stats.getSum()),  // Sum of all quantities
                    () -> assertEquals(1, stats.getMin()),
                    () -> assertEquals(10, stats.getMax())
            );
        }

        @Test
        @DisplayName("getSalesDistributionByRegion should calculate percentages")
        void getSalesDistributionShouldWork() {
            Map<String, Double> distribution = analyzer.getSalesDistributionByRegion();
            
            // Total: 5960
            // North: 2200 = 36.91%
            // South: 1000 = 16.78%
            // East: 760 = 12.75%
            // West: 2000 = 33.56%
            
            assertAll("Distribution percentages",
                    () -> assertEquals(4, distribution.size()),
                    () -> assertEquals(36.91, distribution.get("North"), 0.1),
                    () -> assertEquals(16.78, distribution.get("South"), 0.1),
                    () -> assertEquals(12.75, distribution.get("East"), 0.1),
                    () -> assertEquals(33.56, distribution.get("West"), 0.1)
            );
            
            // Sum should be 100%
            double totalPercent = distribution.values().stream().mapToDouble(Double::doubleValue).sum();
            assertEquals(100.0, totalPercent, 0.01);
        }

        @Test
        @DisplayName("getSalesDistributionByRegion should return empty for no records")
        void getSalesDistributionEmptyRecords() {
            SalesAnalyzer emptyAnalyzer = new SalesAnalyzer(Collections.emptyList());
            
            assertTrue(emptyAnalyzer.getSalesDistributionByRegion().isEmpty());
        }
    }

    @Nested
    @DisplayName("Multi-Dimensional Grouping Tests")
    class MultiDimensionalGroupingTests {

        @Test
        @DisplayName("getSalesByRegionAndCategory should create nested map")
        void getSalesByRegionAndCategoryShouldWork() {
            Map<String, Map<String, Double>> result = analyzer.getSalesByRegionAndCategory();
            
            assertAll("Nested grouping",
                    () -> assertEquals(4, result.size()),
                    () -> assertTrue(result.containsKey("North")),
                    () -> assertEquals(1700.0, result.get("North").get("Electronics"), 0.01),  // 500+600+600
                    () -> assertEquals(500.0, result.get("North").get("Clothing"), 0.01),
                    () -> assertEquals(760.0, result.get("East").get("Clothing"), 0.01)
            );
        }

        @Test
        @DisplayName("getSalesByMonthAndRegion should create nested map sorted by month")
        void getSalesByMonthAndRegionShouldWork() {
            Map<YearMonth, Map<String, Double>> result = analyzer.getSalesByMonthAndRegion();
            
            // January 2024
            Map<String, Double> jan2024 = result.get(YearMonth.of(2024, 1));
            assertNotNull(jan2024);
            assertEquals(1000.0, jan2024.get("North"), 0.01);  // 500+500
            assertEquals(1000.0, jan2024.get("West"), 0.01);   // 1000
            
            // Verify chronological order
            List<YearMonth> months = new ArrayList<>(result.keySet());
            assertEquals(YearMonth.of(2023, 6), months.get(0));
        }

        @Test
        @DisplayName("getYearOverYearComparison should group by year")
        void getYearOverYearComparisonShouldWork() {
            Map<Integer, Double> result = analyzer.getYearOverYearComparison();
            
            assertAll("Year comparison",
                    () -> assertEquals(2, result.size()),
                    () -> assertEquals(600.0, result.get(2023), 0.01),
                    () -> assertEquals(5360.0, result.get(2024), 0.01)
            );
        }

        @Test
        @DisplayName("getTopProductCategories should return top N sorted")
        void getTopProductCategoriesShouldWork() {
            List<Map.Entry<String, Double>> result = analyzer.getTopProductCategories(2);
            
            assertEquals(2, result.size());
            assertEquals("Electronics", result.get(0).getKey());
            assertEquals(4300.0, result.get(0).getValue(), 0.01);
            assertEquals("Clothing", result.get(1).getKey());
        }
    }

    @Nested
    @DisplayName("generateSummaryReport Tests")
    class GenerateSummaryReportTests {

        @Test
        @DisplayName("Should generate non-empty report")
        void shouldGenerateNonEmptyReport() {
            String report = analyzer.generateSummaryReport();
            
            assertNotNull(report);
            assertFalse(report.isEmpty());
        }

        @Test
        @DisplayName("Report should contain key information")
        void reportShouldContainKeyInfo() {
            String report = analyzer.generateSummaryReport();
            
            assertAll("Report content",
                    () -> assertTrue(report.contains("SALES SUMMARY REPORT")),
                    () -> assertTrue(report.contains("Total Transactions")),
                    () -> assertTrue(report.contains("Total Revenue")),
                    () -> assertTrue(report.contains("Average Sale")),
                    () -> assertTrue(report.contains("Top Region")),
                    () -> assertTrue(report.contains("Top Category")),
                    () -> assertTrue(report.contains("Top Salesperson"))
            );
        }

        @Test
        @DisplayName("Should handle empty records gracefully")
        void shouldHandleEmptyRecords() {
            SalesAnalyzer emptyAnalyzer = new SalesAnalyzer(Collections.emptyList());
            
            String report = emptyAnalyzer.generateSummaryReport();
            
            assertTrue(report.contains("No sales data available"));
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Should handle single record")
        void shouldHandleSingleRecord() {
            List<SaleRecord> single = List.of(
                    createRecord("T1", "2024-01-01", "North", "Alice", "Electronics", 1, 100, 100)
            );
            SalesAnalyzer singleAnalyzer = new SalesAnalyzer(single);
            
            assertAll("Single record handling",
                    () -> assertEquals(1, singleAnalyzer.getTotalSalesByRegion().size()),
                    () -> assertEquals(100.0, singleAnalyzer.getTotalSalesByRegion().get("North")),
                    () -> assertEquals(1, singleAnalyzer.getTopSalespersons(5).size()),
                    () -> assertEquals(1, singleAnalyzer.getMonthlySalesTrend().size())
            );
        }

        @Test
        @DisplayName("Should handle records with same values")
        void shouldHandleDuplicateValues() {
            List<SaleRecord> duplicates = List.of(
                    createRecord("T1", "2024-01-01", "North", "Alice", "E", 1, 100, 100),
                    createRecord("T2", "2024-01-01", "North", "Alice", "E", 1, 100, 100),
                    createRecord("T3", "2024-01-01", "North", "Alice", "E", 1, 100, 100)
            );
            SalesAnalyzer dupAnalyzer = new SalesAnalyzer(duplicates);
            
            assertEquals(300.0, dupAnalyzer.getTotalSalesByRegion().get("North"), 0.01);
            assertEquals(100.0, dupAnalyzer.getAverageSaleByCategory().get("E"), 0.01);
        }
    }
}

