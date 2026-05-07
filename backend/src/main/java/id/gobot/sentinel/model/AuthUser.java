package id.gobot.sentinel.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthUser {

    private String[] scopes;
    private String expires;
    private DiscordUserResponse user;
}
