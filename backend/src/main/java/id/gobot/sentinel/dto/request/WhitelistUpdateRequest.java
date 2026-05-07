package id.gobot.sentinel.dto.request;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WhitelistUpdateRequest {
    private List<String> roleIds;
    private List<String> userIds;
}
