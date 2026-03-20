package com.example.utils;

import com.example.dto.StudentRequestDto;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ExcelHelper {
    
    public static boolean hasExcelFormat(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && contentType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }
    
    public static List<StudentRequestDto> parseExcelFile(InputStream is) {
        List<StudentRequestDto> students = new ArrayList<>();
        
        try (Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();
            
            int rowNumber = 0;
            while (rows.hasNext()) {
                Row currentRow = rows.next();
                
                // Skip header row
                if (rowNumber == 0) {
                    rowNumber++;
                    continue;
                }
                
                // Skip empty rows
                if (isRowEmpty(currentRow)) {
                    rowNumber++;
                    continue;
                }
                
                // Extract data from cells
                Integer rollNo = getIntegerCellValue(currentRow.getCell(0));
                String name = getStringCellValue(currentRow.getCell(1));
                String email = getStringCellValue(currentRow.getCell(2));
                String password = getStringCellValue(currentRow.getCell(3));
                String location = getStringCellValue(currentRow.getCell(4));
                
                // Create StudentRequestDto
                StudentRequestDto studentRequest = new StudentRequestDto(rollNo, name, email, password, location);
                students.add(studentRequest);
                
                rowNumber++;
            }
            
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse Excel file: " + e.getMessage());
        }
        
        return students;
    }
    
    private static boolean isRowEmpty(Row row) {
        if (row == null) return true;
        
        for (int cellNum = 0; cellNum < 5; cellNum++) {
            Cell cell = row.getCell(cellNum, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            if (cell != null && cell.getCellType() != CellType.BLANK && 
                !(cell.getCellType() == CellType.STRING && cell.getStringCellValue().trim().isEmpty())) {
                return false;
            }
        }
        return true;
    }
    
    private static Integer getIntegerCellValue(Cell cell) {
        if (cell == null) return null;
        
        CellType cellType = cell.getCellType();
        if (cellType == CellType.NUMERIC) {
            return (int) cell.getNumericCellValue();
        } else if (cellType == CellType.STRING) {
            try {
                return Integer.parseInt(cell.getStringCellValue().trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
    
    private static String getStringCellValue(Cell cell) {
        if (cell == null) return "";
        
        CellType cellType = cell.getCellType();
        if (cellType == CellType.STRING) {
            return cell.getStringCellValue().trim();
        } else if (cellType == CellType.NUMERIC) {
            return String.valueOf((int) cell.getNumericCellValue());
        }
        return "";
    }
}