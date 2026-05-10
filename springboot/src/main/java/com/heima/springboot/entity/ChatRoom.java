package com.heima.springboot.entity;

//聊天室兼顾好友列表的实体类
public class ChatRoom {
    private Integer idOne;//用户A的id
    private Integer idTwo;//用户B的id
    private String lastMessage;//聊天室的最后一句话
    private Integer pinned1;//对一来说聊天是否置顶了
    private Integer pinned2;//对二来说聊天是否置顶了
    private Integer notlike1;//对一来说聊天是否拉黑了
    private Integer notlike2;//对二来说聊天是否拉黑了
    private String lasttime;//上一次消息的时间
    private Integer isfriend;//是否是好友


    //构造器
    public ChatRoom(Integer idOne, Integer idTwo, String lastMessage, Integer pinned1, Integer pinned2, Integer notlike1, Integer notlike2, String lasttime, Integer isfriend) {
        this.idOne = idOne;
        this.idTwo = idTwo;
        this.lastMessage = lastMessage;
        this.pinned1 = pinned1;
        this.pinned2 = pinned2;
        this.notlike1 = notlike1;
        this.notlike2 = notlike2;
        this.lasttime = lasttime;
        this.isfriend = isfriend;
    }

    //getset方法
    public Integer getIdOne() {
        return idOne;
    }

    public void setIdOne(Integer idOne) {
        this.idOne = idOne;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public Integer getIdTwo() {
        return idTwo;
    }

    public void setIdTwo(Integer idTwo) {
        this.idTwo = idTwo;
    }

    public Integer getPinned1() {
        return pinned1;
    }

    public void setPinned1(Integer pinned1) {
        this.pinned1 = pinned1;
    }

    public Integer getNotlike1() {
        return notlike1;
    }

    public void setNotlike1(Integer notlike1) {
        this.notlike1 = notlike1;
    }

    public Integer getPinned2() {
        return pinned2;
    }

    public void setPinned2(Integer pinned2) {
        this.pinned2 = pinned2;
    }

    public Integer getNotlike2() {
        return notlike2;
    }

    public void setNotlike2(Integer notlike2) {
        this.notlike2 = notlike2;
    }

    public String getLasttime() {
        return lasttime;
    }

    public void setLasttime(String lasttime) {
        this.lasttime = lasttime;
    }

    public Integer getIsfriend() {
        return isfriend;
    }

    public void setIsfriend(Integer isfriend) {
        this.isfriend = isfriend;
    }
}
