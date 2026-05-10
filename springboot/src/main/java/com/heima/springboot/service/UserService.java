package com.heima.springboot.service;

import com.alibaba.fastjson.JSON;
import com.heima.springboot.entity.Attentionlist;
import com.heima.springboot.entity.Likeslist;
import com.heima.springboot.entity.User;
import com.heima.springboot.exception.CustomException;
import com.heima.springboot.mapper.UserMapper;
import com.heima.springboot.utils.JWTUtils;
import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate<String,String> redisTemplate;

    /*用户注册方法*/
    public void register(User user) {
        //账号是否重复
        String phone=user.getPhone();//获取账号
        //判断账号是否存在
        User dbemployee=userMapper.selectByPhone(phone);
        //重复则报错
        if(dbemployee!=null){
            throw new CustomException("500","账号已存在,请更换别的账号");
        }
        //不重复则保存进入数据库
        userMapper.insert(user);//保存进数据库
    }

    /*用户登录的方法*/
    public User login(User user) {
        String phone=user.getPhone();//获取账号
        //判断账号是否存在
        User dbemployee=userMapper.selectByPhone(phone);
        if(dbemployee==null){
            throw new CustomException("500","账号不存在");
        }
        //判断密码是否存在
        String password=dbemployee.getPassword();//获取账号密码
        if(!(user.getPassword().equals(password))){//密码不对应
            throw new CustomException("500","账号或密码不对应");
        }
        return dbemployee;//找到用户返回
    }

    /*
    * 根据id查询用户
    * */
    public User selectById(Integer id) {
        return userMapper.selectById(id);
    }

    /*
    * 更新用户信息
    * */
    public void update(User user) {
      userMapper.update(user);
    }

    /*
    * 根据用户的id查找对应的点赞列表
    * */
    public List<Likeslist> selectLikesList(Integer id) {
        return userMapper.selectLikesList(id);
    }

    /*
    * 添加新的关注数据
    * */
    public void insertAttention(Attentionlist attentionlist) {userMapper.insertAttention(attentionlist);}

    /*
    * 删除关注数据
    * */
    public void deleteAttentionList(int sid, int bsid) {userMapper.deleteAttentionList(sid,bsid);}

    /*
    * 根据用户的id查找对应的关注列表
    * */
    public List<Attentionlist> selectAttentionById(Integer sid) {return userMapper.selectAttentionById(sid);}

    /*
    * 积分前十的用户信息
    * */
    public List<User> selectrankpoints() {return userMapper.selectrankpoints();}


    /*
     * 根据昵称来查找用户
     * */
    public  List<User> selectByName(String name) {return userMapper.selectByName(name);}

    /*
     * 个人中心进行签到
     */
    public void dailySignIn(User user) {
        userMapper.update(user);  //更新用户信息
    }

    /*
     * 通过attentionList的bsid查找关注的用户列表
     */
    public Object selectUsersByAttentionList(List<Attentionlist> list) {
        List<User> usersList= list.stream().map(item->userMapper.selectById(item.getBsid())).collect(Collectors.toList());
        return usersList;
    }

    /*
     * 通过用户id查询用户排名
     */
    public Integer queryUserRankByUserId(Integer userId) {
        return userMapper.queryUserRankByUserId(userId);
    }


    //判断token的合法性
    public User checkToken(String token) {
        //1.1判断是否为空
        if(StringUtil.isBlank(token)){
            return null;
        }
        //1.2选取工具类进行解密
        Map<String,Object> stringObjectMap= JWTUtils.checkToken(token);
        //检查Token是否存在
        if(stringObjectMap==null){
            return null;
        }
        //如果都通过，就获取到用户的个人信息
        String userJson = redisTemplate.opsForValue().get("TOKEN_" + token);
        //如果token过期了,则返回null
        if(StringUtil.isBlank(userJson)){
            return null;
        }
        //把token解析成对象
        User user = JSON.parseObject(userJson, User.class);

        //返回用户信息
        return user;
    }



}
