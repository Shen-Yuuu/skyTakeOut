package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {


    List<ShoppingCart> list(ShoppingCart shoppingCart);

    @Update("update shopping_cart set number = number+1 where id = #{id}")
    void updateNumberById(Long id);

    @Insert("INSERT INTO shopping_cart (id, dish_id, setmeal_id, dish_flavor, number, amount, image, name, create_time) " +
            "VALUES (#{id}, #{dishId}, #{setmealId}, #{dishFlavor}, #{number}, #{amount}, #{image}, #{name}, #{createTime})")
    void insert(ShoppingCart shoppingCart);

    List<ShoppingCart> check(ShoppingCart shoppingCart);


    @Delete("delete from shopping_cart where user_id = #{userId}")
    void clean(long userId);

}
