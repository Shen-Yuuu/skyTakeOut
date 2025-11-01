package com.sky.test;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.*;


public class PIOTest {

    public static void write() throws IOException {
        XSSFWorkbook excel = new XSSFWorkbook();
        XSSFSheet sheet = excel.createSheet("cast");
        XSSFRow row = sheet.createRow(0);
        row.createCell(1).setCellValue("姓名");
        row.createCell(2).setCellValue("城市");

        FileOutputStream fileOutputStream = new FileOutputStream(new File("D:\\202200810021\\cast.xlsx"));
        excel.write(fileOutputStream);

        fileOutputStream.flush();
        fileOutputStream.close();
        excel.close();

    }

    public static void read() throws Exception {
        FileInputStream in = new FileInputStream(new File("D:\\202200810021\\cast.xlsx"));
        XSSFWorkbook excel = new XSSFWorkbook(in);
        XSSFSheet sheet = excel.getSheetAt(0);
        int lastRowNum = sheet.getLastRowNum();

        for (int i = 0; i <= lastRowNum; i++) {
            XSSFRow row = sheet.getRow(i);
            XSSFCell cell1 = row.getCell(1);
            String cellValue1 = cell1.getStringCellValue();
            XSSFCell cell2 = row.getCell(2);
            String cellValue2 = cell2.getStringCellValue();

            System.out.println(cellValue1+" "+cellValue2);
        }

        in.close();
        excel.close();

    }

    public static void main(String[] args) throws Exception {
        read();
    }


}
