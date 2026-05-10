package com.heima.springboot.service;

import com.heima.springboot.entity.Messagelist;
import com.heima.springboot.mapper.MessageListMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageListService {
    @Autowired
    private MessageListMapper messageListMapper;


    /*
     * 根据用户的id和聊天对象的id来查找对应聊天室的所有记录
     * */
    public List<Messagelist> selectByTwoId(Integer idOne, Integer idTwo) {
        return messageListMapper.selectByTwoId(idOne,idTwo);
    }

    /*
     * 根据用户的id来删除聊天记录
     * */
    public void deleteByTwoId(Integer idOne, Integer idTwo) {messageListMapper. deleteByTwoId(idOne,idTwo);}

    /*
     * 添加新的聊天记录
     * */
    public void insertMessaqe(Messagelist messagelist) {messageListMapper.insertMessaqe(messagelist);}

    /*
     * 修改信息为已读
     * */
    public void updateByTwoId(Integer idOne, Integer idTwo) {messageListMapper.updateByTwoId(idOne,idTwo);}

}
