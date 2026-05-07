package id.gobot.sentinel.interfaces;

public interface ViolationSocketInterface {
    void handleAllViolations(Integer page);
    void handleViolation(String id);
}
