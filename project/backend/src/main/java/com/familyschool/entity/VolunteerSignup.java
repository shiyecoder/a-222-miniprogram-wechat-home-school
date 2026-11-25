package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("volunteer_signup")
public class VolunteerSignup implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long activityId;

    private Long studentId;

    private LocalDateTime signupTime;

    private LocalDateTime checkInTime;

    private LocalDateTime checkOutTime;

    /** 0-未签到 1-已签到 2-已签退 */
    private Integer checkStatus;

    /** 学时是否已发放 */
    private Integer creditGranted;

    /** 1-已报名 2-已取消 3-审核中 */
    private Integer status;

    private LocalDateTime createTime;

    @TableField(exist = false)
    private String studentName;

    @TableField(exist = false)
    private String activityName;
}
