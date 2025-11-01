package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkSpaceService;
import com.sky.vo.*;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;


@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WorkSpaceService workSpaceService;

    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {

        ArrayList<LocalDate> dateList = new ArrayList<>();
        ArrayList<Double> turnoverList = new ArrayList<>();
        dateList.add(begin);
        Double amountbyDate = orderMapper.getAmountbyDate(LocalDateTime.of(begin, LocalTime.MIN), LocalDateTime.of(begin, LocalTime.MAX), Orders.COMPLETED);
        turnoverList.add(amountbyDate == null ? 0.0: amountbyDate);
        while(!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add(begin);
            Double amountbyDate1 = orderMapper.getAmountbyDate(LocalDateTime.of(begin, LocalTime.MIN), LocalDateTime.of(begin, LocalTime.MAX), Orders.COMPLETED);
            turnoverList.add(amountbyDate1 == null ? 0.0 : amountbyDate1);
        }


        return TurnoverReportVO.builder()
                .turnoverList(StringUtils.join(turnoverList,",") )
                .dateList(StringUtils.join(dateList,","))
                .build();
    }

    @Override
    public UserReportVO getUserStatistics(LocalDate begin,LocalDate end) {

        ArrayList<LocalDate> dateList = new ArrayList<>();
        ArrayList<Integer> newUserList = new ArrayList<>();
        ArrayList<Integer> totalUserList = new ArrayList<>();
        dateList.add(begin);

        while(!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        for (LocalDate date : dateList) {
            Integer newUser = userMapper.getUserCount(LocalDateTime.of(date,LocalTime.MIN),LocalDateTime.of(date,LocalTime.MAX));
            Integer totalUser = userMapper.getUserCount(null,LocalDateTime.of(date,LocalTime.MAX));

            newUserList.add(newUser);
            totalUserList.add(totalUser);
        }

        return UserReportVO.builder()
                .dateList(StringUtils.join(dateList,","))
                .newUserList(StringUtils.join(newUserList,","))
                .totalUserList(StringUtils.join(totalUserList,","))
                .build();
    }

    @Override
    public OrderReportVO getOrdersStatistics(LocalDate begin, LocalDate end) {

        ArrayList<LocalDate> dateList = new ArrayList<>();
        ArrayList<Integer> orderCountList = new ArrayList<>();
        ArrayList<Integer> validOrderCountList = new ArrayList<>();
        int totalOrderCount = 0;
        int validOrderCount = 0;

        dateList.add(begin);

        while(!begin.equals(end)){
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        for (LocalDate date : dateList) {
            Integer oCount = orderMapper.getOrderCount(LocalDateTime.of(date,LocalTime.MIN),LocalDateTime.of(date,LocalTime.MAX),null);
            Integer vOCount = orderMapper.getOrderCount(LocalDateTime.of(date,LocalTime.MIN),LocalDateTime.of(date,LocalTime.MAX),Orders.COMPLETED);

            orderCountList.add(oCount);
            totalOrderCount+=oCount;
            validOrderCountList.add(vOCount);
            validOrderCount+=vOCount;
        }

        double orderCompletionRate = (double) validOrderCount /totalOrderCount;

        return OrderReportVO.builder()
                .dateList(StringUtils.join(dateList,","))
                .orderCountList(StringUtils.join(orderCountList,","))
                .validOrderCountList(StringUtils.join(validOrderCountList,","))
                .validOrderCount(validOrderCount)
                .totalOrderCount(totalOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();

    }

    @Override
    public SalesTop10ReportVO getTop10(LocalDate begin, LocalDate end) {

        ArrayList<String> nameList = new ArrayList<>();
        ArrayList<Integer> numberList = new ArrayList<>();


        ArrayList<GoodsSalesDTO> goodsSalesList = orderMapper.getTop10(LocalDateTime.of(begin,LocalTime.MIN),LocalDateTime.of(end,LocalTime.MAX));

        for (GoodsSalesDTO goodsSalesDTO : goodsSalesList) {
            nameList.add(goodsSalesDTO.getName());
            numberList.add(goodsSalesDTO.getNumber());
        }

        return SalesTop10ReportVO.builder()
                .nameList(StringUtils.join(nameList,","))
                .numberList(StringUtils.join(numberList,","))
                .build();
    }

    @Override
    public void export(HttpServletResponse response) {
        LocalDate begin = LocalDate.now().minusDays(30);
        LocalDate end = LocalDate.now().minusDays(1);

        LocalDateTime begins = LocalDateTime.of(begin,LocalTime.MIN);
        LocalDateTime ends = LocalDateTime.of(end, LocalTime.MAX);

        BusinessDataVO businessData = workSpaceService.getBusinessData(begins, ends);
        InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream("temp/运营数据报表模板.xlsx");

        XSSFWorkbook excel = null;
        ServletOutputStream out = null;

        try {
            excel = new XSSFWorkbook(inputStream);

            XSSFSheet sheet = excel.getSheet("Sheet1");

            sheet.getRow(1).getCell(1).setCellValue("时间: " + begin + " 至 " + end);

            XSSFRow row = sheet.getRow(3);
            row.getCell(2).setCellValue(businessData.getTurnover());
            row.getCell(4).setCellValue(businessData.getOrderCompletionRate());
            row.getCell(6).setCellValue(businessData.getNewUsers());

            row = sheet.getRow(4);
            row.getCell(2).setCellValue(businessData.getValidOrderCount());
            row.getCell(4).setCellValue(businessData.getUnitPrice());

            for (int i = 0; i < 30; i++) {
                LocalDate date = begin.plusDays(i);
                LocalDateTime begin1 = LocalDateTime.of(date, LocalTime.MIN);
                LocalDateTime end1 = LocalDateTime.of(date, LocalTime.MAX);

                BusinessDataVO businessData1 = workSpaceService.getBusinessData(begin1, end1);

                XSSFRow row1 = sheet.getRow(7 + i);
                row1.getCell(1).setCellValue(date.toString());
                row1.getCell(2).setCellValue(businessData1.getTurnover());
                row1.getCell(3).setCellValue(businessData1.getValidOrderCount());
                row1.getCell(4).setCellValue(businessData1.getOrderCompletionRate());
                row1.getCell(5).setCellValue(businessData1.getUnitPrice());
                row1.getCell(6).setCellValue(businessData1.getNewUsers());
            }

            out = response.getOutputStream();
            excel.write(out);

        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if (out !=null){
                    out.close();
                }

                excel.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }


    }
}
