package com.sky.controller.user;


import com.sky.result.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import static com.sky.controller.admin.ShopController.KEY;

@RestController
@RequestMapping("/user/shop")
public class ShopController {

    @Autowired
    private RedisTemplate redisTemplate;
    @GetMapping("/status")
    @ApiOperation("获取运营状态")
    public Result getStatus(){

        Integer status = (Integer) redisTemplate.opsForValue().get(KEY);

        return Result.success(status);
    }

}
