package com.heima.springboot.controller;

import cn.hutool.json.JSONUtil;
import com.heima.springboot.common.Result;
import com.heima.springboot.entity.ActionLibrary;
import com.heima.springboot.service.ActionLibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/action")
public class ActionLibraryController {
    @Autowired
    private ActionLibraryService actionLibraryService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /*
    * 添加新的动作
    * */
    @PostMapping("/insertAction")
    public Result insertAction(@RequestBody ActionLibrary actionLibrary){
        actionLibraryService.insertAction(actionLibrary);
        //后端发生了修改，则将缓存删除
        stringRedisTemplate.delete("actionLibrary");
        return Result.success();
    }

    /*
    * 删除旧的动作
    * */
    @DeleteMapping("/deleteActionByAid/{aid}")
    public Result deleteActionByAid(@PathVariable Integer aid){
        actionLibraryService.deleteActionByAid(aid);
        //后端发生了修改，则将缓存删除
        stringRedisTemplate.delete("actionLibrary");
        return Result.success();
    }

    /*
    * 获取所有的数据
    * */
    @GetMapping("/selectALL")
    public Result selectALL(){
        //查询redis当中的缓存
        String actionLibrary = stringRedisTemplate.opsForValue().get("actionLibrary");
        //判断是否存在
        if (actionLibrary == null) {
            //不存在则查询数据库
            List<ActionLibrary> list=actionLibraryService.selectALL();
            // 序列化后存入Redis
            stringRedisTemplate.opsForValue().set("actionLibrary", JSONUtil.toJsonStr(list));
            return Result.success(list);
        } else {
            // Redis 中有缓存，则直接反序列化
            List<ActionLibrary> list = JSONUtil.toList(JSONUtil.parseArray(actionLibrary), ActionLibrary.class);
            return Result.success(list);
        }
    }
}
