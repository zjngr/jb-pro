package com.heima.springboot.controller;

import cn.hutool.json.JSONUtil;
import com.heima.springboot.common.Result;
import com.heima.springboot.entity.*;
import com.heima.springboot.service.PostsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostsController {
    @Autowired
    private PostsService postsService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /*
    * 查询所有的帖子
    * */
    @GetMapping("/selectAll")
    public Result selectAll(){
       //从redis当中获取缓存
       String post=stringRedisTemplate.opsForValue().get("posts");
       //假设缓存不存在
       if(post==null){
           //读取数据库的数据
           List<Posts> posts=postsService.selectAll();
           //将数据库的数据序列化存到redis当中
           stringRedisTemplate.opsForValue().set("posts",JSONUtil.toJsonStr(posts));
           return Result.success(posts);
       }else{
           //假设存在就反序列化返回前端
           List<Posts> posts=JSONUtil.toList(JSONUtil.parseArray(post),Posts.class);
           return Result.success(posts);
       }
    }

    /*
    * 发布帖子+
    * */
    @PostMapping("/insert")
    public Result insert(@RequestBody Posts posts){
        postsService.insert(posts);
        //数据库更新则删除缓存
        stringRedisTemplate.delete("posts");
        return Result.success();
    }

    /*
    * 帖子更新
    * */
    @PutMapping("/update")
    public Result update (@RequestBody Posts posts){
        postsService.update(posts);
        //数据库更新则删除缓存
        stringRedisTemplate.delete("posts");
        return Result.success();
    }

    /*
    * 下架帖子
    * */
    @DeleteMapping("/deleteposts/{pid}")
    public Result deleteposts(@PathVariable Integer pid){
        postsService.deleteposts(pid);
        //数据库更新则删除缓存
        stringRedisTemplate.delete("posts");
        return Result.success();
    }

    /*
    * 添加新的点赞列表
    * */
    @PostMapping("/insertLikesList")
    public Result insertLikesList(@RequestBody Likeslist likeslist){
        postsService.insertLikesList(likeslist);
        return Result.success();
    }

    /*
    * 删除点赞列表
    * */
    @DeleteMapping("/deleteLikesList")
    public Result deleteLikesList(
            @RequestParam(value = "sid") int sid,
            @RequestParam(value = "pid") int pid) {
        postsService.deleteLikesList(sid,pid);
        return Result.success();
    }

    /*
    * 添加新的评论
    * */
    @PostMapping("/insertComment")
    public Result insertComment(@RequestBody Comment comment){
        postsService.insertComment(comment);
        return Result.success();
    }

    /*
    *根据帖子的id查找对应的评论列表
    * */
    @GetMapping("/selectByPid/{pid}")
    public Result selectByPid(@PathVariable Integer pid){
        List<Comment> list=postsService.selectByPid(pid);
        return Result.success(list);
    }

    /*
     * 根据用户id查找用户所创建的帖子
     */
    @GetMapping("/selectAllByUserId/{id}")
    public Result selectAllByUserId(@PathVariable Integer id){
        List<Posts> list=postsService.selectAllByUserId(id);
        return Result.success(list);
    }

}
