package id.gobot.sentinel.controller.server;

import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.dto.response.ServerResponse;
import id.gobot.sentinel.dto.response.SubscriptionResponse;
import id.gobot.sentinel.entity.AuthToken;
import id.gobot.sentinel.entity.SubsServer;
import id.gobot.sentinel.model.DiscordGuildResponse;
import id.gobot.sentinel.repository.AuthTokenRepository;
import id.gobot.sentinel.service.DiscordApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/servers")
public class ServerNonSubsDashboard extends ServerManagement {

    @Autowired
    private DiscordApiService discordApiService;

    @Autowired
    private AuthTokenRepository authTokenRepository;

    @Override
    @GetMapping
    public ResponseEntity<?> directAuth() {
        return ResponseEntity.ok(ApiResponse.ok("OK"));
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<ServerResponse>>> getServerList(Authentication auth) {
        String userId = (String) auth.getPrincipal();

        AuthToken token = authTokenRepository.findByUserId(userId).orElse(null);
        if (token == null) {
            return ResponseEntity.ok(ApiResponse.ok(new ArrayList<>()));
        }

        try {
            DiscordGuildResponse[] guilds = discordApiService.getUserGuilds(token.getAccessToken());
            List<ServerResponse> servers = new ArrayList<>();
            for (DiscordGuildResponse guild : guilds) {
                boolean subscribed = subscriptionService.isSubscriptionActive(guild.getId());
                servers.add(new ServerResponse(
                    guild.getId(),
                    guild.getName(),
                    guild.getIconURL(),
                    subscribed,
                    userId
                ));
            }
            return ResponseEntity.ok(ApiResponse.ok(servers));
        } catch (Exception e) {
            @SuppressWarnings("unchecked")
            ApiResponse<List<ServerResponse>> err =
                    (ApiResponse<List<ServerResponse>>) (ApiResponse<?>) ApiResponse.error("Failed to fetch Discord guilds: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(err);
        }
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
