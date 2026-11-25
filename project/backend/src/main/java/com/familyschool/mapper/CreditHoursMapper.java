package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.CreditHours;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 学时记录Mapper
 */
@Mapper
public interface CreditHoursMapper extends BaseMapper<CreditHours> {
    
    @Select("SELECT COALESCE(SUM(credit_hours), 0) FROM credit_hours")
    Double sumTotalHours();
    
    @Select("SELECT u.real_name as realName, u.username, " +
            "COALESCE(SUM(c.credit_hours), 0) as totalHours, COUNT(c.id) as activityCount " +
            "FROM sys_user u LEFT JOIN credit_hours c ON u.id = c.student_id " +
            "WHERE u.user_type = 1 AND u.deleted = 0 " +
            "GROUP BY u.id, u.real_name, u.username " +
            "ORDER BY totalHours DESC LIMIT #{limit}")
    List<Map<String, Object>> getCreditRanking(@Param("limit") Integer limit);
}
