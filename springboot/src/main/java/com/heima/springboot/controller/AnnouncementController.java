package com.heima.springboot.controller;

import com.heima.springboot.common.Result;
import com.heima.springboot.entity.Announcement;
import com.heima.springboot.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    //查询所有公告
    @GetMapping("/selectAll")
    public Result selectAll(){
        List<Announcement> list=announcementService.selectAll();
        return Result.success(list);
    }

    //添加公告
    @PostMapping("/insert")
    public Result insert(@RequestBody Announcement announcement){
       announcementService.insert(announcement);
       return Result.success();
    }

    //根据id删除公告
    @DeleteMapping("/deleteById/{aid}")
    public Result deleteAnnouncementById(@PathVariable Integer aid){
        announcementService.deleteById(aid);
        return Result.success();
    }

    //公告的浏览量加一（每个用户只能加一次）
    @PostMapping("/addViews/{sid}/{aid}")
    public Result addViews(@PathVariable Integer sid,@PathVariable Integer aid){
        announcementService.addViews(sid,aid);
        return Result.success();
    }
}
