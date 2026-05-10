package com.heima.springboot.entity;


import java.util.List;



/*
* 动作库实体类
* */
public class ActionLibrary {
    private Integer aid;//动作的id
    private String name;//动作名称
    private String locationtag;//动作的位置标签
    private String goaltag;//动作的目标标签
    private String tooltag;//动作的器械标签
    private String image;//动作的图片地址
    private String video;//动作的视频地址
    private String description;//动作的要领
    private String notice;//动作的注意事项

    //构造器
    public ActionLibrary(Integer aid, String name, String locationtag, String goaltag, String tooltag, String image, String video, String description, String notice) {
        this.aid = aid;
        this.name = name;
        this.locationtag = locationtag;
        this.goaltag = goaltag;
        this.tooltag = tooltag;
        this.image = image;
        this.video = video;
        this.description = description;
        this.notice = notice;
    }

    //GET SET方法
    public Integer getAid() {
        return aid;
    }

    public void setAid(Integer aid) {
        this.aid = aid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocationtag() {
        return locationtag;
    }

    public void setLocationtag(String locationtag) {
        this.locationtag = locationtag;
    }

    public String getGoaltag() {
        return goaltag;
    }

    public void setGoaltag(String goaltag) {
        this.goaltag = goaltag;
    }

    public String getTooltag() {
        return tooltag;
    }

    public void setTooltag(String tooltag) {
        this.tooltag = tooltag;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getVideo() {
        return video;
    }

    public void setVideo(String video) {
        this.video = video;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getNotice() {
        return notice;
    }

    public void setNotice(String notice) {
        this.notice = notice;
    }
}
