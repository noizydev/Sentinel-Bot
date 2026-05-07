package id.gobot.sentinel.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExceptionTest {

    @Test
    void subscriptionExpiredExceptionCarriesMessage() {
        var ex = new SubscriptionExpiredException("server-123");
        assertTrue(ex.getMessage().contains("server-123"));
        assertInstanceOf(RuntimeException.class, ex);
    }

    @Test
    void serverNotFoundExceptionCarriesServerId() {
        var ex = new ServerNotFoundException("guild-456");
        assertTrue(ex.getMessage().contains("guild-456"));
    }

    @Test
    void unauthorizedAccessExceptionHasMessage() {
        var ex = new UnauthorizedServerAccessException("user-1", "server-2");
        assertTrue(ex.getMessage().contains("user-1"));
    }

    @Test
    void filterValidationExceptionHasMessage() {
        var ex = new FilterValidationException("bad input");
        assertTrue(ex.getMessage().contains("bad input"));
    }
}
