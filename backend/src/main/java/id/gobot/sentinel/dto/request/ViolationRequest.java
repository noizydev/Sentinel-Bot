package id.gobot.sentinel.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ViolationRequest {
    private String userId;
    private String reason;
    private int severity;
}
