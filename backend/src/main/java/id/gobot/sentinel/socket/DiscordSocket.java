package id.gobot.sentinel.socket;

import id.gobot.sentinel.dto.response.ServerResponse;
import id.gobot.sentinel.model.server.Server;
import id.gobot.sentinel.repository.ServerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Optional;

@Controller
public class DiscordSocket extends BaseSocket {

    @Value("${discord.client.id:}")
    private String clientToken;

    @Autowired
    private ServerRepository serverRepository;

    @Autowired
    public DiscordSocket(SimpMessagingTemplate template) {
        super(template);
    }

    @MessageMapping("/server/info")
    public void handleServerInfo() {
        getMessageTemplate().convertAndSend("/topic/server/info", "Discord connection active");
    }

    @MessageMapping("/server/member")
    public void handleMemberInfo(String userId) {
        getMessageTemplate().convertAndSend("/topic/server/member/" + userId,
            "Member info: " + userId);
    }

    private ServerResponse getInfoServer(String serverId) {
        Optional<Server> server = serverRepository.findById(serverId);
        return server.map(s -> new ServerResponse(
            s.getId(), s.getName(), s.getIconURL(), true, s.getOwnerId())).orElse(null);
    }
}
