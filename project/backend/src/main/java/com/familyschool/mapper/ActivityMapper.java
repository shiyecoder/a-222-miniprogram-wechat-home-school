package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 活动Mapper
 */
@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {
    
    @Select("SELECT COUNT(*) FROM activity WHERE deleted = 0")
    Long countTotal();
    
    @Select("SELECT COUNT(*) FROM activity WHERE activity_type = #{type} AND deleted = 0")
    Long countByType(@Param("type") Integer type);
    
    @Select("SELECT COUNT(*) FROM activity WHERE DATE(create_time) = #{date} AND deleted = 0")
    Long countByDate(@Param("date") String date);
    
    @Select("SELECT COUNT(*) FROM activity_signup WHERE DATE(create_time) = #{date}")
    Long countSignupsByDate(@Param("date") String date);
    
    @Select("SELECT COUNT(*) FROM activity_signup")
    Long countTotalSignups();
    
    @Select("SELECT COUNT(*) FROM activity WHERE activity_type = #{type} AND DATE_FORMAT(create_time, '%Y-%m') = #{month} AND deleted = 0")
    Long countByTypeAndMonth(@Param("type") Integer type, @Param("month") String month);
    
    @Select("SELECT a.id, a.title, a.activity_type as activityType, a.start_time as activityTime, " +
            "a.location, a.status, a.credit_hours as creditHours, " +
            "(SELECT COUNT(*) FROM activity_signup WHERE activity_id = a.id) as signupCount " +
            "FROM activity a WHERE a.deleted = 0 ORDER BY a.create_time DESC LIMIT #{limit}")
    List<Map<String, Object>> selectRecentActivities(@Param("limit") Integer limit);
}
