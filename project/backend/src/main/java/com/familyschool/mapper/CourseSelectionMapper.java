package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.CourseSelection;
import org.apache.ibatis.annotations.Mapper;

/**
 * 学生选课Mapper
 */
@Mapper
public interface CourseSelectionMapper extends BaseMapper<CourseSelection> {
}
