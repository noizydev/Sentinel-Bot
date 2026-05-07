package id.gobot.sentinel.interfaces;

import org.springframework.http.ResponseEntity;

public interface ServerDashboardInterface {
    ResponseEntity<?> directAuth();
    ResponseEntity<?> directAuth(String serverId);
    ResponseEntity<?> directPayment(String serverId);
    ResponseEntity<?> directServerList();
}
