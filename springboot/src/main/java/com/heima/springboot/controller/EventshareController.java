package com.heima.springboot.controller;

import cn.hutool.json.JSONUtil;
import com.heima.springboot.common.Result;
import com.heima.springboot.entity.Eventshare;
import com.heima.springboot.service.EventshareService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/eventshare")
public class EventshareController {
    @Autowired
    private EventshareService eventshareService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /*
    * 加入新的赛程数据
    * */
    @PostMapping("/insertevent")
    public Result insertevent (@RequestBody Eventshare eventshare) {
        eventshareService.insertevent(eventshare);
        //有数据更改则删除缓存
        stringRedisTemplate.delete("event");
        return Result.success();
    }

    /*
    * 查询所有的比赛信息
    * */
    @GetMapping("/selectevent")
    public Result selectevent () {
        //从redis获取数据
        String event=stringRedisTemplate.opsForValue().get("event");
        if(event==null){  //假设查找不到
            //从数据库获取数据
            List<Eventshare> list=eventshareService.selectevent();
            //序列化数据到redis
            stringRedisTemplate.opsForValue().set("event", JSONUtil.toJsonStr(list));
            return Result.success(list);
        }else{
            //反序列化数据返回前端
            List<Eventshare> list=JSONUtil.toList(JSONUtil.parseArray(event), Eventshare.class);
            return Result.success(list);
        }

    }

    /*
    * 指定比赛删除比赛的信息
    * */
    @DeleteMapping("/deleteevent")
    public Result deleteevent (@RequestBody Eventshare eventshare) {
        Integer aid=eventshare.getAid();
        eventshareService.deleteevent(aid);
        //有数据更改则删除缓存
        stringRedisTemplate.delete("event");
        return Result.success();
    }

    /*
    * 查询时间最新的三场比赛
    * */
    @GetMapping("/selectnewevent")
    public Result selectnewevent() {
         List<Eventshare> list= eventshareService.selectnewevent();
        return Result.success(list);
    }

}
