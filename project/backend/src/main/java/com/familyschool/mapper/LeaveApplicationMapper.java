package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.LeaveApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 请假申请Mapper
 */
@Mapper
public interface LeaveApplicationMapper extends BaseMapper<LeaveApplication> {
    
    @Select("SELECT COUNT(*) FROM leave_application")
    Long countTotal();
    
    @Select("SELECT COUNT(*) FROM leave_application WHERE leave_type = #{type}")
    Long countByType(@Param("type") Integer type);
    
    @Select("SELECT COUNT(*) FROM leave_application WHERE status = #{status}")
    Long countByStatus(@Param("status") Integer status);
}
