package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.Attendance;
import org.apache.ibatis.annotations.Mapper;

/**
 * 考勤Mapper
 */
@Mapper
public interface AttendanceMapper extends BaseMapper<Attendance> {
}
