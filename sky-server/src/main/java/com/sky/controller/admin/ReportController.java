package com.sky.controller.admin;


import com.sky.result.Result;
import com.sky.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;

@RestController
@RequestMapping("/admin/report")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/turnoverStatistics")
    public Result turnoverStatistics(
            @DateTimeFormat(fallbackPatterns = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(fallbackPatterns = "yyyy-MM-dd") LocalDate end){

        return Result.success(reportService.getTurnoverStatistics(begin,end));
    }

    @GetMapping("userStatistics")
    public Result userStatistics(
            @DateTimeFormat(fallbackPatterns = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(fallbackPatterns = "yyyy-MM-dd") LocalDate end){

        return Result.success(reportService.getUserStatistics(begin,end));
    }

    @GetMapping("ordersStatistics")
    public Result ordersStatistics(
            @DateTimeFormat(fallbackPatterns = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(fallbackPatterns = "yyyy-MM-dd") LocalDate end){

        return Result.success(reportService.getOrdersStatistics(begin,end));
    }

    @GetMapping("top10")
    public Result top10(
            @DateTimeFormat(fallbackPatterns = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(fallbackPatterns = "yyyy-MM-dd") LocalDate end){

        return Result.success(reportService.getTop10(begin,end));
    }

    @GetMapping("export")
    public void export(HttpServletResponse response){

        reportService.export(response);

    }

}
