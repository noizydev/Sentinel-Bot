package id.gobot.sentinel.dto.response;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {
    private String id;
    private String serverId;
    private Date startTimestamp;
    private Date endTimestamp;
    private boolean active;
}
