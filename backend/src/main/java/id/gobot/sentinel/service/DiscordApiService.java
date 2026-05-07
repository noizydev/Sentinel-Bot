package id.gobot.sentinel.service;

import id.gobot.sentinel.model.DiscordGuildResponse;
import id.gobot.sentinel.model.DiscordUserResponse;
import id.gobot.sentinel.model.Token;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.*;
import org.springframework.web.client.RestTemplate;

import java.util.Objects;

@Service
public class DiscordApiService {

    @Value("${discord.client.id}")
    private String clientId;

    @Value("${discord.client.secret}")
    private String clientSecret;

    @Value("${discord.callback.url}")
    private String callbackUrl;

    @Value("${discord.base.url}")
    private String discordBaseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public Token exchangeCode(String code) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("grant_type", "authorization_code");
        body.add("code", code);
        body.add("redirect_uri", callbackUrl);
        ResponseEntity<Token> resp = restTemplate.postForEntity(
            "https://discord.com/api/oauth2/token",
            new HttpEntity<>(body, headers),
            Token.class);
        return Objects.requireNonNull(resp.getBody());
    }

    public DiscordUserResponse getCurrentUser(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        ResponseEntity<DiscordUserResponse> resp = restTemplate.exchange(
            discordBaseUrl + "/users/@me",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            DiscordUserResponse.class);
        return Objects.requireNonNull(resp.getBody());
    }

    public DiscordGuildResponse[] getUserGuilds(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        ResponseEntity<DiscordGuildResponse[]> resp = restTemplate.exchange(
            discordBaseUrl + "/users/@me/guilds",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            DiscordGuildResponse[].class);
        return Objects.requireNonNull(resp.getBody());
    }

    public Token refreshToken(String refreshToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("grant_type", "refresh_token");
        body.add("refresh_token", refreshToken);
        ResponseEntity<Token> resp = restTemplate.postForEntity(
            "https://discord.com/api/oauth2/token",
            new HttpEntity<>(body, headers),
            Token.class);
        return Objects.requireNonNull(resp.getBody());
    }

    public String buildAuthUrl() {
        return "https://discord.com/api/oauth2/authorize?client_id=" + clientId
            + "&redirect_uri=" + callbackUrl
            + "&response_type=code&scope=identify%20guilds";
    }
}
