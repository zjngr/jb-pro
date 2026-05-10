package com.heima.springboot.exception;


import com.heima.springboot.common.Result;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

//全局异常处理器
@ControllerAdvice("com.heima.springboot.controller")//表示是全局的异常管理器,以及捕获的位置
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    @ResponseBody//返回jason串
    public Result error(Exception e) {
        e.printStackTrace();//把错误信息打印到控制器
        return Result.error();
    }

    @ExceptionHandler(CustomException.class)
    @ResponseBody//返回jason串
    public Result error(CustomException e) {
        return Result.error(e.getCode(),e.getMsg());
    }
}
