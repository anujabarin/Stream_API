package com.salesanalytics.report;

import com.salesanalytics.analyzer.SalesAnalyzer;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

/**
 * Generates formatted reports and exports data from sales analytics.
 * 
 * <p>This class provides methods to display analysis results in formatted
 * tables on the console and export data to files.</p>
 *
 * @author Anuja
 */
public class ReportGenerator {
    
    private final SalesAnalyzer analyzer;
    private static final String CURRENCY_FORMAT = "$%,.2f";
    private static final String PERCENT_FORMAT = "%.1f%%";
    
    // Box drawing characters
    private static final char TOP_LEFT = '╔';
    private static final char TOP_RIGHT = '╗';
    private static final char BOTTOM_LEFT = '╚';
    private static final char BOTTOM_RIGHT = '╝';
    private static final char HORIZONTAL = '═';
    private static final char VERTICAL = '║';
    private static final char T_DOWN = '╦';
    private static final char T_UP = '╩';
    private static final char T_RIGHT = '╠';
    private static final char T_LEFT = '╣';
    private static final char CROSS = '╬';
    
    /**
     * Constructs a ReportGenerator with the given SalesAnalyzer.
     * 
     * @param analyzer The SalesAnalyzer to generate reports from
     * @throws IllegalArgumentException if analyzer is null
     */
    public ReportGenerator(SalesAnalyzer analyzer) {
        if (analyzer == null) {
            throw new IllegalArgumentException("Analyzer cannot be null");
        }
        this.analyzer = analyzer;
    }
    
    // ========================================================================
    // CONSOLE OUTPUT METHODS
    // ========================================================================
    
    /**
     * Prints total sales by region in a formatted table.
     */
    public void printTotalSalesByRegion() {
        Map<String, Double> salesByRegion = analyzer.getTotalSalesByRegion();
        
        System.out.println();
        printTableHeader("TOTAL SALES BY REGION", 20, 20);
        printTableDivider("Region", "Total Sales", 20, 20);
        
        double total = 0;
        for (Map.Entry<String, Double> entry : salesByRegion.entrySet()) {
            printTableRow(entry.getKey(), formatCurrency(entry.getValue()), 20, 20);
            total += entry.getValue();
        }
        
        printTableSeparator(20, 20);
        printTableRow("TOTAL", formatCurrency(total), 20, 20);
        printTableFooter(20, 20);
        System.out.println();
    }
    
    /**
     * Prints average sales by category in a formatted table.
     */
    public void printAverageSaleByCategory() {
        Map<String, Double> avgByCategory = analyzer.getAverageSaleByCategory();
        
        System.out.println();
        printTableHeader("AVERAGE SALE BY CATEGORY", 20, 20);
        printTableDivider("Category", "Average Sale", 20, 20);
        
        for (Map.Entry<String, Double> entry : avgByCategory.entrySet()) {
            printTableRow(entry.getKey(), formatCurrency(entry.getValue()), 20, 20);
        }
        
        printTableFooter(20, 20);
        System.out.println();
    }
    
    /**
     * Prints top N salespersons in a formatted ranked table.
     * 
     * @param n Number of top salespersons to display
     */
    public void printTopSalespersons(int n) {
        List<Map.Entry<String, Double>> topSales = analyzer.getTopSalespersons(n);
        
        System.out.println();
        printTableHeader("TOP " + n + " SALESPERSONS", 6, 22, 18);
        printTableDivider3("Rank", "Salesperson", "Total Sales", 6, 22, 18);
        
        int rank = 1;
        for (Map.Entry<String, Double> entry : topSales) {
            printTableRow3(String.valueOf(rank), entry.getKey(), 
                    formatCurrency(entry.getValue()), 6, 22, 18);
            rank++;
        }
        
        printTableFooter3(6, 22, 18);
        System.out.println();
    }
    
    /**
     * Prints monthly sales trend with optional ASCII bar chart.
     */
    public void printMonthlySalesTrend() {
        Map<YearMonth, Double> trend = analyzer.getMonthlySalesTrend();
        
        if (trend.isEmpty()) {
            System.out.println("No monthly data available.");
            return;
        }
        
        // Find max for bar chart scaling
        double maxSales = trend.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        int maxBarLength = 30;
        
        System.out.println();
        printTableHeader("MONTHLY SALES TREND", 12, 18, 32);
        printTableDivider3("Month", "Total Sales", "Trend", 12, 18, 32);
        
        for (Map.Entry<YearMonth, Double> entry : trend.entrySet()) {
            String month = entry.getKey().toString();
            double sales = entry.getValue();
            String salesStr = formatCurrency(sales);
            
            // Create bar chart
            int barLength = (int) ((sales / maxSales) * maxBarLength);
            String bar = "█".repeat(barLength) + "░".repeat(maxBarLength - barLength);
            
            printTableRow3(month, salesStr, bar, 12, 18, 32);
        }
        
        printTableFooter3(12, 18, 32);
        System.out.println();
    }
    
    /**
     * Prints sales distribution by region with percentages.
     */
    public void printSalesDistributionByRegion() {
        Map<String, Double> distribution = analyzer.getSalesDistributionByRegion();
        
        System.out.println();
        printTableHeader("SALES DISTRIBUTION BY REGION", 20, 15, 20);
        printTableDivider3("Region", "Percentage", "Visual", 20, 15, 20);
        
        for (Map.Entry<String, Double> entry : distribution.entrySet()) {
            String region = entry.getKey();
            double percent = entry.getValue();
            String percentStr = String.format(PERCENT_FORMAT, percent);
            
            // Visual bar (max 20 chars for 100%)
            int barLength = (int) (percent / 5);  // 5% per char
            String bar = "▓".repeat(barLength) + "░".repeat(20 - barLength);
            
            printTableRow3(region, percentStr, bar, 20, 15, 20);
        }
        
        printTableFooter3(20, 15, 20);
        System.out.println();
    }
    
    /**
     * Prints a comprehensive summary report.
     */
    public void printSummaryReport() {
        System.out.println(analyzer.generateSummaryReport());
    }
    
    /**
     * Prints sales statistics.
     */
    public void printSalesStatistics() {
        DoubleSummaryStatistics stats = analyzer.getSalesStatistics();
        
        System.out.println();
        System.out.println("═".repeat(50));
        System.out.println("           SALES STATISTICS");
        System.out.println("═".repeat(50));
        System.out.printf("Count:    %,d transactions%n", stats.getCount());
        System.out.printf("Sum:      %s%n", formatCurrency(stats.getSum()));
        System.out.printf("Average:  %s%n", formatCurrency(stats.getAverage()));
        System.out.printf("Minimum:  %s%n", formatCurrency(stats.getMin()));
        System.out.printf("Maximum:  %s%n", formatCurrency(stats.getMax()));
        System.out.println("═".repeat(50));
        System.out.println();
    }
    
    /**
     * Prints top product categories.
     * 
     * @param n Number of categories to display
     */
    public void printTopProductCategories(int n) {
        List<Map.Entry<String, Double>> topCategories = analyzer.getTopProductCategories(n);
        
        System.out.println();
        printTableHeader("TOP " + n + " PRODUCT CATEGORIES", 6, 22, 18);
        printTableDivider3("Rank", "Category", "Total Sales", 6, 22, 18);
        
        int rank = 1;
        for (Map.Entry<String, Double> entry : topCategories) {
            printTableRow3(String.valueOf(rank), entry.getKey(), 
                    formatCurrency(entry.getValue()), 6, 22, 18);
            rank++;
        }
        
        printTableFooter3(6, 22, 18);
        System.out.println();
    }
    
    /**
     * Prints year-over-year sales comparison.
     */
    public void printYearOverYearComparison() {
        Map<Integer, Double> comparison = analyzer.getYearOverYearComparison();
        
        System.out.println();
        printTableHeader("YEAR-OVER-YEAR SALES", 10, 20);
        printTableDivider("Year", "Total Sales", 10, 20);
        
        Double previousYear = null;
        for (Map.Entry<Integer, Double> entry : comparison.entrySet()) {
            String yearStr = String.valueOf(entry.getKey());
            String salesStr = formatCurrency(entry.getValue());
            
            if (previousYear != null) {
                double change = ((entry.getValue() - previousYear) / previousYear) * 100;
                salesStr += String.format(" (%+.1f%%)", change);
            }
            
            printTableRow(yearStr, salesStr, 10, 20);
            previousYear = entry.getValue();
        }
        
        printTableFooter(10, 20);
        System.out.println();
    }
    
    // ========================================================================
    // FILE EXPORT METHODS
    // ========================================================================
    
    /**
     * Exports the summary report to a text file.
     * 
     * @param filename Base filename (timestamp will be added)
     * @return The path to the created file
     * @throws IOException if file cannot be written
     */
    public Path exportSummaryToFile(String filename) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fullFilename = filename.replace(".txt", "") + "_" + timestamp + ".txt";
        Path path = Path.of(fullFilename);
        
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write(analyzer.generateSummaryReport());
            writer.newLine();
            writer.write("Generated: " + LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        
        System.out.println("Summary report exported to: " + path.toAbsolutePath());
        return path;
    }
    
    /**
     * Exports aggregated data to CSV format.
     * 
     * @param filename Base filename (timestamp will be added)
     * @param data Map of key-value pairs to export
     * @param keyHeader Header for the key column
     * @param valueHeader Header for the value column
     * @return The path to the created file
     * @throws IOException if file cannot be written
     */
    public Path exportToCSV(String filename, Map<String, Double> data, 
                            String keyHeader, String valueHeader) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fullFilename = filename.replace(".csv", "") + "_" + timestamp + ".csv";
        Path path = Path.of(fullFilename);
        
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            // Write header
            writer.write(keyHeader + "," + valueHeader);
            writer.newLine();
            
            // Write data
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                writer.write(String.format("%s,%.2f", entry.getKey(), entry.getValue()));
                writer.newLine();
            }
        }
        
        System.out.println("Data exported to: " + path.toAbsolutePath());
        return path;
    }
    
    /**
     * Exports sales by region to CSV.
     * 
     * @param filename Base filename
     * @return The path to the created file
     * @throws IOException if file cannot be written
     */
    public Path exportSalesByRegionToCSV(String filename) throws IOException {
        return exportToCSV(filename, analyzer.getTotalSalesByRegion(), "Region", "TotalSales");
    }
    
    /**
     * Exports monthly trend to CSV.
     * 
     * @param filename Base filename
     * @return The path to the created file
     * @throws IOException if file cannot be written
     */
    public Path exportMonthlyTrendToCSV(String filename) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fullFilename = filename.replace(".csv", "") + "_" + timestamp + ".csv";
        Path path = Path.of(fullFilename);
        
        Map<YearMonth, Double> trend = analyzer.getMonthlySalesTrend();
        
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write("Month,TotalSales");
            writer.newLine();
            
            for (Map.Entry<YearMonth, Double> entry : trend.entrySet()) {
                writer.write(String.format("%s,%.2f", entry.getKey(), entry.getValue()));
                writer.newLine();
            }
        }
        
        System.out.println("Monthly trend exported to: " + path.toAbsolutePath());
        return path;
    }
    
    // ========================================================================
    // TABLE FORMATTING HELPERS
    // ========================================================================
    
    private String formatCurrency(double amount) {
        return String.format(CURRENCY_FORMAT, amount);
    }
    
    private void printTableHeader(String title, int col1Width, int col2Width) {
        int totalWidth = col1Width + col2Width + 3;
        System.out.println(TOP_LEFT + String.valueOf(HORIZONTAL).repeat(totalWidth) + TOP_RIGHT);
        System.out.printf(VERTICAL + " %-" + (totalWidth - 1) + "s" + VERTICAL + "%n", title);
    }
    
    private void printTableHeader(String title, int col1Width, int col2Width, int col3Width) {
        int totalWidth = col1Width + col2Width + col3Width + 5;
        System.out.println(TOP_LEFT + String.valueOf(HORIZONTAL).repeat(totalWidth) + TOP_RIGHT);
        System.out.printf(VERTICAL + " %-" + (totalWidth - 1) + "s" + VERTICAL + "%n", title);
    }
    
    private void printTableDivider(String header1, String header2, int col1Width, int col2Width) {
        System.out.println(T_RIGHT + String.valueOf(HORIZONTAL).repeat(col1Width) + 
                T_DOWN + String.valueOf(HORIZONTAL).repeat(col2Width + 2) + T_LEFT);
        System.out.printf(VERTICAL + " %-" + (col1Width - 2) + "s " + VERTICAL + 
                " %-" + col2Width + "s " + VERTICAL + "%n", header1, header2);
        System.out.println(T_RIGHT + String.valueOf(HORIZONTAL).repeat(col1Width) + 
                CROSS + String.valueOf(HORIZONTAL).repeat(col2Width + 2) + T_LEFT);
    }
    
    private void printTableDivider3(String h1, String h2, String h3, int w1, int w2, int w3) {
        System.out.println(T_RIGHT + String.valueOf(HORIZONTAL).repeat(w1) + 
                T_DOWN + String.valueOf(HORIZONTAL).repeat(w2) +
                T_DOWN + String.valueOf(HORIZONTAL).repeat(w3 + 2) + T_LEFT);
        System.out.printf(VERTICAL + " %-" + (w1 - 2) + "s" + VERTICAL + 
                " %-" + (w2 - 2) + "s " + VERTICAL + 
                " %-" + w3 + "s " + VERTICAL + "%n", h1, h2, h3);
        System.out.println(T_RIGHT + String.valueOf(HORIZONTAL).repeat(w1) + 
                CROSS + String.valueOf(HORIZONTAL).repeat(w2) +
                CROSS + String.valueOf(HORIZONTAL).repeat(w3 + 2) + T_LEFT);
    }
    
    private void printTableRow(String col1, String col2, int col1Width, int col2Width) {
        System.out.printf(VERTICAL + " %-" + (col1Width - 2) + "s " + VERTICAL + 
                " %-" + col2Width + "s " + VERTICAL + "%n", col1, col2);
    }
    
    private void printTableRow3(String c1, String c2, String c3, int w1, int w2, int w3) {
        System.out.printf(VERTICAL + " %-" + (w1 - 2) + "s" + VERTICAL + 
                " %-" + (w2 - 2) + "s " + VERTICAL + 
                " %-" + w3 + "s " + VERTICAL + "%n", c1, c2, c3);
    }
    
    private void printTableSeparator(int col1Width, int col2Width) {
        System.out.println(T_RIGHT + String.valueOf(HORIZONTAL).repeat(col1Width) + 
                CROSS + String.valueOf(HORIZONTAL).repeat(col2Width + 2) + T_LEFT);
    }
    
    private void printTableFooter(int col1Width, int col2Width) {
        System.out.println(BOTTOM_LEFT + String.valueOf(HORIZONTAL).repeat(col1Width) + 
                T_UP + String.valueOf(HORIZONTAL).repeat(col2Width + 2) + BOTTOM_RIGHT);
    }
    
    private void printTableFooter3(int w1, int w2, int w3) {
        System.out.println(BOTTOM_LEFT + String.valueOf(HORIZONTAL).repeat(w1) + 
                T_UP + String.valueOf(HORIZONTAL).repeat(w2) +
                T_UP + String.valueOf(HORIZONTAL).repeat(w3 + 2) + BOTTOM_RIGHT);
    }
}

