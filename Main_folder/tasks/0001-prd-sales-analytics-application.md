# Product Requirements Document (PRD)
# Sales Analytics Application

**Document Version:** 1.1  
**Created:** December 21, 2025  
**Updated:** December 21, 2025  
**Status:** Draft  
**Language:** Java

---

## 1. Introduction/Overview

### 1.1 Problem Statement

Organizations generate vast amounts of sales data stored in CSV files, but extracting meaningful insights requires manual effort or complex tooling. Data analysts and sales managers need a streamlined way to perform common analytical operations—filtering, grouping, aggregating, and identifying trends—without writing custom queries each time.

### 1.2 Solution Overview

The **Sales Analytics Application** is a command-line data analysis tool built in **Java** that processes CSV-based sales data using functional programming paradigms. The application leverages the **Java Streams API** with functional operations:

- `filter()` - Select elements matching conditions
- `map()` - Transform elements
- `collect()` - Accumulate results with collectors
- `groupingBy()` - Group elements by classifier
- `summarizingDouble()` - Statistical aggregation
- `reduce()` - Combine elements into single result

The system provides pre-built analytical methods for common sales analytics use cases, demonstrating mastery of stream operations, lambda expressions, data aggregation, and functional programming principles.

### 1.3 Target Audience for This Application

| User Type | Use Case |
|-----------|----------|
| **Data Analysts** | Generate sales reports, identify trends, export aggregated data for further analysis |
| **Sales Managers** | Monitor team performance, identify top performers, track regional/category performance |

---

## 2. Goals

### 2.1 Primary Goals

| ID | Goal | Measurable Outcome |
|----|------|-------------------|
| G1 | Demonstrate functional programming proficiency | All analytical methods use Java Streams exclusively (no imperative loops for core logic) |
| G2 | Provide comprehensive sales analytics | Minimum 6 distinct analytical operations implemented |
| G3 | Support robust data handling | Gracefully handle malformed data, missing files, and edge cases |
| G4 | Production-quality code | Include unit tests, JavaDoc documentation, and clean architecture |

### 2.2 Secondary Goals

| ID | Goal | Measurable Outcome |
|----|------|-------------------|
| G5 | Scalable performance | Process 100,000+ records without memory issues |
| G6 | Extensible design | New analytical methods can be added without modifying existing code |
| G7 | User-friendly output | Clear, formatted console output and exportable reports |

---

## 3. User Stories

### 3.1 Core User Stories

| ID | User Story | Priority |
|----|-----------|----------|
| US1 | As a **data analyst**, I want to load sales data from a CSV file so that I can perform analysis on historical transactions. | High |
| US2 | As a **data analyst**, I want to filter sales by date range so that I can analyze performance for specific periods (e.g., Q4 2024). | High |
| US3 | As a **data analyst**, I want to filter sales by region so that I can compare geographic performance. | High |
| US4 | As a **data analyst**, I want to filter sales by product category so that I can understand category-level trends. | High |
| US5 | As a **sales manager**, I want to see total sales grouped by region so that I can allocate resources effectively. | High |
| US6 | As a **sales manager**, I want to see average sale amounts by category so that I can identify high-value product lines. | High |
| US7 | As a **sales manager**, I want to identify the top N salespersons so that I can recognize high performers. | High |
| US8 | As a **data analyst**, I want to view monthly sales trends so that I can identify seasonal patterns. | High |
| US9 | As a **data analyst**, I want to generate a summary report so that I can share insights with stakeholders. | High |
| US10 | As a **data analyst**, I want to combine multiple filters (e.g., region + date range) so that I can perform granular analysis. | Medium |

### 3.2 Extended User Stories

| ID | User Story | Priority |
|----|-----------|----------|
| US11 | As a **data analyst**, I want to compare year-over-year sales so that I can measure growth. | Medium |
| US12 | As a **data analyst**, I want to see statistical summaries (min, max, avg, sum, count) so that I can understand data distribution. | Medium |
| US13 | As a **sales manager**, I want to group sales by multiple dimensions (e.g., region AND category) so that I can perform cross-dimensional analysis. | Medium |
| US14 | As a **data analyst**, I want to export analysis results to a file so that I can use them in other tools. | Medium |
| US15 | As a **user**, I want clear error messages when data is malformed so that I can fix issues in my CSV files. | High |

---

## 4. Functional Requirements

### 4.1 Data Model

#### FR1: SaleRecord Class

The application must implement a `SaleRecord` data class with the following fields:

| Field | Type | Description | Validation |
|-------|------|-------------|------------|
| `transactionId` | String | Unique identifier for each sale | Required, non-empty |
| `date` | LocalDate | Date of the transaction | Required, valid date format (YYYY-MM-DD) |
| `region` | String | Geographic region of the sale | Required, non-empty |
| `salesperson` | String | Name of the salesperson | Required, non-empty |
| `productCategory` | String | Category of the product sold | Required, non-empty |
| `quantity` | int | Number of units sold | Required, positive integer |
| `unitPrice` | double | Price per unit | Required, non-negative |
| `totalAmount` | double | Total sale amount (quantity × unitPrice) | Required, non-negative |

**Implementation Notes:**
- Use Java `record` (Java 14+) or immutable class with private final fields
- Implement proper `equals()`, `hashCode()`, and `toString()` methods
- Include a static factory method or Builder pattern for construction with validation

#### FR2: Data Immutability

All `SaleRecord` instances must be **immutable** after creation to support safe concurrent processing and functional programming principles.

---

### 4.2 Data Loading

#### FR3: SalesDataLoader Class

The application must implement a `SalesDataLoader` class responsible for:

| Requirement ID | Description |
|----------------|-------------|
| FR3.1 | Load sales data from a CSV file path |
| FR3.2 | Parse CSV headers and map to SaleRecord fields |
| FR3.3 | Convert each valid row into a SaleRecord object |
| FR3.4 | Return a `List<SaleRecord>` or `Stream<SaleRecord>` |
| FR3.5 | Support both absolute and relative file paths |

#### FR4: CSV Format Specification

The CSV file must follow this format:

```csv
transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount
TXN001,2024-01-15,North,Alice Johnson,Electronics,5,299.99,1499.95
TXN002,2024-01-16,South,Bob Smith,Clothing,10,49.99,499.90
```

**Requirements:**
- First row must be a header row
- Delimiter: comma (`,`)
- Date format: `YYYY-MM-DD` (ISO-8601)
- Numeric fields: standard decimal notation

---

### 4.3 Sales Analysis Operations

#### FR5: SalesAnalyzer Class

The application must implement a `SalesAnalyzer` class with the following methods. **All methods must use Java Streams API.**

##### FR5.1: getTotalSalesByRegion()

| Aspect | Specification |
|--------|---------------|
| **Input** | `List<SaleRecord>` |
| **Output** | `Map<String, Double>` (Region → Total Sales Amount) |
| **Stream Operations** | `stream()`, `collect()`, `Collectors.groupingBy()`, `Collectors.summingDouble()` |
| **Example Output** | `{"North": 150000.00, "South": 120000.00, "East": 95000.00, "West": 180000.00}` |

##### FR5.2: getAverageSaleByCategory()

| Aspect | Specification |
|--------|---------------|
| **Input** | `List<SaleRecord>` |
| **Output** | `Map<String, Double>` (Category → Average Sale Amount) |
| **Stream Operations** | `stream()`, `collect()`, `Collectors.groupingBy()`, `Collectors.averagingDouble()` |
| **Example Output** | `{"Electronics": 450.75, "Clothing": 89.50, "Home": 125.00}` |

##### FR5.3: getTopSalespersons(int n)

| Aspect | Specification |
|--------|---------------|
| **Input** | `List<SaleRecord>`, `int n` |
| **Output** | `List<Map.Entry<String, Double>>` (Top N salespersons with total sales) |
| **Stream Operations** | `stream()`, `collect()`, `Collectors.groupingBy()`, `Collectors.summingDouble()`, `sorted()`, `limit()` |
| **Sorting** | Descending by total sales amount |
| **Example Output** | `[("Alice Johnson", 50000.00), ("Bob Smith", 45000.00), ("Carol Davis", 42000.00)]` |

##### FR5.4: getMonthlySalesTrend()

| Aspect | Specification |
|--------|---------------|
| **Input** | `List<SaleRecord>` |
| **Output** | `Map<YearMonth, Double>` (Year-Month → Total Sales Amount) |
| **Stream Operations** | `stream()`, `collect()`, `Collectors.groupingBy()`, `Collectors.summingDouble()` |
| **Sorting** | Chronological order (use `TreeMap` or sorted stream) |
| **Example Output** | `{2024-01: 50000.00, 2024-02: 55000.00, 2024-03: 62000.00}` |

##### FR5.5: getSalesByDateRange(LocalDate startDate, LocalDate endDate)

| Aspect | Specification |
|--------|---------------|
| **Input** | `List<SaleRecord>`, `LocalDate startDate`, `LocalDate endDate` (inclusive) |
| **Output** | `List<SaleRecord>` within the date range |
| **Stream Operations** | `stream()`, `filter()`, `collect()` |
| **Edge Cases** | Handle null dates, validate start ≤ end |

##### FR5.6: generateSummaryReport()

| Aspect | Specification |
|--------|---------------|
| **Input** | `List<SaleRecord>` |
| **Output** | `String` (Formatted summary report) |
| **Content** | Total records, total revenue, average sale, top region, top category, top salesperson, date range |
| **Stream Operations** | Multiple operations combined (`Collectors.summarizingDouble()`, `max()`, `min()`) |

---

### 4.4 Additional Filtering Operations

#### FR6: Filter Methods

| Method | Description | Stream Operations |
|--------|-------------|-------------------|
| `filterByRegion(String region)` | Filter records by specific region | `stream()`, `filter()`, `collect()` |
| `filterByCategory(String category)` | Filter records by product category | `stream()`, `filter()`, `collect()` |
| `filterBySalesperson(String name)` | Filter records by salesperson name | `stream()`, `filter()`, `collect()` |
| `filterByMinAmount(double amount)` | Filter records with total ≥ amount | `stream()`, `filter()`, `collect()` |
| `filterCombined(Predicate<SaleRecord>... predicates)` | Apply multiple filter conditions | `stream()`, `filter()` with `Predicate.and()` |

---

### 4.5 Advanced Analytics

#### FR7: Statistical Analysis

| Method | Description | Stream Operations |
|--------|-------------|-------------------|
| `getSalesStatistics()` | Return `DoubleSummaryStatistics` (count, sum, min, max, avg) | `Collectors.summarizingDouble()` |
| `getQuantityStatistics()` | Return `IntSummaryStatistics` on quantities sold | `Collectors.summarizingInt()` |
| `getSalesDistributionByRegion()` | Percentage distribution across regions | `groupingBy()`, `summingDouble()`, then calculate percentages |

#### FR8: Multi-Dimensional Grouping

| Method | Description | Stream Operations |
|--------|-------------|-------------------|
| `getSalesByRegionAndCategory()` | `Map<String, Map<String, Double>>` - Nested grouping by region then category | Nested `Collectors.groupingBy()` |
| `getSalesByMonthAndRegion()` | `Map<YearMonth, Map<String, Double>>` - Nested grouping by month then region | Nested `Collectors.groupingBy()` |

#### FR9: Comparison Analytics

| Method | Description | Stream Operations |
|--------|-------------|-------------------|
| `getYearOverYearComparison()` | `Map<Integer, Double>` comparing sales by year | `groupingBy()` by year, calculate differences |
| `getTopProductCategories(int n)` | Top N categories by total sales | `groupingBy()`, `sorted()`, `limit()` |

---

### 4.6 Output and Reporting

#### FR10: Console Output

| Requirement ID | Description |
|----------------|-------------|
| FR10.1 | Display results in formatted, readable tables |
| FR10.2 | Include headers and separators for clarity |
| FR10.3 | Format currency values with 2 decimal places using `NumberFormat` or `String.format()` |
| FR10.4 | Format percentages with 1 decimal place |

#### FR11: File Export

| Requirement ID | Description |
|----------------|-------------|
| FR11.1 | Export summary report to text file |
| FR11.2 | Export aggregated data to CSV format |
| FR11.3 | Include timestamp in export filename using `DateTimeFormatter` |

---

### 4.7 Error Handling

#### FR12: Exception Handling Requirements

| Exception Type | Trigger Condition | Handling |
|----------------|-------------------|----------|
| `FileNotFoundException` | CSV file path does not exist | Display user-friendly message with file path |
| `MalformedCSVException` (custom) | Invalid CSV format (wrong column count) | Log line number, skip row, continue processing |
| `InvalidDataException` (custom) | Invalid field values (negative quantity, invalid date) | Log field name, line number, skip row |
| `EmptyFileException` (custom) | CSV file has only headers or is empty | Display message, return empty list |
| `NumberFormatException` | Non-numeric value in numeric field | Log details, skip row, continue |
| `DateTimeParseException` | Invalid date format | Log details, skip row, continue |

#### FR13: Error Reporting

| Requirement ID | Description |
|----------------|-------------|
| FR13.1 | Collect all parsing errors during load in a `List<String>` or custom `LoadResult` class |
| FR13.2 | Report total rows processed vs. rows skipped |
| FR13.3 | Provide detailed error log with line numbers |
| FR13.4 | Allow configurable behavior: fail-fast vs. skip-and-continue (via constructor parameter or enum) |

---

### 4.8 Main Program / Demo

#### FR14: Demonstration Program

The application must include a `Main` class that demonstrates:

| Requirement ID | Description |
|----------------|-------------|
| FR14.1 | Load sample sales data from CSV file |
| FR14.2 | Execute all analytical methods |
| FR14.3 | Display results for each operation with clear section headers |
| FR14.4 | Demonstrate filter combinations |
| FR14.5 | Generate and display summary report |
| FR14.6 | Demonstrate error handling with intentionally malformed data file |

---

## 5. Non-Goals (Out of Scope)

The following are explicitly **NOT** included in this version:

| ID | Non-Goal | Rationale |
|----|----------|-----------|
| NG1 | Graphical User Interface (GUI) | Focus is on functional programming, not UI development |
| NG2 | Database integration | Focus is on CSV processing and streams |
| NG3 | Real-time data streaming | Batch processing only |
| NG4 | Web API / REST endpoints | Command-line application only |
| NG5 | Multi-threading / Parallel streams | Sequential processing (parallel streams optional as enhancement) |
| NG6 | Data visualization / Charts | Text-based output only |
| NG7 | Machine learning / Predictive analytics | Descriptive analytics only |
| NG8 | User authentication | Single-user, local application |

---

## 6. Design Considerations

### 6.1 Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Main.java                                │
│                   (Demo & Orchestration)                         │
└─────────────────────────────────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                      SalesAnalyzer                               │
│            (Analysis Methods - Java Streams API)                 │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │ getTotalSalesByRegion() │ getTopSalespersons(n)          │   │
│  │ getAverageSaleByCategory() │ getMonthlySalesTrend()      │   │
│  │ getSalesByDateRange() │ generateSummaryReport()          │   │
│  │ filterByRegion() │ filterByCategory() │ ...              │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                      SalesDataLoader                             │
│              (CSV Parsing & Validation)                          │
└─────────────────────────────────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────┐
│                        SaleRecord                                │
│                  (Immutable Data Model)                          │
│  transactionId │ date │ region │ salesperson │ productCategory  │
│  quantity │ unitPrice │ totalAmount                              │
└─────────────────────────────────────────────────────────────────┘
```

### 6.2 Package Structure

```
src/
├── main/
│   └── java/
│       └── com/
│           └── salesanalytics/
│               ├── model/
│               │   └── SaleRecord.java
│               ├── loader/
│               │   └── SalesDataLoader.java
│               ├── analyzer/
│               │   └── SalesAnalyzer.java
│               ├── exception/
│               │   ├── MalformedCSVException.java
│               │   ├── InvalidDataException.java
│               │   └── EmptyFileException.java
│               ├── report/
│               │   └── ReportGenerator.java
│               ├── util/
│               │   └── DateUtils.java
│               └── Main.java
└── test/
    └── java/
        └── com/
            └── salesanalytics/
                ├── model/
                │   └── SaleRecordTest.java
                ├── loader/
                │   └── SalesDataLoaderTest.java
                └── analyzer/
                    └── SalesAnalyzerTest.java
```

### 6.3 Coding Standards

| Aspect | Standard |
|--------|----------|
| **Style Guide** | Google Java Style Guide |
| **Java Version** | Java 11+ (Java 17 recommended for records) |
| **Records** | Use Java `record` for SaleRecord if Java 14+ |
| **Documentation** | JavaDoc for all public classes and methods |
| **Naming** | camelCase for methods/variables, PascalCase for classes |

### 6.4 Functional Programming Requirements

**All core analytical methods MUST use Java Streams API:**

| Operation | Java Streams Implementation |
|-----------|----------------------------|
| Iterate collection | `collection.stream()` |
| Filter elements | `.filter(predicate)` |
| Transform elements | `.map(function)` |
| Group elements | `.collect(Collectors.groupingBy(...))` |
| Aggregate to list | `.collect(Collectors.toList())` |
| Sum values | `Collectors.summingDouble(...)` |
| Average values | `Collectors.averagingDouble(...)` |
| Statistics | `Collectors.summarizingDouble(...)` |
| Reduce to single value | `.reduce(identity, accumulator)` |
| Sort elements | `.sorted(Comparator)` |
| Limit results | `.limit(n)` |
| Lambda expressions | `sale -> sale.getRegion()` |
| Method references | `SaleRecord::getTotalAmount` |

---

## 7. Technical Considerations

### 7.1 Dependencies

| Dependency | Purpose |
|------------|---------|
| Java 11+ (built-in) | Streams API, LocalDate, YearMonth |
| Java 14+ (optional) | Records for data classes |
| JUnit 5 | Unit testing |
| No external libraries | Demonstrate pure Java capabilities |

### 7.2 Build Configuration

**Maven (`pom.xml`):**
```xml
<properties>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
    <junit.version>5.10.0</junit.version>
</properties>
<dependencies>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>${junit.version}</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

### 7.3 Performance Considerations

| Consideration | Approach |
|--------------|----------|
| Large file handling | Use `BufferedReader` with streams for lazy loading |
| Memory efficiency | Process records as stream where possible |
| Caching | Consider caching aggregations if reused |

### 7.4 Date Handling

| Aspect | Java Implementation |
|--------|---------------------|
| Date Type | `java.time.LocalDate` |
| Month-Year | `java.time.YearMonth` |
| Parsing | `LocalDate.parse(string)` (ISO-8601 default) |
| Month Extraction | `date.getMonth()`, `date.getYear()` |
| YearMonth from Date | `YearMonth.from(date)` |
| Comparison | `isBefore()`, `isAfter()`, `compareTo()` |

---

## 8. Success Metrics

### 8.1 Functional Completeness

| Metric | Target | Measurement |
|--------|--------|-------------|
| Core methods implemented | 100% (6/6 required methods) | Code review |
| Filter operations | ≥4 filter methods | Code review |
| Advanced analytics | ≥3 additional methods | Code review |
| Error handling | All exception types handled | Test coverage |

### 8.2 Code Quality

| Metric | Target | Measurement |
|--------|--------|-------------|
| Functional programming usage | 100% for analytical methods | Code review (no for/while loops in analyzers) |
| Test coverage | ≥80% line coverage | JaCoCo coverage report |
| Documentation | All public methods have JavaDoc | Build verification |
| Code style compliance | 0 style violations | Checkstyle |

---

## 9. Sample Data Specification

### 9.1 Sample CSV File

A sample file `sales_data.csv` must be provided with:

| Attribute | Specification |
|-----------|---------------|
| **Record Count** | Minimum 100 records |
| **Date Range** | At least 12 months of data |
| **Regions** | At least 4 distinct regions (e.g., North, South, East, West) |
| **Salespersons** | At least 10 distinct salespersons |
| **Categories** | At least 5 distinct product categories |
| **Value Range** | Mix of small and large transactions ($10 - $10,000) |

### 9.2 Sample Data Generator

Include a utility class `SampleDataGenerator.java` to generate random but realistic sample data with:
- Configurable record count
- Realistic name generation (from predefined list)
- Proper date distribution across months
- Reasonable price/quantity combinations

### 9.3 Malformed Data Sample

Include a separate `sales_data_errors.csv` with intentional errors for testing:
- Missing fields
- Invalid dates (e.g., "2024-13-45")
- Negative quantities
- Non-numeric values in numeric fields (e.g., "abc" for quantity)
- Empty rows

---

## 10. Test Requirements

### 10.1 Unit Test Coverage

| Component | Test Focus |
|-----------|------------|
| `SaleRecord` | Immutability, equals/hashCode, toString, validation |
| `SalesDataLoader` | Valid parsing, error handling, edge cases |
| `SalesAnalyzer` (each method) | Correct calculations, empty input, single record |
| `FilterMethods` | Single filters, combined filters, no matches |

### 10.2 Test Scenarios

| Scenario | Description |
|----------|-------------|
| Empty file | Handle gracefully, return empty results |
| Single record | All methods work with minimal data |
| Duplicate data | Aggregations handle duplicates correctly |
| Boundary dates | Date range filters include boundary dates correctly |
| Tie-breaking | Top N handles ties consistently |
| Large dataset | Performance with 10,000+ records |

---

## 11. Deliverables

| Deliverable | Description |
|-------------|-------------|
| Java Source Code | Complete implementation in `src/main/java` |
| Unit Tests | Comprehensive JUnit 5 tests in `src/test/java` |
| Maven Build | `pom.xml` with all configurations |
| Sample Data | `sales_data.csv` and `sales_data_errors.csv` |
| README.md | Setup instructions, build commands, usage examples |
| Demo Output | Sample output from running the Main program |

---

## 12. Open Questions

| ID | Question | Status |
|----|----------|--------|
| OQ1 | Should parallel streams be demonstrated as an optional enhancement? | Open |
| OQ2 | Should the application support custom date formats or only YYYY-MM-DD? | Default: YYYY-MM-DD only |
| OQ3 | Should currency formatting be locale-aware? | Open |

---

## Appendix A: Java Stream Operations Reference

### Required Stream Operations

```java
// filter() - Select elements matching a condition
sales.stream()
    .filter(sale -> sale.getRegion().equals("North"))

// map() - Transform elements
sales.stream()
    .map(SaleRecord::getTotalAmount)

// collect() with groupingBy - Group elements
sales.stream()
    .collect(Collectors.groupingBy(SaleRecord::getRegion))

// collect() with groupingBy + summingDouble - Group and sum
sales.stream()
    .collect(Collectors.groupingBy(
        SaleRecord::getRegion,
        Collectors.summingDouble(SaleRecord::getTotalAmount)
    ))

// collect() with summarizingDouble - Statistical summary
sales.stream()
    .collect(Collectors.summarizingDouble(SaleRecord::getTotalAmount))

// reduce() - Combine elements
sales.stream()
    .map(SaleRecord::getTotalAmount)
    .reduce(0.0, Double::sum)

// sorted() - Order elements
sales.stream()
    .sorted(Comparator.comparing(SaleRecord::getDate))

// limit() - Take first N elements
sales.stream()
    .limit(10)

// Nested groupingBy - Multi-dimensional grouping
sales.stream()
    .collect(Collectors.groupingBy(
        SaleRecord::getRegion,
        Collectors.groupingBy(
            SaleRecord::getProductCategory,
            Collectors.summingDouble(SaleRecord::getTotalAmount)
        )
    ))
```

---

## Appendix B: Expected Output Format Examples

### Total Sales by Region
```
╔═══════════════════════════════════════════╗
║         TOTAL SALES BY REGION             ║
╠═══════════════╦═══════════════════════════╣
║ Region        ║ Total Sales               ║
╠═══════════════╬═══════════════════════════╣
║ North         ║ $150,000.00               ║
║ South         ║ $120,000.00               ║
║ East          ║  $95,000.00               ║
║ West          ║ $180,000.00               ║
╠═══════════════╬═══════════════════════════╣
║ TOTAL         ║ $545,000.00               ║
╚═══════════════╩═══════════════════════════╝
```

### Top Salespersons
```
╔═══════════════════════════════════════════╗
║          TOP 5 SALESPERSONS               ║
╠═════╦════════════════════╦════════════════╣
║ Rank║ Salesperson        ║ Total Sales    ║
╠═════╬════════════════════╬════════════════╣
║  1  ║ Alice Johnson      ║ $50,000.00     ║
║  2  ║ Bob Smith          ║ $45,000.00     ║
║  3  ║ Carol Davis        ║ $42,000.00     ║
║  4  ║ David Wilson       ║ $38,500.00     ║
║  5  ║ Emma Brown         ║ $35,750.00     ║
╚═════╩════════════════════╩════════════════╝
```

### Summary Report
```
═══════════════════════════════════════════════════════════════
                    SALES SUMMARY REPORT
                 Generated: 2024-12-21 14:30:00
═══════════════════════════════════════════════════════════════

OVERVIEW
────────────────────────────────────────────────────────────────
Total Transactions:     1,250
Total Revenue:          $545,000.00
Average Sale:           $436.00
Date Range:             2024-01-01 to 2024-12-20

TOP PERFORMERS
────────────────────────────────────────────────────────────────
Top Region:             West ($180,000.00)
Top Category:           Electronics ($175,000.00)
Top Salesperson:        Alice Johnson ($50,000.00)

MONTHLY TREND
────────────────────────────────────────────────────────────────
2024-01: $40,000.00  ████████░░░░░░░░
2024-02: $42,500.00  ████████░░░░░░░░
2024-03: $38,000.00  ███████░░░░░░░░░
...

═══════════════════════════════════════════════════════════════
```

---

*End of PRD*
