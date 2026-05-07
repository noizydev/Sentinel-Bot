package id.gobot.sentinel.exception;

public class UnauthorizedServerAccessException extends RuntimeException {
    public UnauthorizedServerAccessException(String userId, String serverId) {
        super("User " + userId + " is not authorized to access server: " + serverId);
    }
}
