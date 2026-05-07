package id.gobot.sentinel.model.violation;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("MINOR")
@Getter
@Setter
@NoArgsConstructor
public class Minor extends Violation {

    private int level;

    public Minor(String id, String userId, String reason, int level) {
        super(id, userId, reason);
        this.level = level;
        timeoutMember(10);
    }

    @Override
    public void timeoutMember(int duration) {
        super.timeoutMember(duration);
    }
}
