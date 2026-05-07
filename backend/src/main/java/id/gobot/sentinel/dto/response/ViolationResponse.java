package id.gobot.sentinel.dto.response;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ViolationResponse {
    private String id;
    private String guildId;
    private String userId;
    private String reason;
    private int action;
    private String type;
    private Date timestamp;
}
