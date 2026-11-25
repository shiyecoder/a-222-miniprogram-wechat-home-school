package com.familyschool.controller;

import com.familyschool.common.Result;
import com.familyschool.service.DashboardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 仪表盘统计Controller
 */
@Api(tags = "仪表盘统计")
@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    @ApiOperation("获取统计概览")
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(dashboardService.getOverview());
    }
    
    @ApiOperation("获取用户类型分布")
    @GetMapping("/user-type-distribution")
    public Result<Map<String, Object>> getUserTypeDistribution() {
        return Result.success(dashboardService.getUserTypeDistribution());
    }
    
    @ApiOperation("获取活动类型统计")
    @GetMapping("/activity-type-stats")
    public Result<Map<String, Object>> getActivityTypeStats() {
        return Result.success(dashboardService.getActivityTypeStats());
    }
    
    @ApiOperation("获取近7天活动趋势")
    @GetMapping("/activity-trend")
    public Result<Map<String, Object>> getActivityTrend() {
        return Result.success(dashboardService.getActivityTrend());
    }
    
    @ApiOperation("获取学院人数统计")
    @GetMapping("/college-user-stats")
    public Result<Map<String, Object>> getCollegeUserStats() {
        return Result.success(dashboardService.getCollegeUserStats());
    }
    
    @ApiOperation("获取学时排行榜")
    @GetMapping("/credit-ranking")
    public Result<Map<String, Object>> getCreditRanking() {
        return Result.success(dashboardService.getCreditRanking());
    }
    
    @ApiOperation("获取请假统计")
    @GetMapping("/leave-stats")
    public Result<Map<String, Object>> getLeaveStats() {
        return Result.success(dashboardService.getLeaveStats());
    }
    
    @ApiOperation("获取月度活动统计")
    @GetMapping("/monthly-activity-stats")
    public Result<Map<String, Object>> getMonthlyActivityStats() {
        return Result.success(dashboardService.getMonthlyActivityStats());
    }
    
    @ApiOperation("获取最新活动列表")
    @GetMapping("/recent-activities")
    public Result<?> getRecentActivities() {
        return Result.success(dashboardService.getRecentActivities());
    }
    
    @ApiOperation("获取最新通知列表")
    @GetMapping("/recent-notices")
    public Result<?> getRecentNotices() {
        return Result.success(dashboardService.getRecentNotices());
    }
}









