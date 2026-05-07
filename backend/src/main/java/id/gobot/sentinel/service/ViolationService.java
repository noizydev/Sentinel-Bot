package id.gobot.sentinel.service;

import id.gobot.sentinel.dto.request.ViolationRequest;
import id.gobot.sentinel.exception.ServerNotFoundException;
import id.gobot.sentinel.model.violation.Violation;
import id.gobot.sentinel.repository.ViolationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ViolationService {

    @Autowired
    private ViolationRepo violationRepo;

    private final Map<String, List<Violation>> violationCache = new HashMap<>();

    public Violation addViolation(String guildId, ViolationRequest request) {
        Violation violation = Violation.create(request.getSeverity(),
            request.getUserId(), request.getReason());
        violation.setGuildId(guildId);
        Violation saved = violationRepo.save(violation);
        violationCache.remove(guildId);
        return saved;
    }

    public List<Violation> getAllViolations(String guildId) {
        return violationCache.computeIfAbsent(guildId,
            id -> violationRepo.findAllByGuildId(id));
    }

    public Violation getViolationById(String guildId, String id) {
        return violationRepo.findByIdAndGuildId(id, guildId)
            .orElseThrow(() -> new ServerNotFoundException(id));
    }

    public void removeViolation(String guildId, String id) {
        violationRepo.findByIdAndGuildId(id, guildId)
            .orElseThrow(() -> new ServerNotFoundException(id));
        violationRepo.deleteByIdAndGuildId(id, guildId);
        violationCache.remove(guildId);
    }
}
