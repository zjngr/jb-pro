package com.heima.springboot.controller;

import com.heima.springboot.common.Result;
import com.heima.springboot.entity.Messagelist;
import com.heima.springboot.service.MessageListService;
import com.heima.springboot.utils.JsonUtils;
import com.heima.springboot.websocket.WebSocketServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/messagelist")
public class MessageListController {
    @Autowired
    private MessageListService messageListService;

    /*
    * 根据用户的id和聊天对象的id来查找对应聊天室的所有记录
    * */
    @GetMapping("/selectByTwoId")
    public Result selectByTwoId(
            @RequestParam(value = "idOne") Integer idOne,
            @RequestParam(value = "idTwo") Integer idTwo) {
        List<Messagelist> messagelists=messageListService.selectByTwoId(idOne,idTwo);
        return Result.success(messagelists);
    }


    /*
    * 根据用户的id来删除聊天记录
    * */
    @DeleteMapping("/deleteByTwoId")
    public Result deleteByTwoId(
            @RequestParam(value = "idOne") Integer idOne,
            @RequestParam(value = "idTwo") Integer idTwo){
        messageListService. deleteByTwoId(idOne,idTwo);
        return Result.success();
    }

    /*
    * 添加新的聊天记录
    * */
    @PostMapping("/insertMessaqe")
    public Result insertMessaqe(@RequestBody Messagelist messagelist){
        messageListService.insertMessaqe(messagelist);

        //生成一个聊天信息Map对象(记录前端一个新消息所需要的所有信息）
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("type", "CHAT");
        messageData.put("senderId", messagelist.getIdOne());
        messageData.put("receiverId", messagelist.getIdTwo());
        messageData.put("text", messagelist.getText());
        messageData.put("time", messagelist.getTime());
        messageData.put("sent", messagelist.getSent());
        messageData.put("picture", messagelist.getPicture());
        if(messagelist.getPicture()!=null&& !messagelist.getPicture().isEmpty()){
            messageData.put("lastMessage", "[图片]");
        }else messageData.put("lastMessage", messagelist.getText());

        //将消息数据转换成JSON字符串
        String messageJson = JsonUtils.convertObj2Json(messageData);
        //通过WebSocket的方法发送消息给接受消息的用户（该用户在线就直接发过去，不在线就等该用户访问聊天页面时访问数据库的数据了）
        WebSocketServer.getInstance().sendMessageToUser(messagelist.getIdTwo(), messageJson);



        return Result.success();
    }

    /*
    *修改消息为已读
    * */
    @PutMapping("/updateByTwoId")
    public  Result updateByTwoId(@RequestBody Messagelist messagelist) {
        Integer idOne=messagelist.getIdOne();
        Integer idTwo=messagelist.getIdTwo();
        messageListService.updateByTwoId(idOne ,idTwo);
        return Result.success();
    }

}
