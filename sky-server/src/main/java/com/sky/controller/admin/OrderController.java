package com.sky.controller.admin;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderStatisticsVO;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 订单
 */
@RestController("adminOrderController")
@RequestMapping("/admin/order")
@Slf4j
@Api(tags = "订单接口")
public class OrderController {

    @Autowired
    private OrderService orderService;


    @PutMapping("cancel")
    public Result cancel(@RequestBody OrdersCancelDTO ordersCancelDTO) throws Exception {

        orderService.cancel(ordersCancelDTO);

        return Result.success();
    }

    @GetMapping("statistics")
    public Result statistics(){

        OrderStatisticsVO orderStatisticsVO = orderService.statistics();

        return Result.success(orderStatisticsVO);
    }

    @PutMapping("complete/{id}")
    public Result complete(@PathVariable Long id){

        orderService.comlete(id);

        return Result.success();

    }

    @PutMapping("rejection")
    public Result complete(@RequestBody OrdersRejectionDTO ordersRejectionDTO) throws Exception {


        orderService.rejection(ordersRejectionDTO);

        return Result.success();

    }

    @PutMapping("confirm")
    public Result confirm(@RequestBody OrdersConfirmDTO ordersConfirmDTO) throws Exception {


        orderService.confirm(ordersConfirmDTO);

        return Result.success();

    }


    @GetMapping("detail/{id}")
    public Result orderDetail(@PathVariable Long id){
        OrderVO orderVO = orderService.orderDetail(id);
        return Result.success(orderVO);

    }

    @PutMapping("delivery/{id}")
    public Result delivery(@PathVariable Long id){

        orderService.delivery(id);

        return Result.success();

    }

    @GetMapping("/conditionSearch")
    public Result conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO){
        PageResult result = orderService.conditionSearch(ordersPageQueryDTO);

        return Result.success(result);
    }

}
