package workshop.exception;

import workshop.model.ExceptionType;

public interface ManualScanAlertable extends Alertable {
    void reportExceptionByScan(String qrCode, String deviceId, String details);
}
