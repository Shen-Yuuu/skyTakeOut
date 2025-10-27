package com.sky.controller.admin;


import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/admin/dish")
@Api(tags="菜品接口设计")
public class DishController {

    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;


    @PostMapping
    @ApiOperation("新增菜品")
    public Result save(@RequestBody DishDTO dishDTO){

        dishService.save(dishDTO);
        cleanCache("dish_"+dishDTO.getCategoryId());
        return Result.success();
    }

    @GetMapping("/page")
    @ApiOperation("分页查询")
    public Result query(DishPageQueryDTO dishPageQueryDTO){

        PageResult pageResult = dishService.query(dishPageQueryDTO);

        return Result.success(pageResult);
    }

    @DeleteMapping
    @ApiOperation("删除菜品")
    public Result delete(@RequestParam List<Long> ids){

        dishService.delete(ids);
        cleanCache("dish_*");
        return Result.success();
    }

    @GetMapping("{id}")
    @ApiOperation("根据ID查询")
    public Result selectById(@PathVariable long id){

        DishVO dishVO = dishService.getByIdWithFlavor(id);

        return Result.success(dishVO);
    }

    @PutMapping
    @ApiOperation("编辑菜品")
    public Result editDish(@RequestBody DishDTO dishDTO){

        dishService.editDish(dishDTO);
        cleanCache("dish_*");
        return Result.success();
    }

    @PostMapping("status/{status}")
    @ApiOperation("改变状态")
    public Result changeDishStatus(@PathVariable Integer status, long id){

        dishService.changeDishStatus(status,id);
        cleanCache("dish_*");

        return Result.success();
    }

    @GetMapping("list")
    @ApiOperation("根据分类ID查询")
    public Result selectByCategoryId(long categoryId){

        Dish dish = new Dish();
        dish.setCategoryId(categoryId);

        List<DishVO> dishlist = dishService.listWithFlavor(dish);

        return Result.success(dishlist);
    }

    private void cleanCache(String s){
        Set keys = redisTemplate.keys(s);
        redisTemplate.delete(keys);
    }

}
