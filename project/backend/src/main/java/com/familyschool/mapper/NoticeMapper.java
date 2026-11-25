package com.familyschool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.familyschool.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 通知公告Mapper
 */
@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {
    
    @Select("SELECT COUNT(*) FROM notice WHERE deleted = 0")
    Long countTotal();
    
    @Select("SELECT n.id, n.title, n.notice_type as noticeType, n.create_time as createTime, " +
            "u.real_name as publisherName " +
            "FROM notice n LEFT JOIN sys_user u ON n.publisher_id = u.id " +
            "WHERE n.deleted = 0 ORDER BY n.create_time DESC LIMIT #{limit}")
    List<Map<String, Object>> selectRecentNotices(@Param("limit") Integer limit);
}
