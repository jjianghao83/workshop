package workshop.exception;

import workshop.model.ExceptionType;

public interface Alertable {
    void reportException(ExceptionType type, String deviceId, String details);
}
