package com.heima.springboot.websocket;

import com.heima.springboot.entity.ChatRoom;
import com.heima.springboot.entity.User;
import com.heima.springboot.service.ChatRoomService;
import com.heima.springboot.service.UserService;
import com.heima.springboot.utils.JsonUtils;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ServerEndpoint("/ws/{sid}")
public class WebSocketServer {

    /**
     *  获取单例实例WebSocketServer对象
     */
    public static WebSocketServer getInstance(){
          return SpringContextHolder.getBean(WebSocketServer.class);
      }

    //用户ID 到 Session 的映射(当需要向某个用户发送消息时，通过用户ID快速找到对应的 Session)
    private static final Map<Integer, Session> userSessionMap = new ConcurrentHashMap<>();

    //SessionID 到 用户ID 的反向映射(当连接发生错误或关闭时，通过 SessionID 找到对应的用户ID)
    private static final Map<String,Integer> sessionUserMap = new ConcurrentHashMap<>();

    /**
     * 获取 UserService 实例
     * 为什么不用 @Autowired 直接注入？
     * - 因为 @ServerEndpoint 创建的实例不受 Spring 管理
     * - 不能直接使用依赖注入
     *
     * 解决方案：
     * - 通过 SpringContextHolder（一个实现了 ApplicationContextAware 的工具类）
     * - 从 Spring 容器中获取需要的 Bean
     */
    private UserService getUserService() {
        return SpringContextHolder.getBean(UserService.class);
    }

    //
    private ChatRoomService getChatRoomService() {
        return SpringContextHolder.getBean(ChatRoomService.class);
    }


    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid) {
        try{
            //解释用户id
            Integer userId =Integer.parseInt(sid);

            //保存两个映射
            userSessionMap.put(userId,session);
            sessionUserMap.put(session.getId(),userId);

            //向客户端发送连接成功响应
            String response = JsonUtils.convertObj2Json(Map.of(
                    "type", "CONNECT",
                    "userId", userId,
                    "sessionId", session.getId(),
                    "message", "连接成功"
            ));
            session.getBasicRemote().sendText(response);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 通知好友用户的在线状态变更
     *
     * 功能说明：
     * - 当用户上线或下线时，调用此方法通知所有与该用户有聊天关系的人
     * - 好友会收到一个 ONLINE_STATUS 类型的消息
     *
     * 注意：如果好友不在线（不在 userSessionMap 中），消息不会发送
     *
     * @param userId       状态变更的用户ID
     * @param onlineStatus 在线状态：1-上线，0-下线
     */
    public void notifyFriendsOfOnlineStatus(Integer userId, Integer onlineStatus) {
        try {
            // 1. 获取该用户的所有聊天房间ID列表，获取该列表中的所有非自己的用户ID
            List<ChatRoom> ChatRoomList = getChatRoomService().selectByid(userId);

            // 2. 构造状态变更消息
            String statusMessage = JsonUtils.convertObj2Json (Map.of(
                    "type", "ONLINE_STATUS",
                    "userId", userId,
                    "online", onlineStatus
            ));

            // 3. 向每个与自己聊过天的人发送消息
            for (ChatRoom chatRoom : ChatRoomList) {
                if(Objects.equals(chatRoom.getIdOne(), userId)){ //idOne是当前用户，idTwo是好友
                    sendMessageToUser(chatRoom.getIdTwo(), statusMessage);
                } else sendMessageToUser(chatRoom.getIdOne(), statusMessage);      //idTwo是当前用户，idOne是好友
            }
        } catch (Exception e) {
            System.err.println("通知好友在线状态失败: " + e.getMessage());
        }
    }


    /**
     * 向指定用户发送消息
     *
     * 功能说明：
     * - 通过用户ID查找对应的 WebSocket Session
     * - 如果用户在线且连接正常，则发送消息
     *
     * 为什么要加 synchronized？
     * - Session 的 getBasicRemote().sendText() 不是线程安全的
     *
     * @param userId  目标用户ID
     * @param message 要发送的消息内容（JSON 格式）
     */
    public void sendMessageToUser(Integer userId, String message) {
        System.out.println("jjjjjj");
        // 通过用户ID查找 Session
        Session session = userSessionMap.get(userId);

        // 检查 Session 是否存在且连接是否打开
        if (session != null && session.isOpen()) {
            try {
                // 同步发送消息，保证线程安全
                synchronized (session) {
                    session.getBasicRemote().sendText(message);
                }
            } catch (IOException e) {
                System.err.println("发送消息失败: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            // 用户不在线或连接已关闭
            System.out.println("用户 " + userId + " 不在线或连接已关闭");
        }
    }

    //前端客户端发送信息的处理方法
    @OnMessage
    public void onMessage(String message, @PathParam("sid") String sid, Session session) {
        try {
            // 解析 JSON 消息
            Map<String, Object> data = JsonUtils.convertJson2Obj (message, Map.class);
            String type = (String) data.get("type");

            // 处理心跳检测
            if ("HEARTBEAT".equals(type)) {
                String response = JsonUtils.convertObj2Json (Map.of(
                        "type", "HEARTBEAT",
                        "message", "心跳响应"
                ));
                session.getBasicRemote().sendText(response);
            }
            // 可以在这里添加其他消息类型的处理（后续有的话）
        } catch (Exception e) {
            System.err.println("解析消息失败: " + e.getMessage());
        }
    }

    /**
     * 连接关闭时的回调方法
     */
    @OnClose
    public void onClose(@PathParam("sid") String sid, Session session) {
        try {
            Integer userId = Integer.parseInt(sid);

            // 从映射表中移除
            userSessionMap.remove(userId);
            sessionUserMap.remove(session.getId());
        } catch (Exception e) {
            System.err.println("WebSocket 连接关闭处理失败: " + e.getMessage());
        }
    }

    /**
     * 连接发生错误时的回调方法
     * @param session 当前会话对象
     * @param error   错误信息
     */
    @OnError
    public void onError(Session session, Throwable error) {
        error.printStackTrace();
    }

}
