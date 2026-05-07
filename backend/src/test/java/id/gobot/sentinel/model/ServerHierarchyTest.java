package id.gobot.sentinel.model;

import id.gobot.sentinel.entity.SubsServer;
import id.gobot.sentinel.model.server.ServerNonSubscribe;
import id.gobot.sentinel.model.server.ServerSubscribe;
import id.gobot.sentinel.model.violation.Minor;
import id.gobot.sentinel.model.violation.Violation;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServerHierarchyTest {

    @Test
    void serverSubscribeAggregatesViolations() {
        ServerSubscribe server = new ServerSubscribe("guild-1", "Test Server");
        Violation v = new Minor("v1", "u1", "spam", 1);
        server.addViolation(v);
        assertEquals(1, server.getViolations().size());
    }

    @Test
    void serverSubscribeRemovesViolationById() {
        ServerSubscribe server = new ServerSubscribe("guild-1", "Test Server");
        server.addViolation(new Minor("v1", "u1", "spam", 1));
        server.addViolation(new Minor("v2", "u2", "flood", 1));
        server.removeViolation("v1");
        assertEquals(1, server.getViolations().size());
        assertEquals("v2", server.getViolations().get(0).getId());
    }

    @Test
    void serverSubscribeGetDurationReturnsDiff() {
        ServerSubscribe server = new ServerSubscribe("guild-1", "Test Server");
        Date start = new Date(0);
        Date end = new Date(86400000L);
        server.setSubscriptionStartAt(start);
        server.setSubscriptionEndTime(end);
        assertEquals(86400000L, server.getDuration());
    }

    @Test
    void isActiveReturnsTrueWhenNotExpired() {
        SubsServer sub = new SubsServer();
        sub.setEndTimestamp(new Date(System.currentTimeMillis() + 86400000L));
        assertTrue(ServerSubscribe.isActive(sub));
    }

    @Test
    void isActiveReturnsFalseWhenExpired() {
        SubsServer sub = new SubsServer();
        sub.setEndTimestamp(new Date(System.currentTimeMillis() - 1000));
        assertFalse(ServerSubscribe.isActive(sub));
    }

    @Test
    void serverNonSubscribeFindAllViolationsReturnsEmpty() {
        ServerNonSubscribe server = new ServerNonSubscribe("guild-2", "Other Server");
        List<Violation> violations = server.findAllViolations();
        assertNotNull(violations);
        assertTrue(violations.isEmpty());
    }
}
