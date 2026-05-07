package id.gobot.sentinel.controller.server;

import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.dto.response.SubscriptionResponse;
import id.gobot.sentinel.entity.SubsServer;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/servers")
public class ServerNonSubsDashboard extends ServerManagement {

    @Override
    @GetMapping
    public ResponseEntity<?> directAuth() {
        return ResponseEntity.ok(ApiResponse.ok("Server list endpoint - use /auth/me to verify auth"));
    }

    @PostMapping("/{serverId}/subscribe")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> addSubsServerPage(
            @PathVariable String serverId, Authentication auth) {
        String userId = (String) auth.getPrincipal();
        SubsServer sub = subscriptionService.createSubscription(serverId, userId);
        SubscriptionResponse resp = new SubscriptionResponse(
            sub.getId(), sub.getServerId(),
            sub.getStartTimestamp(), sub.getEndTimestamp(), sub.isActive());
        return ResponseEntity.ok(ApiResponse.ok(resp));
    }
}
