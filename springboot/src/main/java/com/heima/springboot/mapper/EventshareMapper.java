package com.heima.springboot.mapper;


import com.heima.springboot.entity.Eventshare;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface EventshareMapper {
    /*添加新的比赛项目*/
    void insertevent(Eventshare eventshare);

    /*查询所有的比赛信息*/
    @Select("SELECT * FROM `eventshare`")
    List<Eventshare> selectevent();

    /*指定删除比赛的信息*/
    @Delete("DELETE  FROM `eventshare` WHERE aid=#{aid}")
    void deleteevent(Integer aid);

    /*查询最新的三场比赛*/
    @Select("SELECT * FROM `eventshare` ORDER BY adatatime DESC Limit 3")
    List<Eventshare> selectnewevent();
}
