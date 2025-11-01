package com.sky.mapper;

import com.github.pagehelper.Page;

import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;


@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     *
     * @param categoryId
     * @return
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    @Insert("insert into dish(name,category_id,price,image,description,status,create_time,update_time,create_user,update_user)" +
            " values" + "(#{name},#{categoryId},#{price},#{image},#{description},#{status},#{createTime},#{updateTime},#{createUser},#{updateUser})")
    void insert(Dish dish);


    Page<Dish> query(DishPageQueryDTO dishPageQueryDTO);

    @Delete("delete from dish where id = #{id}")
    void deleteById(long id);

    @Select("select * from dish where id = #{id}")
    Dish getById(long id);

    void update(Dish dish);

    List<Dish> list(Dish dish);

    Integer getDishCount(int status);
}
