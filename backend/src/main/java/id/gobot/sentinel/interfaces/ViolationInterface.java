package id.gobot.sentinel.interfaces;

public interface ViolationInterface {
    void kickMember();
    void banMember(int duration);
    void timeoutMember(int duration);
}
