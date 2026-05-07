package id.gobot.sentinel.dto.request;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BadwordsUpdateRequest {
    private List<String> badwords;
}
