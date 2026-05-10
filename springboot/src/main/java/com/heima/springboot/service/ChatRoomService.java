package com.heima.springboot.service;

import com.heima.springboot.entity.ChatRoom;
import com.heima.springboot.mapper.ChatRoomMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatRoomService {
    @Autowired
    private ChatRoomMapper chatRoomMapper;


    //根据用户的id查找对应的好友房间
    public List<ChatRoom> selectByid(Integer id) {
        return chatRoomMapper.selectByid(id);
    }

    /*
     * /根据两个id来查找指定的聊天室
     * */
    public ChatRoom selectBytwoId(Integer idOne, Integer idTwo) {
        return chatRoomMapper.selectBytwoId(idOne,idTwo);
    }

    /*
     * 根据id来修改整个聊天室的数据
     * */
    public void updateBytwoId(ChatRoom chatRoom, Integer idOne, Integer idTwo) {chatRoomMapper.updateBytwoId(chatRoom,idOne,idTwo);}

    /*
     * 添加新的聊天记录
     * */
    public void insertChatRoom(ChatRoom chatRoom) {
        //判断是否重复添加了
        ChatRoom chatRooms=chatRoomMapper.selectBytwoId(chatRoom.getIdOne(),chatRoom.getIdTwo());

        if (chatRooms!=null) {return;}
        chatRoomMapper.insertChatRoom(chatRoom);
    }

    /*
     * 删除聊天室
     * */
    public void deleteChatRoom(Integer idOne, Integer idTwo) {chatRoomMapper.deleteChatRoom(idOne,idTwo);
        chatRoomMapper.deleteChatRoom(idOne,idTwo);}
}
