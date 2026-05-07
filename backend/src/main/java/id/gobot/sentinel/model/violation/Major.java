package id.gobot.sentinel.model.violation;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("MAJOR")
@Getter
@Setter
@NoArgsConstructor
public class Major extends Violation {

    private int level;

    public Major(String id, String userId, String reason, int level) {
        super(id, userId, reason);
        this.level = level;
        banMember(0);
    }

    @Override
    public void banMember(int duration) {
        super.banMember(duration);
    }
}
