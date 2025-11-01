package com.sky.controller.admin;


import com.sky.result.Result;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@RestController
@RequestMapping("/admin/workspace")
public class WorkSpaceController {

    @Autowired
    WorkSpaceService workSpaceService;

    @GetMapping("/businessData")
    public Result<BusinessDataVO> getBusinessData(){

        LocalDateTime begin = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);

        return Result.success(workSpaceService.getBusinessData(begin,end));
    }

    @GetMapping("/overviewOrders")
    public Result<OrderOverViewVO> getOverviewOrders(){

        return Result.success(workSpaceService.getOverviewOrders());
    }

    @GetMapping("/overviewSetmeals")
    public Result<SetmealOverViewVO> getOverviewSetmeals(){

        return Result.success(workSpaceService.getOverviewSetmeals());
    }

    @GetMapping("/overviewDishes")
    public Result<DishOverViewVO> getOverviewDishs(){

        return Result.success(workSpaceService.getOverviewDishs());
    }

}
