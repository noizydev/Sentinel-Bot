package id.gobot.sentinel.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "server_filter_config")
@Getter
@Setter
@NoArgsConstructor
public class FilterConfig {

    @Id
    private String id;

    @Column(name = "server_id", unique = true)
    private String serverId;

    @Column(columnDefinition = "TEXT")
    private String badwords;

    @Column(name = "whitelist_roles", columnDefinition = "TEXT")
    private String whitelistRoles;

    @Column(name = "whitelist_users", columnDefinition = "TEXT")
    private String whitelistUsers;

    @Column(name = "is_enabled")
    private boolean enabled = true;

    public FilterConfig(String serverId) {
        this.id = UUID.randomUUID().toString();
        this.serverId = serverId;
        this.badwords = "[]";
        this.whitelistRoles = "[]";
        this.whitelistUsers = "[]";
    }
}
