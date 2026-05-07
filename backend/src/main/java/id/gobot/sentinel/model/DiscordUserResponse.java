package id.gobot.sentinel.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DiscordUserResponse {

    private String id;
    private String username;
    private String avatar;

    @JsonProperty("global_name")
    private String globalName;

    @JsonProperty("public_flags")
    private Long publicFlags;

    public String getAvatarURL() {
        return (avatar != null)
            ? "https://cdn.discordapp.com/avatars/" + id + "/" + avatar + ".png"
            : "https://cdn.discordapp.com/embed/avatars/0.png";
    }
}
