package com.sky.mapper;


import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Mapper;


import java.util.List;

@Mapper
public interface SetmealDishMapper {


    void update(SetmealDish dish);

    List<Long> getSetMealIdByDishId(List<Long> ids);

    List<SetmealDish> getBySetmealId(long id);
}
