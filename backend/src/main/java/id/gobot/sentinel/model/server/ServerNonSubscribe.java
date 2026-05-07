package id.gobot.sentinel.model.server;

import id.gobot.sentinel.model.violation.Violation;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("NON_SUBSCRIBED")
@Getter
@Setter
@NoArgsConstructor
public class ServerNonSubscribe extends Server {

    public ServerNonSubscribe(String id, String name) {
        super(id, name);
    }

    public List<Violation> findAllViolations() {
        return new ArrayList<>();
    }
}
