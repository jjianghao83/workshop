package workshop.model;

import workshop.manager.WorkshopManager;

public class AGVCartDevice extends Device {

    public AGVCartDevice(String deviceId, WorkshopManager manager) {
        super(deviceId, manager);
    }

    @Override
    protected void executeWorkOrder() {
        int target = currentWorkOrder.getTargetQuantity();
        for (int i = 1; i <= target; i++) {
            System.out.println("[AGV-" + deviceId + "] 运输第 " + i + " 趟...");
            producedCount++;

            if (i == 2) {
                manager.reportException(
                        ExceptionType.TOOL_WEAR,
                        deviceId,
                        "运输第 " + i + " 趟时检测到轮组磨损"
                );
                throw new RuntimeException("轮组磨损异常");
            }
        }
    }
}
