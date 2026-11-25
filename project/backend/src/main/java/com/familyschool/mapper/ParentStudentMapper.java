package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.ParentStudent;
import org.apache.ibatis.annotations.Mapper;

/**
 * 家长-学生关联Mapper
 */
@Mapper
public interface ParentStudentMapper extends BaseMapper<ParentStudent> {
}
