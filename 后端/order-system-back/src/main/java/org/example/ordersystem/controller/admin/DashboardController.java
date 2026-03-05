package org.example.ordersystem.controller.admin;

import org.example.ordersystem.common.Result;
import org.example.ordersystem.common.annotation.RequireAdmin;
import org.example.ordersystem.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理端仪表盘
 */
@RestController
@RequestMapping("/api/admin/dashboard")
@RequireAdmin
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(dashboardService.getOverview());
    }

    @GetMapping("/revenue-chart")
    public Result<Map<String, Object>> getRevenueChart(@RequestParam(defaultValue = "week") String range) {
        return Result.success(dashboardService.getChartData(range));
    }

    @GetMapping("/order-trend")
    public Result<Map<String, Object>> getOrderTrend(@RequestParam(defaultValue = "week") String range) {
        return Result.success(dashboardService.getChartData(range));
    }
}
