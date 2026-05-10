package com.heima.springboot.entity;

public class Bottle {
    private Integer bid;//瓶子的id
    private Integer sid;//发布瓶子的id
    private String title;//帖子的id
    private String content;//帖子的具体内容
    private String tag;//帖子的标签
    private String location;//发帖人的地点
private Integer replies;//瓶子收到的回复次数

    //构造器
    public Bottle(Integer bid, Integer sid, String title, String content, String tag, String location, Integer replies) {
        this.bid = bid;
        this.sid = sid;
        this.title = title;
        this.content = content;
        this.tag = tag;
        this.location = location;
        this.replies = replies;
    }

    //setget方法


    public Integer getReplies() {
        return replies;
    }

    public void setReplies(Integer replies) {
        this.replies = replies;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public Integer getBid() {
        return bid;
    }

    public void setBid(Integer bid) {
        this.bid = bid;
    }

    public Integer getSid() {
        return sid;
    }

    public void setSid(Integer sid) {
        this.sid = sid;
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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
