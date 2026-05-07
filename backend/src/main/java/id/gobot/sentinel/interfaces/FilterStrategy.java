package id.gobot.sentinel.interfaces;

public interface FilterStrategy {

    FilterResult evaluate(String content, String userId, String guildId);

    record FilterResult(boolean isViolation, int severity, String reason) {

        public static FilterResult pass() {
            return new FilterResult(false, 0, null);
        }

        public static FilterResult violation(int severity, String reason) {
            return new FilterResult(true, severity, reason);
        }
    }
}
