package com.heima.springboot.controller;

import com.heima.springboot.common.Result;
import com.heima.springboot.entity.Bottle;
import com.heima.springboot.service.BottleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bottle")
public class BottleController {
    @Autowired
    private BottleService bottleService;

    /*
    * 加入新的瓶子信息
    * */
    @PostMapping("/insert")
    public Result insert(@RequestBody Bottle bottle){
        bottle.setReplies(0);
        bottleService.insert(bottle);
        return Result.success();
    }
    /*
    * 删除指定的瓶子
    * */
    @DeleteMapping("/delete")
    public Result delete(@RequestParam(value = "bid") Integer bid) {
        bottleService.delete(bid);
        return Result.success();
    }

    /*
    * 查找所有的瓶子信息
    * */
    @GetMapping("/selectAll")
    public Result selectAll(){
        List<Bottle> list=bottleService.selectAll();
        return Result.success(list);
    }

    /*
    * 查找所有瓶子不包括自己的
    * */
    @GetMapping("/selectAllnuid/{sid}")
    public Result selectAllnuid(@PathVariable Integer sid){
        List<Bottle> list=bottleService.selectAllnuid(sid);
        return Result.success(list);
    }

    /*
    * 根据用户id查找用户抛出的所有瓶子
    * */
    @GetMapping("/selectBySid/{sid}")
    public Result selectBySid(@PathVariable Integer sid){
        List<Bottle> list=bottleService.selectBySid(sid);
        return Result.success(list);
    }

    /*
    * 根据瓶子bid查找瓶子信息
    * */
    @GetMapping("/selectByBid/{bid}")
    public Result selectByBid(@PathVariable Integer bid){
        Bottle bottle=bottleService.selectByBid(bid);
        return Result.success(bottle);
    }

    /*
     * 增加一条捞起瓶子的信息
     * */
    @PostMapping("/insertbottleList")
    public Result insertbottleList(@RequestBody Bottle bottle){
        bottleService.insertbottleList(bottle);
        return Result.success();
    }

    /*
    * 根据用户sid查找其捞起的瓶子bid
    * */
    @GetMapping("/selectBottleListBySid/{sid}")
    public Result selectBottleListBySid(@PathVariable Integer sid){
        List<Integer> list=bottleService.selectBottleListBySid(sid);
        return Result.success(list);
    }

    /*
    * 更改瓶子的属性
    * */
    @PutMapping("/updateBottle")
    public Result updateByid(@RequestBody Bottle bottle){
        bottleService.update(bottle);
        return Result.success();
    }
}
