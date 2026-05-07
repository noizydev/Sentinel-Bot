package id.gobot.sentinel.controller.dashboard;

import id.gobot.sentinel.dto.response.ApiResponse;
import id.gobot.sentinel.model.violation.Violation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/servers/{serverId}")
public class NonSubsDashboard extends ServerDashboard {

    @Override
    @GetMapping("/dashboard/preview")
    public ResponseEntity<?> mainPage(@PathVariable String serverId) {
        return ResponseEntity.ok(ApiResponse.ok(
            "Subscribe to unlock full dashboard for server: " + serverId));
    }

    @GetMapping("/violations")
    public ResponseEntity<ApiResponse<List<Violation>>> historyLogs(
            @PathVariable String serverId) {
        List<Violation> violations = violationService.getAllViolations(serverId);
        return ResponseEntity.ok(ApiResponse.ok(violations));
    }
}
