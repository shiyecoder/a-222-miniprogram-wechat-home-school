package com.familyschool.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.Notice;
import com.familyschool.entity.NoticeRead;
import com.familyschool.entity.SysUser;
import com.familyschool.mapper.NoticeMapper;
import com.familyschool.mapper.NoticeReadMapper;
import com.familyschool.mapper.SysUserMapper;
import com.familyschool.security.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 通知公告Controller
 */
@Api(tags = "通知公告管理")
@RestController
@RequestMapping("/notice")
public class NoticeController {
    
    @Autowired
    private NoticeMapper noticeMapper;
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Autowired
    private NoticeReadMapper noticeReadMapper;
    
    @ApiOperation("分页查询通知")
    @GetMapping({"/page", "/list"})
    public Result<PageResult<Notice>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(defaultValue = "10") Long pageSize,
            Notice query) {
        Long actualCurrent = pageNum != null && pageNum > 1 ? pageNum : current;
        Long actualSize = pageSize != null && pageSize != 10 ? pageSize : size;
        Page<Notice> page = new Page<>(actualCurrent, actualSize);
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getDeleted, 0);
        if (query != null && query.getStatus() != null) {
            wrapper.eq(Notice::getStatus, query.getStatus());
        }
        if (query != null) {
            wrapper.like(StringUtils.isNotBlank(query.getTitle()), Notice::getTitle, query.getTitle());
            wrapper.eq(query.getNoticeType() != null, Notice::getNoticeType, query.getNoticeType());
        }
        wrapper.orderByDesc(Notice::getTopFlag);
        wrapper.orderByDesc(Notice::getPublishTime);
        Page<Notice> result = noticeMapper.selectPage(page, wrapper);
        
        // 填充发布人姓名
        List<Notice> records = result.getRecords();
        if (records != null && !records.isEmpty()) {
            Set<Long> publisherIds = records.stream()
                    .map(Notice::getPublisherId)
                    .filter(id -> id != null)
                    .collect(Collectors.toSet());
            Map<Long, String> userMap = publisherIds.isEmpty() ? Collections.emptyMap() :
                    userMapper.selectBatchIds(publisherIds).stream()
                            .collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
            for (Notice notice : records) {
                if (notice.getPublisherId() != null) {
                    notice.setPublisherName(userMap.get(notice.getPublisherId()));
                }
            }
        }
        
        PageResult<Notice> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("获取通知详情")
    @GetMapping("/{id}")
    public Result<Notice> getById(@PathVariable Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null || (notice.getDeleted() != null && notice.getDeleted() == 1)) {
            return Result.error("通知不存在");
        }
        return Result.success(notice);
    }
    
    @ApiOperation("新增通知")
    @PostMapping
    public Result<Boolean> add(@RequestBody Notice notice) {
        notice.setPublisherId(SecurityUtils.getUserId());
        notice.setPublishTime(LocalDateTime.now());
        int result = noticeMapper.insert(notice);
        return Result.success(result > 0);
    }
    
    @ApiOperation("修改通知")
    @PutMapping
    public Result<Boolean> update(@RequestBody Notice notice) {
        int result = noticeMapper.updateById(notice);
        return Result.success(result > 0);
    }
    
    @ApiOperation("删除通知")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        int result = noticeMapper.deleteById(id);
        return Result.success(result > 0);
    }
    
    @ApiOperation("置顶/取消置顶")
    @PutMapping("/{id}/top")
    public Result<Boolean> top(@PathVariable Long id, @RequestParam Integer topFlag) {
        Notice notice = new Notice();
        notice.setId(id);
        notice.setTopFlag(topFlag);
        int result = noticeMapper.updateById(notice);
        return Result.success(result > 0);
    }
    
    @ApiOperation("标记已读")
    @PostMapping("/{id}/read")
    public Result<Boolean> markRead(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) return Result.unauthorized();
        
        LambdaQueryWrapper<NoticeRead> check = new LambdaQueryWrapper<>();
        check.eq(NoticeRead::getNoticeId, id);
        check.eq(NoticeRead::getUserId, userId);
        if (noticeReadMapper.selectCount(check) > 0) {
            return Result.success(true);
        }
        
        NoticeRead record = new NoticeRead();
        record.setNoticeId(id);
        record.setUserId(userId);
        record.setReadTime(LocalDateTime.now());
        noticeReadMapper.insert(record);
        return Result.success(true);
    }
}


