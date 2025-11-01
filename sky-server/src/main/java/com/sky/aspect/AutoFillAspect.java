package com.sky.aspect;


import com.sky.annotations.AutoFill;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
@Slf4j
public class AutoFillAspect {


    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.annotations.AutoFill)")
    public void autoFillPointCut(){

    }

    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint){
        log.info("开始拦截公共字段自动填充");
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AutoFill annotation = signature.getMethod().getAnnotation(AutoFill.class);
        OperationType operationType = annotation.value();

        Object[] args = joinPoint.getArgs();

        if(args==null||args.length == 0){
            return ;
        }

        Object o = args[0];

        LocalDateTime now =LocalDateTime.now();
        long currentId = BaseContext.getCurrentId();

        try {
            Method updateTime = o.getClass().getDeclaredMethod("updateTime",LocalDateTime.class);
            Method updateUser = o.getClass().getDeclaredMethod("updateUser", long.class);
            if(operationType==OperationType.INSERT){
                Method createTime = o.getClass().getDeclaredMethod("createTime", LocalDateTime.class);
                Method createUser = o.getClass().getDeclaredMethod("createUser", long.class);
                createUser.invoke(o,currentId);
                createTime.invoke(o,now);
                updateTime.invoke(o,now);
                updateUser.invoke(o,currentId);
            }else{
                updateTime.invoke(o,now);
                updateUser.invoke(o,currentId);
            }
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        } catch (SecurityException e) {
            throw new RuntimeException(e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(e);
        } catch (InvocationTargetException e) {
            throw new RuntimeException(e);
        }


    }

}
