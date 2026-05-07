package id.gobot.sentinel.interfaces;

import org.springframework.http.ResponseEntity;

public interface ServerManagementInterface {
    String path = "/servers";
    ResponseEntity<?> directAuth();
}
