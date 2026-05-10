package com.heima.springboot.entity;

//餐食计划表
public class Fastplanlist {
    private Integer sid;//用户的id
    private String wid;//周几的id
    private String did;//早中晚饭的id
    private String fastname;//餐食的名称
    private Integer calorie;//卡路里
    private Integer carbohydrate;//碳水
    private Integer protein;//蛋白质

    //构造器
    public Fastplanlist(Integer sid, String wid, String did, String fastname, Integer calorie, Integer carbohydrate, Integer protein) {
        this.sid = sid;
        this.wid = wid;
        this.did = did;
        this.fastname = fastname;
        this.calorie = calorie;
        this.carbohydrate = carbohydrate;
        this.protein = protein;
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

    public String getDid() {
        return did;
    }

    public void setDid(String did) {
        this.did = did;
    }

    public String getFastname() {
        return fastname;
    }

    public void setFastname(String fastname) {
        this.fastname = fastname;
    }

    public Integer getCalorie() {
        return calorie;
    }

    public void setCalorie(Integer calorie) {
        this.calorie = calorie;
    }

    public Integer getCarbohydrate() {
        return carbohydrate;
    }

    public void setCarbohydrate(Integer carbohydrate) {
        this.carbohydrate = carbohydrate;
    }

    public Integer getProtein() {
        return protein;
    }

    public void setProtein(Integer protein) {
        this.protein = protein;
    }
}
