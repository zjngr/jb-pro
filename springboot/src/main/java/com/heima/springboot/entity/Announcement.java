package com.heima.springboot.entity;

//公告类
public class Announcement {
    private Integer aid; //公告id
    private String title; //公告标题
    private String content;  //公告的简化内容
    private String contents;  //公告的详细内容
    private String category;  // 分类
    private String createTime;  //创建时间
    private  Integer isSpecial;  //是否是特殊公告
    private String tags;  //标签
    private String images;  // 图片
    private Long pageView;  //浏览量

    public Announcement(Integer aid, String title, String content, String contents, String category, String createTime, Integer isSpecial, String tags, String images, Long pageView) {
        this.aid = aid;
        this.title = title;
        this.content = content;
        this.contents = contents;
        this.category = category;
        this.createTime = createTime;
        this.isSpecial = isSpecial;
        this.tags = tags;
        this.images = images;
        this.pageView = pageView;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getAid() {
        return aid;
    }

    public void setAid(Integer aid) {
        this.aid = aid;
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

    public String getContents() {
        return contents;
    }

    public void setContents(String contents) {
        this.contents = contents;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public Integer getIsSpecial() {
        return isSpecial;
    }

    public void setIsSpecial(Integer isSpecial) {
        this.isSpecial = isSpecial;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public Long getPageView() {
        return pageView;
    }

    public void setPageView(Long pageView) {
        this.pageView = pageView;
    }
}
