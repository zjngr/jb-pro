package com.heima.springboot.mapper;

import com.heima.springboot.entity.ChatRoom;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ChatRoomMapper {

    //根据用户的id来查找对应的好友房间
    @Select("SELECT *  FROM  `chatroom` WHERE idOne=#{id} or idTwo=#{id}")
    List<ChatRoom> selectByid(Integer id);

    //根据两个id来查找指定的聊天室
    @Select("SELECT * FROM `chatroom` WHERE idOne=#{idOne} and idTwo=#{idTwo} or idOne=#{idTwo} and idTwo=#{idOne}")
    ChatRoom selectBytwoId(Integer idOne, Integer idTwo);

    //根据id来修改整个聊天室的数据
    void updateBytwoId(ChatRoom chatRoom, Integer idOne, Integer idTwo);

    //添加新的聊天记录
    void insertChatRoom(ChatRoom chatRoom);

    //删除聊天室
    @Delete("DELETE FROM `chatroom` WHERE idOne=#{idOne} and idTwo=#{idTwo} ")
    void deleteChatRoom(Integer idOne, Integer idTwo);
}
