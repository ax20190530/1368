package com.hssystem.utils;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;

public class ExcelUtils {


    public static <T> void creatExcel(List<T> dataList, String sheetName, String excelUrl) {
        try {
            XSSFWorkbook workbook = new XSSFWorkbook();
            File file = new File(excelUrl + "historyMessage.xlsx");
            if (file.exists()) {
                workbook = new XSSFWorkbook(file);
                file.delete();
            }

            XSSFSheet sheet = creatSheet(workbook, sheetName);
            int rowNum = 0;
            XSSFRow row;
            row = sheet.createRow(rowNum);
            rowNum++;

            Class aClass = dataList.get(0).getClass();
            Field[] declaredFields = aClass.getDeclaredFields();
            int callNum = 0;
            for (Field declaredField : declaredFields) {
                XSSFCell cell = row.createCell(callNum);
                cell.setCellValue(declaredField.getName());
                callNum++;
            }

            for (T t : dataList) {
                callNum = 0;
                row = sheet.createRow(rowNum);
                rowNum++;
                for (Field declaredField : declaredFields) {
                    XSSFCell cell = row.createCell(callNum);
                    declaredField.setAccessible(true);
                    if (Objects.nonNull(declaredField.get(t))) {
                        cell.setCellValue(declaredField.get(t).toString());
                    }
                    callNum++;
                }
            }

            try (BufferedOutputStream outputStream = new BufferedOutputStream(new FileOutputStream(excelUrl + "历史数据.xlsx"))) {
                workbook.write(outputStream);
            } catch (Exception e) {
                e.printStackTrace();
            }

            workbook.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static XSSFSheet creatSheet(XSSFWorkbook workbook, String sheetName) {
        XSSFSheet sheet;
        if (StringUtils.isEmpty(sheetName)) {
            sheet = workbook.createSheet();
        } else {
            sheet = workbook.createSheet(sheetName);
        }

        return sheet;
    }
}
