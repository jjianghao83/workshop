package workshop.model;

import workshop.manager.WorkshopManager;

public class CNCDevice extends Device {

    public CNCDevice(String deviceId, WorkshopManager manager) {
        super(deviceId, manager);
    }

    @Override
    protected void executeWorkOrder() {
        int target = currentWorkOrder.getTargetQuantity();
        for (int i = 1; i <= target; i++) {
            System.out.println("[CNC-" + deviceId + "] 加工第 " + i + " 件...");
            producedCount++;

            if (i == 3) {
                manager.reportException(
                        ExceptionType.MATERIAL_SHORTAGE,
                        deviceId,
                        "加工第 " + i + " 件时发现原料不足"
                );
                throw new RuntimeException("缺料异常");
            }
        }
    }
}
