package com.heima.springboot.service;

import com.heima.springboot.entity.Bottle;
import com.heima.springboot.mapper.BottleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BottleService {
    @Autowired
    private BottleMapper bottleMapper;
    /*
    * 加入新的瓶子信息
    * */
    public void insert(Bottle bottle) {
    bottleMapper.insert(bottle);
    }

    /*
    * 删除指定的瓶子信息
    * */
    public void delete(Integer bid) {
        bottleMapper.delete(bid);
    }

    /*
    * 查找所有瓶子的信息
    * */
    public List<Bottle> selectAll() {
        return bottleMapper.selectAll();
    }

    /*
    * 根据用户id查找用户抛出的所有瓶子
    * */
    public List<Bottle> selectBySid(Integer sid) {
        return bottleMapper.selectBySid(sid);
    }

    /*
     * 更据瓶子bid查找瓶子的信息
     * */
    public Bottle selectByBid(Integer bid) {
        return bottleMapper.selectByBid(bid);
    }
    /*
     * 增加一条捞起瓶子的信息
     * */
    public void insertbottleList(Bottle bottle) {
        bottleMapper.insertbottleList(bottle);
    }
    /*
     * 根据用户sid查找其捞起的瓶子bid
     * */
    public List<Integer> selectBottleListBySid(Integer sid) {
        return bottleMapper.selectBottleListBySid(sid);
    }

    /*
    * 查询瓶子不包括自己的
    * */
    public List<Bottle> selectAllnuid(Integer sid) {
        return  bottleMapper.selectAllnuid(sid);
    }

    /*
     * 更改瓶子的属性
     * */
    public void update(Bottle bottle) {bottleMapper.update(bottle);}
}
