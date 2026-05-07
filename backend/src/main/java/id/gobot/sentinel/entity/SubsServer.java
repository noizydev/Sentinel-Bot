package id.gobot.sentinel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
public class SubsServer {

    @Id
    private String id;

    @Column(name = "server_id")
    private String serverId;

    @Column(name = "user_id")
    private String userId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "start_timestamp")
    private Date startTimestamp;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "end_timestamp")
    private Date endTimestamp;

    @Column(name = "is_active")
    private boolean active = true;

    public SubsServer(String id, String serverId, String userId, Date start, Date end) {
        this.id = id;
        this.serverId = serverId;
        this.userId = userId;
        this.startTimestamp = start;
        this.endTimestamp = end;
        this.active = true;
    }
}
