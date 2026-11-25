package com.familyschool.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.familyschool.common.PageResult;
import com.familyschool.common.Result;
import com.familyschool.entity.*;
import com.familyschool.mapper.*;
import com.familyschool.security.SecurityUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 请假管理Controller
 * 审批流程：学生提交(status=0) -> 通知家长 -> 家长审批通过(status=1)/拒绝(status=3)
 *          -> 辅导员审批通过(status=2)/拒绝(status=3) -> 已销假(status=4)
 */
@Api(tags = "请假管理")
@RestController
@RequestMapping("/leave")
public class LeaveController {
    
    @Autowired
    private LeaveApplicationMapper leaveMapper;
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Autowired
    private OrgClassMapper classMapper;
    
    @Autowired
    private ParentStudentMapper parentStudentMapper;
    
    @Autowired
    private MessageMapper messageMapper;
    
    @ApiOperation("提交请假申请")
    @PostMapping("/apply")
    public Result<Boolean> apply(@RequestBody LeaveApplication leave) {
        Long studentId = SecurityUtils.getUserId();
        if (studentId == null) {
            return Result.unauthorized();
        }
        
        leave.setStudentId(studentId);
        leave.setStatus(0); // 待家长审批
        leave.setCreateTime(LocalDateTime.now());
        
        int result = leaveMapper.insert(leave);
        
        // 提交成功后通知家长
        if (result > 0) {
            notifyParents(studentId, leave);
        }
        
        return Result.success(result > 0);
    }
    
    @ApiOperation("我的请假记录")
    @GetMapping("/my")
    public Result<PageResult<LeaveApplication>> myLeaves(
            @RequestParam(defaultValue = "1") Long pageNum,
            @RequestParam(defaultValue = "10") Long pageSize) {
        Long studentId = SecurityUtils.getUserId();
        if (studentId == null) {
            return Result.unauthorized();
        }
        
        Page<LeaveApplication> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<LeaveApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaveApplication::getStudentId, studentId);
        wrapper.orderByDesc(LeaveApplication::getCreateTime);
        
        Page<LeaveApplication> result = leaveMapper.selectPage(page, wrapper);
        PageResult<LeaveApplication> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("取消请假申请")
    @PostMapping("/{id}/cancel")
    public Result<Boolean> cancel(@PathVariable Long id) {
        Long studentId = SecurityUtils.getUserId();
        if (studentId == null) {
            return Result.unauthorized();
        }
        
        LeaveApplication leave = leaveMapper.selectById(id);
        if (leave == null || !leave.getStudentId().equals(studentId)) {
            return Result.error("请假记录不存在");
        }
        if (leave.getStatus() != 0) {
            return Result.error("只能取消待审批的请假申请");
        }
        
        int result = leaveMapper.deleteById(id);
        return Result.success(result > 0);
    }
    
    @ApiOperation("待审批请假列表（家长/辅导员）")
    @GetMapping("/pending")
    public Result<PageResult<LeaveApplication>> pending(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            return Result.unauthorized();
        }
        
        SysUser currentUser = userMapper.selectById(userId);
        if (currentUser == null) {
            return Result.error("用户不存在");
        }
        
        Page<LeaveApplication> page = new Page<>(current, size);
        LambdaQueryWrapper<LeaveApplication> wrapper = new LambdaQueryWrapper<>();
        
        Integer userType = currentUser.getUserType();
        if (userType != null) {
            if (userType == 2) {
                // 家长：只能看到自己孩子的请假
                LambdaQueryWrapper<ParentStudent> psWrapper = new LambdaQueryWrapper<>();
                psWrapper.eq(ParentStudent::getParentId, userId);
                List<ParentStudent> relations = parentStudentMapper.selectList(psWrapper);
                
                if (relations.isEmpty()) {
                    return Result.success(new PageResult<>(0L, 0L, current, size, Collections.emptyList()));
                }
                
                Set<Long> childIds = relations.stream().map(ParentStudent::getStudentId).collect(Collectors.toSet());
                wrapper.in(LeaveApplication::getStudentId, childIds);
                
                // 家长只看 status=0（待家长审批）和已处理的
                if (status != null) {
                    wrapper.eq(LeaveApplication::getStatus, status);
                }
            } else if (userType == 5) {
                // 辅导员：看到家长已批准的（status=1）和已处理的
                LambdaQueryWrapper<SysUser> studentWrapper = new LambdaQueryWrapper<>();
                studentWrapper.eq(SysUser::getUserType, 1);
                studentWrapper.eq(SysUser::getDeleted, 0);
                Long classId = currentUser.getClassId();
                Long collegeId = currentUser.getCollegeId();
                if (classId != null) {
                    studentWrapper.eq(SysUser::getClassId, classId);
                } else if (collegeId != null) {
                    studentWrapper.eq(SysUser::getCollegeId, collegeId);
                }
                List<SysUser> students = userMapper.selectList(studentWrapper);
                
                if (students.isEmpty()) {
                    return Result.success(new PageResult<>(0L, 0L, current, size, Collections.emptyList()));
                }
                
                Set<Long> studentIds = students.stream().map(SysUser::getId).collect(Collectors.toSet());
                wrapper.in(LeaveApplication::getStudentId, studentIds);
                
                if (status != null) {
                    wrapper.eq(LeaveApplication::getStatus, status);
                } else {
                    wrapper.ge(LeaveApplication::getStatus, 1);
                }
            } else if (userType == 6) {
                Long classId = currentUser.getClassId();
                if (classId != null) {
                    LambdaQueryWrapper<SysUser> studentWrapper = new LambdaQueryWrapper<>();
                    studentWrapper.eq(SysUser::getClassId, classId);
                    studentWrapper.eq(SysUser::getUserType, 1);
                    studentWrapper.eq(SysUser::getDeleted, 0);
                    List<SysUser> students = userMapper.selectList(studentWrapper);
                    
                    if (students.isEmpty()) {
                        return Result.success(new PageResult<>(0L, 0L, current, size, Collections.emptyList()));
                    }
                    
                    Set<Long> studentIds = students.stream().map(SysUser::getId).collect(Collectors.toSet());
                    wrapper.in(LeaveApplication::getStudentId, studentIds);
                }
                if (status != null) {
                    wrapper.eq(LeaveApplication::getStatus, status);
                }
            }
        }
        
        wrapper.orderByDesc(LeaveApplication::getCreateTime);
        
        Page<LeaveApplication> result = leaveMapper.selectPage(page, wrapper);
        fillStudentInfo(result.getRecords());
        
        PageResult<LeaveApplication> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }

    @ApiOperation("分页查询请假（管理端）")
    @GetMapping("/page")
    public Result<PageResult<LeaveApplication>> page(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            LeaveApplication query) {
        Page<LeaveApplication> page = new Page<>(current, size);
        LambdaQueryWrapper<LeaveApplication> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            if (StringUtils.isNotBlank(query.getStudentNo())) {
                LambdaQueryWrapper<SysUser> stuWrapper = new LambdaQueryWrapper<>();
                stuWrapper.eq(SysUser::getUsername, query.getStudentNo());
                stuWrapper.eq(SysUser::getDeleted, 0);
                SysUser stu = userMapper.selectOne(stuWrapper);
                if (stu != null) {
                    wrapper.eq(LeaveApplication::getStudentId, stu.getId());
                } else {
                    return Result.success(new PageResult<>(0L, 0L, current, size, Collections.emptyList()));
                }
            } else {
                wrapper.eq(query.getStudentId() != null, LeaveApplication::getStudentId, query.getStudentId());
            }
            wrapper.eq(query.getStatus() != null, LeaveApplication::getStatus, query.getStatus());
            wrapper.eq(query.getLeaveType() != null, LeaveApplication::getLeaveType, query.getLeaveType());
        }
        wrapper.orderByDesc(LeaveApplication::getCreateTime);
        
        Page<LeaveApplication> result = leaveMapper.selectPage(page, wrapper);
        fillStudentInfo(result.getRecords());
        
        PageResult<LeaveApplication> pageResult = new PageResult<>(
                result.getTotal(), result.getPages(), result.getCurrent(), result.getSize(), result.getRecords());
        return Result.success(pageResult);
    }
    
    @ApiOperation("审批请假")
    @PostMapping("/{id}/approve")
    public Result<Boolean> approve(@PathVariable Long id, 
                                   @RequestBody Map<String, Object> params) {
        Object statusObj = params.get("status");
        if (statusObj == null) {
            return Result.error("缺少审批状态参数");
        }
        Integer status;
        try {
            status = statusObj instanceof Integer ? (Integer) statusObj : Integer.parseInt(statusObj.toString());
        } catch (NumberFormatException e) {
            return Result.error("审批状态参数无效");
        }
        String opinion = params.get("approveRemark") != null ? params.get("approveRemark").toString() : null;
        
        LeaveApplication leave = leaveMapper.selectById(id);
        if (leave == null) {
            return Result.error("请假记录不存在");
        }
        
        Long userId = SecurityUtils.getUserId();
        SysUser currentUser = userMapper.selectById(userId);
        if (currentUser == null) {
            return Result.error("用户不存在");
        }
        
        SysUser student = userMapper.selectById(leave.getStudentId());
        String studentName = student != null ? student.getRealName() : "学生";
        
        Integer userType = currentUser.getUserType();
        if (userType == null) {
            return Result.error("用户类型异常");
        }
        
        if (userType == 2) {
            // 家长审批
            if (leave.getStatus() != 0) {
                return Result.error("该请假申请当前状态不允许家长审批");
            }
            leave.setParentApproveTime(LocalDateTime.now());
            leave.setParentOpinion(opinion);
            
            if (status == 1) {
                // 家长通过 -> 状态变为1（待辅导员审批）
                leave.setStatus(1);
                // 通知辅导员
                notifyCounselor(leave, studentName);
            } else {
                // 家长拒绝 -> 状态变为3
                leave.setStatus(3);
                // 通知学生被拒绝
                sendMessage(null, leave.getStudentId(), "请假申请被家长拒绝",
                    "您的请假申请（" + getLeaveTypeName(leave.getLeaveType()) + "）已被家长拒绝。原因：" + (opinion != null ? opinion : "无"), 1);
            }
        } else if (userType == 5 || userType == 3 || userType == 4) {
            // 辅导员/管理员审批
            if (leave.getStatus() != 1) {
                return Result.error("该请假申请需要先经过家长审批");
            }
            leave.setCounselorId(userId);
            leave.setCounselorApproveTime(LocalDateTime.now());
            leave.setCounselorOpinion(opinion);
            
            if (status == 2) {
                // 辅导员通过 -> 状态变为2（已通过）
                leave.setStatus(2);
                sendMessage(null, leave.getStudentId(), "请假申请已通过",
                    "您的请假申请（" + getLeaveTypeName(leave.getLeaveType()) + "）已获批准。", 1);
            } else {
                // 辅导员拒绝 -> 状态变为3
                leave.setStatus(3);
                sendMessage(null, leave.getStudentId(), "请假申请被辅导员拒绝",
                    "您的请假申请（" + getLeaveTypeName(leave.getLeaveType()) + "）已被辅导员拒绝。原因：" + (opinion != null ? opinion : "无"), 1);
            }
        } else {
            return Result.error("您没有审批权限");
        }
        
        leave.setUpdateTime(LocalDateTime.now());
        int result = leaveMapper.updateById(leave);
        return Result.success(result > 0);
    }
    
    /**
     * 学生提交请假后通知绑定的家长
     */
    private void notifyParents(Long studentId, LeaveApplication leave) {
        SysUser student = userMapper.selectById(studentId);
        String studentName = student != null ? student.getRealName() : "学生";
        
        LambdaQueryWrapper<ParentStudent> psWrapper = new LambdaQueryWrapper<>();
        psWrapper.eq(ParentStudent::getStudentId, studentId);
        List<ParentStudent> relations = parentStudentMapper.selectList(psWrapper);
        
        for (ParentStudent ps : relations) {
            sendMessage(studentId, ps.getParentId(), "您的孩子提交了请假申请",
                studentName + "提交了" + getLeaveTypeName(leave.getLeaveType()) + "申请，请及时审批。请假原因：" + leave.getReason(), 1);
        }
    }
    
    /**
     * 家长审批通过后通知辅导员
     */
    private void notifyCounselor(LeaveApplication leave, String studentName) {
        SysUser student = userMapper.selectById(leave.getStudentId());
        if (student == null) return;
        
        LambdaQueryWrapper<SysUser> counselorWrapper = new LambdaQueryWrapper<>();
        counselorWrapper.eq(SysUser::getUserType, 5);
        counselorWrapper.eq(SysUser::getDeleted, 0);
        if (student.getClassId() != null) {
            counselorWrapper.eq(SysUser::getClassId, student.getClassId());
        } else if (student.getCollegeId() != null) {
            counselorWrapper.eq(SysUser::getCollegeId, student.getCollegeId());
        } else {
            return;
        }
        List<SysUser> counselors = userMapper.selectList(counselorWrapper);
        
        for (SysUser counselor : counselors) {
            sendMessage(null, counselor.getId(), "请假申请待审批",
                studentName + "的" + getLeaveTypeName(leave.getLeaveType()) + "申请已经家长同意，请及时审批。", 1);
        }
    }
    
    private void sendMessage(Long senderId, Long receiverId, String title, String content, Integer msgType) {
        Message msg = new Message();
        msg.setSenderId(senderId != null ? senderId : SecurityUtils.getUserId());
        msg.setReceiverId(receiverId);
        msg.setMsgType(msgType);
        msg.setTitle(title);
        msg.setContent(content);
        msg.setReadStatus(0);
        msg.setCreateTime(LocalDateTime.now());
        msg.setDeleted(0);
        messageMapper.insert(msg);
    }
    
    private String getLeaveTypeName(Integer type) {
        if (type == null) return "请假";
        switch (type) {
            case 1: return "事假";
            case 2: return "病假";
            case 3: return "其他假";
            default: return "请假";
        }
    }
    
    private void fillStudentInfo(List<LeaveApplication> records) {
        if (records == null || records.isEmpty()) return;
        
        Set<Long> studentIds = records.stream().map(LeaveApplication::getStudentId).filter(id -> id != null).collect(Collectors.toSet());
        Map<Long, SysUser> studentMap = studentIds.isEmpty() ? Collections.emptyMap() :
                userMapper.selectBatchIds(studentIds).stream().collect(Collectors.toMap(SysUser::getId, u -> u));
        
        Set<Long> classIds = studentMap.values().stream().map(SysUser::getClassId).filter(id -> id != null).collect(Collectors.toSet());
        Map<Long, String> classMap = classIds.isEmpty() ? Collections.emptyMap() :
                classMapper.selectBatchIds(classIds).stream().collect(Collectors.toMap(OrgClass::getId, OrgClass::getClassName));
        
        for (LeaveApplication leave : records) {
            if (leave.getStudentId() != null) {
                SysUser student = studentMap.get(leave.getStudentId());
                if (student != null) {
                    leave.setStudentNo(student.getUsername());
                    leave.setStudentName(student.getRealName());
                    if (student.getClassId() != null) {
                        leave.setClassName(classMap.get(student.getClassId()));
                    }
                }
            }
        }
    }
}








