# Transaction Compliance Evaluator

## Prerequisites

- JDK 21
- Apache Maven

The input files are already included in the `data` directory. To use different input files, replace the existing files
while keeping their names unchanged:

- `transactions.json`
- `rules.csv`

## How to Run the Program

### Option 1: Using an IDE

1. Open the project in your preferred Java IDE.
2. Configure Java 21 as the project SDK.
3. Ensure the working directory is set to the project root.
4. Run `TransactionComplianceApplication`.

### Option 2: Without an IDE
Build the executable JAR using Maven:

```bash
mvn clean package
```

Run the application:

```bash
java -jar target/transaction-compliance-evaluator-1.0.0.jar
```

**Prerequisite:** Java 21 or later must be installed.

The executable JAR includes the application dependencies. Maven and an IDE are not required to run it.

Ensure the `data` directory containing `transactions.json` and `rules.csv` is available in the current working directory.

## How to Run the tests

Execute the following command from the project root:

```bash
mvn clean test
```

The tests cover models, input parsing, validation, rule evaluation, compliance evaluation and report formatting.

## Assumptions and Handling of Unexpected Data

- All required transaction fields and rule columns must be present.
- Transaction IDs and rule IDs must be unique.
- Transaction amounts must be valid JSON numbers and are handled using `BigDecimal`.
- Timestamps must be valid ISO-8601 instants.
- Unknown JSON properties and additional CSV columns are ignored.
- CSV column order is not fixed.
- Supported operators are `gt`, `lt`, `eq`, `neq` and `in`.
- Numeric comparisons are performed using strict greater-than and less-than semantics.
- String comparisons are case-sensitive.
- `timestamp.hour` is evaluated in UTC.
- Blank values, unsupported fields, operators, severities and invalid numeric thresholds are rejected.
- Quoted comma-separated values are supported for the `in` operator.
- Invalid input causes the application to fail with a meaningful error message rather than producing an incomplete
  report.

## What I Would Do Next With More Time

- Add support for streaming large input files.
- Improve validation reporting to collect multiple errors before rejecting input.
- Add support for structured JSON output.

## Tools Used

- Java 21
- IntelliJ IDEA
- Maven
- Jackson
- Apache Commons CSV
- JUnit 5
- ChatGPT for implementation planning, design discussions, code review and unit test development.

## Time Taken

Actual time taken: **90 minutes**.
