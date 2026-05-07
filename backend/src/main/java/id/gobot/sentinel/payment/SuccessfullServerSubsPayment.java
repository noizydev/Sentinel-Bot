package id.gobot.sentinel.payment;

import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.entity.SubsServer;
import id.gobot.sentinel.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/payment")
public class SuccessfullServerSubsPayment extends BaseServerSubsPayment {

    @Autowired
    private SubscriptionService subscriptionService;

    @Override
    @GetMapping("/auth")
    public ResponseEntity<?> directAuth() {
        return ResponseEntity.ok(ApiResponse.ok("Payment auth OK"));
    }

    @Override
    @GetMapping("/auth/{serverId}")
    public ResponseEntity<?> directAuth(@PathVariable String serverId) {
        return ResponseEntity.ok(ApiResponse.ok("Payment auth for: " + serverId));
    }

    @GetMapping("/success")
    public ResponseEntity<ApiResponse<Object>> directPaymentCallback(
            @RequestParam String serverId,
            @RequestParam(required = false) String userId) {
        Optional<SubsServer> existing = repository.findSubsServerByServerId(serverId);
        if (existing.isEmpty() && userId != null) {
            subscriptionService.createSubscription(serverId, userId);
        }
        getMessageTemplate().convertAndSend(
            "/topic/payment/" + serverId,
            Map.of("status", "SUCCESS", "serverId", serverId));
        return ResponseEntity.ok(ApiResponse.ok(
            Map.of("message", "Subscription activated", "serverId", serverId)));
    }
}
