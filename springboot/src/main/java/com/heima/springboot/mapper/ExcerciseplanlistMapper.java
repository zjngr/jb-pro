package com.heima.springboot.mapper;


import com.heima.springboot.entity.Excerciseplanlist;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ExcerciseplanlistMapper {

    /*添加新的计划*/
    void insertExcerciseplanlist(Excerciseplanlist excerciseplanlist);

    /*查找用户id和周的对应计划*/
    @Select("SELECT  * FROM  `excerciseplanlist` WHERE sid=#{sid} and wid=#{wid}")
    List<Excerciseplanlist> selectExcerciseplanlist(Integer sid, String wid);

    /*删除对应的计划*/
    @Delete("DELETE  FROM  `excerciseplanlist` WHERE sid=#{sid} and wid=#{wid} and actionname=#{actionname}")
    void deleteExcerciseplanlist(Integer sid, String wid, String actionname);

    /* 更新数据*/
    void updateExcerciseplanlist(Excerciseplanlist excerciseplanlist);
}
