# Task List: Sales Analytics Application

**PRD Reference:** `0001-prd-sales-analytics-application.md`  
**Generated:** December 21, 2025  
**Language:** Java (Streams API)  
**Status:** Complete with Sub-Tasks

---

## Relevant Files

### Source Code
- `src/main/java/com/salesanalytics/model/SaleRecord.java` - Immutable data model (Java record) representing a sales transaction
- `src/main/java/com/salesanalytics/loader/SalesDataLoader.java` - CSV file loading, parsing, and validation logic
- `src/main/java/com/salesanalytics/analyzer/SalesAnalyzer.java` - Core analytics methods using Java Streams API
- `src/main/java/com/salesanalytics/exception/MalformedCSVException.java` - Custom exception for CSV format errors
- `src/main/java/com/salesanalytics/exception/InvalidDataException.java` - Custom exception for invalid field values
- `src/main/java/com/salesanalytics/exception/EmptyFileException.java` - Custom exception for empty CSV files
- `src/main/java/com/salesanalytics/report/ReportGenerator.java` - Formatted console output and file export logic
- `src/main/java/com/salesanalytics/util/SampleDataGenerator.java` - Utility to generate realistic sample sales data
- `src/main/java/com/salesanalytics/Main.java` - Main entry point demonstrating all features

### Test Files
- `src/test/java/com/salesanalytics/model/SaleRecordTest.java` - Unit tests for SaleRecord
- `src/test/java/com/salesanalytics/loader/SalesDataLoaderTest.java` - Unit tests for data loading and error handling
- `src/test/java/com/salesanalytics/analyzer/SalesAnalyzerTest.java` - Unit tests for all analytics methods

### Configuration & Data
- `pom.xml` - Maven build configuration with Java 17 and JUnit 5 dependencies
- `data/sales_data.csv` - Sample sales data (100+ records, 12 months)
- `data/sales_data_errors.csv` - Malformed data for error handling tests
- `README.md` - Project documentation with setup, build, and usage instructions

### Notes

- Project uses Maven standard directory layout (`src/main/java`, `src/test/java`)
- Java 17 is recommended (supports records); Java 11+ is minimum
- All analytical methods must use Java Streams API - no imperative loops (for/while) in core logic
- Run tests with `mvn test`
- Run application with `mvn exec:java -Dexec.mainClass="com.salesanalytics.Main"`

---

## Tasks

- [x] 1.0 Project Setup and Build Configuration
  - [x] 1.1 Create Maven project directory structure: `src/main/java/com/salesanalytics/` with subdirectories `model/`, `loader/`, `analyzer/`, `exception/`, `report/`, `util/`
  - [x] 1.2 Create `src/test/java/com/salesanalytics/` with subdirectories `model/`, `loader/`, `analyzer/`
  - [x] 1.3 Create `data/` directory for CSV files
  - [x] 1.4 Create `pom.xml` with Java 17 compiler settings, JUnit 5 dependency, and exec-maven-plugin for running Main
  - [x] 1.5 Create basic `README.md` with project overview, prerequisites (Java 17, Maven), and build/run instructions

- [x] 2.0 Data Model Implementation (SaleRecord)
  - [x] 2.1 Create `SaleRecord.java` as a Java `record` with fields: transactionId (String), date (LocalDate), region (String), salesperson (String), productCategory (String), quantity (int), unitPrice (double), totalAmount (double)
  - [x] 2.2 Add compact constructor with validation: non-empty strings, positive quantity, non-negative prices
  - [x] 2.3 Add static factory method `fromCSVLine(String[] fields)` that parses and validates CSV row data
  - [x] 2.4 Create `SaleRecordTest.java` with tests for: valid record creation, validation failures (empty fields, negative values), equals/hashCode behavior, toString output

- [x] 3.0 Custom Exceptions
  - [x] 3.1 Create `MalformedCSVException.java` extending RuntimeException with fields for lineNumber and message
  - [x] 3.2 Create `InvalidDataException.java` extending RuntimeException with fields for lineNumber, fieldName, and invalidValue
  - [x] 3.3 Create `EmptyFileException.java` extending RuntimeException with message about empty/header-only file

- [x] 4.0 Data Loading and CSV Parsing (SalesDataLoader)
  - [x] 4.1 Create `SalesDataLoader.java` class with constructor accepting file path (String or Path)
  - [x] 4.2 Implement `load()` method using BufferedReader to read CSV file, skip header row, and parse each line
  - [x] 4.3 Implement row parsing: split by comma, validate column count (8 columns), call `SaleRecord.fromCSVLine()`
  - [x] 4.4 Implement skip-and-continue error handling: catch exceptions per row, collect errors in List<String>, continue processing
  - [x] 4.5 Create `LoadResult` inner class or record containing: List<SaleRecord> records, List<String> errors, int totalRows, int skippedRows
  - [x] 4.6 Handle FileNotFoundException with user-friendly message including file path
  - [x] 4.7 Handle EmptyFileException when file has no data rows (only header or empty)
  - [x] 4.8 Create `SalesDataLoaderTest.java` with tests for: valid CSV loading, file not found, malformed rows (wrong column count), invalid data (bad dates, negative quantities), empty file, mixed valid/invalid rows

- [x] 5.0 Core Analytics Methods - SalesAnalyzer (Part 1)
  - [x] 5.1 Create `SalesAnalyzer.java` class with constructor accepting `List<SaleRecord>`
  - [x] 5.2 Implement `getTotalSalesByRegion()`: return `Map<String, Double>` using `stream().collect(groupingBy(region, summingDouble(totalAmount)))`
  - [x] 5.3 Implement `getAverageSaleByCategory()`: return `Map<String, Double>` using `stream().collect(groupingBy(category, averagingDouble(totalAmount)))`
  - [x] 5.4 Implement `getTopSalespersons(int n)`: group by salesperson, sum totals, sort descending, limit to n, return List of entries
  - [x] 5.5 Implement `getMonthlySalesTrend()`: return `Map<YearMonth, Double>` using groupingBy with YearMonth.from(date), sorted chronologically
  - [x] 5.6 Implement `getSalesByDateRange(LocalDate start, LocalDate end)`: return filtered List<SaleRecord> using stream().filter() with date comparisons (inclusive)

- [x] 6.0 Core Analytics Methods - SalesAnalyzer (Part 2: Summary & Filters)
  - [x] 6.1 Implement `generateSummaryReport()`: return formatted String with total records, total revenue, avg sale, date range, top region/category/salesperson using multiple stream operations
  - [x] 6.2 Implement `filterByRegion(String region)`: return List<SaleRecord> using filter with region.equals()
  - [x] 6.3 Implement `filterByCategory(String category)`: return List<SaleRecord> using filter with category.equals()
  - [x] 6.4 Implement `filterBySalesperson(String name)`: return List<SaleRecord> using filter with salesperson.equals()
  - [x] 6.5 Implement `filterByMinAmount(double minAmount)`: return List<SaleRecord> using filter with totalAmount >= minAmount
  - [x] 6.6 Implement `filterCombined(Predicate<SaleRecord>... predicates)`: combine predicates with .and() and apply single filter

- [x] 7.0 Advanced Analytics Methods - SalesAnalyzer (Part 3)
  - [x] 7.1 Implement `getSalesStatistics()`: return `DoubleSummaryStatistics` using `collect(summarizingDouble(totalAmount))`
  - [x] 7.2 Implement `getQuantityStatistics()`: return `IntSummaryStatistics` using `collect(summarizingInt(quantity))`
  - [x] 7.3 Implement `getSalesDistributionByRegion()`: return `Map<String, Double>` with percentage per region (calculate total first, then map each region's sum to percentage)
  - [x] 7.4 Implement `getSalesByRegionAndCategory()`: return nested `Map<String, Map<String, Double>>` using nested groupingBy collectors
  - [x] 7.5 Implement `getSalesByMonthAndRegion()`: return `Map<YearMonth, Map<String, Double>>` using nested groupingBy collectors
  - [x] 7.6 Implement `getYearOverYearComparison()`: return `Map<Integer, Double>` grouping by year and summing totals
  - [x] 7.7 Implement `getTopProductCategories(int n)`: group by category, sum totals, sort descending, limit to n

- [x] 8.0 Unit Tests for SalesAnalyzer
  - [x] 8.1 Create `SalesAnalyzerTest.java` with helper method to create test SaleRecord instances
  - [x] 8.2 Write tests for `getTotalSalesByRegion()`: multiple regions, single region, empty list
  - [x] 8.3 Write tests for `getAverageSaleByCategory()`: multiple categories, verify correct averages
  - [x] 8.4 Write tests for `getTopSalespersons(n)`: verify ordering, verify limit, handle n > total salespersons
  - [x] 8.5 Write tests for `getMonthlySalesTrend()`: verify chronological order, multiple months
  - [x] 8.6 Write tests for `getSalesByDateRange()`: inclusive boundaries, no matches, all matches
  - [x] 8.7 Write tests for filter methods: single filter, combined filters, no matches
  - [x] 8.8 Write tests for statistics methods: verify count, sum, min, max, average values
  - [x] 8.9 Write tests for multi-dimensional grouping: nested maps structure, correct values

- [x] 9.0 Report Generation and Output Formatting
  - [x] 9.1 Create `ReportGenerator.java` class with constructor accepting `SalesAnalyzer`
  - [x] 9.2 Implement `printTotalSalesByRegion()`: formatted table output with box-drawing characters, currency formatting ($X,XXX.XX)
  - [x] 9.3 Implement `printTopSalespersons(int n)`: ranked table with salesperson names and totals
  - [x] 9.4 Implement `printMonthlySalesTrend()`: year-month and totals with optional ASCII bar chart
  - [x] 9.5 Implement `printSummaryReport()`: comprehensive formatted report with sections for overview, top performers, trends
  - [x] 9.6 Implement `exportSummaryToFile(String filename)`: write summary report to text file with timestamp in filename
  - [x] 9.7 Implement `exportToCSV(String filename, Map<String, Double> data)`: export aggregated data to CSV format

- [x] 10.0 Sample Data Generation
  - [x] 10.1 Create `SampleDataGenerator.java` with static method `generate(int recordCount)`
  - [x] 10.2 Define arrays of sample data: regions (North, South, East, West), salesperson names (10+), product categories (Electronics, Clothing, Home, Sports, Books)
  - [x] 10.3 Implement random but realistic data generation: dates spread across 12+ months, quantities 1-50, unit prices $10-$500 based on category
  - [x] 10.4 Implement `writeToCSV(List<SaleRecord> records, String filename)`: write generated data to CSV file with header row
  - [x] 10.5 Create `data/sales_data.csv` with 100+ generated records
  - [x] 10.6 Create `data/sales_data_errors.csv` with intentional errors: missing fields, invalid dates ("2024-13-45"), negative quantities, non-numeric values ("abc"), empty rows

- [x] 11.0 Main Program and Demonstration
  - [x] 11.1 Create `Main.java` with main() method
  - [x] 11.2 Load sales data from `data/sales_data.csv` using SalesDataLoader, print load statistics
  - [x] 11.3 Create SalesAnalyzer instance with loaded records
  - [x] 11.4 Create ReportGenerator instance
  - [x] 11.5 Demonstrate all core analytics: print total by region, average by category, top 5 salespersons, monthly trend
  - [x] 11.6 Demonstrate filtering: filter by region "North", filter by category "Electronics", combined filters
  - [x] 11.7 Demonstrate statistics: print DoubleSummaryStatistics for sales
  - [x] 11.8 Demonstrate multi-dimensional grouping: print sales by region and category
  - [x] 11.9 Generate and print full summary report
  - [x] 11.10 Demonstrate error handling: attempt to load `data/sales_data_errors.csv`, print error summary (rows skipped, error messages)
  - [x] 11.11 Export summary report to file

- [x] 12.0 Documentation and Final Polish
  - [x] 12.1 Add JavaDoc comments to all public classes: class-level description, @author tag
  - [x] 12.2 Add JavaDoc to all public methods: @param, @return, @throws descriptions
  - [x] 12.3 Update `README.md` with: complete build instructions, usage examples, method documentation table, sample output
  - [x] 12.4 Verify all tests pass with `mvn test`
  - [x] 12.5 Run Main and capture sample output for README
  - [x] 12.6 Final code review: ensure no for/while loops in SalesAnalyzer methods (all Streams), consistent formatting

---

## Summary

| Task | Description | Sub-tasks |
|------|-------------|-----------|
| 1.0 | Project Setup | 5 |
| 2.0 | Data Model (SaleRecord) | 4 |
| 3.0 | Custom Exceptions | 3 |
| 4.0 | Data Loading (SalesDataLoader) | 8 |
| 5.0 | Core Analytics Part 1 | 6 |
| 6.0 | Core Analytics Part 2 | 6 |
| 7.0 | Advanced Analytics | 7 |
| 8.0 | Unit Tests for Analyzer | 9 |
| 9.0 | Report Generation | 7 |
| 10.0 | Sample Data | 6 |
| 11.0 | Main Program Demo | 11 |
| 12.0 | Documentation | 6 |
| **Total** | | **78 sub-tasks** |

---

*Task list complete. Ready for implementation.*
