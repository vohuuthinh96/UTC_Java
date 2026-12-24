package com.minisupermarket.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.swing.JTable;
import javax.swing.table.TableModel;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Tien ich xuat du lieu tu JTable ra file Excel (.xlsx) su dung Apache POI.
 */
public class ExcelExportUtil {

    public static void exportTableToExcel(JTable table, String sheetName, String title, File targetFile) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);
            TableModel model = table.getModel();

            // Style tieu de lon
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);

            // Style header bang
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            setThinBorder(headerStyle);

            // Style du lieu
            CellStyle dataStyle = workbook.createCellStyle();
            setThinBorder(dataStyle);

            int rowIdx = 0;
            Row titleRow = sheet.createRow(rowIdx++);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(title);
            titleCell.setCellStyle(titleStyle);
            rowIdx++; // dong trong

            Row headerRow = sheet.createRow(rowIdx++);
            int colCount = model.getColumnCount();
            for (int c = 0; c < colCount; c++) {
                Cell cell = headerRow.createCell(c);
                cell.setCellValue(model.getColumnName(c));
                cell.setCellStyle(headerStyle);
            }

            int rowCount = model.getRowCount();
            for (int r = 0; r < rowCount; r++) {
                Row row = sheet.createRow(rowIdx++);
                for (int c = 0; c < colCount; c++) {
                    Cell cell = row.createCell(c);
                    Object val = model.getValueAt(r, c);
                    if (val instanceof Number num) {
                        cell.setCellValue(num.doubleValue());
                    } else {
                        cell.setCellValue(val == null ? "" : val.toString());
                    }
                    cell.setCellStyle(dataStyle);
                }
            }

            for (int c = 0; c < colCount; c++) {
                sheet.autoSizeColumn(c);
                sheet.setColumnWidth(c, Math.min(sheet.getColumnWidth(c) + 800, 14000));
            }

            try (FileOutputStream fos = new FileOutputStream(targetFile)) {
                workbook.write(fos);
            }
        }
    }

    private static void setThinBorder(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }
}
