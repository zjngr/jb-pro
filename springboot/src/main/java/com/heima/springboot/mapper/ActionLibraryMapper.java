package com.heima.springboot.mapper;

import com.heima.springboot.entity.ActionLibrary;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ActionLibraryMapper {
    /*添加新的动作*/
    void insertAction(ActionLibrary actionLibrary);

    /*删除旧的动作*/
    @Delete("DELETE  FROM `actionlibrary` WHERE aid=#{aid}")
    void deleteActionByAid(Integer aid);


    /*获取所有的数据*/
    @Select("SELECT * FROM `actionlibrary`")
    List<ActionLibrary> selectALL();
}
