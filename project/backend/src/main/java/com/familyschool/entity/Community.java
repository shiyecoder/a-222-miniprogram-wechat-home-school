package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 社区实体类
 */
@Data
@TableName("community")
public class Community implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 社区管理员用户ID */
    private Long userId;
    
    /** 社区名称 */
    private String communityName;
    
    /** 省 */
    private String province;
    
    /** 市 */
    private String city;
    
    /** 区 */
    private String district;
    
    /** 详细地址 */
    private String address;
    
    /** 经度 */
    private BigDecimal longitude;
    
    /** 纬度 */
    private BigDecimal latitude;
    
    /** 联系人 */
    private String contactName;
    
    /** 联系电话 */
    private String contactPhone;
    
    /** 社区简介 */
    private String description;
    
    /** 状态 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
    
    /** 删除标志 */
    @TableLogic
    private Integer deleted;
}
