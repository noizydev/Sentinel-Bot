package id.gobot.sentinel.socket;

import id.gobot.sentinel.interfaces.SocketInterface;
import org.springframework.messaging.simp.SimpMessagingTemplate;

public abstract class BaseSocket implements SocketInterface {

    private final SimpMessagingTemplate messageTemplate;

    protected BaseSocket(SimpMessagingTemplate messageTemplate) {
        this.messageTemplate = messageTemplate;
    }

    @Override
    public SimpMessagingTemplate getMessageTemplate() {
        return messageTemplate;
    }

    public String getDiscordBaseURL() {
        return "https://discord.com/api/v10";
    }
}
