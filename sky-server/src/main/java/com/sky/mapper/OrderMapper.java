package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Mapper
public interface OrderMapper {
    /**
     * 插入订单数据
     * @param order
     */
    void insert(Orders order);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);

    Page<Orders> query(OrdersPageQueryDTO ordersPageQueryDTO);

    @Select("select * from orders where id = #{id}")
    Orders getById(long id);

    @Select("select count(id) from orders where status = #{status}")
    Integer getCountByStatus(Integer status);

    @Select("select * from orders where status = #{status} and order_time < #{time}")
    List<Orders> getByStatusAndTimeLT(Integer status, LocalDateTime time);

    Integer getOrderCount(LocalDateTime begin, LocalDateTime end, Integer status);

    @Select("select sum(amount) from orders where order_time >= #{dateTimeBegin} and order_time <= #{dateTimeEnd} and status = #{status}")
    Double getAmountbyDate(LocalDateTime dateTimeBegin, LocalDateTime dateTimeEnd, Integer status);

    @Select("SELECT od.name , SUM(od.number) number FROM order_detail od , orders o " +
            "WHERE od.order_id = o.id AND STATUS = 5 AND o.order_time > #{begin} AND o.order_time < #{end} " +
            "GROUP BY od.name ORDER BY number DESC LIMIT 0,10")
    ArrayList<GoodsSalesDTO> getTop10(LocalDateTime begin, LocalDateTime end);
}
