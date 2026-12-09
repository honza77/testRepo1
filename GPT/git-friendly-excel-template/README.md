# Git-friendly Excel templates (Scala 2 + Apache POI)

A separate, practical example showing how to keep an Excel workbook as a versioned project asset and keep workbook-processing code separate from the template.

## Project layout

- `src/main/resources/templates/monthly-report.xlsx` — the source workbook template (create it once with the demo, inspect it in Excel, then commit it to Git).
- `src/main/scala/example/GenerateReport.scala` — loads the committed template and writes a separate generated workbook.
- `bash tools/xlsx-diff.sh` — unpacks OOXML parts so changes inside an `.xlsx` can be inspected as text.
- `.gitattributes` — tells Git to treat workbook files as binary for normal diffs (the helper script provides the readable alternative).

## Requirements

- JDK 8
- Maven 3.x
- Scala 2.12.18
- Apache POI 5.2.5

## First run: create the starter template

```bash
mvn clean compile
mvn exec:java -Dexec.args="--create-template"
```

This creates `src/main/resources/templates/monthly-report.xlsx`. Open it in Excel, adjust formatting/layout if you like, and commit that file. **After it is committed, treat it as the source template**; the application writes generated files under `target/generated/` and never overwrites the source template.

## Generate a report

```bash
mvn exec:java
```

The example loads the template from the classpath, fills the customer/date/amount cells, and writes `target/generated/monthly-report.xlsx`.

## Review template changes in Git

An `.xlsx` file is a ZIP package containing XML parts. Git's normal line diff is not useful for the binary ZIP, so this project deliberately marks it binary. To compare two versions:

```bash
bash tools/xlsx-diff.sh path/to/old.xlsx path/to/new.xlsx
```

The script extracts both workbooks into temporary directories and runs a recursive diff over their XML and relationship files. It requires `unzip` and `diff` (available on common Linux/macOS environments; on Windows use Git Bash or WSL).

For a quick check of a committed template against the previous commit:

```bash
git show HEAD~1:GPT/git-friendly-excel-template/src/main/resources/templates/monthly-report.xlsx > /tmp/old.xlsx
bash tools/xlsx-diff.sh /tmp/old.xlsx src/main/resources/templates/monthly-report.xlsx
```

XML diffs can be noisy because Excel may reorder or rewrite XML. They are useful for review, but Excel remains the authoritative way to verify layout, formulas, print settings, and appearance.

## Important habits

1. Keep source templates in `src/main/resources/templates/`.
2. Never save generated output over the source template.
3. Commit template changes in their own focused commit and describe the reason.
4. Review the XML diff and open the workbook in Excel before merging.
5. Avoid editing the same workbook concurrently in Excel and from the application.

This is intentionally a small example, not a general-purpose reporting framework. The existing `GPT/scala-apache-poi` project remains the simpler Apache POI introduction.
