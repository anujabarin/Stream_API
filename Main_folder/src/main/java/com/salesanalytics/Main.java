package com.salesanalytics;

import com.salesanalytics.analyzer.SalesAnalyzer;
import com.salesanalytics.loader.SalesDataLoader;
import com.salesanalytics.model.SaleRecord;
import com.salesanalytics.report.ReportGenerator;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Main entry point for the Sales Analytics Application.
 * 
 * <p>This class demonstrates all features of the application including:</p>
 * <ul>
 *   <li>Loading sales data from CSV files</li>
 *   <li>Performing various analytics using Java Streams API</li>
 *   <li>Filtering and combining predicates</li>
 *   <li>Generating formatted reports</li>
 *   <li>Error handling for malformed data</li>
 *   <li>Exporting reports to files</li>
 * </ul>
 * 
 * @author Anuja
 * @version 1.0
 */
public class Main {
    
    private static final String DATA_FILE = "data/sales_data.csv";
    private static final String ERROR_FILE = "data/sales_data_errors.csv";
    
    /**
     * Runs the demonstration program.
     *
     * <p>Loads sample sales data, performs analytics using {@link java.util.stream.Stream}
     * operations, prints formatted reports, and exports a few artifacts to {@code data/}.</p>
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║           SALES ANALYTICS APPLICATION - DEMONSTRATION              ║");
        System.out.println("║                    Using Java Streams API                          ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝");
        System.out.println();
        
        try {
            // ================================================================
            // SECTION 1: Load Sales Data
            // ================================================================
            printSection("1. LOADING SALES DATA");
            
            SalesDataLoader loader = new SalesDataLoader(DATA_FILE);
            SalesDataLoader.LoadResult loadResult = loader.load();
            
            System.out.printf("File: %s%n", DATA_FILE);
            System.out.printf("Total rows processed: %d%n", loadResult.totalRows());
            System.out.printf("Successfully loaded: %d records%n", loadResult.successfulRows());
            System.out.printf("Skipped (errors): %d rows%n", loadResult.skippedRows());
            
            if (loadResult.hasErrors()) {
                System.out.println("\nErrors encountered:");
                loadResult.errors().forEach(e -> System.out.println("  - " + e));
            }
            
            List<SaleRecord> records = loadResult.records();
            SalesAnalyzer analyzer = new SalesAnalyzer(records);
            ReportGenerator reporter = new ReportGenerator(analyzer);
            
            // ================================================================
            // SECTION 2: Core Analytics - Total Sales by Region
            // ================================================================
            printSection("2. TOTAL SALES BY REGION");
            System.out.println("Using: stream().collect(groupingBy(region, summingDouble(totalAmount)))");
            reporter.printTotalSalesByRegion();
            
            // ================================================================
            // SECTION 3: Average Sale by Category
            // ================================================================
            printSection("3. AVERAGE SALE BY CATEGORY");
            System.out.println("Using: stream().collect(groupingBy(category, averagingDouble(totalAmount)))");
            reporter.printAverageSaleByCategory();
            
            // ================================================================
            // SECTION 4: Top Salespersons
            // ================================================================
            printSection("4. TOP 5 SALESPERSONS");
            System.out.println("Using: groupingBy(), summingDouble(), sorted().reversed(), limit()");
            reporter.printTopSalespersons(5);
            
            // ================================================================
            // SECTION 5: Monthly Sales Trend
            // ================================================================
            printSection("5. MONTHLY SALES TREND");
            System.out.println("Using: groupingBy(YearMonth.from(date)), TreeMap for ordering");
            reporter.printMonthlySalesTrend();
            
            // ================================================================
            // SECTION 6: Date Range Filtering
            // ================================================================
            printSection("6. SALES BY DATE RANGE");
            System.out.println("Using: stream().filter() with date comparisons");
            
            LocalDate startDate = LocalDate.of(2025, 1, 1);
            LocalDate endDate = LocalDate.of(2025, 6, 30);
            List<SaleRecord> dateFiltered = analyzer.getSalesByDateRange(startDate, endDate);
            
            System.out.printf("Date range: %s to %s%n", startDate, endDate);
            System.out.printf("Records found: %d%n", dateFiltered.size());
            
            if (!dateFiltered.isEmpty()) {
                double total = dateFiltered.stream().mapToDouble(SaleRecord::totalAmount).sum();
                System.out.printf("Total sales in range: $%,.2f%n", total);
            }
            
            // ================================================================
            // SECTION 7: Filter by Region
            // ================================================================
            printSection("7. FILTER BY REGION");
            System.out.println("Using: stream().filter(r -> r.region().equalsIgnoreCase(region))");
            
            String targetRegion = "North";
            List<SaleRecord> regionFiltered = analyzer.filterByRegion(targetRegion);
            
            System.out.printf("Region: %s%n", targetRegion);
            System.out.printf("Records: %d%n", regionFiltered.size());
            System.out.printf("Total sales: $%,.2f%n", 
                    regionFiltered.stream().mapToDouble(SaleRecord::totalAmount).sum());
            
            // ================================================================
            // SECTION 8: Filter by Category
            // ================================================================
            printSection("8. FILTER BY CATEGORY");
            System.out.println("Using: stream().filter(r -> r.productCategory().equalsIgnoreCase(category))");
            
            String targetCategory = "Electronics";
            List<SaleRecord> categoryFiltered = analyzer.filterByCategory(targetCategory);
            
            System.out.printf("Category: %s%n", targetCategory);
            System.out.printf("Records: %d%n", categoryFiltered.size());
            System.out.printf("Total sales: $%,.2f%n", 
                    categoryFiltered.stream().mapToDouble(SaleRecord::totalAmount).sum());
            
            // ================================================================
            // SECTION 9: Combined Filters
            // ================================================================
            printSection("9. COMBINED FILTERS");
            System.out.println("Using: filterCombined(predicates...) with Predicate.and()");
            
            Predicate<SaleRecord> isNorth = r -> r.region().equals("North");
            Predicate<SaleRecord> isElectronics = r -> r.productCategory().equals("Electronics");
            Predicate<SaleRecord> highValue = r -> r.totalAmount() >= 500.0;
            
            List<SaleRecord> combined = analyzer.filterCombined(isNorth, isElectronics, highValue);
            
            System.out.println("Filters: North region + Electronics category + Amount >= $500");
            System.out.printf("Records matching all criteria: %d%n", combined.size());
            
            if (!combined.isEmpty()) {
                System.out.println("\nMatching transactions:");
                combined.stream()
                        .limit(5)
                        .forEach(r -> System.out.printf("  %s: %s - %s - $%,.2f%n", 
                                r.transactionId(), r.salesperson(), r.date(), r.totalAmount()));
                if (combined.size() > 5) {
                    System.out.printf("  ... and %d more%n", combined.size() - 5);
                }
            }
            
            // ================================================================
            // SECTION 10: Sales Statistics
            // ================================================================
            printSection("10. SALES STATISTICS");
            System.out.println("Using: collect(Collectors.summarizingDouble(totalAmount))");
            reporter.printSalesStatistics();
            
            // ================================================================
            // SECTION 11: Sales Distribution by Region
            // ================================================================
            printSection("11. SALES DISTRIBUTION BY REGION");
            System.out.println("Using: groupingBy() then calculating percentages");
            reporter.printSalesDistributionByRegion();
            
            // ================================================================
            // SECTION 12: Multi-Dimensional Grouping
            // ================================================================
            printSection("12. MULTI-DIMENSIONAL GROUPING");
            System.out.println("Using: nested Collectors.groupingBy()");
            
            Map<String, Map<String, Double>> regionCategory = analyzer.getSalesByRegionAndCategory();
            
            System.out.println("\nSales by Region → Category:");
            regionCategory.forEach((region, categories) -> {
                System.out.printf("%n  %s:%n", region);
                categories.forEach((category, total) -> 
                        System.out.printf("    %-15s $%,.2f%n", category, total));
            });
            
            // ================================================================
            // SECTION 13: Year-Over-Year Comparison
            // ================================================================
            printSection("13. YEAR-OVER-YEAR COMPARISON");
            System.out.println("Using: groupingBy(year, summingDouble(totalAmount))");
            reporter.printYearOverYearComparison();
            
            // ================================================================
            // SECTION 14: Top Product Categories
            // ================================================================
            printSection("14. TOP PRODUCT CATEGORIES");
            System.out.println("Using: groupingBy(), sorted().reversed(), limit()");
            reporter.printTopProductCategories(5);
            
            // ================================================================
            // SECTION 15: Monthly Sales by Region
            // ================================================================
            printSection("15. MONTHLY SALES BY REGION (Sample)");
            System.out.println("Using: nested groupingBy(YearMonth, Region)");
            
            Map<YearMonth, Map<String, Double>> monthlyByRegion = analyzer.getSalesByMonthAndRegion();
            
            // Show first 3 months
            monthlyByRegion.entrySet().stream()
                    .limit(3)
                    .forEach(entry -> {
                        System.out.printf("%n  %s:%n", entry.getKey());
                        entry.getValue().forEach((region, total) -> 
                                System.out.printf("    %-10s $%,.2f%n", region, total));
                    });
            
            if (monthlyByRegion.size() > 3) {
                System.out.printf("%n  ... and %d more months%n", monthlyByRegion.size() - 3);
            }
            
            // ================================================================
            // SECTION 16: Summary Report
            // ================================================================
            printSection("16. COMPREHENSIVE SUMMARY REPORT");
            System.out.println("Using: Multiple stream operations combined\n");
            reporter.printSummaryReport();
            
            // ================================================================
            // SECTION 17: Error Handling Demonstration
            // ================================================================
            printSection("17. ERROR HANDLING DEMONSTRATION");
            System.out.println("Loading file with intentional errors: " + ERROR_FILE);
            
            try {
                SalesDataLoader errorLoader = new SalesDataLoader(ERROR_FILE);
                SalesDataLoader.LoadResult errorResult = errorLoader.load();
                
                System.out.printf("%nTotal rows: %d%n", errorResult.totalRows());
                System.out.printf("Successful: %d%n", errorResult.successfulRows());
                System.out.printf("Skipped: %d%n", errorResult.skippedRows());
                
                System.out.println("\nErrors captured:");
                errorResult.errors().forEach(e -> 
                        System.out.println("  ✗ " + truncate(e, 80)));
                
                System.out.printf("%nValid records recovered: %d%n", errorResult.records().size());
                
            } catch (FileNotFoundException e) {
                System.out.println("Error file not found: " + e.getMessage());
            }
            
            // ================================================================
            // SECTION 18: Export Reports
            // ================================================================
            printSection("18. EXPORT REPORTS TO FILES");
            
            try {
                reporter.exportSummaryToFile("data/summary_report.txt");
                reporter.exportSalesByRegionToCSV("data/sales_by_region.csv");
                reporter.exportMonthlyTrendToCSV("data/monthly_trend.csv");
                System.out.println("\nExport complete!");
            } catch (IOException e) {
                System.out.println("Export error: " + e.getMessage());
            }
            
            // ================================================================
            // FINAL SUMMARY
            // ================================================================
            printSection("DEMONSTRATION COMPLETE");
            System.out.println("This application demonstrates the following Java Streams operations:");
            System.out.println("  • stream()           - Create stream from collection");
            System.out.println("  • filter()           - Select elements by condition");
            System.out.println("  • map()              - Transform elements");
            System.out.println("  • collect()          - Accumulate to collection");
            System.out.println("  • groupingBy()       - Group elements by classifier");
            System.out.println("  • summingDouble()    - Sum numeric values");
            System.out.println("  • averagingDouble()  - Calculate averages");
            System.out.println("  • summarizingDouble()- Full statistics");
            System.out.println("  • sorted()           - Order elements");
            System.out.println("  • limit()            - Restrict result count");
            System.out.println("  • reduce()           - Combine to single value");
            System.out.println("  • Lambda expressions - Inline function definitions");
            System.out.println("  • Method references  - SaleRecord::totalAmount");
            System.out.println();
            System.out.println("All analytical methods use FUNCTIONAL PROGRAMMING - no for/while loops!");
            System.out.println();
            
        } catch (FileNotFoundException e) {
            System.err.println("Error: Data file not found - " + e.getMessage());
            System.err.println("Please ensure the data files exist in the 'data/' directory.");
            System.err.println("Run SampleDataGenerator to create sample data.");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Prints a section header.
     */
    private static void printSection(String title) {
        System.out.println();
        System.out.println("━".repeat(70));
        System.out.println("  " + title);
        System.out.println("━".repeat(70));
    }
    
    /**
     * Truncates a string to a maximum length.
     */
    private static String truncate(String str, int maxLength) {
        if (str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength - 3) + "...";
    }
}

