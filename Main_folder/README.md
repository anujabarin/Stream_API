# Sales Analytics Application

A command-line sales analytics application built in **Java** that processes CSV-based sales data using the **Java Streams API**. This application demonstrates functional programming concepts including stream operations, lambda expressions, data aggregation, and grouping operations.

## 🎯 Project Overview

This application is designed to:
- **Load and parse** sales data from CSV files with robust error handling
- **Analyze** sales using functional programming (Java Streams API)
- **Filter** data by multiple criteria with combinable predicates
- **Aggregate** and group data across multiple dimensions
- **Generate** formatted reports for console and file export

### Key Highlights

✅ **Pure Functional Programming** - All analytical methods use Java Streams (no for/while loops)  
✅ **Comprehensive Error Handling** - Gracefully handles malformed data with detailed error reporting  
✅ **Rich Analytics** - 19+ analytical methods covering various use cases  
✅ **Beautiful Output** - Formatted tables with box-drawing characters and ASCII charts  
✅ **Fully Tested** - 100+ unit tests with comprehensive coverage

---

## 📋 Prerequisites

- **Java 17** or higher (required for records and modern Streams features)
- **Apache Maven 3.6+** (for building and running the project)

### Verify Installation

```bash
java -version    # Should show Java 17+
mvn -version     # Should show Maven 3.6+
```

---

## 📁 Project Structure

```
sales-analytics/
├── src/
│   ├── main/java/com/salesanalytics/
│   │   ├── model/
│   │   │   └── SaleRecord.java          # Immutable data record
│   │   ├── loader/
│   │   │   └── SalesDataLoader.java     # CSV parsing with error handling
│   │   ├── analyzer/
│   │   │   └── SalesAnalyzer.java       # 19 analytics methods (Streams API)
│   │   ├── exception/
│   │   │   ├── MalformedCSVException.java
│   │   │   ├── InvalidDataException.java
│   │   │   └── EmptyFileException.java
│   │   ├── report/
│   │   │   └── ReportGenerator.java     # Formatted output & file export
│   │   ├── util/
│   │   │   └── SampleDataGenerator.java # Generate test data
│   │   └── Main.java                    # Demo entry point
│   └── test/java/com/salesanalytics/
│       ├── model/SaleRecordTest.java
│       ├── loader/SalesDataLoaderTest.java
│       └── analyzer/SalesAnalyzerTest.java
├── data/
│   ├── sales_data.csv                   # 150 sample records
│   └── sales_data_errors.csv            # Error test file
├── pom.xml                              # Maven build configuration
└── README.md                            # This file
```

---

## 🚀 Build Instructions

### Compile the Project

```bash
mvn clean compile
```

### Run Tests

```bash
mvn test
```

### Package as JAR

```bash
mvn package
```

---

## ▶️ Running the Application

### Using Maven

```bash
mvn exec:java -Dexec.mainClass="com.salesanalytics.Main"
```

### Using Java directly

```bash
# After compiling
java -cp target/classes com.salesanalytics.Main
```

### Using JAR (after packaging)

```bash
java -jar target/sales-analytics-1.0.0.jar
```

---

## 📊 Sample Data Format

The application expects CSV files with the following format:

```csv
transactionId,date,region,salesperson,productCategory,quantity,unitPrice,totalAmount
TXN001,2024-01-15,North,Alice Johnson,Electronics,5,299.99,1499.95
TXN002,2024-01-16,South,Bob Smith,Clothing,10,49.99,499.90
```

### Field Specifications

| Field | Type | Description | Validation |
|-------|------|-------------|------------|
| transactionId | String | Unique transaction ID | Required, non-empty |
| date | LocalDate | Transaction date | YYYY-MM-DD format |
| region | String | Geographic region | Required, non-empty |
| salesperson | String | Salesperson name | Required, non-empty |
| productCategory | String | Product category | Required, non-empty |
| quantity | int | Units sold | Positive integer |
| unitPrice | double | Price per unit | Non-negative |
| totalAmount | double | Total sale amount | Non-negative |

---

## 🔧 Key Classes

| Class | Description |
|-------|-------------|
| `SaleRecord` | Immutable Java record representing a sales transaction |
| `SalesDataLoader` | Loads and parses CSV files with skip-and-continue error handling |
| `SalesAnalyzer` | 19 analytical methods using Java Streams API |
| `ReportGenerator` | Formatted console output and file export |
| `SampleDataGenerator` | Utility to generate realistic sample data |

---

## 📈 Analytics Methods

All analytical methods use **Java Streams API** exclusively (no imperative loops):

### Core Analytics

| Method | Description | Stream Operations |
|--------|-------------|-------------------|
| `getTotalSalesByRegion()` | Total sales by region | `groupingBy()`, `summingDouble()` |
| `getAverageSaleByCategory()` | Average sale by category | `groupingBy()`, `averagingDouble()` |
| `getTopSalespersons(n)` | Top N salespersons | `groupingBy()`, `sorted()`, `limit()` |
| `getMonthlySalesTrend()` | Monthly sales totals | `groupingBy(YearMonth)`, TreeMap |
| `getSalesByDateRange()` | Filter by date range | `filter()` |
| `generateSummaryReport()` | Comprehensive report | Multiple operations |

### Filter Methods

| Method | Description |
|--------|-------------|
| `filterByRegion(region)` | Filter by region name |
| `filterByCategory(category)` | Filter by product category |
| `filterBySalesperson(name)` | Filter by salesperson |
| `filterByMinAmount(amount)` | Filter by minimum amount |
| `filterCombined(predicates...)` | Combine multiple filters with AND logic |

### Statistics & Advanced

| Method | Description |
|--------|-------------|
| `getSalesStatistics()` | DoubleSummaryStatistics (count, sum, min, max, avg) |
| `getQuantityStatistics()` | IntSummaryStatistics for quantities |
| `getSalesDistributionByRegion()` | Percentage distribution |
| `getSalesByRegionAndCategory()` | Nested grouping (region → category) |
| `getSalesByMonthAndRegion()` | Nested grouping (month → region) |
| `getYearOverYearComparison()` | Sales by year |
| `getTopProductCategories(n)` | Top N categories |

---

## 🌊 Java Streams Operations Used

```java
// filter() - Select elements matching a condition
sales.stream().filter(s -> s.region().equals("North"))

// map() - Transform elements
sales.stream().map(SaleRecord::totalAmount)

// collect() with groupingBy - Group elements
sales.stream().collect(Collectors.groupingBy(SaleRecord::region))

// groupingBy + summingDouble - Group and sum
sales.stream().collect(Collectors.groupingBy(
    SaleRecord::region,
    Collectors.summingDouble(SaleRecord::totalAmount)
))

// summarizingDouble - Statistical summary
sales.stream().collect(Collectors.summarizingDouble(SaleRecord::totalAmount))

// sorted() + limit() - Top N
sales.stream()
    .sorted(Comparator.comparing(SaleRecord::totalAmount).reversed())
    .limit(10)

// Nested groupingBy - Multi-dimensional grouping
sales.stream().collect(Collectors.groupingBy(
    SaleRecord::region,
    Collectors.groupingBy(
        SaleRecord::productCategory,
        Collectors.summingDouble(SaleRecord::totalAmount)
    )
))

// Combined predicates
Predicate<SaleRecord> combined = pred1.and(pred2).and(pred3);
sales.stream().filter(combined)
```

---

## 📄 Sample Output

> Note: Output values depend on the input data and ordering may vary.  
> If your terminal doesn't support Unicode box-drawing characters, you may see `?` instead of borders.

### Total Sales by Region
```
╔═══════════════════════════════════════════╗
║         TOTAL SALES BY REGION             ║
╠═══════════════╦═══════════════════════════╣
║ Region        ║ Total Sales               ║
╠═══════════════╬═══════════════════════════╣
║ West          ║ $20,148.06                ║
║ South         ║ $19,495.99                ║
║ North         ║ $13,829.27                ║
║ East          ║ $25,762.30                ║
╠═══════════════╬═══════════════════════════╣
║ TOTAL         ║ $79,235.62                ║
╚═══════════════╩═══════════════════════════╝
```

### Monthly Trend with ASCII Chart
```
╔═══════════════════════════════════════════════════════════════╗
║                   MONTHLY SALES TREND                          ║
╠════════════╦══════════════════╦════════════════════════════════╣
║ Month      ║ Total Sales      ║ Trend                          ║
╠════════════╬══════════════════╬════════════════════════════════╣
║ 2024-12    ║ $4,007.59        ║ ████████░░░░░░░░░░░░░░░░░░░░░░ ║
║ 2025-01    ║ $8,272.65        ║ ███████████████░░░░░░░░░░░░░░░ ║
║ 2025-02    ║ $3,895.19        ║ ███████░░░░░░░░░░░░░░░░░░░░░░░ ║
║ 2025-03    ║ $2,641.07        ║ █████░░░░░░░░░░░░░░░░░░░░░░░░░ ║
║ 2025-04    ║ $3,724.67        ║ ███████░░░░░░░░░░░░░░░░░░░░░░░ ║
╚════════════╩══════════════════╩════════════════════════════════╝
```

---

## 🧪 Testing

The project includes comprehensive unit tests:

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=SalesAnalyzerTest

# Run with coverage report (if JaCoCo configured)
mvn test jacoco:report
```

### Test Coverage

| Component | Tests | Coverage |
|-----------|-------|----------|
| SaleRecord | 25+ | Validation, parsing, equality |
| SalesDataLoader | 30+ | Loading, errors, edge cases |
| SalesAnalyzer | 40+ | All 19 methods |

---

## 📝 Error Handling

The application gracefully handles various error conditions:

| Error Type | Handling |
|------------|----------|
| File not found | Clear error message with file path |
| Empty file | EmptyFileException with details |
| Malformed rows | Skip row, log error, continue processing |
| Invalid dates | Log line number, skip row |
| Invalid numbers | Log field name, skip row |
| Negative quantities | Validation exception |

### Skip-and-Continue Mode (Default)
```java
SalesDataLoader loader = new SalesDataLoader("data.csv");
LoadResult result = loader.load();
// result.records() - valid records
// result.errors() - list of error messages
// result.skippedRows() - count of skipped rows
```

### Fail-Fast Mode
```java
SalesDataLoader loader = new SalesDataLoader("data.csv", true);
// Throws exception on first error
```

---

## 📤 Export Capabilities

```java
ReportGenerator reporter = new ReportGenerator(analyzer);

// Export summary to text file
reporter.exportSummaryToFile("report.txt");  // Creates report_20241221_143000.txt

// Export to CSV
reporter.exportSalesByRegionToCSV("by_region.csv");
reporter.exportMonthlyTrendToCSV("trend.csv");
```

---

## 🏗️ Generating Sample Data

```java
SampleDataGenerator generator = new SampleDataGenerator();
List<SaleRecord> records = generator.generate(1000);  // Generate 1000 records
SampleDataGenerator.writeToCSV(records, "data/my_data.csv");

// Or use the built-in main method
java -cp target/classes com.salesanalytics.util.SampleDataGenerator
```

---

## 📚 Dependencies

| Dependency | Version | Purpose |
|------------|---------|---------|
| Java | 17+ | Language runtime |
| JUnit Jupiter | 5.10.0 | Unit testing |
| Maven | 3.6+ | Build tool |

**No external libraries** - demonstrates pure Java capabilities.

---

## 📖 API Documentation

JavaDoc documentation is available for all public classes and methods. Generate with:

```bash
mvn javadoc:javadoc
# Open target/site/apidocs/index.html
```

---

## 🎓 Learning Objectives

This project demonstrates:

1. **Functional Programming** - Lambda expressions, method references
2. **Stream Operations** - filter, map, collect, groupingBy, reduce
3. **Data Aggregation** - summingDouble, averagingDouble, summarizingDouble
4. **Multi-dimensional Grouping** - Nested collectors
5. **Immutable Data** - Java records
6. **Error Handling** - Custom exceptions, graceful degradation
7. **Clean Architecture** - Separation of concerns
8. **Testing** - JUnit 5, parameterized tests

---

## 📄 License

This project is for educational purposes.

---

## 👥 Author

Anuja - December 2025
