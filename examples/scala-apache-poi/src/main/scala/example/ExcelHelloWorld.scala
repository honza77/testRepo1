package example

import java.nio.file.{Files, Path, Paths}

import org.apache.poi.ss.usermodel.{Cell, CellStyle, FillPatternType, IndexedColors, Row, WorkbookFactory}
import org.apache.poi.xssf.usermodel.XSSFWorkbook

object ExcelHelloWorld {

  def main(args: Array[String]): Unit = {
    val templatePath = Paths.get("template.xlsx")
    val outputPath = Paths.get("output.xlsx")

    if (!Files.exists(templatePath)) {
      createTemplate(templatePath)
      println("Created template: " + templatePath.toAbsolutePath)
    }

    fillTemplate(templatePath, outputPath)
    readBack(outputPath)
  }

  private def createTemplate(path: Path): Unit = {
    val workbook = new XSSFWorkbook()
    try {
      val sheet = workbook.createSheet("Report")
      val headerStyle = workbook.createCellStyle()
      headerStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex)
      headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND)

      val header = sheet.createRow(0)
      setText(header.createCell(0), "Item")
      setText(header.createCell(1), "Amount")
      header.getCell(0).setCellStyle(headerStyle)
      header.getCell(1).setCellStyle(headerStyle)

      val first = sheet.createRow(1)
      setText(first.createCell(0), "Existing item")
      first.createCell(1).setCellValue(10.0)

      sheet.setColumnWidth(0, 24 * 256)
      sheet.setColumnWidth(1, 16 * 256)

      val out = Files.newOutputStream(path)
      try workbook.write(out) finally out.close()
    } finally {
      workbook.close()
    }
  }

  private def fillTemplate(templatePath: Path, outputPath: Path): Unit = {
    val workbook = WorkbookFactory.create(templatePath.toFile)
    try {
      val sheet = workbook.getSheet("Report")
      if (sheet == null) {
        throw new IllegalStateException("The template does not contain a 'Report' sheet")
      }

      val existingRow = getOrCreateRow(sheet, 1)
      setText(getOrCreateCell(existingRow, 0), "Updated item")
      getOrCreateCell(existingRow, 1).setCellValue(25.0)

      val secondRow = getOrCreateRow(sheet, 2)
      setText(getOrCreateCell(secondRow, 0), "Added item A")
      getOrCreateCell(secondRow, 1).setCellValue(12.5)

      val thirdRow = getOrCreateRow(sheet, 3)
      setText(getOrCreateCell(thirdRow, 0), "Added item B")
      getOrCreateCell(thirdRow, 1).setCellValue(7.5)

      val totalRow = getOrCreateRow(sheet, 4)
      setText(getOrCreateCell(totalRow, 0), "Total")
      getOrCreateCell(totalRow, 1).setCellFormula("SUM(B2:B4)")

      val totalStyle = workbook.createCellStyle()
      totalStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0.00"))
      totalStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN)
      totalRow.getCell(0).setCellStyle(totalStyle)
      totalRow.getCell(1).setCellStyle(totalStyle)

      workbook.getCreationHelper.createFormulaEvaluator().evaluateAll()

      val out = Files.newOutputStream(outputPath)
      try workbook.write(out) finally out.close()
    } finally {
      workbook.close()
    }
  }

  private def readBack(path: Path): Unit = {
    val workbook = WorkbookFactory.create(path.toFile)
    try {
      val sheet = workbook.getSheet("Report")
      val total = sheet.getRow(4).getCell(1).getNumericCellValue
      println("Saved workbook: " + path.toAbsolutePath)
      println("Calculated total: " + total)
    } finally {
      workbook.close()
    }
  }

  private def getOrCreateRow(sheet: org.apache.poi.ss.usermodel.Sheet, index: Int): Row = {
    val existing = sheet.getRow(index)
    if (existing != null) existing else sheet.createRow(index)
  }

  private def getOrCreateCell(row: Row, index: Int): Cell = {
    val existing = row.getCell(index)
    if (existing != null) existing else row.createCell(index)
  }

  private def setText(cell: Cell, value: String): Unit = {
    cell.setCellValue(value)
  }
}
