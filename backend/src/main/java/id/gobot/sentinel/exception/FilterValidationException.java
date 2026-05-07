package id.gobot.sentinel.exception;

public class FilterValidationException extends RuntimeException {
    public FilterValidationException(String message) {
        super("Filter validation failed: " + message);
    }
}
