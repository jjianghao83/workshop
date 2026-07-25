import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import workshop.exception.ExceptionReport;
import workshop.manager.WorkshopManager;
import workshop.model.*;
import workshop.notify.MaintenanceWorker;
import workshop.notify.MaterialHandler;

import static org.junit.jupiter.api.Assertions.*;

public class WorkshopTest {

    private WorkshopManager manager;
    private MaterialHandler materialHandler;
    private MaintenanceWorker maintenanceWorker;

    @BeforeEach
    void setUp() {
        WorkshopManager.resetInstance();
        manager = WorkshopManager.getInstance();
        materialHandler = new MaterialHandler();
        maintenanceWorker = new MaintenanceWorker();

        manager.registerNotifier(materialHandler, ExceptionType.MATERIAL_SHORTAGE);
        manager.registerNotifier(maintenanceWorker, ExceptionType.TOOL_WEAR);
    }

    @AfterEach
    void tearDown() {
        WorkshopManager.resetInstance();
    }

    @Test
    void testRobotArmNormalProduction() {
        // 场景 A：机械臂正常完成生产
        RobotArmDevice robot = new RobotArmDevice("ROBOT-001", manager);
        manager.registerDevice(robot);
        manager.assignWorkOrder("ROBOT-001", new WorkOrder("产品X", 5));
        robot.executeAssignedWorkOrder();

        assertEquals(DeviceStatus.STOPPED, robot.getStatus());
        assertEquals(5, robot.getProducedCount());
        assertTrue(manager.getExceptionReports().isEmpty());
        assertEquals(0, materialHandler.getNotificationCount());
        assertEquals(0, maintenanceWorker.getNotificationCount());
    }

    @Test
    void testCNCExceptionAndNotification() {
        // 场景 B：CNC加工触发缺料异常，验证停机、报告、通知路由
        CNCDevice cnc = new CNCDevice("CNC-001", manager);
        manager.registerDevice(cnc);
        manager.assignWorkOrder("CNC-001", new WorkOrder("产品Y", 5));
        cnc.executeAssignedWorkOrder();

        // 1. 设备处于故障状态
        assertEquals(DeviceStatus.FAULT, cnc.getStatus());
        // 2. 产出为 3 件（第 3 件时触发异常）
        assertEquals(3, cnc.getProducedCount());

        // 3. 异常报告列表非空
        assertFalse(manager.getExceptionReports().isEmpty());
        ExceptionReport report = manager.getExceptionReports().get(0);
        assertEquals(ExceptionType.MATERIAL_SHORTAGE, report.getType());
        assertEquals("CNC-001", report.getDeviceId());

        // 4. 物料员收到通知，维修工未收到
        assertEquals(1, materialHandler.getNotificationCount());
        assertEquals(0, maintenanceWorker.getNotificationCount());
    }

    @Test
    void testAGVExceptionAndNotification() {
        // AGV 触发 TOOL_WEAR，验证维修工收到通知
        AGVCartDevice agv = new AGVCartDevice("AGV-001", manager);
        manager.registerDevice(agv);
        manager.assignWorkOrder("AGV-001", new WorkOrder("物料Z", 3));
        agv.executeAssignedWorkOrder();

        assertEquals(DeviceStatus.FAULT, agv.getStatus());
        assertEquals(2, agv.getProducedCount());

        assertFalse(manager.getExceptionReports().isEmpty());
        assertEquals(ExceptionType.TOOL_WEAR, manager.getExceptionReports().get(0).getType());

        // 维修工收到通知，物料员未收到
        assertEquals(1, maintenanceWorker.getNotificationCount());
        assertEquals(0, materialHandler.getNotificationCount());
    }

    @Test
    void testManualScanAlert() {
        // 场景 C：人工扫码上报异常
        manager.reportExceptionByScan("AGV-001-QRCODE", "AGV-001", "扫码发现异常磨损");

        assertFalse(manager.getExceptionReports().isEmpty());
        assertEquals("AGV-001", manager.getExceptionReports().get(0).getDeviceId());
    }

    @Test
    void testTwoDevicesWithMixedResults() {
        // 综合场景：两台设备同时运行，一台正常、一台异常
        RobotArmDevice robot = new RobotArmDevice("ROBOT-002", manager);
        CNCDevice cnc = new CNCDevice("CNC-002", manager);
        manager.registerDevice(robot);
        manager.registerDevice(cnc);

        manager.assignWorkOrder("ROBOT-002", new WorkOrder("产品A", 2));
        manager.assignWorkOrder("CNC-002", new WorkOrder("产品B", 4));

        robot.executeAssignedWorkOrder();
        cnc.executeAssignedWorkOrder();

        // 机械臂正常完成
        assertEquals(DeviceStatus.STOPPED, robot.getStatus());
        assertEquals(2, robot.getProducedCount());

        // CNC 触发异常
        assertEquals(DeviceStatus.FAULT, cnc.getStatus());
        assertEquals(3, cnc.getProducedCount());

        // 仅物料员收到通知（CNC的 MATERIAL_SHORTAGE）
        assertEquals(1, materialHandler.getNotificationCount());
        assertEquals(0, maintenanceWorker.getNotificationCount());

        // 仅一条异常报告
        assertEquals(1, manager.getExceptionReports().size());
        assertEquals(ExceptionType.MATERIAL_SHORTAGE, manager.getExceptionReports().get(0).getType());
    }
}
