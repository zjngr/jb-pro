package com.heima.springboot.mapper;

import com.heima.springboot.entity.Fastplanlist;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FastplanlistMapper {

    /*
    * 添加新的餐食计划
    * */
    void insertfastplan(Fastplanlist fastplanlist);

    /*
    * 删除指定的餐食计划
    * */
    @Delete("DELETE FROM `fastplanlist` WHERE sid=#{sid} and wid=#{wid} and did=#{did} and fastname=#{fastname}")
    void deletefastplan(Integer sid, String wid, String did, String fastname);

    /*
    *根据指定数据查询餐食计划
    * */
    @Select("SELECT * FROM `fastplanlist` WHERE sid=#{sid} and wid=#{wid} and did=#{did}")
    List<Fastplanlist> selectfastplan(Integer sid, String wid, String did);
}
