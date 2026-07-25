package workshop.notify;

import workshop.exception.ExceptionReport;

public class MaintenanceWorker implements Notifiable {
    private int notificationCount = 0;
    private ExceptionReport lastReport = null;

    @Override
    public void onException(ExceptionReport report) {
        this.notificationCount++;
        this.lastReport = report;
        System.out.println("[维修工] 收到异常通知：" + report.getType() + " - 设备：" + report.getDeviceId());
    }

    public int getNotificationCount() {
        return notificationCount;
    }

    public ExceptionReport getLastReport() {
        return lastReport;
    }
}
