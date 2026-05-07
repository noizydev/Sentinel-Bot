package id.gobot.sentinel.exception;

public class SubscriptionExpiredException extends RuntimeException {
    public SubscriptionExpiredException(String serverId) {
        super("Subscription expired for server: " + serverId);
    }
}
