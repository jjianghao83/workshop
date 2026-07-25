package workshop.exception;

import workshop.model.ExceptionType;
import java.time.LocalDateTime;

public class ExceptionReport {
    private final ExceptionType type;
    private final LocalDateTime timestamp;
    private final String deviceId;
    private final String details;

    public ExceptionReport(ExceptionType type, String deviceId, String details) {
        this.type = type;
        this.timestamp = LocalDateTime.now();
        this.deviceId = deviceId;
        this.details = details;
    }

    public ExceptionType getType() {
        return type;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getDetails() {
        return details;
    }

    @Override
    public String toString() {
        return "ExceptionReport{type=" + type + ", deviceId='" + deviceId + "', details='" + details + "'}";
    }
}
