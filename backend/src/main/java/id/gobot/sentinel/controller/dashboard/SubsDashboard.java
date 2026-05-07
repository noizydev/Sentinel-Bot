package id.gobot.sentinel.controller.dashboard;

import id.gobot.sentinel.dto.request.BadwordsUpdateRequest;
import id.gobot.sentinel.dto.request.WhitelistUpdateRequest;
import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.entity.FilterConfig;
import id.gobot.sentinel.exception.SubscriptionExpiredException;
import id.gobot.sentinel.repository.FilterConfigRepository;
import id.gobot.sentinel.service.FilterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/servers/{serverId}")
public class SubsDashboard extends ServerDashboard {

    @Autowired
    private FilterService filterService;

    @Autowired
    private FilterConfigRepository filterConfigRepository;

    @Override
    @GetMapping("/dashboard")
    public ResponseEntity<?> mainPage(@PathVariable String serverId) {
        if (!subscriptionService.isSubscriptionActive(serverId)) {
            throw new SubscriptionExpiredException(serverId);
        }
        var sub = subscriptionService.getActiveSubscription(serverId);
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
            "serverId", serverId,
            "subscriptionEnd", sub.getEndTimestamp(),
            "active", true
        )));
    }

    @GetMapping("/whitelist")
    public ResponseEntity<ApiResponse<FilterConfig>> whitelistUserRolesPage(
            @PathVariable String serverId) {
        FilterConfig config = filterConfigRepository.findByServerId(serverId)
            .orElse(new FilterConfig(serverId));
        return ResponseEntity.ok(ApiResponse.ok(config));
    }

    @PutMapping("/whitelist")
    public ResponseEntity<ApiResponse<Void>> updateWhitelist(
            @PathVariable String serverId,
            @RequestBody WhitelistUpdateRequest request) {
        filterService.updateWhitelist(serverId, request.getRoleIds(), request.getUserIds());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/badwords")
    public ResponseEntity<ApiResponse<FilterConfig>> customBadwordsListPage(
            @PathVariable String serverId) {
        FilterConfig config = filterConfigRepository.findByServerId(serverId)
            .orElse(new FilterConfig(serverId));
        return ResponseEntity.ok(ApiResponse.ok(config));
    }

    @PutMapping("/badwords")
    public ResponseEntity<ApiResponse<Void>> updateBadwords(
            @PathVariable String serverId,
            @RequestBody BadwordsUpdateRequest request) {
        filterService.updateBadwords(serverId, request.getBadwords());
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    @GetMapping("/logs")
    public ResponseEntity<ApiResponse<Object>> realTimeLogsPage(@PathVariable String serverId) {
        return ResponseEntity.ok(ApiResponse.ok(Map.of("serverId", serverId, "wsEndpoint", "/ws")));
    }

    @GetMapping("/punishment")
    public ResponseEntity<ApiResponse<Object>> punishmentConfigurationPage(
            @PathVariable String serverId) {
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
            "minorAction", "timeout",
            "mediumAction", "kick",
            "majorAction", "ban"
        )));
    }
}
