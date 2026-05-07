package id.gobot.sentinel.controller.auth;

import id.gobot.sentinel.config.JwtUtil;
import id.gobot.sentinel.entity.AuthToken;
import id.gobot.sentinel.model.DiscordUserResponse;
import id.gobot.sentinel.model.Token;
import id.gobot.sentinel.model.User;
import id.gobot.sentinel.repository.AuthTokenRepository;
import id.gobot.sentinel.service.DiscordApiService;
import id.gobot.sentinel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/auth")
public class LoginAccount extends AccountAuthentication {

    @Value("${cors.allowed.origins}")
    private String frontendUrl;

    @Autowired
    private DiscordApiService discordApiService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthTokenRepository authTokenRepository;

    @Override
    @GetMapping("/login")
    public ResponseEntity<?> login(@RequestParam(required = false) String redirectUri) {
        String authUrl = discordApiService.buildAuthUrl();
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(authUrl))
                .build();
    }

    @Override
    @GetMapping("/callback")
    public ResponseEntity<?> callback(@RequestParam String code) {
        Token token = discordApiService.exchangeCode(code);
        DiscordUserResponse discordUser = discordApiService.getCurrentUser(token.getAccessToken());
        User user = userService.saveOrUpdate(discordUser);

        AuthToken authToken = new AuthToken(user.getId(), token.getAccessToken(),
            token.getRefreshToken(), token.getExpiresIn(), token.getTokenType(), token.getScope());
        authTokenRepository.findByUserId(user.getId()).ifPresent(authTokenRepository::delete);
        authTokenRepository.save(authToken);

        String jwt = jwtUtil.generateToken(user.getId());
        String redirectTo = frontendUrl.split(",")[0] + "/auth/callback?token=" + jwt;
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(redirectTo))
                .build();
    }
}
