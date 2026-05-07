package id.gobot.sentinel.controller.dashboard;

import id.gobot.sentinel.interfaces.ServerDashboardInterface;
import id.gobot.sentinel.service.SubscriptionService;
import id.gobot.sentinel.service.ViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public abstract class ServerDashboard implements ServerDashboardInterface {

    @Autowired
    protected SubscriptionService subscriptionService;

    @Autowired
    protected ViolationService violationService;

    @Override
    public ResponseEntity<?> directAuth() {
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<?> directAuth(String serverId) {
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<?> directPayment(String serverId) {
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<?> directServerList() {
        return ResponseEntity.ok().build();
    }

    public abstract ResponseEntity<?> mainPage(String serverId);
}
