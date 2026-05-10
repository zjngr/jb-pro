package com.heima.springboot.service;

import com.heima.springboot.entity.Excerciseplanlist;
import com.heima.springboot.mapper.ExcerciseplanlistMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Service
public class ExcerciseplanlistService {
    @Autowired
    private ExcerciseplanlistMapper excerciseplanlistMapper;

    /*
    * 添加新的计划
    * */
    public void insertExcerciseplanlist(Excerciseplanlist excerciseplanlist) {
        excerciseplanlistMapper.insertExcerciseplanlist(excerciseplanlist);
    }

    /*
    * 查找用户id和周的对应计划
    * */
    public List<Excerciseplanlist> selectExcerciseplanlist(Integer sid, String wid) {
        return excerciseplanlistMapper.selectExcerciseplanlist(sid,wid);
    }

    /*
     * 删除对应的计划
     * */
    public void deleteExcerciseplanlist(Integer sid, String wid, String actionname) {
        excerciseplanlistMapper.deleteExcerciseplanlist(sid,wid,actionname);
    }

    /*
     * 更新数据
     * */
    public void updateExcerciseplanlist(Excerciseplanlist excerciseplanlist) {
        excerciseplanlistMapper.updateExcerciseplanlist(excerciseplanlist);
    }
}
