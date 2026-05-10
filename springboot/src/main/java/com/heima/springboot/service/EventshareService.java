package com.heima.springboot.service;


import com.heima.springboot.entity.Eventshare;
import com.heima.springboot.mapper.EventshareMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventshareService {
    @Autowired
    private EventshareMapper eventshareMapper;

    /*
    * 加入新的比赛信息
    * */
    public void insertevent(Eventshare eventshare) {
        eventshareMapper.insertevent(eventshare);
    }

    /*
    * 查询所有的比赛信息
    * */
    public List<Eventshare> selectevent() {
        return eventshareMapper.selectevent();
    }

    /*
    * 指定删除比赛的信息
    * */
    public void deleteevent(Integer aid) {
        eventshareMapper.deleteevent(aid);
    }

    /*
    * 查询最新的三项比赛
    * */
    public List<Eventshare> selectnewevent() {
       return eventshareMapper.selectnewevent();
    }
}
