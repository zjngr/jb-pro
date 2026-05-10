package com.heima.springboot.entity;

//消息列表的实体类
public class Messagelist {
    private int idOne;//用户A的id
    private int idTwo;//用户B的id
    private String text;//消息的具体内容
    private String time;//消息发送的时间
    private Integer sent;//消息是否已读
    private String picture;//图片信息的地址

    //构造器
    public Messagelist(int idOne, int idTwo, String text, String time, Integer sent, String picture) {
        this.idOne = idOne;
        this.idTwo = idTwo;
        this.text = text;
        this.time = time;
        this.sent = sent;
        this.picture = picture;
    }

    //getset方法
    public int getIdOne() {
        return idOne;
    }

    public void setIdOne(int idOne) {
        this.idOne = idOne;
    }

    public int getIdTwo() {
        return idTwo;
    }

    public void setIdTwo(int idTwo) {
        this.idTwo = idTwo;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public Integer getSent() {
        return sent;
    }

    public void setSent(Integer sent) {
        this.sent = sent;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }
}
