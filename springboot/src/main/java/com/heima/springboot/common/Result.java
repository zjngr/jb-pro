package com.heima.springboot.common;


/*
* 统一返回的包装类(统一后端返回的数据类型)
* */
public class Result {
    private String code;//返回的响应状态码
    private String msg;//响应的情况
    private Object data;//返回给前端的数据

    //响应成功的方法
    public static Result success(){
        Result result = new Result();
        result.setCode("200");
        result.setMsg("请求成功");
        return result;
    }
    //响应成功带数据的的方法
    public static Result success(Object data){
        Result result=success();
        result.setData(data);
        return result;
    }
    //返回错误的方法
    public static Result error(){
        Result result = new Result();
        result.setCode("500");
        result.setMsg("系统错误");
        return result;
    }
    //返回错误的方法
    public static Result error(String code,String msg){
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }



    //GET与SET方法
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}
