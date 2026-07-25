package workshop.model;

import workshop.manager.WorkshopManager;

public class RobotArmDevice extends Device {

    public RobotArmDevice(String deviceId, WorkshopManager manager) {
        super(deviceId, manager);
    }

    @Override
    protected void executeWorkOrder() {
        int target = currentWorkOrder.getTargetQuantity();
        for (int i = 1; i <= target; i++) {
            System.out.println("[机械臂-" + deviceId + "] 装配第 " + i + " 件...");
            producedCount++;
        }
    }
}
