package com.sky.controller.admin;



import com.sky.result.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController("adminShopController")
@RequestMapping("/admin/shop")
public class ShopController {

    public static final String KEY = "SHOP_STATUS";

    @Autowired
    private RedisTemplate redisTemplate;

    @PutMapping("{status}")
    @ApiOperation("设置shop状态")
    public Result setStatus(@PathVariable Integer status){

        redisTemplate.opsForValue().set(KEY,status);

        return Result.success();
    }


    @GetMapping("/status")
    @ApiOperation("获取shop状态")
    public Result getStatus(){

        Integer status = (Integer) redisTemplate.opsForValue().get(KEY);

        return Result.success(status);
    }

}
