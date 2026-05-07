package id.gobot.sentinel.model.server;

import id.gobot.sentinel.entity.SubsServer;
import id.gobot.sentinel.model.violation.Violation;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@DiscriminatorValue("SUBSCRIBED")
@Getter
@Setter
@NoArgsConstructor
public class ServerSubscribe extends Server {

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "subscription_start_at")
    private Date subscriptionStartAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "subscription_end_time")
    private Date subscriptionEndTime;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "guild_id")
    private List<Violation> violations = new ArrayList<>();

    public ServerSubscribe(String id, String name) {
        super(id, name);
    }

    public long getDuration() {
        if (subscriptionStartAt == null || subscriptionEndTime == null) return 0L;
        return subscriptionEndTime.getTime() - subscriptionStartAt.getTime();
    }

    public void addViolation(Violation v) {
        violations.add(v);
    }

    public void removeViolation(String id) {
        violations.removeIf(v -> v.getId().equals(id));
    }

    public static boolean isActive(SubsServer sub) {
        return sub != null
            && sub.getEndTimestamp() != null
            && sub.getEndTimestamp().after(new Date());
    }
}
