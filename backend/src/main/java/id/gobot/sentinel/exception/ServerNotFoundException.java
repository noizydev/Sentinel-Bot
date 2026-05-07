package id.gobot.sentinel.exception;

public class ServerNotFoundException extends RuntimeException {
    public ServerNotFoundException(String serverId) {
        super("Server not found: " + serverId);
    }
}
