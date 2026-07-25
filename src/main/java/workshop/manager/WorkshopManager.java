package workshop.manager;

import workshop.exception.Alertable;
import workshop.exception.ExceptionReport;
import workshop.exception.ManualScanAlertable;
import workshop.model.Device;
import workshop.model.ExceptionType;
import workshop.model.WorkOrder;
import workshop.notify.Notifiable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WorkshopManager implements Alertable, ManualScanAlertable {

    private static WorkshopManager instance;

    private final Map<String, Device> deviceMap = new HashMap<>();
    private final EnumMap<ExceptionType, List<Notifiable>> notifierMap = new EnumMap<>(ExceptionType.class);
    private final List<ExceptionReport> exceptionReports = new ArrayList<>();

    private WorkshopManager() {
    }

    public static synchronized WorkshopManager getInstance() {
        if (instance == null) {
            instance = new WorkshopManager();
        }
        return instance;
    }

    public static void resetInstance() {
        instance = null;
    }

    public void registerDevice(Device device) {
        deviceMap.put(device.getDeviceId(), device);
        System.out.println("[车间管理器] 注册设备：" + device.getDeviceId());
    }

    public void registerNotifier(Notifiable notifier, ExceptionType... types) {
        for (ExceptionType type : types) {
            notifierMap.computeIfAbsent(type, k -> new ArrayList<>()).add(notifier);
        }
    }

    public void assignWorkOrder(String deviceId, WorkOrder order) {
        Device device = deviceMap.get(deviceId);
        if (device == null) {
            throw new IllegalArgumentException("设备未注册：" + deviceId);
        }
        device.assignWorkOrder(order);
        System.out.println("[车间管理器] 分配工单给 " + deviceId + "：" + order);
    }

    public Device getDevice(String deviceId) {
        return deviceMap.get(deviceId);
    }

    @Override
    public void reportException(ExceptionType type, String deviceId, String details) {
        ExceptionReport report = new ExceptionReport(type, deviceId, details);
        exceptionReports.add(report);
        System.out.println("[车间管理器] 收到异常上报：" + report);
        routeNotification(report);
    }

    @Override
    public void reportExceptionByScan(String qrCode, String deviceId, String details) {
        System.out.println("[车间管理器] 收到扫码上报：QR=" + qrCode + "，设备=" + deviceId);
        ExceptionReport report = new ExceptionReport(null, deviceId, details);
        exceptionReports.add(report);
        routeNotification(report);
    }

    private void routeNotification(ExceptionReport report) {
        List<Notifiable> notifiers = notifierMap.get(report.getType());
        if (notifiers != null) {
            for (Notifiable notifier : notifiers) {
                notifier.onException(report);
            }
        }
    }

    public List<ExceptionReport> getExceptionReports() {
        return List.copyOf(exceptionReports);
    }

    public Map<String, Device> getDeviceMap() {
        return deviceMap;
    }
}
