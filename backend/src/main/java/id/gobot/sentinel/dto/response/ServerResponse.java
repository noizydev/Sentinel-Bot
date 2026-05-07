package id.gobot.sentinel.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ServerResponse {
    private String id;
    private String name;
    private String iconURL;
    private boolean subscribed;
    private String ownerId;
}
