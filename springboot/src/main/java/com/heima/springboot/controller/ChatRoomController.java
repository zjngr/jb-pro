package com.heima.springboot.controller;


import com.heima.springboot.common.Result;
import com.heima.springboot.entity.ChatRoom;
import com.heima.springboot.service.ChatRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chatroom")
public class ChatRoomController {
    @Autowired
    private ChatRoomService chatRoomService;
    /*
    * 根据用户的id查找对应的所有好友的房间
    * */
    @GetMapping("/selectByid/{id}")
    public Result selectByid(@PathVariable Integer id) {
        List<ChatRoom> chatRooms=chatRoomService.selectByid(id);
        return Result.success(chatRooms);
    }

    /*
    * /根据两个id来查找指定的聊天室
    * */
    @GetMapping("/selectBytwoId")
    public Result selectBytwoId(
            @RequestParam(value = "idOne") Integer idOne,
            @RequestParam(value = "idTwo") Integer idTwo) {
         ChatRoom chatRoom=chatRoomService.selectBytwoId(idOne,idTwo);
         return Result.success(chatRoom);
    }

    /*
    * 根据id来修改整个聊天室的数据
    * */
    @PutMapping("/updateBytwoId")
    public Result updateBytwoId(
            @RequestBody ChatRoom chatRoom,
            @RequestParam(value = "idOne") Integer idOne,
            @RequestParam(value = "idTwo") Integer idTwo){
        chatRoomService.updateBytwoId(chatRoom,idOne,idTwo);
        return Result.success();
    }

    /*
    * 添加新的聊天记录
    * */
    @PostMapping("/insertChatRoom")
    public Result insertChatRoom(@RequestBody ChatRoom chatRoom){
        chatRoomService.insertChatRoom(chatRoom);
        return Result.success();
    }

    /*
    * 删除聊天室
    * */
    @DeleteMapping("/deleteChatRoom")
    public Result deleteChatRoom(@RequestParam(value = "idOne") Integer idOne,
                                 @RequestParam(value = "idTwo") Integer idTwo){
        chatRoomService.deleteChatRoom(idOne,idTwo);
        return Result.success();
    }
}
