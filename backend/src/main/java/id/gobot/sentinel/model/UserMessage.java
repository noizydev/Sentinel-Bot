package id.gobot.sentinel.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserMessage {

    private String id;
    private String userId;
    private String content;
}
