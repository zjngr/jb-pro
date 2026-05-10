package com.heima.springboot.controller;

import com.heima.springboot.common.Result;
import com.heima.springboot.entity.Excerciseplanlist;
import com.heima.springboot.service.ExcerciseplanlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/Excerciseplanlist")
public class ExcerciseplanlistController {
    @Autowired
    private ExcerciseplanlistService excerciseplanlistService;

    /*
    * 添加新的计划
    * */
    @PostMapping("/insertExcerciseplanlist")
    public Result insertExcerciseplanlist(@RequestBody Excerciseplanlist excerciseplanlist){
        excerciseplanlist.setIsok(0);
        excerciseplanlistService.insertExcerciseplanlist(excerciseplanlist);
        return Result.success();
    }

    /*
    * 查询用户id和对应周的对应训练计划
    * */
    @GetMapping("/selectExcerciseplanlist")
    public Result selectExcerciseplanlist(
            @RequestParam(value = "sid") Integer sid,
            @RequestParam(value = "wid") String wid){
        List<Excerciseplanlist> list=excerciseplanlistService.selectExcerciseplanlist(sid,wid);
        return Result.success(list);
    }

    /*
     * 删除对应的计划
     * */
    @DeleteMapping("/deleteExcerciseplanlist")
    public Result deleteExcerciseplanlist(
            @RequestParam(value = "sid") Integer sid,
            @RequestParam(value = "wid") String wid,
            @RequestParam(value = "actionname") String actionname){
        excerciseplanlistService.deleteExcerciseplanlist(sid,wid,actionname);
        return Result.success();
    }

    /*
    * 更新数据
    * */
    @PutMapping("/updateExcerciseplanlist")
    public Result updateExcerciseplanlist(@RequestBody Excerciseplanlist excerciseplanlist){
        excerciseplanlistService.updateExcerciseplanlist(excerciseplanlist);
        return Result.success();
    }
}
