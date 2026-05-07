package id.gobot.sentinel.model;

import id.gobot.sentinel.model.violation.*;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ViolationHierarchyTest {

    @Test
    void minorViolationHasLevelAndTimesOut() {
        Minor minor = new Minor("v1", "user1", "spamming", 1);
        assertEquals("v1", minor.getId());
        assertEquals("user1", minor.getUserId());
        assertEquals(1, minor.getLevel());
        assertEquals(1, minor.getAction());
    }

    @Test
    void mediumViolationHasLevelAndKicks() {
        Medium medium = new Medium("v2", "user1", "harassment", 2);
        assertEquals(2, medium.getLevel());
        assertEquals(2, medium.getAction());
    }

    @Test
    void majorViolationHasLevelAndBans() {
        Major major = new Major("v3", "user1", "raiding", 3);
        assertEquals(3, major.getLevel());
        assertEquals(3, major.getAction());
    }

    @Test
    void staticFactoryCreatesCorrectSubtype() {
        Violation v1 = Violation.create(1, "u1", "reason");
        Violation v2 = Violation.create(2, "u1", "reason");
        Violation v3 = Violation.create(3, "u1", "reason");
        assertInstanceOf(Minor.class, v1);
        assertInstanceOf(Medium.class, v2);
        assertInstanceOf(Major.class, v3);
    }

    @Test
    void polymorphismExecutesDifferentActions() {
        List<Violation> violations = Arrays.asList(
            new Minor("v1", "u1", "reason", 1),
            new Medium("v2", "u1", "reason", 2),
            new Major("v3", "u1", "reason", 3)
        );
        int[] expectedActions = {1, 2, 3};
        for (int i = 0; i < violations.size(); i++) {
            assertEquals(expectedActions[i], violations.get(i).getAction());
        }
    }

    @Test
    void staticCounterTracksCreatedViolations() {
        int before = Violation.getTotalViolationCount();
        new Minor("vx", "u1", "r", 1);
        assertEquals(before + 1, Violation.getTotalViolationCount());
    }

    @Test
    void invalidSeverityThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> Violation.create(99, "u1", "reason"));
    }

    @Test
    void violationTimestampIsSetOnCreation() {
        Minor minor = new Minor("v1", "u1", "reason", 1);
        assertNotNull(minor.getTimestamp());
    }
}
