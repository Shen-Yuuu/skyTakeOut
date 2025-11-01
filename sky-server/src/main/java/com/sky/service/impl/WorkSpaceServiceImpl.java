package com.sky.service.impl;


import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class WorkSpaceServiceImpl implements WorkSpaceService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private DishMapper dishMapper;

    @Override
    public BusinessDataVO getBusinessData(LocalDateTime begin,LocalDateTime end) {

        Double turnover = orderMapper.getAmountbyDate(begin,end, Orders.COMPLETED);
        Integer validOrderCount = orderMapper.getOrderCount(begin,end,Orders.COMPLETED);
        double orderCompletionRate = 0.0;
        Integer totalOrderCount = orderMapper.getOrderCount(begin,end,null);
        if (totalOrderCount != null && totalOrderCount != 0) {
            orderCompletionRate = (double) validOrderCount / totalOrderCount;
        }

        // 计算客单价，避免除零异常
        double unitPrice = 0.0;
        if (turnover != null && turnover != 0) {
            unitPrice = validOrderCount / turnover;
        }
        Integer newUsers = userMapper.getUserCount(begin,end);

        return BusinessDataVO.builder()
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .unitPrice(unitPrice)
                .orderCompletionRate(orderCompletionRate)
                .newUsers(newUsers)
                .build();

    }

    @Override
    public OrderOverViewVO getOverviewOrders() {

        Integer allOrders = orderMapper.getOrderCount(null,null,null);
        Integer cancelledOrders = orderMapper.getOrderCount(null,null,Orders.CANCELLED);
        Integer completedOrders = orderMapper.getOrderCount(null,null,Orders.COMPLETED);
        Integer deliveredOrders = orderMapper.getOrderCount(null,null,Orders.CONFIRMED);
        Integer refundOrders = orderMapper.getOrderCount(null, null, Orders.REFUND);

        return OrderOverViewVO.builder()
                .allOrders(allOrders)
                .cancelledOrders(cancelledOrders)
                .completedOrders(completedOrders)
                .deliveredOrders(deliveredOrders)
                .waitingOrders(refundOrders)
                .build();
    }

    @Override
    public SetmealOverViewVO getOverviewSetmeals() {

        Integer discontinued = setmealMapper.getSetmealCount(0);
        Integer sold = setmealMapper.getSetmealCount(1);

        return SetmealOverViewVO.builder()
                .discontinued(discontinued)
                .sold(sold)
                .build();
    }

    @Override
    public DishOverViewVO getOverviewDishs() {
        Integer discontinued = dishMapper.getDishCount(0);
        Integer sold = dishMapper.getDishCount(1);

        return DishOverViewVO.builder()
                .discontinued(discontinued)
                .sold(sold)
                .build();
    }
}
