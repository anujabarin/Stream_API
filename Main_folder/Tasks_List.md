# Tasks: Sales Analytics Application

## Project Overview
Build a cross-platform sales analytics tool to process CSV data using functional programming paradigms (Java Streams and Python Functional Tools).

## Relevant Files

### Java Implementation (Maven/Gradle Structure)
- `src/main/java/models/SaleRecord.java` - Data model (Fields: id, date, region, salesperson, category, qty, price, total).
- `src/main/java/loader/SalesDataLoader.java` - Resilient CSV parsing using Streams.
- `src/main/java/analytics/SalesAnalyzer.java` - Aggregation logic (groupingBy, summingDouble).
- `src/main/java/reports/ReportGenerator.java` - Logic for file writing and console output.
- `src/main/java/Main.java` - Application entry point to demonstrate functionality.
- `src/test/java/analytics/SalesAnalyzerTest.java` - Unit tests.

### Python Implementation
- `src/models/sale_record.py` - `@dataclass` implementation.
- `src/loader/sales_data_loader.py` - CSV processing with exception handling.
- `src/analytics/sales_analyzer.py` - Functional processing (map, filter, reduce).
- `src/main.py` - Script entry point.
- `tests/test_sales_analyzer.py` - Pytest-based unit tests.

### Shared Resources
- `data/sales_data.csv` - Input source.
- `outputs/sales_summary.txt` - Generated report.

---

## Task List

### 1.0 Project Initialization and Domain Modeling
- [ ] 1.1 Set up Java project (Maven/Gradle) and Python virtual environment (`venv`).
- [ ] 1.2 Implement `SaleRecord` in Java with appropriate data types (e.g., `LocalDate` for dates, `double` for amounts).
- [ ] 1.3 Implement `SaleRecord` in Python using `@dataclass`.

### 2.0 Resilient Data Loading
- [ ] 2.1 Implement `SalesDataLoader` to read CSV rows as a Stream/Generator.
- [ ] 2.2 Add parsing logic to skip malformed rows (e.g., header rows or empty lines) and log errors to console.
- [ ] 2.3 Handle `FileNotFoundException` and IO errors gracefully.

### 3.0 Functional Analytical Operations
- [ ] 3.1 **Regional Analysis:** Implement `getTotalSalesByRegion()` using `groupingBy` and `summingDouble`.
- [ ] 3.2 **Category Statistics:** Implement `getAverageSaleByCategory()` using averaging collectors.
- [ ] 3.3 **Performance Ranking:** Implement `getTopSalespersons(n)` to sort by revenue and limit results.
- [ ] 3.4 **Trend Analysis:** Implement `getMonthlySalesTrend()` to group revenue by Month/Year.
- [ ] 3.5 **Filtering:** Implement `getSalesByDateRange()` and `generateSummaryReport()`.

### 4.0 Testing and Execution
- [ ] 4.1 Write unit tests for all `SalesAnalyzer` methods using JUnit (Java) and Pytest (Python).
- [ ] 4.2 Create a `Main` program that loads the sample CSV and prints all analytical results to the console.
- [ ] 4.3 Ensure no imperative loops (`for`, `while`) are used in data processing logic.

## Technical Notes
- **Java Testing:** Use `mvn test` or `./gradlew test`. Tests must reside in `src/test/java`.
- **Python Testing:** Use `pytest` from the project root.
- **Constraint:** All data transformations must use the Streams API (Java) or Functional Tools (Python).