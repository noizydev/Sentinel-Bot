package id.gobot.sentinel.service;

import id.gobot.sentinel.dto.request.ViolationRequest;
import id.gobot.sentinel.exception.ServerNotFoundException;
import id.gobot.sentinel.model.violation.*;
import id.gobot.sentinel.repository.ViolationRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ViolationServiceTest {

    @Mock
    private ViolationRepo violationRepo;

    @InjectMocks
    private ViolationService violationService;

    @Test
    void addViolationCreatesMinorForSeverity1() {
        var req = new ViolationRequest("user1", "spam", 1);
        when(violationRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Violation result = violationService.addViolation("guild-1", req);

        assertInstanceOf(Minor.class, result);
        assertEquals("guild-1", result.getGuildId());
        verify(violationRepo).save(result);
    }

    @Test
    void addViolationCreatesMajorForSeverity3() {
        var req = new ViolationRequest("user1", "raid", 3);
        when(violationRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Violation result = violationService.addViolation("guild-1", req);

        assertInstanceOf(Major.class, result);
    }

    @Test
    void getAllViolationsDelegatesToRepo() {
        when(violationRepo.findAllByGuildId("guild-1")).thenReturn(List.of());
        List<Violation> result = violationService.getAllViolations("guild-1");
        assertTrue(result.isEmpty());
        verify(violationRepo).findAllByGuildId("guild-1");
    }

    @Test
    void removeViolationThrowsIfNotFound() {
        when(violationRepo.findByIdAndGuildId("v1", "guild-1")).thenReturn(Optional.empty());
        assertThrows(ServerNotFoundException.class,
            () -> violationService.removeViolation("guild-1", "v1"));
    }
}
