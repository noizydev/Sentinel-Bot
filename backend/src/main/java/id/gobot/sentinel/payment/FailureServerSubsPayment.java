package id.gobot.sentinel.payment;

import id.gobot.sentinel.dto.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/payment")
public class FailureServerSubsPayment extends BaseServerSubsPayment {

    @Override
    @GetMapping("/fail-auth")
    public ResponseEntity<?> directAuth() {
        return ResponseEntity.ok(ApiResponse.ok("Failure payment auth"));
    }

    @Override
    @GetMapping("/fail-auth/{serverId}")
    public ResponseEntity<?> directAuth(@PathVariable String serverId) {
        return ResponseEntity.ok(ApiResponse.ok("Failure auth for: " + serverId));
    }

    @GetMapping("/failure")
    public ResponseEntity<ApiResponse<Object>> directPaymentCallbackCancel(
            @RequestParam String serverId) {
        getMessageTemplate().convertAndSend(
            "/topic/payment/" + serverId,
            Map.of("status", "FAILED", "serverId", serverId));
        return ResponseEntity.ok(ApiResponse.ok(
            Map.of("message", "Payment failed", "serverId", serverId)));
    }

    @GetMapping("/cancel")
    public ResponseEntity<ApiResponse<Object>> directPaymentCallbackError(
            @RequestParam String serverId) {
        getMessageTemplate().convertAndSend(
            "/topic/payment/" + serverId,
            Map.of("status", "CANCELLED", "serverId", serverId));
        return ResponseEntity.ok(ApiResponse.ok(
            Map.of("message", "Payment cancelled", "serverId", serverId)));
    }
}
