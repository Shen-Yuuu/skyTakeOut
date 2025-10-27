package com.sky.mapper;


import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {

    @Insert("insert into dish_flavor(id,dish_id,name,value)"+
            " values"+"(default,#{dishId},#{name},#{value})")
    void insertFlavor(DishFlavor flavor);

    @Delete("delete from dish_flavor where dish_id = #{id}")
    void deleteByDishId(long id);

    void update(DishFlavor dishFlavor);


    List<DishFlavor> getByDishId(long id);
}
