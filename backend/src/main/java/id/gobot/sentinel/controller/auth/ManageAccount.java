package id.gobot.sentinel.controller.auth;

import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.entity.AuthToken;
import id.gobot.sentinel.model.*;
import id.gobot.sentinel.repository.AuthTokenRepository;
import id.gobot.sentinel.service.DiscordApiService;
import id.gobot.sentinel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class ManageAccount extends AccountAuthentication {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthTokenRepository authTokenRepository;

    @Autowired
    private DiscordApiService discordApiService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthUser>> getCurrentUser(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        User user = userService.getById(userId);
        DiscordUserResponse discordUser = new DiscordUserResponse(
            user.getId(), user.getUsername(), user.getIcon(), null, null);
        AuthUser authUser = new AuthUser(new String[]{"identify", "guilds"}, null, discordUser);
        return ResponseEntity.ok(ApiResponse.ok(authUser));
    }

    @GetMapping("/token")
    public ResponseEntity<ApiResponse<Token>> getToken(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        AuthToken authToken = authTokenRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Token not found"));
        Token token = new Token(authToken.getAccessToken(), authToken.getTokenType(),
            authToken.getExpiresIn(), authToken.getRefreshToken(), authToken.getScope());
        return ResponseEntity.ok(ApiResponse.ok(token));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthUser>> refreshToken(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        AuthToken existing = authTokenRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Token not found"));
        Token newToken = discordApiService.refreshToken(existing.getRefreshToken());
        existing.setAccessToken(newToken.getAccessToken());
        existing.setRefreshToken(newToken.getRefreshToken());
        authTokenRepository.save(existing);
        DiscordUserResponse discordUser = discordApiService.getCurrentUser(newToken.getAccessToken());
        return ResponseEntity.ok(ApiResponse.ok(
            new AuthUser(new String[]{"identify", "guilds"}, null, discordUser)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        authTokenRepository.findByUserId(userId).ifPresent(authTokenRepository::delete);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }

    // Required by AuthenticationInterface — handled by LoginAccount
    @Override
    public ResponseEntity<?> login(String redirectUri) {
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<?> callback(String code) {
        return ResponseEntity.ok().build();
    }
}
