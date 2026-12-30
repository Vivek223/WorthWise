# Net Worth Analyzer

A small Java 17 + Maven command-line application that reads a CSV file and reports total assets, liabilities, net worth, category allocation, and individual holdings.

## Requirements
- Java 17 or newer
- Maven 3.8+ (or an IDE such as IntelliJ IDEA with Maven support)

## Run
From the project directory:

```bash
mvn clean package
java -cp target/classes com.finance.Main
```

By default, it reads `data/assets.csv`.

To use another CSV file:

```bash
java -cp target/classes com.finance.Main path/to/your-assets-30dec-2026.csv
```

## CSV format
Header must be:

```csv
name,category,value,liability
```

Valid categories: `EQUITY`, `DEBT`, `REAL_ESTATE`, `GOLD`, `CASH`, `OTHER`

- `value` is a numeric amount in INR (no commas or currency symbols).
- `liability` must be `true` or `false`.
- Liabilities are subtracted from assets for net worth and excluded from asset allocation.

The included CSV contains example values. Replace them with your own before using the report. The app does not store or transmit data.
