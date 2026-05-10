package com.heima.springboot.mapper;

import com.heima.springboot.entity.Announcement;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AnnouncementMapper {

    //查询所有公告
    @Select("select * from `announcement`")
    List<Announcement> selectAll();

    //添加公告
    void insert(Announcement announcement);

    //更新公告
    void update(Announcement announcement);

    //删除公告
    @Delete("delete from `announcement` where aid=#{aid}")
    void deleteById(Integer aid);

    //根据公告id查询公告
    @Select("select * from `announcement` where aid= #{aid}")
    Announcement selectByAid(Integer aid);
}
