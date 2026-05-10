package com.heima.springboot.controller;

import com.heima.springboot.common.Result;
import com.heima.springboot.entity.Fastplanlist;
import com.heima.springboot.service.FastplanlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fastplanlist")
public class FastplanlistController {
    @Autowired
    private FastplanlistService fastplanlistService;

    //加入新的餐食计划
    @PostMapping("/insertfastplan")
    public Result insertfastplan(@RequestBody Fastplanlist fastplanlist){
        fastplanlistService.insertfastplan(fastplanlist);
        return Result.success();
    }

    //删除指定的餐食计划
    @DeleteMapping("/deletefastplan")
    public Result deleteAttentionList(
            @RequestParam(value = "sid") Integer sid,
            @RequestParam(value = "wid") String wid,
            @RequestParam(value = "did") String did,
            @RequestParam(value = "fastname") String fastname) {
        fastplanlistService.deletefastplan(sid,wid,did,fastname);
        return Result.success();
    }

    /*
    * 根据指定的数据查找对应的餐食计划
    * */
    @GetMapping("/selectfastplan")
    public Result selectfastplan(
            @RequestParam(value = "sid") Integer sid,
            @RequestParam(value = "wid") String wid,
            @RequestParam(value = "did") String did){
        List<Fastplanlist> list=fastplanlistService.selectfastplan(sid,wid,did);
        return Result.success(list);
    }
}
