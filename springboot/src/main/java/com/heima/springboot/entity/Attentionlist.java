package com.heima.springboot.entity;

public class Attentionlist {
    private Integer sid;//关注方的id
    private Integer bsid;//被关注方的id

    //构造器
    public Attentionlist(Integer sid, Integer bsid) {
        this.sid = sid;
        this.bsid = bsid;
    }

    //getset方法
    public Integer getSid() {
        return sid;
    }

    public void setSid(Integer sid) {
        this.sid = sid;
    }

    public Integer getBsid() {
        return bsid;
    }

    public void setBsid(Integer bsid) {
        this.bsid = bsid;
    }
}
