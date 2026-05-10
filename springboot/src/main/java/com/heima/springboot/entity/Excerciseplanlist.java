package com.heima.springboot.entity;

public class Excerciseplanlist {
    private Integer sid;//用户的id
    private String wid;//周几的id
    private String actionname;//动作的名称
    private String actiontimes;//动作的组数
    private Integer freetime;//休息的时间
    private Integer calorie;//消耗的卡路里
    private Integer  plantime;//预计消耗的时间
    private String  video;//演示视频的地址
    private Integer  isok;//是否完成

    //构造器
    public Excerciseplanlist(Integer sid, String wid, String actionname, String actiontimes, Integer freetime, Integer calorie, Integer plantime, String video, Integer isok) {
        this.sid = sid;
        this.wid = wid;
        this.actionname = actionname;
        this.actiontimes = actiontimes;
        this.freetime = freetime;
        this.calorie = calorie;
        this.plantime = plantime;
        this.video = video;
        this.isok = isok;
    }

    //getset方法
    public Integer getSid() {
        return sid;
    }

    public void setSid(Integer sid) {
        this.sid = sid;
    }

    public String getWid() {
        return wid;
    }

    public void setWid(String wid) {
        this.wid = wid;
    }

    public String getActionname() {
        return actionname;
    }

    public void setActionname(String actionname) {
        this.actionname = actionname;
    }

    public String getActiontimes() {
        return actiontimes;
    }

    public void setActiontimes(String actiontimes) {
        this.actiontimes = actiontimes;
    }

    public Integer getFreetime() {
        return freetime;
    }

    public void setFreetime(Integer freetime) {
        this.freetime = freetime;
    }

    public Integer getCalorie() {
        return calorie;
    }

    public void setCalorie(Integer calorie) {
        this.calorie = calorie;
    }

    public Integer getPlantime() {
        return plantime;
    }

    public void setPlantime(Integer plantime) {
        this.plantime = plantime;
    }

    public String getVideo() {
        return video;
    }

    public void setVideo(String video) {
        this.video = video;
    }

    public Integer getIsok() {
        return isok;
    }

    public void setIsok(Integer isok) {
        this.isok = isok;
    }
}
