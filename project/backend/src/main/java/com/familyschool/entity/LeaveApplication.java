package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 请假申请表
 */
@Data
@TableName("leave_application")
public class LeaveApplication implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 学生用户ID */
    private Long studentId;
    
    /** 请假类型：1-事假 2-病假 3-其他 */
    private Integer leaveType;
    
    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;
    
    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;
    
    /** 请假原因 */
    private String reason;
    
    /** 附件 */
    private String attachment;
    
    /** 状态：0-待审批 1-家长已批 2-辅导员已批 3-已拒绝 4-已销假 */
    private Integer status;
    
    /** 家长审批时间 */
    private LocalDateTime parentApproveTime;
    
    /** 家长意见 */
    private String parentOpinion;
    
    /** 审批辅导员ID */
    private Long counselorId;
    
    /** 辅导员审批时间 */
    private LocalDateTime counselorApproveTime;
    
    /** 辅导员意见 */
    private String counselorOpinion;
    
    /** 销假时间 */
    private LocalDateTime cancelTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /** 学号（非数据库字段） */
    @TableField(exist = false)
    private String studentNo;
    
    /** 学生姓名（非数据库字段） */
    @TableField(exist = false)
    private String studentName;
    
    /** 班级名称（非数据库字段） */
    @TableField(exist = false)
    private String className;
    
    /** 辅导员姓名（非数据库字段） */
    @TableField(exist = false)
    private String counselorName;
}









