package workshop.model;

import workshop.manager.WorkshopManager;

public abstract class Device {
    protected final String deviceId;
    protected DeviceStatus status;
    protected WorkOrder currentWorkOrder;
    protected int producedCount;
    protected final WorkshopManager manager;

    public Device(String deviceId, WorkshopManager manager) {
        this.deviceId = deviceId;
        this.manager = manager;
        this.status = DeviceStatus.STOPPED;
        this.producedCount = 0;
    }

    public void assignWorkOrder(WorkOrder order) {
        this.currentWorkOrder = order;
        this.producedCount = 0;
        this.status = DeviceStatus.STOPPED;
    }

    public final void executeAssignedWorkOrder() {
        if (currentWorkOrder == null) {
            throw new IllegalStateException("设备 " + deviceId + " 没有分配工单，无法执行");
        }
        this.status = DeviceStatus.RUNNING;
        System.out.println("[设备-" + deviceId + "] 开始执行工单...");
        try {
            executeWorkOrder();
            this.status = DeviceStatus.STOPPED;
            System.out.println("[设备-" + deviceId + "] 工单执行完毕，共生产 " + producedCount + " 件");
        } catch (Exception e) {
            this.status = DeviceStatus.FAULT;
            System.out.println("[设备-" + deviceId + "] 发生异常，已停机：" + e.getMessage());
        }
    }

    protected abstract void executeWorkOrder();

    public void stop() {
        this.status = DeviceStatus.STOPPED;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public DeviceStatus getStatus() {
        return status;
    }

    public WorkOrder getCurrentWorkOrder() {
        return currentWorkOrder;
    }

    public int getProducedCount() {
        return producedCount;
    }
}
