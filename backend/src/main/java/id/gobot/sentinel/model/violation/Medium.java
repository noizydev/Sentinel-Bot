package id.gobot.sentinel.model.violation;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("MEDIUM")
@Getter
@Setter
@NoArgsConstructor
public class Medium extends Violation {

    private int level;

    public Medium(String id, String userId, String reason, int level) {
        super(id, userId, reason);
        this.level = level;
        kickMember();
    }

    @Override
    public void kickMember() {
        super.kickMember();
    }
}
