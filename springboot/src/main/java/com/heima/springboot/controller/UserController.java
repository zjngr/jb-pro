package com.heima.springboot.controller;

import com.alibaba.fastjson.JSON;
import com.heima.springboot.common.Result;
import com.heima.springboot.entity.Attentionlist;
import com.heima.springboot.entity.Likeslist;
import com.heima.springboot.entity.User;
import com.heima.springboot.service.UserService;
import com.heima.springboot.utils.JWTUtils;
import com.heima.springboot.websocket.WebSocketServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private RedisTemplate<String,String>redisTemplate;

    /*
    * 根据id查找用户
    * */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable  Integer id){
        User user=userService.selectById(id);
        return Result.success(user);
    }

    /*
    * 根据昵称来查找用户
    * */
    @GetMapping("/selectByName/{name}")
    public Result selectByName(@PathVariable  String name){
        List<User> user=userService.selectByName(name);
        return Result.success(user);
    }
    /*
    * 注册方法
    * */
    @PostMapping("/register")
    public Result register (@RequestBody User user){
        user.setAge(0);
        user.setLikes(0);
        user.setAttention(0);
        user.setFans(0);
        user.setPosts(0);
        user.setPoints(0);
        user.setOnline(0);
        userService.register(user);
        return Result.success();
    }

    /*
    * 用户的登录方法
    * */
    @PostMapping("/login")
    public Result login(@RequestBody User user){
        User users=userService.login(user);
        //生成JWT令牌
        String token= JWTUtils.createToken(users.getId());
        if(users!=null){
            //存入Redis当中
            redisTemplate.opsForValue().set("TOKEN_"+token, JSON.toJSONString(users),1, TimeUnit.DAYS);
            //更新数据为在线
            users.setOnline(1);
            userService.update(users);

            //用ws通知所有的与我有过聊天的人：我上线了
             WebSocketServer.getInstance().notifyFriendsOfOnlineStatus(users.getId(),1);
        }
        return Result.success(token);
    }

    /*
    * 退出登录逻辑，将redis数据删除
    * */
    @DeleteMapping("/logout")
    public Result logout(@RequestHeader("Authorization") String token){
        redisTemplate.delete("TOKEN_"+token);
        return Result.success();
    }

    /*
    * 通过token获取用户的信息
    * */
    @GetMapping("/currentUser")
    public Result currentUser(@RequestHeader("Authorization") String token){
         //判断token是否合法
         User user=userService.checkToken(token);
         //判断是否能获取到用户信息
         if(user!=null){
             return Result.success(user);
         }else{
             return Result.error();
         }
    }

    /*
    * 更新用户信息
    * */
    @PutMapping("/update")
    public Result update(@RequestBody User user){
        userService.update(user);
        return Result.success();
    }

    /*
    * 根据用户id查找对应的点赞列表
    * */
    @GetMapping("/selectLikesList/{id}")
    public Result selectLikesList(@PathVariable Integer id){
        List<Likeslist> list=userService.selectLikesList(id);
        return Result.success(list);
    }


    /*
    * 添加新的关注数据
    * */
    @PostMapping("/insertAttention")
    public Result insertAttention(@RequestBody Attentionlist attentionlist){
        userService.insertAttention(attentionlist);
        return Result.success();
    }

    /*
     * 删除关注数据
     * */
    @DeleteMapping("/deleteAttention")
    public Result deleteAttentionList(
            @RequestParam(value = "sid") int sid,
            @RequestParam(value = "bsid") int bsid) {
        userService.deleteAttentionList(sid,bsid);
        return Result.success();
    }

    /*
    * 根据用户的id查找其对应的关注列表
    * */
    @GetMapping("/selectAttentionById/{sid}")
    public Result selectAttentionById(@PathVariable Integer sid){
        List<Attentionlist> list=userService.selectAttentionById(sid);
        return Result.success(list);
    }

   /*
   * 获取积分前十名的用户信息
   * */
    @GetMapping("/selectrankpoints")
    public Result selectrankpoints(){
        List<User> list=userService.selectrankpoints();
        return Result.success(list);
    }


    /*
     * 个人中心进行签到
     */
    @GetMapping("/dailySignIn")
    public Result dailySignIn(@RequestBody User user){
        userService.dailySignIn(user);
        return Result.success();
    }

    /*
     * 通过attentionList的bsid查找关注的用户列表
     */
    @PostMapping("/selectUsersByAttentionList")
    public Result selectUsersByAttentionList(@RequestBody List<Attentionlist> list){
        return Result.success(userService.selectUsersByAttentionList(list));
    }

    /*
     * 通过用户id查询用户排名
     */
    @GetMapping("/queryUserRankByUserId/{userId}")
    public Result queryUserRankByUserId(@PathVariable Integer userId){
        return Result.success(userService.queryUserRankByUserId(userId));
    }

    /**
     * 新增方法: 登出方法的辅助方法（更新用户信息和通知websocket）
     */
    @PutMapping("/updateAndNoticeWebSocket")
    public Result updateAndNoticeWebSocket(@RequestBody User user){
        userService.update(user);
        //通知所有好友我下线了
        WebSocketServer.getInstance().notifyFriendsOfOnlineStatus(user.getId(),0);
        return Result.success();
    }

}
