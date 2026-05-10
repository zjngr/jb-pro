package com.heima.springboot.entity;

import com.alibaba.fastjson.annotation.JSONField;

import java.time.LocalDate;

//用户的实体类
public class User {
    private Integer id;//用户id
    private String phone;//用户账号(电话号码)
    private String password;//用户密码
    private String username;//用户姓名
    private String sex;//用户性别
    private Integer age;//用户年龄
    private String avatar;//用户头像地址
    private String userwork;//用户的工作
    private String description;//用户的简述
    private Integer likes;//用户的获赞量
    private Integer attention;//用户的关注数
    private Integer fans;//用户的粉丝数
    private Integer posts;//用户的发布帖子数
    private Integer points;//用户获取的运动积分
    private String role;//用户是否为管理员
    private String address;  //用户所在的地区，如北京市
    private String backgroundImage;  //个人中心页面的背景图
    @JSONField(format = "yyyy-MM-dd")
    private LocalDate lastSignInTime;  //最后签到的是哪一天，如2025-11-16
    private Integer totalSignInTime;  //一共签到了多少天
    private Integer online;//用户是否在线

    //构造器
    public User(Integer id, String phone, String password, String username, String sex, Integer age, String avatar, String userwork, String description, Integer likes, Integer attention, Integer fans, Integer posts, Integer points, String role, String address, String backgroundImage, LocalDate lastSignInTime, Integer totalSignInTime, Integer online) {
        this.id = id;
        this.phone = phone;
        this.password = password;
        this.username = username;
        this.sex = sex;
        this.age = age;
        this.avatar = avatar;
        this.userwork = userwork;
        this.description = description;
        this.likes = likes;
        this.attention = attention;
        this.fans = fans;
        this.posts = posts;
        this.points = points;
        this.role = role;
        this.address = address;
        this.backgroundImage = backgroundImage;
        this.lastSignInTime = lastSignInTime;
        this.totalSignInTime = totalSignInTime;
        this.online = online;
    }

    //set,get方法
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUserwork() {
        return userwork;
    }

    public void setUserwork(String userwork) {
        this.userwork = userwork;
    }

    public Integer getLikes() {
        return likes;
    }

    public void setLikes(Integer likes) {
        this.likes = likes;
    }

    public Integer getFans() {
        return fans;
    }

    public void setFans(Integer fans) {
        this.fans = fans;
    }

    public Integer getAttention() {
        return attention;
    }

    public void setAttention(Integer attention) {
        this.attention = attention;
    }

    public Integer getPosts() {
        return posts;
    }

    public void setPosts(Integer posts) {
        this.posts = posts;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getBackgroundImage() {
        return backgroundImage;
    }

    public void setBackgroundImage(String backgroundImage) {
        this.backgroundImage = backgroundImage;
    }

    public Integer getTotalSignInTime() {
        return totalSignInTime;
    }

    public void setTotalSignInTime(Integer totalSignInTime) {
        this.totalSignInTime = totalSignInTime;
    }

    public LocalDate getLastSignInTime() {
        return lastSignInTime;
    }

    public void setLastSignInTime(LocalDate lastSignInTime) {
        this.lastSignInTime = lastSignInTime;
    }

    public Integer getOnline() {
        return online;
    }

    public void setOnline(Integer online) {
        this.online = online;
    }
}
