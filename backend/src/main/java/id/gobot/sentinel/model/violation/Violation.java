package id.gobot.sentinel.model.violation;

import id.gobot.sentinel.interfaces.ViolationInterface;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "violations")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING)
@Getter
@Setter
@NoArgsConstructor
public abstract class Violation implements ViolationInterface {

    @Id
    private String id;

    @Column(name = "guild_id")
    private String guildId;

    @Column(name = "user_id")
    private String userId;

    private String reason;

    private int action;

    @Temporal(TemporalType.TIMESTAMP)
    private Date timestamp;

    private static int totalViolationCount = 0;

    protected Violation(String id, String userId, String reason) {
        this.id = (id != null) ? id : UUID.randomUUID().toString();
        this.userId = userId;
        this.reason = reason;
        this.timestamp = new Date();
        totalViolationCount++;
    }

    public static int getTotalViolationCount() {
        return totalViolationCount;
    }

    public static Violation create(int severity, String userId, String reason) {
        String id = UUID.randomUUID().toString();
        return switch (severity) {
            case 1 -> new Minor(id, userId, reason, 1);
            case 2 -> new Medium(id, userId, reason, 2);
            case 3 -> new Major(id, userId, reason, 3);
            default -> throw new IllegalArgumentException("Invalid severity level: " + severity);
        };
    }

    @Override
    public void kickMember() {
        this.action = 2;
    }

    @Override
    public void banMember(int duration) {
        this.action = 3;
    }

    @Override
    public void timeoutMember(int duration) {
        this.action = 1;
    }
}
