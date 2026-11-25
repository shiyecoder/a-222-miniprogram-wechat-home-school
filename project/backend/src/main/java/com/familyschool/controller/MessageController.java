package com.familyschool.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.Message;
import com.familyschool.entity.SysUser;
import com.familyschool.mapper.MessageMapper;
import com.familyschool.mapper.SysUserMapper;
import com.familyschool.security.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 消息Controller
 */
@Api(tags = "消息管理")
@RestController
@RequestMapping("/message")
public class MessageController {
    
    @Autowired
    private MessageMapper messageMapper;
    
    @Autowired
    private SysUserMapper userMapper;
    
    @ApiOperation("分页查询消息")
    @GetMapping("/page")
    public Result<PageResult<Message>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            Message query) {
        Long userId = SecurityUtils.getUserId();
        
        Page<Message> page = new Page<>(current, size);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        
        // 小程序端只能查看自己收到的消息；管理端可传 receiverId/senderId
        if (query != null && (query.getReceiverId() != null || query.getSenderId() != null)) {
            wrapper.eq(query.getReceiverId() != null, Message::getReceiverId, query.getReceiverId());
            wrapper.eq(query.getSenderId() != null, Message::getSenderId, query.getSenderId());
        } else if (userId != null) {
            wrapper.eq(Message::getReceiverId, userId);
        }
        
        if (query != null) {
            wrapper.eq(query.getMsgType() != null, Message::getMsgType, query.getMsgType());
            wrapper.eq(query.getReadStatus() != null, Message::getReadStatus, query.getReadStatus());
        }
        wrapper.eq(Message::getDeleted, 0);
        wrapper.orderByDesc(Message::getCreateTime);
        
        Page<Message> result = messageMapper.selectPage(page, wrapper);
        
        // 填充发送人和接收人姓名
        List<Message> records = result.getRecords();
        if (records != null && !records.isEmpty()) {
            Set<Long> userIds = new HashSet<>();
            for (Message msg : records) {
                if (msg.getSenderId() != null) userIds.add(msg.getSenderId());
                if (msg.getReceiverId() != null) userIds.add(msg.getReceiverId());
            }
            Map<Long, String> userMap = userIds.isEmpty() ? Collections.emptyMap() :
                    userMapper.selectBatchIds(userIds).stream()
                            .collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
            for (Message msg : records) {
                if (msg.getSenderId() != null) {
                    msg.setSenderName(userMap.get(msg.getSenderId()));
                }
                if (msg.getReceiverId() != null) {
                    msg.setReceiverName(userMap.get(msg.getReceiverId()));
                }
            }
        }
        
        PageResult<Message> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("发送消息")
    @PostMapping
    public Result<Boolean> send(@RequestBody Message message) {
        Long senderId = SecurityUtils.getUserId();
        message.setSenderId(senderId);
        message.setReadStatus(0);
        message.setDeleted(0);
        message.setCreateTime(LocalDateTime.now());
        return Result.success(messageMapper.insert(message) > 0);
    }
    
    @ApiOperation("标记消息已读")
    @PostMapping("/{id}/read")
    public Result<Boolean> markRead(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        Message existing = messageMapper.selectById(id);
        if (existing == null || (userId != null && !userId.equals(existing.getReceiverId()))) {
            return Result.error("消息不存在");
        }
        Message message = new Message();
        message.setId(id);
        message.setReadStatus(1);
        message.setReadTime(LocalDateTime.now());
        return Result.success(messageMapper.updateById(message) > 0);
    }
    
    @ApiOperation("全部标记已读")
    @PostMapping("/readAll")
    public Result<Boolean> markAllRead() {
        Long userId = SecurityUtils.getUserId();
        LambdaUpdateWrapper<Message> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Message::getReceiverId, userId);
        wrapper.eq(Message::getReadStatus, 0);
        wrapper.set(Message::getReadStatus, 1);
        wrapper.set(Message::getReadTime, LocalDateTime.now());
        messageMapper.update(null, wrapper);
        return Result.success(true);
    }
    
    @ApiOperation("删除消息")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        Message existing = messageMapper.selectById(id);
        if (existing == null || (userId != null && !userId.equals(existing.getReceiverId()))) {
            return Result.error("消息不存在");
        }
        Message message = new Message();
        message.setId(id);
        message.setDeleted(1);
        return Result.success(messageMapper.updateById(message) > 0);
    }
}
