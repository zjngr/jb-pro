package com.heima.springboot.service;


import com.heima.springboot.entity.Fastplanlist;
import com.heima.springboot.mapper.FastplanlistMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FastplanlistService {
    @Autowired
    private FastplanlistMapper fastplanlistMapper;


    //添加新的餐食计划
    public void insertfastplan(Fastplanlist fastplanlist) {
        fastplanlistMapper.insertfastplan(fastplanlist);
    }


    //删除指定的餐食计划
    public void deletefastplan(Integer sid, String wid, String did,String fastname) {
        fastplanlistMapper.deletefastplan(sid,wid,did,fastname);
    }

    //根据指定数据查找对应的餐食列表
    public List<Fastplanlist> selectfastplan(Integer sid, String wid, String did) {
        return  fastplanlistMapper.selectfastplan(sid,wid,did);
    }
}
