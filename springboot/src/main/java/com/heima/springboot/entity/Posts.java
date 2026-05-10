package com.heima.springboot.entity;

public class Posts {
    private Integer pid;//帖子的id
    private Integer sid;//发布的作者id
    private String time;//发布时间
    private String title;//帖子的标题
    private String content;//帖子的简介
    private String contents;//帖子的内容
    private String images;//图片的地址
    private Integer likes;//帖子的获赞数
    private Integer comments;//帖子的评论数
    private String sportType;//帖子的运动类型
    private String sporttime;//运动时间
    private Integer Calorie;//消耗的卡路里

    //构造器
    public Posts(Integer pid, Integer sid, String time, String title, String content, String contents, String images, Integer likes, Integer comments, String sportType, String sporttime, Integer calorie) {
        this.pid = pid;
        this.sid = sid;
        this.time = time;
        this.title = title;
        this.content = content;
        this.contents = contents;
        this.images = images;
        this.likes = likes;
        this.comments = comments;
        this.sportType = sportType;
        this.sporttime = sporttime;
        Calorie = calorie;
    }


    //get,set方法
    public Integer getPid() {
        return pid;
    }

    public void setPid(Integer pid) {
        this.pid = pid;
    }

    public Integer getSid() {
        return sid;
    }

    public void setSid(Integer sid) {
        this.sid = sid;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getContents() {
        return contents;
    }

    public void setContents(String contents) {
        this.contents = contents;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public Integer getLikes() {
        return likes;
    }

    public void setLikes(Integer likes) {
        this.likes = likes;
    }

    public Integer getComments() {
        return comments;
    }

    public void setComments(Integer comments) {
        this.comments = comments;
    }

    public String getSportType() {
        return sportType;
    }

    public void setSportType(String sportType) {
        this.sportType = sportType;
    }

    public String getSporttime() {
        return sporttime;
    }

    public void setSporttime(String sporttime) {
        this.sporttime = sporttime;
    }

    public Integer getCalorie() {
        return Calorie;
    }

    public void setCalorie(Integer calorie) {
        Calorie = calorie;
    }
}
