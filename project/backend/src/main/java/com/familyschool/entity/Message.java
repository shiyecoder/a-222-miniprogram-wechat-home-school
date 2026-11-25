package com.familyschool.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消息实体类
 */
@Data
@TableName("message")
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 发送人ID */
    private Long senderId;
    
    /** 接收人ID */
    private Long receiverId;
    
    /** 消息类型：1-系统消息 2-私信 3-预警通知 */
    private Integer msgType;
    
    /** 消息标题 */
    private String title;
    
    /** 消息内容 */
    private String content;
    
    /** 阅读状态：0-未读 1-已读 */
    private Integer readStatus;
    
    /** 阅读时间 */
    private LocalDateTime readTime;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 删除标志 */
    private Integer deleted;
    
    /** 发送人姓名（非数据库字段） */
    @TableField(exist = false)
    private String senderName;
    
    /** 接收人姓名（非数据库字段） */
    @TableField(exist = false)
    private String receiverName;
}
