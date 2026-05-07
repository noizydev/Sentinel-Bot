package id.gobot.sentinel.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DiscordGuildResponse {

    private String id;
    private String name;
    private String icon;
    private boolean owner;
    private String permissions;

    public String getIconURL() {
        return (icon != null && !icon.isBlank())
            ? "https://cdn.discordapp.com/icons/" + id + "/" + icon + ".png"
            : null;
    }
}
