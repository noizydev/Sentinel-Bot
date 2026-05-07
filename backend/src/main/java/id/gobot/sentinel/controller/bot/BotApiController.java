package id.gobot.sentinel.controller.bot;

import id.gobot.sentinel.dto.request.ViolationRequest;
import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.entity.FilterConfig;
import id.gobot.sentinel.interfaces.FilterStrategy;
import id.gobot.sentinel.model.violation.Violation;
import id.gobot.sentinel.repository.FilterConfigRepository;
import id.gobot.sentinel.service.FilterService;
import id.gobot.sentinel.service.SubscriptionService;
import id.gobot.sentinel.service.ViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/bot")
public class BotApiController {

    @Value("${bot.api.key}")
    private String expectedApiKey;

    @Autowired
    private FilterService filterService;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private ViolationService violationService;

    @Autowired
    private FilterConfigRepository filterConfigRepository;

    private void requireAuth(String apiKey) {
        if (!expectedApiKey.equals(apiKey)) {
            throw new SecurityException("Invalid bot API key");
        }
    }

    @PostMapping("/filter/evaluate")
    public ResponseEntity<ApiResponse<FilterStrategy.FilterResult>> evaluateMessage(
            @RequestHeader("X-Bot-Api-Key") String apiKey,
            @RequestParam String guildId,
            @RequestParam String userId,
            @RequestParam String content) {
        requireAuth(apiKey);
        FilterStrategy.FilterResult result = filterService.evaluateMessage(content, userId, guildId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/config/{guildId}")
    public ResponseEntity<ApiResponse<FilterConfig>> getConfig(
            @RequestHeader("X-Bot-Api-Key") String apiKey,
            @PathVariable String guildId) {
        requireAuth(apiKey);
        Optional<FilterConfig> config = filterConfigRepository.findByServerId(guildId);
        return ResponseEntity.ok(ApiResponse.ok(config.orElse(new FilterConfig(guildId))));
    }

    @GetMapping("/subscription/{guildId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkSubscription(
            @RequestHeader("X-Bot-Api-Key") String apiKey,
            @PathVariable String guildId) {
        requireAuth(apiKey);
        boolean active = subscriptionService.isSubscriptionActive(guildId);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("active", active, "guildId", guildId)));
    }

    @PostMapping("/violation/{guildId}")
    public ResponseEntity<ApiResponse<Violation>> reportViolation(
            @RequestHeader("X-Bot-Api-Key") String apiKey,
            @PathVariable String guildId,
            @RequestBody ViolationRequest request) {
        requireAuth(apiKey);
        Violation v = violationService.addViolation(guildId, request);
        return ResponseEntity.ok(ApiResponse.ok(v));
    }
}
