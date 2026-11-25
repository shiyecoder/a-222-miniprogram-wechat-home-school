package com.familyschool.service.impl;

import com.familyschool.mapper.*;
import com.familyschool.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 仪表盘统计Service实现
 */
@Service
public class DashboardServiceImpl implements DashboardService {
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Autowired
    private ActivityMapper activityMapper;
    
    @Autowired
    private NoticeMapper noticeMapper;
    
    @Autowired
    private LeaveApplicationMapper leaveMapper;
    
    @Autowired
    private CreditHoursMapper creditMapper;
    
    @Autowired
    private OrgCollegeMapper collegeMapper;
    
    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> result = new HashMap<>();
        
        // 统计各类数据总数
        Long studentCount = userMapper.countByUserType(1);
        Long parentCount = userMapper.countByUserType(2);
        Long teacherCount = userMapper.countByUserType(3);
        Long activityCount = activityMapper.countTotal();
        Long noticeCount = noticeMapper.countTotal();
        Long leaveCount = leaveMapper.countTotal();
        Long signupCount = activityMapper.countTotalSignups();
        Double totalCreditHours = creditMapper.sumTotalHours();
        
        result.put("studentCount", studentCount != null ? studentCount : 0);
        result.put("parentCount", parentCount != null ? parentCount : 0);
        result.put("teacherCount", teacherCount != null ? teacherCount : 0);
        result.put("activityCount", activityCount != null ? activityCount : 0);
        result.put("noticeCount", noticeCount != null ? noticeCount : 0);
        result.put("leaveCount", leaveCount != null ? leaveCount : 0);
        result.put("signupCount", signupCount != null ? signupCount : 0);
        result.put("totalCreditHours", totalCreditHours != null ? totalCreditHours : 0);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getUserTypeDistribution() {
        Map<String, Object> result = new HashMap<>();
        
        List<String> types = Arrays.asList("学生", "家长", "教师", "辅导员", "学院管理员", "学校管理员");
        List<Long> counts = new ArrayList<>();
        
        for (int i = 1; i <= 6; i++) {
            Long count = userMapper.countByUserType(i);
            counts.add(count != null ? count : 0L);
        }
        
        result.put("types", types);
        result.put("counts", counts);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getActivityTypeStats() {
        Map<String, Object> result = new HashMap<>();
        
        List<String> types = Arrays.asList("校级活动", "院级活动", "社区活动");
        List<Long> counts = new ArrayList<>();
        
        for (int i = 1; i <= 3; i++) {
            Long count = activityMapper.countByType(i);
            counts.add(count != null ? count : 0L);
        }
        
        result.put("types", types);
        result.put("counts", counts);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getActivityTrend() {
        Map<String, Object> result = new HashMap<>();
        
        List<String> dates = new ArrayList<>();
        List<Long> activityCounts = new ArrayList<>();
        List<Long> signupCounts = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            dates.add(date.format(formatter));
            
            String dateStr = date.toString();
            Long actCount = activityMapper.countByDate(dateStr);
            Long signCount = activityMapper.countSignupsByDate(dateStr);
            
            activityCounts.add(actCount != null ? actCount : 0L);
            signupCounts.add(signCount != null ? signCount : 0L);
        }
        
        result.put("dates", dates);
        result.put("activityCounts", activityCounts);
        result.put("signupCounts", signupCounts);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getCollegeUserStats() {
        Map<String, Object> result = new HashMap<>();
        
        List<Map<String, Object>> collegeStats = userMapper.countByCollege();
        
        List<String> colleges = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        
        if (collegeStats != null) {
            for (Map<String, Object> stat : collegeStats) {
                String name = (String) stat.get("collegeName");
                Long count = ((Number) stat.get("count")).longValue();
                if (name != null) {
                    colleges.add(name);
                    counts.add(count);
                }
            }
        }
        
        // 如果没有数据，添加示例
        if (colleges.isEmpty()) {
            colleges = Arrays.asList("计算机学院", "商学院", "文学院", "理学院", "艺术学院");
            counts = Arrays.asList(0L, 0L, 0L, 0L, 0L);
        }
        
        result.put("colleges", colleges);
        result.put("counts", counts);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getCreditRanking() {
        Map<String, Object> result = new HashMap<>();
        
        List<Map<String, Object>> rankings = creditMapper.getCreditRanking(10);
        
        if (rankings == null || rankings.isEmpty()) {
            rankings = new ArrayList<>();
        }
        
        result.put("rankings", rankings);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getLeaveStats() {
        Map<String, Object> result = new HashMap<>();
        
        List<String> types = Arrays.asList("事假", "病假", "丧假", "其他");
        List<Long> counts = new ArrayList<>();
        
        for (int i = 1; i <= 4; i++) {
            Long count = leaveMapper.countByType(i);
            counts.add(count != null ? count : 0L);
        }
        
        // 状态统计
        Long pendingCount = leaveMapper.countByStatus(0);
        Long approvedCount = leaveMapper.countByStatus(1);
        Long rejectedCount = leaveMapper.countByStatus(2);
        
        result.put("types", types);
        result.put("counts", counts);
        result.put("pendingCount", pendingCount != null ? pendingCount : 0);
        result.put("approvedCount", approvedCount != null ? approvedCount : 0);
        result.put("rejectedCount", rejectedCount != null ? rejectedCount : 0);
        
        return result;
    }
    
    @Override
    public Map<String, Object> getMonthlyActivityStats() {
        Map<String, Object> result = new HashMap<>();
        
        List<String> months = new ArrayList<>();
        List<Long> schoolCounts = new ArrayList<>();
        List<Long> collegeCounts = new ArrayList<>();
        List<Long> communityCounts = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        
        for (int i = 5; i >= 0; i--) {
            LocalDate date = today.minusMonths(i);
            String monthStr = date.format(formatter);
            months.add(date.format(DateTimeFormatter.ofPattern("M月")));
            
            Long school = activityMapper.countByTypeAndMonth(1, monthStr);
            Long college = activityMapper.countByTypeAndMonth(2, monthStr);
            Long community = activityMapper.countByTypeAndMonth(3, monthStr);
            
            schoolCounts.add(school != null ? school : 0L);
            collegeCounts.add(college != null ? college : 0L);
            communityCounts.add(community != null ? community : 0L);
        }
        
        result.put("months", months);
        result.put("schoolCounts", schoolCounts);
        result.put("collegeCounts", collegeCounts);
        result.put("communityCounts", communityCounts);
        
        return result;
    }
    
    @Override
    public List<Map<String, Object>> getRecentActivities() {
        List<Map<String, Object>> activities = activityMapper.selectRecentActivities(5);
        return activities != null ? activities : new ArrayList<>();
    }
    
    @Override
    public List<Map<String, Object>> getRecentNotices() {
        List<Map<String, Object>> notices = noticeMapper.selectRecentNotices(5);
        return notices != null ? notices : new ArrayList<>();
    }
}









