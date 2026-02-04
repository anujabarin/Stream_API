package com.salesanalytics.analyzer;

import com.salesanalytics.model.SaleRecord;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Analyzes sales data using Java Streams API.
 * 
 * <p>This class provides various analytical methods for processing sales records,
 * including aggregations, groupings, filtering, and statistical analysis.
 * All methods use functional programming with Java Streams - no imperative loops.</p>
 * 
 * <p>Example usage:</p>
 * <pre>
 * List&lt;SaleRecord&gt; records = loader.load().records();
 * SalesAnalyzer analyzer = new SalesAnalyzer(records);
 * Map&lt;String, Double&gt; byRegion = analyzer.getTotalSalesByRegion();
 * </pre>
 *
 * @author Anuja
 */
public class SalesAnalyzer {
    
    private final List<SaleRecord> records;
    
    /**
     * Constructs a SalesAnalyzer with the given sales records.
     * 
     * @param records List of SaleRecord objects to analyze
     * @throws IllegalArgumentException if records is null
     */
    public SalesAnalyzer(List<SaleRecord> records) {
        if (records == null) {
            throw new IllegalArgumentException("Records list cannot be null");
        }
        this.records = new ArrayList<>(records); // Defensive copy
    }
    
    /**
     * Returns the number of records being analyzed.
     * 
     * @return The count of sales records
     */
    public int getRecordCount() {
        return records.size();
    }
    
    /**
     * Returns an unmodifiable view of the records.
     * 
     * @return Unmodifiable list of sales records
     */
    public List<SaleRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }
    
    // ========================================================================
    // CORE ANALYTICS METHODS (Task 5.0)
    // ========================================================================
    
    /**
     * Calculates total sales amount grouped by region.
     * 
     * <p>Uses: stream(), collect(), Collectors.groupingBy(), Collectors.summingDouble()</p>
     * 
     * @return Map of region name to total sales amount
     */
    public Map<String, Double> getTotalSalesByRegion() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::region,
                        Collectors.summingDouble(SaleRecord::totalAmount)
                ));
    }
    
    /**
     * Calculates average sale amount grouped by product category.
     * 
     * <p>Uses: stream(), collect(), Collectors.groupingBy(), Collectors.averagingDouble()</p>
     * 
     * @return Map of category name to average sale amount
     */
    public Map<String, Double> getAverageSaleByCategory() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::productCategory,
                        Collectors.averagingDouble(SaleRecord::totalAmount)
                ));
    }
    
    /**
     * Identifies the top N salespersons by total sales amount.
     * 
     * <p>Uses: stream(), collect(), Collectors.groupingBy(), Collectors.summingDouble(),
     * sorted(), limit()</p>
     * 
     * @param n Number of top salespersons to return
     * @return List of map entries (salesperson name -> total sales), sorted descending
     * @throws IllegalArgumentException if n is less than 1
     */
    public List<Map.Entry<String, Double>> getTopSalespersons(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("n must be at least 1, got: " + n);
        }
        
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::salesperson,
                        Collectors.summingDouble(SaleRecord::totalAmount)
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .collect(Collectors.toList());
    }
    
    /**
     * Calculates monthly sales trend (total sales per month).
     * 
     * <p>Uses: stream(), collect(), Collectors.groupingBy(), Collectors.summingDouble(),
     * TreeMap for chronological ordering</p>
     * 
     * @return Map of YearMonth to total sales amount, sorted chronologically
     */
    public Map<YearMonth, Double> getMonthlySalesTrend() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        record -> YearMonth.from(record.date()),
                        TreeMap::new,  // TreeMap for natural chronological ordering
                        Collectors.summingDouble(SaleRecord::totalAmount)
                ));
    }
    
    /**
     * Filters sales records by date range (inclusive).
     * 
     * <p>Uses: stream(), filter(), collect()</p>
     * 
     * @param startDate Start date (inclusive), null means no lower bound
     * @param endDate End date (inclusive), null means no upper bound
     * @return List of SaleRecord within the date range
     * @throws IllegalArgumentException if startDate is after endDate
     */
    public List<SaleRecord> getSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        // Validate date range
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    String.format("Start date (%s) must not be after end date (%s)", startDate, endDate)
            );
        }
        
        return records.stream()
                .filter(record -> {
                    LocalDate date = record.date();
                    boolean afterStart = (startDate == null) || !date.isBefore(startDate);
                    boolean beforeEnd = (endDate == null) || !date.isAfter(endDate);
                    return afterStart && beforeEnd;
                })
                .collect(Collectors.toList());
    }
    
    // ========================================================================
    // FILTER METHODS (Task 6.0)
    // ========================================================================
    
    /**
     * Filters records by region.
     * 
     * <p>Uses: stream(), filter(), collect()</p>
     * 
     * @param region The region to filter by
     * @return List of SaleRecord from the specified region
     */
    public List<SaleRecord> filterByRegion(String region) {
        return records.stream()
                .filter(record -> record.region().equalsIgnoreCase(region))
                .collect(Collectors.toList());
    }
    
    /**
     * Filters records by product category.
     * 
     * <p>Uses: stream(), filter(), collect()</p>
     * 
     * @param category The product category to filter by
     * @return List of SaleRecord from the specified category
     */
    public List<SaleRecord> filterByCategory(String category) {
        return records.stream()
                .filter(record -> record.productCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }
    
    /**
     * Filters records by salesperson name.
     * 
     * <p>Uses: stream(), filter(), collect()</p>
     * 
     * @param name The salesperson name to filter by
     * @return List of SaleRecord from the specified salesperson
     */
    public List<SaleRecord> filterBySalesperson(String name) {
        return records.stream()
                .filter(record -> record.salesperson().equalsIgnoreCase(name))
                .collect(Collectors.toList());
    }
    
    /**
     * Filters records by minimum total amount.
     * 
     * <p>Uses: stream(), filter(), collect()</p>
     * 
     * @param minAmount The minimum total amount (inclusive)
     * @return List of SaleRecord with totalAmount >= minAmount
     */
    public List<SaleRecord> filterByMinAmount(double minAmount) {
        return records.stream()
                .filter(record -> record.totalAmount() >= minAmount)
                .collect(Collectors.toList());
    }
    
    /**
     * Applies multiple filter predicates combined with AND logic.
     * 
     * <p>Uses: stream(), filter(), Predicate.and(), collect()</p>
     * 
     * @param predicates Variable number of predicates to combine
     * @return List of SaleRecord matching all predicates
     */
    @SafeVarargs
    public final List<SaleRecord> filterCombined(Predicate<SaleRecord>... predicates) {
        if (predicates == null || predicates.length == 0) {
            return new ArrayList<>(records);
        }
        
        // Combine all predicates with AND logic
        Predicate<SaleRecord> combined = Arrays.stream(predicates)
                .reduce(Predicate::and)
                .orElse(record -> true);
        
        return records.stream()
                .filter(combined)
                .collect(Collectors.toList());
    }
    
    // ========================================================================
    // STATISTICS METHODS (Task 7.0)
    // ========================================================================
    
    /**
     * Returns statistical summary of sales amounts.
     * 
     * <p>Uses: stream(), collect(), Collectors.summarizingDouble()</p>
     * 
     * @return DoubleSummaryStatistics with count, sum, min, max, average
     */
    public DoubleSummaryStatistics getSalesStatistics() {
        return records.stream()
                .collect(Collectors.summarizingDouble(SaleRecord::totalAmount));
    }
    
    /**
     * Returns statistical summary of quantities sold.
     * 
     * <p>Uses: stream(), collect(), Collectors.summarizingInt()</p>
     * 
     * @return IntSummaryStatistics with count, sum, min, max, average
     */
    public IntSummaryStatistics getQuantityStatistics() {
        return records.stream()
                .collect(Collectors.summarizingInt(SaleRecord::quantity));
    }
    
    /**
     * Calculates percentage distribution of sales by region.
     * 
     * <p>Uses: stream(), collect(), Collectors.groupingBy(), Collectors.summingDouble(), map()</p>
     * 
     * @return Map of region to percentage of total sales (0-100)
     */
    public Map<String, Double> getSalesDistributionByRegion() {
        double totalSales = records.stream()
                .mapToDouble(SaleRecord::totalAmount)
                .sum();
        
        if (totalSales == 0) {
            return Collections.emptyMap();
        }
        
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::region,
                        Collectors.summingDouble(SaleRecord::totalAmount)
                ))
                .entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> (entry.getValue() / totalSales) * 100.0
                ));
    }
    
    // ========================================================================
    // MULTI-DIMENSIONAL GROUPING (Task 7.0)
    // ========================================================================
    
    /**
     * Groups sales by region, then by category within each region.
     * 
     * <p>Uses: stream(), collect(), nested Collectors.groupingBy()</p>
     * 
     * @return Nested map: Region -> (Category -> Total Sales)
     */
    public Map<String, Map<String, Double>> getSalesByRegionAndCategory() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::region,
                        Collectors.groupingBy(
                                SaleRecord::productCategory,
                                Collectors.summingDouble(SaleRecord::totalAmount)
                        )
                ));
    }
    
    /**
     * Groups sales by month, then by region within each month.
     * 
     * <p>Uses: stream(), collect(), nested Collectors.groupingBy(), TreeMap</p>
     * 
     * @return Nested map: YearMonth -> (Region -> Total Sales), sorted chronologically
     */
    public Map<YearMonth, Map<String, Double>> getSalesByMonthAndRegion() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        record -> YearMonth.from(record.date()),
                        TreeMap::new,
                        Collectors.groupingBy(
                                SaleRecord::region,
                                Collectors.summingDouble(SaleRecord::totalAmount)
                        )
                ));
    }
    
    /**
     * Compares total sales by year.
     * 
     * <p>Uses: stream(), collect(), Collectors.groupingBy(), Collectors.summingDouble()</p>
     * 
     * @return Map of year to total sales amount, sorted by year
     */
    public Map<Integer, Double> getYearOverYearComparison() {
        return records.stream()
                .collect(Collectors.groupingBy(
                        record -> record.date().getYear(),
                        TreeMap::new,
                        Collectors.summingDouble(SaleRecord::totalAmount)
                ));
    }
    
    /**
     * Identifies top N product categories by total sales.
     * 
     * <p>Uses: stream(), collect(), Collectors.groupingBy(), sorted(), limit()</p>
     * 
     * @param n Number of top categories to return
     * @return List of map entries (category -> total sales), sorted descending
     */
    public List<Map.Entry<String, Double>> getTopProductCategories(int n) {
        if (n < 1) {
            throw new IllegalArgumentException("n must be at least 1, got: " + n);
        }
        
        return records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::productCategory,
                        Collectors.summingDouble(SaleRecord::totalAmount)
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .collect(Collectors.toList());
    }
    
    // ========================================================================
    // SUMMARY REPORT (Task 6.0)
    // ========================================================================
    
    /**
     * Generates a comprehensive summary report of all sales data.
     * 
     * <p>Uses: multiple stream operations including summarizingDouble(), max(), min()</p>
     * 
     * @return Formatted multi-line summary report string
     */
    public String generateSummaryReport() {
        if (records.isEmpty()) {
            return "No sales data available for report.";
        }
        
        DoubleSummaryStatistics stats = getSalesStatistics();
        
        // Find date range
        LocalDate minDate = records.stream()
                .map(SaleRecord::date)
                .min(LocalDate::compareTo)
                .orElse(null);
        
        LocalDate maxDate = records.stream()
                .map(SaleRecord::date)
                .max(LocalDate::compareTo)
                .orElse(null);
        
        // Find top performers
        Map.Entry<String, Double> topRegion = getTotalSalesByRegion().entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
        
        Map.Entry<String, Double> topCategory = records.stream()
                .collect(Collectors.groupingBy(
                        SaleRecord::productCategory,
                        Collectors.summingDouble(SaleRecord::totalAmount)
                ))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null);
        
        List<Map.Entry<String, Double>> topSalespersons = getTopSalespersons(1);
        Map.Entry<String, Double> topSalesperson = topSalespersons.isEmpty() ? null : topSalespersons.get(0);
        
        // Build report
        StringBuilder report = new StringBuilder();
        report.append("═".repeat(60)).append("\n");
        report.append("                 SALES SUMMARY REPORT\n");
        report.append("═".repeat(60)).append("\n\n");
        
        report.append("OVERVIEW\n");
        report.append("─".repeat(60)).append("\n");
        report.append(String.format("Total Transactions:     %,d%n", (long) stats.getCount()));
        report.append(String.format("Total Revenue:          $%,.2f%n", stats.getSum()));
        report.append(String.format("Average Sale:           $%,.2f%n", stats.getAverage()));
        report.append(String.format("Minimum Sale:           $%,.2f%n", stats.getMin()));
        report.append(String.format("Maximum Sale:           $%,.2f%n", stats.getMax()));
        report.append(String.format("Date Range:             %s to %s%n", minDate, maxDate));
        report.append("\n");
        
        report.append("TOP PERFORMERS\n");
        report.append("─".repeat(60)).append("\n");
        if (topRegion != null) {
            report.append(String.format("Top Region:             %s ($%,.2f)%n", 
                    topRegion.getKey(), topRegion.getValue()));
        }
        if (topCategory != null) {
            report.append(String.format("Top Category:           %s ($%,.2f)%n", 
                    topCategory.getKey(), topCategory.getValue()));
        }
        if (topSalesperson != null) {
            report.append(String.format("Top Salesperson:        %s ($%,.2f)%n", 
                    topSalesperson.getKey(), topSalesperson.getValue()));
        }
        report.append("\n");
        
        report.append("═".repeat(60)).append("\n");
        
        return report.toString();
    }
}

