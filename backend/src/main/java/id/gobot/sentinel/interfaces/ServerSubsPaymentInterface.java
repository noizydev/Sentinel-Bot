package id.gobot.sentinel.interfaces;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;

public interface ServerSubsPaymentInterface {
    ResponseEntity<?> directAuth();
    ResponseEntity<?> directAuth(String serverId);
    SimpMessagingTemplate getMessageTemplate();
}
