package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.CourseSchedule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课程安排（课表）Mapper
 */
@Mapper
public interface CourseScheduleMapper extends BaseMapper<CourseSchedule> {
}
