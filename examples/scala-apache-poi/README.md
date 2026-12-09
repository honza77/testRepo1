# Apache POI + Scala 2 + JDK 8 example

A small Maven project demonstrating how to load an Excel `.xlsx` template, update cells, add rows, write a formula, save the workbook, and read the result back.

## Requirements

- JDK 8
- Maven 3.x
- Internet access for Maven to download dependencies

The example uses Scala 2.12.18 and Apache POI 5.2.5.

## Run

From this directory:

```bash
mvn clean compile
mvn exec:java
```

The first run creates `template.xlsx`. Every run then reads that template and writes `output.xlsx`.

Expected console output includes:

```text
Calculated total: 45.0
```

## Use your own template

1. Put your workbook in this directory and name it `template.xlsx`, or change `templatePath` in `ExcelHelloWorld.scala`.
2. Ensure the workbook contains a sheet named `Report`, or change the sheet name in the source.
3. Adjust the row and cell updates to match your template.
4. Run `mvn exec:java` to create `output.xlsx`.

The sample creates a template only when `template.xlsx` does not already exist, so an existing template is not overwritten.

## Notes on Excel formats

- `.xlsx`: use Apache POI's XSSF implementation (used by this example).
- `.xls`: use HSSF for the legacy binary Excel format. `WorkbookFactory.create(...)` can open either format when the appropriate POI components are on the classpath.
- `.xltx` / `.xlt`: template formats; load them as workbooks and save the generated result under a new output filename.

For large generated workbooks, consider POI's SXSSF streaming API. It is intended for writing large files; it is not a drop-in replacement for editing an existing template.

## Dependencies and compatibility

- Scala 2.12.18
- Apache POI 5.2.5
- Maven
- Java bytecode target: 1.8

Apache POI is open source under the Apache License 2.0.
