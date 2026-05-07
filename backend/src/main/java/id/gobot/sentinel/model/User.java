package id.gobot.sentinel.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    private String id;

    private String username;
    private String icon;
    private String banner;

    @Column(name = "is_bot")
    private boolean bot = false;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt = new Date();

    public User(String id) {
        this.id = id;
    }

    public String getAvatarURL() {
        return (icon != null)
            ? "https://cdn.discordapp.com/avatars/" + id + "/" + icon + ".png"
            : "https://cdn.discordapp.com/embed/avatars/0.png";
    }

    public String getBannerURL() {
        return (banner != null)
            ? "https://cdn.discordapp.com/banners/" + id + "/" + banner + ".png"
            : null;
    }
}
