package com.heima.springboot.mapper;


import com.heima.springboot.entity.Messagelist;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;


@Mapper
public interface MessageListMapper {
    /*
     * 根据用户的id和聊天对象的id来查找对应聊天室的所有记录,并将记录通过时间来排序
     * */
    @Select("SELECT * FROM `messagelist` WHERE idOne=#{idOne} and idTwo=#{idTwo} or idOne=#{idTwo} and idTwo=#{idOne} ORDER BY time ASC")
    List<Messagelist> selectByTwoId(Integer idOne, Integer idTwo);

    /*
     * 根据用户的id来删除聊天记录
     * */
    @Delete("DELETE FROM `messagelist` WHERE idOne=#{idOne} and idTwo=#{idTwo} or idOne=#{idTwo} and idTwo=#{idOne}")
    void deleteByTwoId(Integer idOne, Integer idTwo);

    // 添加新的聊天记录//
    void insertMessaqe(Messagelist messagelist);

    //修改所有的消息为已读
    @Update(" UPDATE `messagelist` SET sent=1 WHERE idOne=#{idOne} and idTwo=#{idTwo} ")
    void updateByTwoId(Integer idOne, Integer idTwo);
}
