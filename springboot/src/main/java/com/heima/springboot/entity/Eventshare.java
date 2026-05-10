package com.heima.springboot.entity;


//活动实体类
public class Eventshare {
    private Integer aid;//活动的id
    private String aname;//活动的名称
    private String alocation;//活动的地点
    private String adatatime;//活动的日期时间
    private String matchurl;//比赛的官网地址
    private String matchtype;//比赛的类型
    private String acontent;//比赛的具体内容
    private String image;//比赛海报的图片地址

    //构造器
    public Eventshare(Integer aid, String aname, String alocation, String adatatime, String matchurl, String matchtype, String acontent, String image) {
        this.aid = aid;
        this.aname = aname;
        this.alocation = alocation;
        this.adatatime = adatatime;
        this.matchurl = matchurl;
        this.matchtype = matchtype;
        this.acontent = acontent;
        this.image = image;
    }

    //GET   SET方法
    public Integer getAid() {
        return aid;
    }

    public void setAid(Integer aid) {
        this.aid = aid;
    }

    public String getAname() {
        return aname;
    }

    public void setAname(String aname) {
        this.aname = aname;
    }

    public String getAlocation() {
        return alocation;
    }

    public void setAlocation(String alocation) {
        this.alocation = alocation;
    }

    public String getAdatatime() {
        return adatatime;
    }

    public void setAdatatime(String adatatime) {
        this.adatatime = adatatime;
    }

    public String getMatchurl() {
        return matchurl;
    }

    public void setMatchurl(String matchurl) {
        this.matchurl = matchurl;
    }

    public String getMatchtype() {
        return matchtype;
    }

    public void setMatchtype(String matchtype) {
        this.matchtype = matchtype;
    }

    public String getAcontent() {
        return acontent;
    }

    public void setAcontent(String acontent) {
        this.acontent = acontent;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}
