package com.hospital.service;

import com.hospital.dto.DoctorRegistrationRow;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ExcelExportService {
    private static final String[] HEADERS = {
            "挂号单号", "病人姓名", "医生姓名", "就诊日期", "时段", "实收费用", "状态", "创建时间"
    };
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void writeRegistrationReport(List<DoctorRegistrationRow> rows, OutputStream out) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("挂号记录");
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            for (int i = 0; i < rows.size(); i++) {
                DoctorRegistrationRow item = rows.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(nullToEmpty(item.getRegistrationNo()));
                row.createCell(1).setCellValue(nullToEmpty(item.getPatientName()));
                row.createCell(2).setCellValue(nullToEmpty(item.getDoctorName()));
                row.createCell(3).setCellValue(item.getVisitDate() == null ? "" : item.getVisitDate().toString());
                row.createCell(4).setCellValue(nullToEmpty(item.getPeriod()));
                row.createCell(5).setCellValue(item.getSourceFee() == null ? "" : item.getSourceFee().toPlainString());
                row.createCell(6).setCellValue(nullToEmpty(item.getStatus()));
                row.createCell(7).setCellValue(item.getCreateTime() == null ? "" : DATE_TIME_FORMATTER.format(item.getCreateTime()));
            }

            for (int i = 0; i < HEADERS.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
        }
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
