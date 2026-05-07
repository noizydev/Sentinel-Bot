package id.gobot.sentinel.interfaces;

import org.springframework.messaging.simp.SimpMessagingTemplate;

public interface SocketInterface {
    String path = "/ws";
    SimpMessagingTemplate getMessageTemplate();
}
