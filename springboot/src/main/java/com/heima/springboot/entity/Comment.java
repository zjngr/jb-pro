package com.heima.springboot.entity;

public class Comment {
    private Integer sid;//发布评论的用户id
    private Integer pid;//被评论的帖子id
    private String  content;//帖子的具体内容

    //构造器
    public Comment(Integer sid, Integer pid, String content) {
        this.sid = sid;
        this.pid = pid;
        this.content = content;
    }

    //setget方法
    public Integer getSid() {
        return sid;
    }

    public void setSid(Integer sid) {
        this.sid = sid;
    }

    public Integer getPid() {
        return pid;
    }

    public void setPid(Integer pid) {
        this.pid = pid;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
