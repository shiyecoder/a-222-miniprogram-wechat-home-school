package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通知公告表
 */
@Data
@TableName("notice")
public class Notice implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 通知标题 */
    private String title;
    
    /** 通知内容 */
    private String content;
    
    /** 通知类型：1-校级通知 2-院级通知 3-年级通知 4-班级通知 */
    private Integer noticeType;
    
    /** 附件 */
    private String attachment;
    
    /** 学校ID */
    private Long schoolId;
    
    /** 学院ID */
    private Long collegeId;
    
    /** 班级ID */
    private Long classId;
    
    /** 年级 */
    private String grade;
    
    /** 发布人ID */
    private Long publisherId;
    
    /** 发布时间 */
    private LocalDateTime publishTime;
    
    /** 是否置顶 */
    private Integer topFlag;
    
    /** 状态：0-草稿 1-已发布 */
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    /** 发布人姓名 */
    @TableField(exist = false)
    private String publisherName;
}









