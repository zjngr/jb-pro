package com.heima.springboot.service;

import com.heima.springboot.entity.Announcement;
import com.heima.springboot.mapper.AnnouncementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    //查询所有公告
    public List<Announcement> selectAll() {
        return announcementMapper.selectAll();
    }

    //添加公告
    public void insert(Announcement announcement) {
        announcementMapper.insert(announcement);
    }

    //删除公告
    public void deleteById(Integer aid) {
        announcementMapper.deleteById(aid);
    }

    //添加浏览量
    @Transactional
    public void addViews(Integer sid,Integer aid) {
        Announcement announcement = announcementMapper.selectByAid(aid);  //查询公告
        announcement.setPageView(announcement.getPageView() + 1);  //阅读量加1
        announcementMapper.update(announcement); //更新公告
    }
}
