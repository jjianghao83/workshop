package workshop.notify;

import workshop.exception.ExceptionReport;

@FunctionalInterface
public interface Notifiable {
    void onException(ExceptionReport report);
}
