package com.heima.springboot.entity;

public class Likeslist {
    private Integer sid;//点赞的用户id
    private Integer pid;//被点赞的帖子id

    //构造器
    public Likeslist(Integer sid, Integer pid) {
        this.sid = sid;
        this.pid = pid;
    }

    //getset方法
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
}
