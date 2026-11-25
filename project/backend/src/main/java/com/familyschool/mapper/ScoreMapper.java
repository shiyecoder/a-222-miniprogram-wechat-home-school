package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.Score;
import org.apache.ibatis.annotations.Mapper;

/**
 * 成绩Mapper
 */
@Mapper
public interface ScoreMapper extends BaseMapper<Score> {
}
