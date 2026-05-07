package id.gobot.sentinel.interfaces;

import org.springframework.http.ResponseEntity;

public interface AuthenticationInterface {
    ResponseEntity<?> login(String redirectUri);
    ResponseEntity<?> callback(String code);
}
