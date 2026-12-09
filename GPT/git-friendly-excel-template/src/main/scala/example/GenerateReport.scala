package example

import java.io.{File, FileOutputStream}
import java.nio.file.{Files, Paths}
import java.time.LocalDate

import org.apache.poi.ss.usermodel.{Cell, FillPatternType, IndexedColors, Row, WorkbookFactory}
import org.apache.poi.xssf.usermodel.XSSFWorkbook

object GenerateReport {
  private val templateResource = "/templates/monthly-report.xlsx"
  private val templateFile = Paths.get("src/main/resources" + templateResource)

  def main(args: Array[String]): Unit = {
    if (args.contains("--create-template")) {
      createStarterTemplate()
      println("Created starter template: " + templateFile.toAbsolutePath)
    } else {
      generateReport()
    }
  }

  private def createStarterTemplate(): Unit = {
    Files.createDirectories(templateFile.getParent)
    val workbook = new XSSFWorkbook()
    try {
      val sheet = workbook.createSheet("Monthly report")
      val titleStyle = workbook.createCellStyle()
      val titleFont = workbook.createFont()
      titleFont.setBold(true)
      titleFont.setFontHeightInPoints(16.toShort)
      titleStyle.setFont(titleFont)

      val headerStyle = workbook.createCellStyle()
      headerStyle.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex)
      headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND)
      val headerFont = workbook.createFont()
      headerFont.setBold(true)
      headerStyle.setFont(headerFont)

      val title = sheet.createRow(0).createCell(0)
      title.setCellValue("Monthly customer report")
      title.setCellStyle(titleStyle)

      val header = sheet.createRow(2)
      header.createCell(0).setCellValue("Customer")
      header.createCell(1).setCellValue("Report date")
      header.createCell(2).setCellValue("Amount")
      (0 to 2).foreach(i => header.getCell(i).setCellStyle(headerStyle))

      sheet.setColumnWidth(0, 28 * 256)
      sheet.setColumnWidth(1, 18 * 256)
      sheet.setColumnWidth(2, 16 * 256)
      sheet.createFreezePane(0, 3)

      val out = new FileOutputStream(templateFile.toFile)
      try workbook.write(out) finally out.close()
    } finally workbook.close()
  }

  private def generateReport(): Unit = {
    val resource = Option(getClass.getResourceAsStream(templateResource)).getOrElse {
      throw new IllegalStateException(
        "Template not found. Run: mvn exec:java -Dexec.args=\"--create-template\"; then commit the generated .xlsx file."
      )
    }

    val workbook = WorkbookFactory.create(resource)
    try {
      val sheet = workbook.getSheet("Monthly report")
      if (sheet == null) throw new IllegalStateException("Missing sheet: Monthly report")

      val row = getOrCreateRow(sheet, 3)
      setText(getOrCreateCell(row, 0), "Example customer")
      setText(getOrCreateCell(row, 1), LocalDate.now().toString)
      getOrCreateCell(row, 2).setCellValue(1234.56)

      val outputDir = Paths.get("target/generated")
      Files.createDirectories(outputDir)
      val output = outputDir.resolve("monthly-report.xlsx")
      val stream = new FileOutputStream(output.toFile)
      try workbook.write(stream) finally stream.close()
      println("Generated workbook: " + output.toAbsolutePath)
    } finally {
      workbook.close()
      resource.close()
    }
  }

  private def getOrCreateRow(sheet: org.apache.poi.ss.usermodel.Sheet, index: Int): Row =
    Option(sheet.getRow(index)).getOrElse(sheet.createRow(index))

  private def getOrCreateCell(row: Row, index: Int): Cell =
    Option(row.getCell(index)).getOrElse(row.createCell(index))

  private def setText(cell: Cell, value: String): Unit = cell.setCellValue(value)
}
