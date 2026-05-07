package id.gobot.sentinel.controller.server;

import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.dto.response.SubscriptionResponse;
import id.gobot.sentinel.entity.SubsServer;
import id.gobot.sentinel.exception.SubscriptionExpiredException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/servers")
public class ServerSubsDashboard extends ServerManagement {

    @Override
    @GetMapping("/subscribed")
    public ResponseEntity<?> directAuth() {
        return ResponseEntity.ok(ApiResponse.ok("Subscribed servers endpoint"));
    }

    @DeleteMapping("/{serverId}")
    public ResponseEntity<ApiResponse<Void>> removeServerPage(@PathVariable String serverId) {
        if (!subscriptionService.isSubscriptionActive(serverId)) {
            throw new SubscriptionExpiredException(serverId);
        }
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/{serverId}/subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> addBotToServerPage(
            @PathVariable String serverId) {
        SubsServer sub = subscriptionService.getActiveSubscription(serverId);
        SubscriptionResponse resp = new SubscriptionResponse(
            sub.getId(), sub.getServerId(),
            sub.getStartTimestamp(), sub.getEndTimestamp(), sub.isActive());
        return ResponseEntity.ok(ApiResponse.ok(resp));
    }
}
