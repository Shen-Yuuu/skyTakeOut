package com.sky.service.impl;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;

    @Override
    public void save(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.insert(dish);
        for (DishFlavor flavor : dishDTO.getFlavors()) {
            flavor.setDishId(dish.getId());
            dishFlavorMapper.insertFlavor(flavor);
        }


    }

    @Override
    public PageResult query(DishPageQueryDTO dishPageQueryDTO) {

        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        Page<Dish> page = dishMapper.query(dishPageQueryDTO);
        long total = page.getTotal();


        return new PageResult(total,page.getResult());
    }

    @Transactional
    public void delete(List<Long> ids) {
        if(ids!=null&& !ids.isEmpty()){
            for(long id:ids){
                Dish dish = dishMapper.getById(id);
                if(Objects.equals(dish.getStatus(), StatusConstant.ENABLE)){
                    throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
                }
            }
            List<Long> setMealId = setmealDishMapper.getSetMealIdByDishId(ids);
            if(setMealId!=null&& !setMealId.isEmpty()){
                    throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
            }

            for(long id:ids){
                dishMapper.deleteById(id);
                dishFlavorMapper.deleteByDishId(id);
            }
        }

    }

    @Override
    public void editDish(DishDTO dishDTO) {
        Dish dish = Dish.builder().id(dishDTO.getId())
                .categoryId(dishDTO.getCategoryId())
                .description(dishDTO.getDescription())
                .image(dishDTO.getImage())
                .status(dishDTO.getStatus())
                .price(dishDTO.getPrice())
                .name(dishDTO.getName())
                .build();

        dishMapper.update(dish);

        List<DishFlavor> flavors = dishDTO.getFlavors();
        for(DishFlavor flavor:flavors){
            flavor.setDishId(dishDTO.getId());
            dishFlavorMapper.update(flavor);
        }
    }

    @Override
    public DishVO getByIdWithFlavor(long id) {

        Dish dish = dishMapper.getById(id);

        List<DishFlavor> flavors = dishFlavorMapper.getByDishId(id);

        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish,dishVO);
        dishVO.setFlavors(flavors);

        return dishVO;
    }

    @Override
    public void changeDishStatus(Integer status, long id) {

        Dish dish = Dish.builder()
                    .id(id)
                    .status(status)
                    .build();

        dishMapper.update(dish);

    }

    @Override
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish d : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d,dishVO);

            //根据菜品id查询对应的口味
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(d.getId());

            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }

        return dishVOList;
    }
}
