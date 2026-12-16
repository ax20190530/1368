package com.hssystem.common.ws;

import com.alibaba.fastjson.JSONObject;
import com.hssystem.common.constant.WebSocketConstant;
import com.hssystem.utils.StringUtils;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint(value = "/wsBgan/{topic}")
@Component
@Slf4j
public class WsServerEndpoint {

    private final static Map<String, WsServerEndpoint> clients = new ConcurrentHashMap<String, WsServerEndpoint>();

    private Session session;

    private String topic;

    /**
     * 连接成功
     *
     * @param session
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("topic") String topic) {
        try {
            this.session = session;
            this.topic = topic;
            clients.put(session.getId() + ":" + topic, this);
            sendStringMessageAll(sendJsonToString(0, "Websocket连接成功:" + this.session.getId(), null, null), true);
        } catch (Exception e) {
            log.error("WsServerEndpoint onOpen Exception", e);
        }
    }

    /**
     * 连接关闭
     */
    @OnClose
    public void onClose() {
        clients.remove(this.session.getId() + ":" + topic);
//        log.info("连接关闭" + this.session.getId());
    }

    /**
     * 连接关闭
     */
    @OnError
    public void onError(Session session, Throwable e) {
        log.error(e.getMessage(), e);
    }

    /**
     * 接收到消息
     *
     * @param msg
     */
    @OnMessage
    public void onMessage(String msg) {
        try {
            log.info("WsServerEndpoint onMessage String {}", msg);
        } catch (Exception e) {
            log.error("WsServerEndpoint onMessage String Exception", e);
        }
    }

    @OnMessage
    public void onMessage(ByteBuffer msg) {
        try {
            log.info("WsServerEndpoint onMessage ByteBuffer");
        } catch (Exception e) {
            log.error("WsServerEndpoint onMessage ByteBuffer Exception", e);
        }
    }

    @OnMessage
    public void onMessage(PongMessage msg) {
        try {
            log.info("WsServerEndpoint onMessage PongMessage");
        } catch (Exception e) {
            log.error("WsServerEndpoint onMessage PongMessage Exception", e);
        }
    }

    public static void sendStringMessageTo(String message, String sessionId) throws IOException {
        try {
            for (WsServerEndpoint item : clients.values()) {
                if (item.session.getId().equals(sessionId))
                    item.session.getAsyncRemote().sendText(message);
            }
        } catch (Exception e) {
            log.error("WsServerEndpoint sendStringMessageTo Exception", e);
        }
    }

    public static void sendBufferMessageTo(String message, String sessionId) throws IOException {
        try {
            for (WsServerEndpoint item : clients.values()) {
                if (item.session.getId().equals(sessionId))
                    item.session.getAsyncRemote().sendText(message);
            }
        } catch (Exception e) {
            log.error("WsServerEndpoint sendBufferMessageTo Exception", e);
        }
    }


    /**
     * 线程安全的单点消息发送
     *
     * @param topic   topic主题
     * @param message 消息内容（自动JSON序列化）
     */
    public static void sendStringMessageByTopic(String topic, String message) {
        Set<String> keys = clients.keySet();
        keys.forEach(key -> {
            if (!key.contains(topic)) {
                return;
            }
            WsServerEndpoint webSocketManager = clients.get(key);
            if (webSocketManager == null || !webSocketManager.session.isOpen()) {
                log.warn("[WS发送] 目标会话不可用: {}", topic);
                return;
            }
            try {
                webSocketManager.session.getBasicRemote().sendText(message);
            } catch (Exception e) {
                log.error("[WS异常] 消息序列化失败: {}", e.getMessage());
            }
        });
    }

    public static void sendStringMessageAll(String message, Boolean logSwitch) {
        try {
            Set<String> keys = clients.keySet();
            String topic = WebSocketConstant.OTHER;
            keys.forEach(key -> {
                if (!key.contains(topic)) {
                    return;
                }
                WsServerEndpoint webSocketManager = clients.get(key);
                if (webSocketManager == null || !webSocketManager.session.isOpen()) {
                    log.warn("[WS发送] 目标会话不可用: {}", topic);
                    return;
                }
                try {
                    webSocketManager.session.getBasicRemote().sendText(message);
                } catch (Exception e) {
                    log.error("[WS异常] 数据发送失败: {}", e.getMessage());
                }
            });
//
////            if (logSwitch) log.info("sendStringMessageAll:{}", message);
//            for (WsServerEndpoint item : clients.values()) {
//                if (StringUtils.isNull(item)) return;
//                Session session = item.session;
//                synchronized (session) {
//                    session.getBasicRemote().sendText(message);
//                }
//            }
        } catch (Exception e) {
            log.error("WsServerEndpoint sendStringMessageAll Exception", e);
        }
    }

    public static void sendBufferMessageAll(ByteBuffer buffer) {
        try {
            for (WsServerEndpoint item : clients.values()) {
                Session session = item.session;
                synchronized (session) {
                    session.getAsyncRemote().sendBinary(buffer);
                }
            }
        } catch (Exception e) {
            log.error("WsServerEndpoint sendBufferMessageAll Exception", e);
        }
    }

    public static synchronized Map<String, WsServerEndpoint> getClients() {
        return clients;
    }

    public static Integer getOnlineCount() {
        return clients.size();
    }

    public static String sendJsonToString(Integer code, Object message, String level, String msg) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code", code);
        jsonObject.put("data", message);
        jsonObject.put("level", level);
        jsonObject.put("msg", msg);
        return jsonObject.toString();
    }

    public static SendObject StringToSendObject(String msg) {
        try {
            return JSONObject.parseObject(msg, SendObject.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Data
    public static class SendObject {
        private Integer code;//前端根据code进行switch case
        private Object data;
        private String level;//message等级
        private String message;//message内容
    }
}
