package com.heima.springboot.mapper;

import com.heima.springboot.entity.Bottle;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BottleMapper {

    /*加入新的瓶子信息*/
    void insert(Bottle bottle);

    /*删除指定瓶子的信息*/
    @Delete("delete FROM `bottle` WHERE bid=#{bid}")
    void delete(Integer bid);

    /*查找所有瓶子的信息*/
    @Select("SELECT * FROM `bottle`")
    List<Bottle> selectAll();

    /*更具用户id查找其所抛售出的所有瓶子*/
    @Select("SELECT * FROM `bottle` WHERE sid=#{sid}")
    List<Bottle> selectBySid(Integer sid);

    /*更据瓶子bid查找瓶子的信息*/
    @Select("SELECT * FROM `bottle` WHERE bid= #{bid}")
    Bottle selectByBid(Integer bid);

    /*增加一条捞起瓶子的信息*/
    void insertbottleList(Bottle bottle);

    /* 根据用户sid查找其捞起的瓶子bid*/
    @Select("SELECT `bid` FROM `bottlelist` WHERE sid=#{sid} ORDER BY bid")
    List<Integer> selectBottleListBySid(Integer sid);

    /*查询所有的瓶子信息不包括自己的*/
    @Select("SELECT * FROM `bottle` WHERE sid!=#{sid}")
    List<Bottle> selectAllnuid(Integer sid);

    /*更改瓶子的属性*/
    void update(Bottle bottle);
}
