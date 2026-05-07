package id.gobot.sentinel.model.server;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "servers")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "server_type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
public abstract class Server {

    @Id
    private String id;

    private String icon;
    private String name;

    @Column(name = "owner_id")
    private String ownerId;

    protected Server(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getIconURL() {
        return (icon != null)
            ? "https://cdn.discordapp.com/icons/" + id + "/" + icon + ".png"
            : null;
    }
}
