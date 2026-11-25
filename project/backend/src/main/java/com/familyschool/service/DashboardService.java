package com.familyschool.service;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘统计Service
 */
public interface DashboardService {
    
    /**
     * 获取统计概览
     */
    Map<String, Object> getOverview();
    
    /**
     * 获取用户类型分布
     */
    Map<String, Object> getUserTypeDistribution();
    
    /**
     * 获取活动类型统计
     */
    Map<String, Object> getActivityTypeStats();
    
    /**
     * 获取近7天活动趋势
     */
    Map<String, Object> getActivityTrend();
    
    /**
     * 获取学院人数统计
     */
    Map<String, Object> getCollegeUserStats();
    
    /**
     * 获取学时排行榜
     */
    Map<String, Object> getCreditRanking();
    
    /**
     * 获取请假统计
     */
    Map<String, Object> getLeaveStats();
    
    /**
     * 获取月度活动统计
     */
    Map<String, Object> getMonthlyActivityStats();
    
    /**
     * 获取最新活动列表
     */
    List<Map<String, Object>> getRecentActivities();
    
    /**
     * 获取最新通知列表
     */
    List<Map<String, Object>> getRecentNotices();
}









