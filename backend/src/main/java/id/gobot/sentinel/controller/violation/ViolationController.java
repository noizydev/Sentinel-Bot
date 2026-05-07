package id.gobot.sentinel.controller.violation;

import id.gobot.sentinel.dto.request.ViolationRequest;
import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.model.violation.Violation;
import id.gobot.sentinel.service.ViolationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/violations/{guildId}")
public class ViolationController {

    @Autowired
    private ViolationService violationService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Violation>>> getAllViolations(
            @PathVariable String guildId) {
        return ResponseEntity.ok(ApiResponse.ok(violationService.getAllViolations(guildId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Violation>> getViolation(
            @PathVariable String guildId, @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(violationService.getViolationById(guildId, id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Violation>> addViolation(
            @PathVariable String guildId, @RequestBody ViolationRequest request) {
        return ResponseEntity.ok(ApiResponse.ok(violationService.addViolation(guildId, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> removeViolation(
            @PathVariable String guildId, @PathVariable String id) {
        violationService.removeViolation(guildId, id);
        return ResponseEntity.ok(ApiResponse.ok(null));
    }
}
