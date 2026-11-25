-- ============================================================================
-- 家校社高校学生管理系统 - 完整数据库初始化脚本（建表 + 测试数据）
-- 使用方法：直接在MySQL中执行本文件即可完成数据库创建和测试数据初始化
-- 所有测试账号密码均为：123456
-- ============================================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `family_school_community` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `family_school_community`;

-- ============================================================================
-- 一、基础系统表
-- ============================================================================

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名（学号/工号）',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像路径',
  `gender` tinyint(1) DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `user_type` tinyint(1) NOT NULL COMMENT '用户类型：1-学生 2-家长 3-校级管理员 4-院级管理员 5-辅导员 6-任课教师 7-社区',
  `school_id` bigint(20) DEFAULT NULL COMMENT '所属学校ID',
  `college_id` bigint(20) DEFAULT NULL COMMENT '所属学院ID',
  `class_id` bigint(20) DEFAULT NULL COMMENT '所属班级ID',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `invite_code` varchar(20) DEFAULT NULL COMMENT '邀请码（学生专用，家长绑定用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `description` varchar(200) DEFAULT NULL COMMENT '角色描述',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户角色关联表
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- Web端菜单表
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父菜单ID',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `menu_type` tinyint(1) NOT NULL COMMENT '菜单类型：1-目录 2-菜单 3-按钮',
  `path` varchar(200) DEFAULT NULL COMMENT '路由地址',
  `component` varchar(200) DEFAULT NULL COMMENT '组件路径',
  `permission` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) DEFAULT NULL COMMENT '菜单图标',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序',
  `visible` tinyint(1) DEFAULT 1 COMMENT '是否可见：0-隐藏 1-显示',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Web端菜单表';

-- 小程序菜单表
DROP TABLE IF EXISTS `sys_mini_menu`;
CREATE TABLE `sys_mini_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父菜单ID',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `menu_type` tinyint(1) NOT NULL COMMENT '菜单类型：1-Tab页 2-功能页 3-按钮',
  `page_path` varchar(200) DEFAULT NULL COMMENT '页面路径',
  `permission` varchar(100) DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) DEFAULT NULL COMMENT '菜单图标',
  `sort_order` int(11) DEFAULT 0 COMMENT '排序',
  `visible` tinyint(1) DEFAULT 1 COMMENT '是否可见',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小程序菜单表';

-- 角色Web菜单关联表
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `menu_id` bigint(20) NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`, `menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色Web菜单关联表';

-- 角色小程序菜单关联表
DROP TABLE IF EXISTS `sys_role_mini_menu`;
CREATE TABLE `sys_role_mini_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `mini_menu_id` bigint(20) NOT NULL COMMENT '小程序菜单ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_mini_menu` (`role_id`, `mini_menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色小程序菜单关联表';

-- ============================================================================
-- 二、组织架构表
-- ============================================================================

-- 学校表
DROP TABLE IF EXISTS `org_school`;
CREATE TABLE `org_school` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '学校ID',
  `school_name` varchar(100) NOT NULL COMMENT '学校名称',
  `school_code` varchar(50) DEFAULT NULL COMMENT '学校代码',
  `address` varchar(200) DEFAULT NULL COMMENT '学校地址',
  `logo` varchar(255) DEFAULT NULL COMMENT '学校Logo',
  `description` text DEFAULT NULL COMMENT '学校简介',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学校表';

-- 学院表
DROP TABLE IF EXISTS `org_college`;
CREATE TABLE `org_college` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '学院ID',
  `school_id` bigint(20) NOT NULL COMMENT '所属学校ID',
  `college_name` varchar(100) NOT NULL COMMENT '学院名称',
  `college_code` varchar(50) DEFAULT NULL COMMENT '学院代码',
  `description` text DEFAULT NULL COMMENT '学院简介',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学院表';

-- 专业表
DROP TABLE IF EXISTS `org_major`;
CREATE TABLE `org_major` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '专业ID',
  `college_id` bigint(20) NOT NULL COMMENT '所属学院ID',
  `major_name` varchar(100) NOT NULL COMMENT '专业名称',
  `major_code` varchar(50) DEFAULT NULL COMMENT '专业代码',
  `description` text DEFAULT NULL COMMENT '专业简介',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专业表';

-- 班级表
DROP TABLE IF EXISTS `org_class`;
CREATE TABLE `org_class` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '班级ID',
  `major_id` bigint(20) NOT NULL COMMENT '所属专业ID',
  `college_id` bigint(20) NOT NULL COMMENT '所属学院ID',
  `class_name` varchar(100) NOT NULL COMMENT '班级名称',
  `grade` varchar(20) DEFAULT NULL COMMENT '年级',
  `counselor_id` bigint(20) DEFAULT NULL COMMENT '辅导员ID',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- ============================================================================
-- 三、学生相关表
-- ============================================================================

-- 学生信息扩展表
DROP TABLE IF EXISTS `stu_student`;
CREATE TABLE `stu_student` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `student_no` varchar(50) NOT NULL COMMENT '学号',
  `grade` varchar(20) DEFAULT NULL COMMENT '年级',
  `enrollment_date` date DEFAULT NULL COMMENT '入学日期',
  `id_card` varchar(20) DEFAULT NULL COMMENT '身份证号',
  `birthday` date DEFAULT NULL COMMENT '出生日期',
  `native_place` varchar(100) DEFAULT NULL COMMENT '籍贯',
  `address` varchar(200) DEFAULT NULL COMMENT '家庭住址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  UNIQUE KEY `uk_student_no` (`student_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息扩展表';

-- 家长绑定表
DROP TABLE IF EXISTS `stu_parent_bindind`;
CREATE TABLE `stu_parent_bindind` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `parent_user_id` bigint(20) NOT NULL COMMENT '家长用户ID',
  `student_user_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `relation` varchar(20) DEFAULT NULL COMMENT '关系：父亲、母亲、其他',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_parent_student` (`parent_user_id`, `student_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家长绑定表';

-- ============================================================================
-- 四、教师相关表
-- ============================================================================

-- 教师信息扩展表
DROP TABLE IF EXISTS `tea_teacher`;
CREATE TABLE `tea_teacher` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `teacher_no` varchar(50) NOT NULL COMMENT '工号',
  `title` varchar(50) DEFAULT NULL COMMENT '职称',
  `education` varchar(50) DEFAULT NULL COMMENT '学历',
  `join_date` date DEFAULT NULL COMMENT '入职日期',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  UNIQUE KEY `uk_teacher_no` (`teacher_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师信息扩展表';

-- 辅导员管理年段表
DROP TABLE IF EXISTS `tea_counselor_grade`;
CREATE TABLE `tea_counselor_grade` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `counselor_id` bigint(20) NOT NULL COMMENT '辅导员用户ID',
  `college_id` bigint(20) NOT NULL COMMENT '学院ID',
  `grade` varchar(20) NOT NULL COMMENT '管理年级',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='辅导员管理年段表';

-- 任课教师班级关联表
DROP TABLE IF EXISTS `tea_teacher_class`;
CREATE TABLE `tea_teacher_class` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `teacher_id` bigint(20) NOT NULL COMMENT '教师用户ID',
  `class_id` bigint(20) NOT NULL COMMENT '班级ID',
  `course_id` bigint(20) DEFAULT NULL COMMENT '课程ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任课教师班级关联表';

-- ============================================================================
-- 五、课程相关表
-- ============================================================================

-- 课程表
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '课程ID',
  `course_name` varchar(100) NOT NULL COMMENT '课程名称',
  `course_code` varchar(50) DEFAULT NULL COMMENT '课程代码',
  `course_type` tinyint(1) DEFAULT 1 COMMENT '课程类型：1-必修 2-选修 3-公共课',
  `credit` decimal(3,1) DEFAULT 0.0 COMMENT '学分',
  `hours` int(11) DEFAULT 0 COMMENT '学时',
  `college_id` bigint(20) DEFAULT NULL COMMENT '开课学院ID',
  `description` text DEFAULT NULL COMMENT '课程描述',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 课程安排表（课表）
DROP TABLE IF EXISTS `course_schedule`;
CREATE TABLE `course_schedule` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `course_id` bigint(20) NOT NULL COMMENT '课程ID',
  `class_id` bigint(20) NOT NULL COMMENT '班级ID',
  `teacher_id` bigint(20) NOT NULL COMMENT '任课教师ID',
  `semester` varchar(50) NOT NULL COMMENT '学期',
  `week_day` tinyint(1) NOT NULL COMMENT '星期几：1-7',
  `start_section` int(11) NOT NULL COMMENT '开始节次',
  `end_section` int(11) NOT NULL COMMENT '结束节次',
  `classroom` varchar(100) DEFAULT NULL COMMENT '教室',
  `start_week` int(11) DEFAULT 1 COMMENT '开始周',
  `end_week` int(11) DEFAULT 18 COMMENT '结束周',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程安排表';

-- 学生选课表
DROP TABLE IF EXISTS `course_selection`;
CREATE TABLE `course_selection` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `course_id` bigint(20) NOT NULL COMMENT '课程ID',
  `semester` varchar(50) NOT NULL COMMENT '学期',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1-已选 2-已退',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_course_semester` (`student_id`, `course_id`, `semester`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生选课表';

-- ============================================================================
-- 六、成绩相关表
-- ============================================================================

-- 成绩表
DROP TABLE IF EXISTS `score`;
CREATE TABLE `score` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `course_id` bigint(20) NOT NULL COMMENT '课程ID',
  `semester` varchar(50) NOT NULL COMMENT '学期',
  `regular_score` decimal(5,2) DEFAULT NULL COMMENT '平时成绩',
  `midterm_score` decimal(5,2) DEFAULT NULL COMMENT '期中成绩',
  `final_score` decimal(5,2) DEFAULT NULL COMMENT '期末成绩',
  `total_score` decimal(5,2) DEFAULT NULL COMMENT '总成绩',
  `gpa` decimal(3,2) DEFAULT NULL COMMENT '绩点',
  `teacher_id` bigint(20) DEFAULT NULL COMMENT '录入教师ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_student_course_semester` (`student_id`, `course_id`, `semester`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- 等级考试成绩表
DROP TABLE IF EXISTS `score_level_exam`;
CREATE TABLE `score_level_exam` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `exam_name` varchar(100) NOT NULL COMMENT '考试名称',
  `exam_type` varchar(50) DEFAULT NULL COMMENT '考试类型',
  `exam_date` date DEFAULT NULL COMMENT '考试日期',
  `score` decimal(5,2) DEFAULT NULL COMMENT '成绩',
  `pass_status` tinyint(1) DEFAULT 0 COMMENT '是否通过：0-否 1-是',
  `certificate_no` varchar(100) DEFAULT NULL COMMENT '证书编号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='等级考试成绩表';

-- ============================================================================
-- 七、考勤相关表
-- ============================================================================

-- 考勤记录表
DROP TABLE IF EXISTS `attendance`;
CREATE TABLE `attendance` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `course_id` bigint(20) DEFAULT NULL COMMENT '课程ID',
  `schedule_id` bigint(20) DEFAULT NULL COMMENT '课程安排ID',
  `attendance_date` date NOT NULL COMMENT '考勤日期',
  `status` tinyint(1) NOT NULL COMMENT '状态：1-出勤 2-迟到 3-早退 4-请假 5-旷课',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  `recorder_id` bigint(20) DEFAULT NULL COMMENT '记录人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

-- ============================================================================
-- 八、请假相关表
-- ============================================================================

-- 请假申请表
DROP TABLE IF EXISTS `leave_application`;
CREATE TABLE `leave_application` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `leave_type` tinyint(1) NOT NULL COMMENT '请假类型：1-事假 2-病假 3-其他',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `reason` text NOT NULL COMMENT '请假原因',
  `attachment` varchar(255) DEFAULT NULL COMMENT '附件（如病假条）',
  `status` tinyint(1) DEFAULT 0 COMMENT '状态：0-待审批 1-家长已批 2-辅导员已批 3-已拒绝 4-已销假',
  `parent_approve_time` datetime DEFAULT NULL COMMENT '家长审批时间',
  `parent_opinion` varchar(200) DEFAULT NULL COMMENT '家长意见',
  `counselor_id` bigint(20) DEFAULT NULL COMMENT '审批辅导员ID',
  `counselor_approve_time` datetime DEFAULT NULL COMMENT '辅导员审批时间',
  `counselor_opinion` varchar(200) DEFAULT NULL COMMENT '辅导员意见',
  `cancel_time` datetime DEFAULT NULL COMMENT '销假时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假申请表';

-- ============================================================================
-- 九、活动相关表
-- ============================================================================

-- 活动表（校级、院级活动）
DROP TABLE IF EXISTS `activity`;
CREATE TABLE `activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `title` varchar(200) NOT NULL COMMENT '活动标题',
  `activity_type` tinyint(1) NOT NULL COMMENT '活动类型：1-校级活动 2-院级活动',
  `cover_image` varchar(255) DEFAULT NULL COMMENT '封面图片',
  `content` text DEFAULT NULL COMMENT '活动内容',
  `location` varchar(200) DEFAULT NULL COMMENT '活动地点',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `signup_start` datetime DEFAULT NULL COMMENT '报名开始时间',
  `signup_end` datetime DEFAULT NULL COMMENT '报名截止时间',
  `max_participants` int(11) DEFAULT 0 COMMENT '最大参与人数，0表示不限',
  `current_participants` int(11) DEFAULT 0 COMMENT '当前报名人数',
  `credit_hours` decimal(3,1) DEFAULT 0.0 COMMENT '二课学时',
  `sign_code` varchar(50) DEFAULT NULL COMMENT '签到码（用于生成二维码扫码签到）',
  `school_id` bigint(20) DEFAULT NULL COMMENT '学校ID',
  `college_id` bigint(20) DEFAULT NULL COMMENT '学院ID（院级活动）',
  `publisher_id` bigint(20) NOT NULL COMMENT '发布人ID',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0-草稿 1-已发布 2-进行中 3-已结束 4-已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动表';

-- 活动报名表
DROP TABLE IF EXISTS `activity_signup`;
CREATE TABLE `activity_signup` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `activity_id` bigint(20) NOT NULL COMMENT '活动ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `signup_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `check_in_time` datetime DEFAULT NULL COMMENT '签到时间',
  `check_in_status` tinyint(1) DEFAULT 0 COMMENT '签到状态：0-未签到 1-已签到',
  `credit_granted` tinyint(1) DEFAULT 0 COMMENT '学时是否已发放：0-否 1-是',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1-已报名 2-已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_student` (`activity_id`, `student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名表';

-- ============================================================================
-- 十、社区志愿活动相关表
-- ============================================================================

-- 社区表
DROP TABLE IF EXISTS `community`;
CREATE TABLE `community` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '社区ID',
  `user_id` bigint(20) NOT NULL COMMENT '社区管理员用户ID',
  `community_name` varchar(100) NOT NULL COMMENT '社区名称',
  `province` varchar(50) DEFAULT NULL COMMENT '省',
  `city` varchar(50) DEFAULT NULL COMMENT '市',
  `district` varchar(50) DEFAULT NULL COMMENT '区',
  `address` varchar(200) DEFAULT NULL COMMENT '详细地址',
  `longitude` decimal(10,6) DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,6) DEFAULT NULL COMMENT '纬度',
  `contact_name` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `description` text DEFAULT NULL COMMENT '社区简介',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='社区表';

-- 志愿活动表
DROP TABLE IF EXISTS `volunteer_activity`;
CREATE TABLE `volunteer_activity` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `community_id` bigint(20) NOT NULL COMMENT '社区ID',
  `title` varchar(200) NOT NULL COMMENT '活动标题',
  `cover_image` varchar(255) DEFAULT NULL COMMENT '封面图片',
  `content` text DEFAULT NULL COMMENT '活动内容',
  `location` varchar(200) DEFAULT NULL COMMENT '活动地点',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `signup_start` datetime DEFAULT NULL COMMENT '报名开始时间',
  `signup_end` datetime DEFAULT NULL COMMENT '报名截止时间',
  `max_participants` int(11) DEFAULT 0 COMMENT '最大参与人数',
  `current_participants` int(11) DEFAULT 0 COMMENT '当前报名人数',
  `credit_hours` decimal(3,1) DEFAULT 0.0 COMMENT '二课学时',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0-草稿 1-已发布 2-进行中 3-已结束 4-已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿活动表';

-- 志愿活动报名表
DROP TABLE IF EXISTS `volunteer_signup`;
CREATE TABLE `volunteer_signup` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `activity_id` bigint(20) NOT NULL COMMENT '活动ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `signup_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `check_in_time` datetime DEFAULT NULL COMMENT '签到时间',
  `check_out_time` datetime DEFAULT NULL COMMENT '签退时间',
  `check_status` tinyint(1) DEFAULT 0 COMMENT '签到状态：0-未签到 1-已签到 2-已签退',
  `credit_granted` tinyint(1) DEFAULT 0 COMMENT '学时是否已发放',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1-已报名 2-已取消 3-审核中',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_student` (`activity_id`, `student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿活动报名表';

-- ============================================================================
-- 十一、二课学时表
-- ============================================================================

-- 二课学时记录表
DROP TABLE IF EXISTS `credit_hours`;
CREATE TABLE `credit_hours` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `source_type` tinyint(1) NOT NULL COMMENT '来源类型：1-校级活动 2-院级活动 3-社区志愿活动',
  `source_id` bigint(20) NOT NULL COMMENT '来源ID（活动ID）',
  `source_name` varchar(200) DEFAULT NULL COMMENT '来源名称',
  `credit_hours` decimal(3,1) NOT NULL COMMENT '学时数',
  `grant_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发放时间',
  `operator_id` bigint(20) DEFAULT NULL COMMENT '操作人ID',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='二课学时记录表';

-- ============================================================================
-- 十二、通知公告相关表
-- ============================================================================

-- 通知公告表
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `title` varchar(200) NOT NULL COMMENT '通知标题',
  `content` text NOT NULL COMMENT '通知内容',
  `notice_type` tinyint(1) NOT NULL COMMENT '通知类型：1-校级通知 2-院级通知 3-年级通知 4-班级通知',
  `attachment` varchar(255) DEFAULT NULL COMMENT '附件',
  `school_id` bigint(20) DEFAULT NULL COMMENT '学校ID',
  `college_id` bigint(20) DEFAULT NULL COMMENT '学院ID',
  `class_id` bigint(20) DEFAULT NULL COMMENT '班级ID',
  `grade` varchar(20) DEFAULT NULL COMMENT '年级',
  `publisher_id` bigint(20) NOT NULL COMMENT '发布人ID',
  `publish_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `top_flag` tinyint(1) DEFAULT 0 COMMENT '是否置顶：0-否 1-是',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0-草稿 1-已发布',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';

-- 通知阅读记录表
DROP TABLE IF EXISTS `notice_read`;
CREATE TABLE `notice_read` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `notice_id` bigint(20) NOT NULL COMMENT '通知ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `read_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_notice_user` (`notice_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知阅读记录表';

-- ============================================================================
-- 十三、消息相关表
-- ============================================================================

-- 消息表
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `sender_id` bigint(20) NOT NULL COMMENT '发送人ID',
  `receiver_id` bigint(20) NOT NULL COMMENT '接收人ID',
  `msg_type` tinyint(1) DEFAULT 1 COMMENT '消息类型：1-系统消息 2-私信 3-预警通知',
  `title` varchar(200) DEFAULT NULL COMMENT '消息标题',
  `content` text NOT NULL COMMENT '消息内容',
  `read_status` tinyint(1) DEFAULT 0 COMMENT '阅读状态：0-未读 1-已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息表';

-- ============================================================================
-- 十四、等级考试报名表
-- ============================================================================

-- 等级考试表
DROP TABLE IF EXISTS `level_exam`;
CREATE TABLE `level_exam` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '考试ID',
  `exam_name` varchar(100) NOT NULL COMMENT '考试名称',
  `exam_type` varchar(50) DEFAULT NULL COMMENT '考试类型',
  `exam_date` date DEFAULT NULL COMMENT '考试日期',
  `signup_start` datetime DEFAULT NULL COMMENT '报名开始时间',
  `signup_end` datetime DEFAULT NULL COMMENT '报名截止时间',
  `fee` decimal(10,2) DEFAULT 0.00 COMMENT '报名费用',
  `description` text DEFAULT NULL COMMENT '考试说明',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：0-未开始 1-报名中 2-已结束',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '删除标志',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='等级考试表';

-- 等级考试报名表
DROP TABLE IF EXISTS `level_exam_signup`;
CREATE TABLE `level_exam_signup` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `exam_id` bigint(20) NOT NULL COMMENT '考试ID',
  `student_id` bigint(20) NOT NULL COMMENT '学生用户ID',
  `signup_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `pay_status` tinyint(1) DEFAULT 0 COMMENT '支付状态：0-未支付 1-已支付',
  `status` tinyint(1) DEFAULT 1 COMMENT '状态：1-已报名 2-已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_exam_student` (`exam_id`, `student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='等级考试报名表';

-- ============================================================================
-- 十五、校历表
-- ============================================================================

DROP TABLE IF EXISTS `school_calendar`;
CREATE TABLE `school_calendar` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `school_id` bigint(20) NOT NULL COMMENT '学校ID',
  `semester` varchar(50) NOT NULL COMMENT '学期',
  `event_name` varchar(200) NOT NULL COMMENT '事件名称',
  `event_date` date NOT NULL COMMENT '事件日期',
  `end_date` date DEFAULT NULL COMMENT '结束日期',
  `event_type` tinyint(1) DEFAULT 1 COMMENT '事件类型：1-假期 2-考试 3-活动 4-其他',
  `description` text DEFAULT NULL COMMENT '描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='校历表';

-- ============================================================================
-- 十六、文件上传记录表
-- ============================================================================

DROP TABLE IF EXISTS `sys_file`;
CREATE TABLE `sys_file` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `original_name` varchar(255) NOT NULL COMMENT '原始文件名',
  `file_name` varchar(255) NOT NULL COMMENT '存储文件名',
  `file_path` varchar(500) NOT NULL COMMENT '文件路径',
  `file_size` bigint(20) DEFAULT 0 COMMENT '文件大小（字节）',
  `file_type` varchar(100) DEFAULT NULL COMMENT '文件类型',
  `uploader_id` bigint(20) DEFAULT NULL COMMENT '上传人ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件上传记录表';

-- ============================================================================
-- 十七、短信验证码记录表
-- ============================================================================

DROP TABLE IF EXISTS `sms_code`;
CREATE TABLE `sms_code` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `phone` varchar(20) NOT NULL COMMENT '手机号',
  `code` varchar(10) NOT NULL COMMENT '验证码',
  `expire_time` datetime NOT NULL COMMENT '过期时间',
  `used` tinyint(1) DEFAULT 0 COMMENT '是否已使用：0-否 1-是',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信验证码记录表';

-- ============================================================================
-- ============================================================================
--                          初始化数据（角色、菜单、权限）
-- ============================================================================
-- ============================================================================

-- 初始化角色
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `description`) VALUES
(1, '超级管理员', 'SUPER_ADMIN', '系统超级管理员，拥有所有权限'),
(2, '学生', 'STUDENT', '学生角色'),
(3, '家长', 'PARENT', '家长角色'),
(4, '校级管理员', 'SCHOOL_ADMIN', '校级管理员角色'),
(5, '院级管理员', 'COLLEGE_ADMIN', '院级管理员角色'),
(6, '辅导员', 'COUNSELOR', '辅导员角色'),
(7, '任课教师', 'TEACHER', '任课教师角色'),
(8, '社区管理员', 'COMMUNITY', '社区管理员角色');

-- 初始化超级管理员用户（密码：123456，使用BCrypt加密）
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `user_type`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '超级管理员', 3, 1);
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (1, 1);

-- 初始化Web端菜单
INSERT INTO `sys_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `path`, `component`, `permission`, `icon`, `sort_order`) VALUES
-- 系统管理
(1, 0, '系统管理', 1, '/system', NULL, NULL, 'Setting', 1),
(2, 1, '用户管理', 2, '/system/user', 'system/user/index', 'system:user:list', 'User', 1),
(3, 1, '角色管理', 2, '/system/role', 'system/role/index', 'system:role:list', 'UserFilled', 2),
(4, 1, '菜单管理', 2, '/system/menu', 'system/menu/index', 'system:menu:list', 'Menu', 3),
(5, 1, '小程序菜单', 2, '/system/miniMenu', 'system/miniMenu/index', 'system:miniMenu:list', 'Cellphone', 4),
-- 组织管理
(10, 0, '组织管理', 1, '/org', NULL, NULL, 'OfficeBuilding', 2),
(11, 10, '学校管理', 2, '/org/school', 'org/school/index', 'org:school:list', 'School', 1),
(12, 10, '学院管理', 2, '/org/college', 'org/college/index', 'org:college:list', 'House', 2),
(13, 10, '专业管理', 2, '/org/major', 'org/major/index', 'org:major:list', 'Reading', 3),
(14, 10, '班级管理', 2, '/org/class', 'org/class/index', 'org:class:list', 'Collection', 4),
-- 用户中心
(20, 0, '用户中心', 1, '/userCenter', NULL, NULL, 'Avatar', 3),
(21, 20, '学生管理', 2, '/userCenter/student', 'userCenter/student/index', 'user:student:list', 'User', 1),
(22, 20, '家长管理', 2, '/userCenter/parent', 'userCenter/parent/index', 'user:parent:list', 'UserFilled', 2),
(23, 20, '教师管理', 2, '/userCenter/teacher', 'userCenter/teacher/index', 'user:teacher:list', 'Avatar', 3),
(24, 20, '社区管理', 2, '/userCenter/community', 'userCenter/community/index', 'user:community:list', 'Location', 4),
-- 教务管理
(30, 0, '教务管理', 1, '/education', NULL, NULL, 'Notebook', 4),
(31, 30, '课程管理', 2, '/education/course', 'education/course/index', 'edu:course:list', 'Tickets', 1),
(32, 30, '课表管理', 2, '/education/schedule', 'education/schedule/index', 'edu:schedule:list', 'Calendar', 2),
(33, 30, '成绩管理', 2, '/education/score', 'education/score/index', 'edu:score:list', 'Document', 3),
(34, 30, '考勤管理', 2, '/education/attendance', 'education/attendance/index', 'edu:attendance:list', 'Clock', 4),
(35, 30, '请假管理', 2, '/education/leave', 'education/leave/index', 'edu:leave:list', 'DocumentRemove', 5),
-- 活动管理
(40, 0, '活动管理', 1, '/activity', NULL, NULL, 'Flag', 5),
(41, 40, '校级活动', 2, '/activity/school', 'activity/school/index', 'activity:school:list', 'Trophy', 1),
(42, 40, '院级活动', 2, '/activity/college', 'activity/college/index', 'activity:college:list', 'Medal', 2),
(43, 40, '志愿活动', 2, '/activity/volunteer', 'activity/volunteer/index', 'activity:volunteer:list', 'Promotion', 3),
(44, 40, '二课学时', 2, '/activity/credit', 'activity/credit/index', 'activity:credit:list', 'Coin', 4),
-- 通知管理
(50, 0, '通知管理', 1, '/notice', NULL, NULL, 'Bell', 6),
(51, 50, '通知公告', 2, '/notice/list', 'notice/list/index', 'notice:list:list', 'ChatDotSquare', 1),
(52, 50, '消息中心', 2, '/notice/message', 'notice/message/index', 'notice:message:list', 'Message', 2),
-- 考试管理
(60, 0, '考试管理', 1, '/exam', NULL, NULL, 'Edit', 7),
(61, 60, '等级考试', 2, '/exam/level', 'exam/level/index', 'exam:level:list', 'EditPen', 1),
(62, 60, '报名管理', 2, '/exam/signup', 'exam/signup/index', 'exam:signup:list', 'List', 2),
-- 校历管理
(70, 0, '校历管理', 1, '/calendar', NULL, NULL, 'Calendar', 8),
(71, 70, '校历设置', 2, '/calendar/setting', 'calendar/setting/index', 'calendar:setting:list', 'SetUp', 1);

-- 为超级管理员分配所有菜单
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, id FROM `sys_menu`;

-- 初始化小程序菜单
INSERT INTO `sys_mini_menu` (`id`, `parent_id`, `menu_name`, `menu_type`, `page_path`, `permission`, `icon`, `sort_order`) VALUES
-- Tab页
(1, 0, '首页', 1, '/pages/index/index', NULL, 'home', 1),
(2, 0, '活动', 1, '/pages/activity/index', NULL, 'flag', 2),
(3, 0, '消息', 1, '/pages/message/index', NULL, 'chat', 3),
(4, 0, '我的', 1, '/pages/mine/index', NULL, 'user', 4),
-- 学生功能页
(10, 0, '学生功能', 2, NULL, NULL, NULL, 10),
(11, 10, '请假申请', 2, '/pages/student/leave/index', 'student:leave', 'document', 1),
(12, 10, '公共课选课', 2, '/pages/student/course/index', 'student:course', 'notebook', 2),
(13, 10, '我的课表', 2, '/pages/student/schedule/index', 'student:schedule', 'calendar', 3),
(14, 10, '成绩查询', 2, '/pages/student/score/index', 'student:score', 'document', 4),
(15, 10, '考试报名', 2, '/pages/student/exam/index', 'student:exam', 'edit', 5),
(16, 10, '二课学时', 2, '/pages/student/credit/index', 'student:credit', 'coin', 6),
-- 家长功能页
(20, 0, '家长功能', 2, NULL, NULL, NULL, 20),
(21, 20, '查看考勤', 2, '/pages/parent/attendance/index', 'parent:attendance', 'clock', 1),
(22, 20, '审批请假', 2, '/pages/parent/leave/index', 'parent:leave', 'document', 2),
(23, 20, '查看成绩', 2, '/pages/parent/score/index', 'parent:score', 'document', 3),
(24, 20, '联系辅导员', 2, '/pages/parent/contact/index', 'parent:contact', 'chat', 4),
-- 教师功能页
(30, 0, '教师功能', 2, NULL, NULL, NULL, 30),
(31, 30, '考勤管理', 2, '/pages/teacher/attendance/index', 'teacher:attendance', 'clock', 1),
(32, 30, '成绩录入', 2, '/pages/teacher/score/index', 'teacher:score', 'edit', 2),
-- 辅导员功能页
(40, 0, '辅导员功能', 2, NULL, NULL, NULL, 40),
(41, 40, '请假审批', 2, '/pages/counselor/leave/index', 'counselor:leave', 'document', 1),
(42, 40, '学生管理', 2, '/pages/counselor/student/index', 'counselor:student', 'user', 2),
(43, 40, '联系家长', 2, '/pages/counselor/contact/index', 'counselor:contact', 'chat', 3),
(44, 40, '发布通知', 2, '/pages/counselor/notice/index', 'counselor:notice', 'bell', 4),
-- 管理员功能页
(50, 0, '管理员功能', 2, NULL, NULL, NULL, 50),
(51, 50, '发布活动', 2, '/pages/admin/activity/index', 'admin:activity', 'flag', 1),
(52, 50, '发布通知', 2, '/pages/admin/notice/index', 'admin:notice', 'bell', 2),
-- 社区功能页
(60, 0, '社区功能', 2, NULL, NULL, NULL, 60),
(61, 60, '发布志愿活动', 2, '/pages/community/activity/index', 'community:activity', 'promotion', 1),
(62, 60, '活动管理', 2, '/pages/community/manage/index', 'community:manage', 'setting', 2);

-- 为各角色分配小程序菜单
-- 学生角色
INSERT INTO `sys_role_mini_menu` (`role_id`, `mini_menu_id`) VALUES
(2, 1), (2, 2), (2, 3), (2, 4), (2, 10), (2, 11), (2, 12), (2, 13), (2, 14), (2, 15), (2, 16);
-- 家长角色
INSERT INTO `sys_role_mini_menu` (`role_id`, `mini_menu_id`) VALUES
(3, 1), (3, 3), (3, 4), (3, 20), (3, 21), (3, 22), (3, 23), (3, 24);
-- 任课教师角色
INSERT INTO `sys_role_mini_menu` (`role_id`, `mini_menu_id`) VALUES
(7, 1), (7, 3), (7, 4), (7, 30), (7, 31), (7, 32);
-- 辅导员角色
INSERT INTO `sys_role_mini_menu` (`role_id`, `mini_menu_id`) VALUES
(6, 1), (6, 3), (6, 4), (6, 40), (6, 41), (6, 42), (6, 43), (6, 44);
-- 校级/院级管理员角色
INSERT INTO `sys_role_mini_menu` (`role_id`, `mini_menu_id`) VALUES
(4, 1), (4, 2), (4, 3), (4, 4), (4, 50), (4, 51), (4, 52);
INSERT INTO `sys_role_mini_menu` (`role_id`, `mini_menu_id`) VALUES
(5, 1), (5, 2), (5, 3), (5, 4), (5, 50), (5, 51), (5, 52);
-- 社区角色
INSERT INTO `sys_role_mini_menu` (`role_id`, `mini_menu_id`) VALUES
(8, 1), (8, 3), (8, 4), (8, 60), (8, 61), (8, 62);

-- ============================================================================
-- ============================================================================
--                          测试数据
-- ============================================================================
-- ============================================================================

-- 初始化学校
INSERT INTO `org_school` (`id`, `school_name`, `school_code`, `address`) VALUES
(1, '新疆师范大学', 'XJNU', '新疆维吾尔自治区乌鲁木齐市');

-- 初始化学院
INSERT INTO `org_college` (`id`, `school_id`, `college_name`, `college_code`) VALUES
(1, 1, '大数据与人工智能学院', 'DSJYRGZN'),
(2, 1, '信息工程学院', 'XXGC'),
(3, 1, '机械工程学院', 'JXGC'),
(4, 1, '经济管理学院', 'JJGL'),
(5, 1, '外国语学院', 'WGYXY');

-- 初始化专业
INSERT INTO `org_major` (`id`, `college_id`, `major_name`, `major_code`) VALUES
(1, 1, '网络工程', 'WLGC'),
(2, 1, '计算机科学与技术', 'JSJKX'),
(3, 1, '数据科学与大数据技术', 'SJKX'),
(4, 2, '软件工程', 'RJGC'),
(5, 2, '信息安全', 'XXAQ'),
(6, 3, '机械设计制造及其自动化', 'JXSJ'),
(7, 4, '会计学', 'KJX'),
(8, 5, '英语', 'YY');

-- 初始化班级
INSERT INTO `org_class` (`id`, `major_id`, `college_id`, `class_name`, `grade`) VALUES
(1, 1, 1, '网络工程2201班', '2022'),
(2, 2, 1, '计算机2201班', '2022'),
(3, 2, 1, '计算机2202班', '2022'),
(4, 3, 1, '大数据2201班', '2022'),
(5, 4, 2, '软件工程2201班', '2022'),
(6, 5, 2, '信息安全2201班', '2022'),
(7, 1, 1, '网络工程2301班', '2023'),
(8, 2, 1, '计算机2301班', '2023');

-- ============================================================================
-- 测试用户（密码均为：123456）
-- ============================================================================

-- 校级管理员
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `user_type`, `school_id`, `status`) VALUES
(2, 'schooladmin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张校长', 3, 1, 1);
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (2, 4);

-- 院级管理员
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `user_type`, `school_id`, `college_id`, `status`) VALUES
(3, 'collegeadmin1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李院长', 4, 1, 1, 1),
(4, 'collegeadmin2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王院长', 4, 1, 2, 1);
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (3, 5), (4, 5);

-- 辅导员
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `user_type`, `phone`, `school_id`, `college_id`, `status`) VALUES
(5, 'counselor1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '陈老师', 5, '13800001001', 1, 1, 1),
(6, 'counselor2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '刘老师', 5, '13800001002', 1, 1, 1),
(7, 'counselor3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵老师', 5, '13800001003', 1, 2, 1);
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (5, 6), (6, 6), (7, 6);

-- 任课教师
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `user_type`, `phone`, `school_id`, `college_id`, `status`) VALUES
(8, 'teacher1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '孙教授', 6, '13800002001', 1, 1, 1),
(9, 'teacher2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '钱教授', 6, '13800002002', 1, 1, 1),
(10, 'teacher3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '周老师', 6, '13800002003', 1, 2, 1);
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (8, 7), (9, 7), (10, 7);

-- 学生
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `gender`, `user_type`, `phone`, `school_id`, `college_id`, `class_id`, `invite_code`, `status`) VALUES
(11, '2022001001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三', 1, 1, '13900001001', 1, 1, 1, 'INV001', 1),
(12, '2022001002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李四', 1, 1, '13900001002', 1, 1, 1, 'INV002', 1),
(13, '2022001003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王五', 1, 1, '13900001003', 1, 1, 2, 'INV003', 1),
(14, '2022001004', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵六', 2, 1, '13900001004', 1, 1, 2, 'INV004', 1),
(15, '2022001005', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '孙七', 1, 1, '13900001005', 1, 1, 3, 'INV005', 1),
(16, '2022001006', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '周八', 2, 1, '13900001006', 1, 1, 4, 'INV006', 1),
(17, '2022002001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '吴九', 1, 1, '13900002001', 1, 2, 5, 'INV007', 1),
(18, '2022002002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '郑十', 2, 1, '13900002002', 1, 2, 5, 'INV008', 1),
(19, '2023001001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '冯一一', 1, 1, '13900003001', 1, 1, 7, 'INV009', 1),
(20, '2023001002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '陈二二', 2, 1, '13900003002', 1, 1, 8, 'INV010', 1);
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(11, 2), (12, 2), (13, 2), (14, 2), (15, 2), (16, 2), (17, 2), (18, 2), (19, 2), (20, 2);

-- 学生扩展信息
INSERT INTO `stu_student` (`user_id`, `student_no`, `grade`, `enrollment_date`) VALUES
(11, '2022001001', '2022', '2022-09-01'),
(12, '2022001002', '2022', '2022-09-01'),
(13, '2022001003', '2022', '2022-09-01'),
(14, '2022001004', '2022', '2022-09-01'),
(15, '2022001005', '2022', '2022-09-01'),
(16, '2022001006', '2022', '2022-09-01'),
(17, '2022002001', '2022', '2022-09-01'),
(18, '2022002002', '2022', '2022-09-01'),
(19, '2023001001', '2023', '2023-09-01'),
(20, '2023001002', '2023', '2023-09-01');

-- 家长
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `gender`, `user_type`, `phone`, `status`) VALUES
(21, 'parent1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三爸爸', 1, 2, '13800003001', 1),
(22, 'parent2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李四妈妈', 2, 2, '13800003002', 1),
(23, 'parent3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王五爸爸', 1, 2, '13800003003', 1);
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (21, 3), (22, 3), (23, 3);

-- 绑定家长学生关系
INSERT INTO `stu_parent_bindind` (`parent_user_id`, `student_user_id`, `relation`) VALUES
(21, 11, '父亲'),
(22, 12, '母亲'),
(23, 13, '父亲');

-- 社区管理员
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `user_type`, `phone`, `status`) VALUES
(24, 'community1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '社区张主任', 7, '13800004001', 1),
(25, 'community2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '社区李主任', 7, '13800004002', 1);
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES (24, 8), (25, 8);

-- 教师扩展信息
INSERT INTO `tea_teacher` (`user_id`, `teacher_no`, `title`, `education`, `join_date`) VALUES
(5, 'T2020001', '讲师', '硕士', '2020-09-01'),
(6, 'T2019001', '讲师', '硕士', '2019-09-01'),
(7, 'T2018001', '副教授', '博士', '2018-09-01'),
(8, 'T2015001', '教授', '博士', '2015-09-01'),
(9, 'T2016001', '副教授', '博士', '2016-09-01'),
(10, 'T2017001', '讲师', '硕士', '2017-09-01');

-- 更新班级辅导员
UPDATE `org_class` SET `counselor_id` = 5 WHERE `id` IN (1, 2, 3, 4);
UPDATE `org_class` SET `counselor_id` = 6 WHERE `id` IN (7, 8);
UPDATE `org_class` SET `counselor_id` = 7 WHERE `id` IN (5, 6);

-- ============================================================================
-- 社区数据
-- ============================================================================

INSERT INTO `community` (`id`, `user_id`, `community_name`, `province`, `city`, `district`, `address`, `contact_name`, `contact_phone`) VALUES
(1, 24, '阳光社区', '河南省', '郑州市', '金水区', '农业路100号', '张主任', '13800004001'),
(2, 25, '幸福社区', '河南省', '郑州市', '中原区', '建设路200号', '李主任', '13800004002');

-- ============================================================================
-- 课程数据
-- ============================================================================

INSERT INTO `course` (`id`, `course_name`, `course_code`, `course_type`, `credit`, `hours`, `college_id`) VALUES
(1, '高等数学', 'MATH001', 1, 4.0, 64, NULL),
(2, '大学英语', 'ENG001', 1, 3.0, 48, NULL),
(3, '计算机网络', 'CS001', 1, 3.0, 48, 1),
(4, '数据结构与算法', 'CS002', 1, 4.0, 64, 1),
(5, 'Java程序设计', 'CS003', 1, 3.5, 56, 1),
(6, '数据库原理', 'CS004', 1, 3.0, 48, 1),
(7, '操作系统', 'CS005', 1, 3.0, 48, 1),
(8, '人工智能导论', 'AI001', 2, 2.0, 32, 1),
(9, '大数据技术', 'BD001', 2, 2.5, 40, 1),
(10, '体育', 'PE001', 1, 1.0, 32, NULL);

-- ============================================================================
-- 课表数据
-- ============================================================================

INSERT INTO `course_schedule` (`id`, `course_id`, `class_id`, `teacher_id`, `semester`, `week_day`, `start_section`, `end_section`, `classroom`, `start_week`, `end_week`) VALUES
-- 网络工程2201班课表
(1, 1, 1, 8, '2024-2025-1', 1, 1, 2, '教学楼A101', 1, 16),
(2, 2, 1, 9, '2024-2025-1', 1, 3, 4, '教学楼A102', 1, 16),
(3, 3, 1, 8, '2024-2025-1', 2, 1, 2, '教学楼B201', 1, 16),
(4, 5, 1, 9, '2024-2025-1', 2, 5, 6, '机房C301', 1, 16),
(5, 6, 1, 8, '2024-2025-1', 3, 3, 4, '教学楼A103', 1, 16),
(6, 8, 1, 9, '2024-2025-1', 4, 1, 2, '教学楼B202', 1, 16),
(7, 4, 1, 8, '2024-2025-1', 4, 3, 4, '机房C302', 1, 16),
(8, 10, 1, 10, '2024-2025-1', 5, 5, 6, '体育馆', 1, 16),
-- 计算机2201班课表
(9, 1, 2, 8, '2024-2025-1', 1, 5, 6, '教学楼A101', 1, 16),
(10, 3, 2, 8, '2024-2025-1', 2, 3, 4, '教学楼B201', 1, 16),
(11, 4, 2, 9, '2024-2025-1', 3, 1, 2, '机房C301', 1, 16),
(12, 7, 2, 8, '2024-2025-1', 3, 5, 6, '教学楼A201', 1, 16),
(13, 2, 2, 9, '2024-2025-1', 4, 1, 2, '教学楼A102', 1, 16),
-- 软件工程2201班课表
(14, 1, 5, 10, '2024-2025-1', 1, 1, 2, '教学楼A103', 1, 16),
(15, 5, 5, 10, '2024-2025-1', 2, 1, 2, '机房C303', 1, 16),
(16, 6, 5, 10, '2024-2025-1', 3, 3, 4, '教学楼B203', 1, 16);

-- ============================================================================
-- 成绩数据
-- ============================================================================

INSERT INTO `score` (`student_id`, `course_id`, `semester`, `regular_score`, `midterm_score`, `final_score`, `total_score`, `gpa`, `teacher_id`) VALUES
(11, 1, '2022-2023-1', 85, 80, 88, 86, 3.6, 8),
(11, 2, '2022-2023-1', 90, 85, 92, 90, 4.0, 9),
(11, 3, '2023-2024-1', 88, 82, 85, 85, 3.5, 8),
(11, 4, '2023-2024-1', 92, 90, 95, 93, 4.3, 8),
(12, 1, '2022-2023-1', 78, 75, 80, 78, 2.8, 8),
(12, 2, '2022-2023-1', 85, 80, 88, 85, 3.5, 9),
(12, 3, '2023-2024-1', 82, 78, 80, 80, 3.0, 8),
(12, 4, '2023-2024-1', 75, 70, 78, 75, 2.5, 8),
(13, 1, '2022-2023-1', 95, 92, 98, 96, 4.5, 8),
(13, 2, '2022-2023-1', 88, 85, 90, 88, 3.8, 9),
(13, 3, '2023-2024-1', 90, 88, 92, 90, 4.0, 8),
(13, 4, '2023-2024-1', 85, 82, 88, 86, 3.6, 8);

-- ============================================================================
-- 考勤数据
-- ============================================================================

INSERT INTO `attendance` (`id`, `student_id`, `course_id`, `schedule_id`, `attendance_date`, `status`, `remark`, `recorder_id`) VALUES
(1, 11, 1, 1, '2024-04-01', 1, NULL, 8),
(2, 12, 1, 1, '2024-04-01', 1, NULL, 8),
(3, 13, 1, 1, '2024-04-01', 2, '迟到5分钟', 8),
(4, 14, 1, 1, '2024-04-01', 1, NULL, 8),
(5, 11, 2, 2, '2024-04-01', 1, NULL, 9),
(6, 12, 2, 2, '2024-04-01', 1, NULL, 9),
(7, 13, 2, 2, '2024-04-01', 1, NULL, 9),
(8, 14, 2, 2, '2024-04-01', 4, '病假', 9),
(9, 11, 3, 3, '2024-04-02', 1, NULL, 8),
(10, 12, 3, 3, '2024-04-02', 1, NULL, 8),
(11, 13, 3, 3, '2024-04-02', 1, NULL, 8),
(12, 14, 3, 3, '2024-04-02', 1, NULL, 8),
(13, 11, 5, 4, '2024-04-02', 1, NULL, 9),
(14, 12, 5, 4, '2024-04-02', 2, '迟到10分钟', 9),
(15, 13, 5, 4, '2024-04-02', 1, NULL, 9),
(16, 14, 5, 4, '2024-04-02', 5, '旷课', 9),
(17, 11, 6, 5, '2024-04-03', 1, NULL, 8),
(18, 12, 6, 5, '2024-04-03', 1, NULL, 8),
(19, 13, 6, 5, '2024-04-03', 3, '早退', 8),
(20, 14, 6, 5, '2024-04-03', 1, NULL, 8),
(21, 11, 1, 1, '2024-04-08', 1, NULL, 8),
(22, 12, 1, 1, '2024-04-08', 1, NULL, 8),
(23, 13, 1, 1, '2024-04-08', 1, NULL, 8),
(24, 14, 1, 1, '2024-04-08', 1, NULL, 8),
(25, 11, 2, 2, '2024-04-08', 1, NULL, 9),
(26, 12, 2, 2, '2024-04-08', 4, '事假', 9),
(27, 13, 2, 2, '2024-04-08', 1, NULL, 9),
(28, 14, 2, 2, '2024-04-08', 1, NULL, 9),
(29, 15, 1, 9, '2024-04-01', 1, NULL, 8),
(30, 16, 1, 9, '2024-04-01', 1, NULL, 8),
(31, 15, 3, 10, '2024-04-02', 2, '迟到3分钟', 8),
(32, 16, 3, 10, '2024-04-02', 1, NULL, 8);

-- ============================================================================
-- 请假申请数据
-- ============================================================================

INSERT INTO `leave_application` (`id`, `student_id`, `leave_type`, `start_time`, `end_time`, `reason`, `status`, `parent_approve_time`, `parent_opinion`, `counselor_id`, `counselor_approve_time`, `counselor_opinion`) VALUES
(1, 11, 2, '2024-04-15 08:00:00', '2024-04-15 18:00:00', '身体不适，需要去医院检查。', 2, '2024-04-14 20:30:00', '同意，注意身体', 5, '2024-04-14 21:00:00', '同意，注意休息'),
(2, 12, 1, '2024-04-20 08:00:00', '2024-04-22 18:00:00', '家中有事，需要回家处理。', 2, '2024-04-19 19:00:00', '同意', 5, '2024-04-19 20:00:00', '同意，按时返校'),
(3, 13, 2, '2024-04-18 08:00:00', '2024-04-18 12:00:00', '感冒发烧，需要休息。', 1, '2024-04-17 22:00:00', '同意，多喝水', NULL, NULL, NULL),
(4, 14, 1, '2024-04-25 08:00:00', '2024-04-26 18:00:00', '参加家人婚礼。', 0, NULL, NULL, NULL, NULL, NULL),
(5, 11, 3, '2024-03-10 14:00:00', '2024-03-10 18:00:00', '参加省级编程竞赛。', 4, '2024-03-09 20:00:00', '同意，加油', 5, '2024-03-09 21:00:00', '同意，取得好成绩');

-- ============================================================================
-- 活动数据
-- ============================================================================

-- 校级活动
INSERT INTO `activity` (`id`, `title`, `activity_type`, `content`, `location`, `start_time`, `end_time`, `signup_start`, `signup_end`, `max_participants`, `current_participants`, `credit_hours`, `sign_code`, `school_id`, `publisher_id`, `status`) VALUES
(1, '2024年校园音乐节', 1, '一年一度的校园音乐节来啦！现场将有精彩的乐队表演、歌手演唱、舞蹈表演等节目。欢迎全校师生参加！', '校园大礼堂', '2024-05-01 19:00:00', '2024-05-01 22:00:00', '2024-04-15 00:00:00', '2024-04-30 23:59:59', 500, 128, 2.0, 'SIGN_A1B2C3D4E5F6G7H8', 1, 2, 1),
(2, '校运动会', 1, '2024年春季运动会，包含田径、球类等多个项目。展现青春风采，挑战自我极限！', '校体育场', '2024-04-20 08:00:00', '2024-04-21 18:00:00', '2024-04-01 00:00:00', '2024-04-18 23:59:59', 1000, 456, 3.0, 'SIGN_H8G7F6E5D4C3B2A1', 1, 2, 1),
(3, '创新创业大赛宣讲会', 1, '第十届"互联网+"大学生创新创业大赛校内选拔赛宣讲会，邀请往届获奖团队分享经验。', '学术报告厅', '2024-03-20 14:00:00', '2024-03-20 17:00:00', '2024-03-10 00:00:00', '2024-03-19 23:59:59', 200, 180, 1.0, 'SIGN_CXCY2024ABCDEF01', 1, 2, 1),
(4, '校园招聘双选会', 1, '2024届毕业生校园招聘双选会，超过100家企业参会，提供5000+岗位。', '体育馆', '2024-03-25 09:00:00', '2024-03-25 17:00:00', '2024-03-15 00:00:00', '2024-03-24 23:59:59', 0, 890, 0.0, 'SIGN_ZPSX2024ABCDEF02', 1, 2, 1),
(5, '五四青年节主题活动', 1, '纪念五四运动105周年主题活动，传承五四精神，展现青年担当。', '校史馆广场', '2024-05-04 10:00:00', '2024-05-04 12:00:00', '2024-04-25 00:00:00', '2024-05-03 23:59:59', 300, 0, 1.5, 'SIGN_54QN2024ABCDEF03', 1, 2, 1);

-- 院级活动
INSERT INTO `activity` (`id`, `title`, `activity_type`, `content`, `location`, `start_time`, `end_time`, `signup_start`, `signup_end`, `max_participants`, `current_participants`, `credit_hours`, `sign_code`, `school_id`, `college_id`, `publisher_id`, `status`) VALUES
(6, '大数据学院迎新晚会', 2, '大数据与人工智能学院2024年迎新晚会，精彩节目等你来！', '学院报告厅', '2024-09-15 19:00:00', '2024-09-15 21:30:00', '2024-09-01 00:00:00', '2024-09-14 23:59:59', 300, 256, 1.0, 'SIGN_YXWH2024ABCDEF04', 1, 1, 3, 1),
(7, 'AI技术讲座', 2, '邀请业界专家讲解人工智能最新发展趋势和技术应用。', '学院205教室', '2024-04-10 14:00:00', '2024-04-10 16:00:00', '2024-04-01 00:00:00', '2024-04-09 23:59:59', 100, 85, 1.5, 'SIGN_AIJZ2024ABCDEF05', 1, 1, 3, 1),
(8, '信息学院编程竞赛', 2, '信息工程学院ACM程序设计竞赛选拔赛，优胜者将代表学院参加省赛。', '机房301', '2024-04-15 09:00:00', '2024-04-15 12:00:00', '2024-04-05 00:00:00', '2024-04-14 23:59:59', 50, 48, 2.0, 'SIGN_BCJS2024ABCDEF06', 1, 2, 4, 1),
(9, '学院篮球赛', 2, '大数据学院班级篮球联赛，增进班级友谊，展现运动风采。', '篮球场', '2024-04-08 16:00:00', '2024-04-30 18:00:00', '2024-04-01 00:00:00', '2024-04-07 23:59:59', 120, 96, 2.0, 'SIGN_LQLS2024ABCDEF07', 1, 1, 3, 1),
(10, '学业规划指导讲座', 2, '大一新生学业规划与职业发展指导讲座。', '学院报告厅', '2024-03-28 15:00:00', '2024-03-28 17:00:00', '2024-03-20 00:00:00', '2024-03-27 23:59:59', 200, 168, 1.0, 'SIGN_XYGH2024ABCDEF08', 1, 1, 3, 1);

-- ============================================================================
-- 活动报名数据
-- ============================================================================

INSERT INTO `activity_signup` (`activity_id`, `student_id`, `signup_time`, `check_in_status`, `check_in_time`, `credit_granted`, `status`) VALUES
(1, 11, '2024-04-16 10:30:00', 1, '2024-05-01 18:45:00', 1, 1),
(1, 12, '2024-04-17 14:20:00', 1, '2024-05-01 18:50:00', 1, 1),
(1, 13, '2024-04-18 09:15:00', 0, NULL, 0, 1),
(1, 14, '2024-04-19 16:00:00', 1, '2024-05-01 18:55:00', 1, 1),
(2, 11, '2024-04-02 08:30:00', 1, '2024-04-20 07:45:00', 1, 1),
(2, 12, '2024-04-03 11:20:00', 1, '2024-04-20 07:50:00', 1, 1),
(2, 15, '2024-04-05 15:00:00', 1, '2024-04-20 07:55:00', 1, 1),
(2, 17, '2024-04-06 09:30:00', 0, NULL, 0, 1),
(7, 11, '2024-04-02 10:00:00', 1, '2024-04-10 13:50:00', 1, 1),
(7, 13, '2024-04-03 14:30:00', 1, '2024-04-10 13:55:00', 1, 1),
(7, 15, '2024-04-04 11:00:00', 0, NULL, 0, 1),
(9, 11, '2024-04-02 16:00:00', 1, '2024-04-08 15:50:00', 1, 1),
(9, 12, '2024-04-02 16:05:00', 1, '2024-04-08 15:52:00', 1, 1),
(9, 13, '2024-04-02 16:10:00', 1, '2024-04-08 15:55:00', 1, 1);

-- ============================================================================
-- 志愿活动数据
-- ============================================================================

INSERT INTO `volunteer_activity` (`id`, `community_id`, `title`, `content`, `location`, `start_time`, `end_time`, `signup_start`, `signup_end`, `max_participants`, `current_participants`, `credit_hours`, `status`) VALUES
(1, 1, '社区环境清洁志愿服务', '参与社区环境卫生清洁，美化社区环境，提升居民生活品质。', '阳光社区广场', '2024-04-20 09:00:00', '2024-04-20 12:00:00', '2024-04-10 00:00:00', '2024-04-19 23:59:59', 30, 25, 3.0, 1),
(2, 1, '敬老院探访活动', '走进敬老院，陪伴老人聊天、表演节目，传递温暖与关爱。', '阳光敬老院', '2024-04-27 14:00:00', '2024-04-27 17:00:00', '2024-04-15 00:00:00', '2024-04-26 23:59:59', 20, 18, 3.0, 1),
(3, 2, '社区图书整理志愿活动', '协助社区图书馆整理图书、登记借阅，为居民提供便利服务。', '幸福社区图书馆', '2024-05-05 09:00:00', '2024-05-05 12:00:00', '2024-04-25 00:00:00', '2024-05-04 23:59:59', 15, 0, 2.0, 1),
(4, 2, '交通安全宣传志愿活动', '在社区周边开展交通安全知识宣传，提高居民交通安全意识。', '幸福社区门口', '2024-05-12 08:30:00', '2024-05-12 11:30:00', '2024-05-01 00:00:00', '2024-05-11 23:59:59', 25, 0, 2.5, 1);

-- 志愿活动报名
INSERT INTO `volunteer_signup` (`activity_id`, `student_id`, `signup_time`, `check_status`, `check_in_time`, `check_out_time`, `credit_granted`, `status`) VALUES
(1, 11, '2024-04-11 10:00:00', 2, '2024-04-20 08:55:00', '2024-04-20 12:05:00', 1, 1),
(1, 12, '2024-04-12 14:30:00', 2, '2024-04-20 08:58:00', '2024-04-20 12:02:00', 1, 1),
(1, 14, '2024-04-13 09:20:00', 1, '2024-04-20 09:00:00', NULL, 0, 1),
(2, 11, '2024-04-16 11:00:00', 0, NULL, NULL, 0, 1),
(2, 13, '2024-04-17 15:30:00', 0, NULL, NULL, 0, 1);

-- ============================================================================
-- 二课学时记录
-- ============================================================================

INSERT INTO `credit_hours` (`student_id`, `source_type`, `source_id`, `source_name`, `credit_hours`, `grant_time`, `operator_id`) VALUES
(11, 1, 1, '2024年校园音乐节', 2.0, '2024-05-02 10:00:00', 2),
(11, 1, 2, '校运动会', 3.0, '2024-04-22 10:00:00', 2),
(11, 2, 7, 'AI技术讲座', 1.5, '2024-04-11 10:00:00', 3),
(11, 2, 9, '学院篮球赛', 2.0, '2024-05-01 10:00:00', 3),
(11, 3, 1, '社区环境清洁志愿服务', 3.0, '2024-04-21 10:00:00', 24),
(12, 1, 1, '2024年校园音乐节', 2.0, '2024-05-02 10:00:00', 2),
(12, 1, 2, '校运动会', 3.0, '2024-04-22 10:00:00', 2),
(12, 2, 9, '学院篮球赛', 2.0, '2024-05-01 10:00:00', 3),
(12, 3, 1, '社区环境清洁志愿服务', 3.0, '2024-04-21 10:00:00', 24),
(13, 2, 7, 'AI技术讲座', 1.5, '2024-04-11 10:00:00', 3),
(13, 2, 9, '学院篮球赛', 2.0, '2024-05-01 10:00:00', 3),
(14, 1, 1, '2024年校园音乐节', 2.0, '2024-05-02 10:00:00', 2),
(15, 1, 2, '校运动会', 3.0, '2024-04-22 10:00:00', 2);

-- ============================================================================
-- 通知公告数据
-- ============================================================================

INSERT INTO `notice` (`id`, `title`, `content`, `notice_type`, `school_id`, `college_id`, `publisher_id`, `top_flag`, `status`) VALUES
(1, '关于2024年清明节放假的通知', '根据国家规定，2024年清明节放假安排如下：4月4日至4月6日放假调休，共3天。4月7日（星期日）上班。请各单位做好假期值班安排，确保校园安全。', 1, 1, NULL, 2, 1, 1),
(2, '2024年春季学期期中考试安排', '2024年春季学期期中考试将于4月22日至4月26日进行。请各学院通知学生按时参加考试，遵守考场纪律。具体考试时间和地点请查看教务系统。', 1, 1, NULL, 2, 0, 1),
(3, '关于开展校园安全隐患排查的通知', '为确保校园安全，学校将于4月15日起开展安全隐患排查工作。请各单位积极配合，及时整改发现的问题。', 1, 1, NULL, 2, 0, 1),
(4, '大数据学院关于毕业设计中期检查的通知', '根据教学计划安排，2024届毕业生毕业设计中期检查将于4月20日进行。请各位同学准备好中期检查材料，按时参加检查。', 2, 1, 1, 3, 1, 1),
(5, '学院关于举办学术讲座的通知', '学院将于4月10日下午举办"人工智能前沿技术"学术讲座，邀请业界专家主讲。欢迎全院师生参加。', 2, 1, 1, 3, 0, 1),
(6, '关于2022级专业分流的通知', '根据学院教学安排，2022级学生专业分流工作将于5月进行。请同学们关注后续通知，做好专业选择准备。', 2, 1, 1, 3, 0, 1),
(7, '网络工程2201班班会通知', '定于4月12日下午4点在教室301召开班会，讨论五一假期安排及近期学习情况。请全体同学准时参加。', 4, 1, 1, 5, 0, 1),
(8, '关于缴纳下学期学费的通知', '2024-2025学年第一学期学费缴纳工作即将开始，请同学们于5月31日前完成缴费。具体缴费方式请查看财务处通知。', 1, 1, NULL, 2, 0, 1);

-- ============================================================================
-- 消息数据
-- ============================================================================

INSERT INTO `message` (`sender_id`, `receiver_id`, `msg_type`, `title`, `content`, `read_status`) VALUES
(5, 11, 1, '请假申请已通过', '您的请假申请已通过审批，请按时返校。', 1),
(5, 12, 1, '请假申请已通过', '您的请假申请已通过审批，请按时返校。', 1),
(3, 11, 1, '活动提醒', '您报名的"AI技术讲座"将于明天下午举行，请准时参加。', 0),
(2, 11, 1, '二课学时已发放', '恭喜您获得"校园音乐节"活动2.0学时，请查收。', 0),
(2, 12, 1, '二课学时已发放', '恭喜您获得"校园音乐节"活动2.0学时，请查收。', 0);

-- ============================================================================
-- 等级考试数据
-- ============================================================================

INSERT INTO `level_exam` (`id`, `exam_name`, `exam_type`, `exam_date`, `signup_start`, `signup_end`, `fee`, `description`, `status`, `deleted`) VALUES
(1, '2024年6月大学英语四级考试', 'CET4', '2024-06-15', '2024-03-01 00:00:00', '2024-04-15 23:59:59', 30.00, '全国大学英语四级考试，考试时间约125分钟。请携带准考证、身份证、2B铅笔、黑色签字笔参加考试。', 2, 0),
(2, '2024年6月大学英语六级考试', 'CET6', '2024-06-15', '2024-03-01 00:00:00', '2024-04-15 23:59:59', 30.00, '全国大学英语六级考试，考试时间约130分钟。需通过四级考试方可报名。', 2, 0),
(3, '2024年12月大学英语四级考试', 'CET4', '2024-12-14', '2024-09-01 00:00:00', '2024-10-15 23:59:59', 30.00, '全国大学英语四级考试（下半年）', 1, 0),
(4, '2024年12月大学英语六级考试', 'CET6', '2024-12-14', '2024-09-01 00:00:00', '2024-10-15 23:59:59', 30.00, '全国大学英语六级考试（下半年）', 1, 0),
(5, '2024年全国计算机等级考试(二级)', 'NCRE2', '2024-03-30', '2024-01-10 00:00:00', '2024-02-20 23:59:59', 80.00, '全国计算机等级考试二级，可选科目：C语言、Java、Python、MS Office等。', 2, 0),
(6, '2024年9月全国计算机等级考试(二级)', 'NCRE2', '2024-09-21', '2024-06-15 00:00:00', '2024-07-31 23:59:59', 80.00, '全国计算机等级考试二级（下半年）', 1, 0),
(7, '2024年普通话水平测试', 'PSC', '2024-05-20', '2024-04-01 00:00:00', '2024-05-10 23:59:59', 50.00, '普通话水平测试，师范类专业学生必考。', 1, 0),
(8, '2024年教师资格证考试(笔试)', 'NTCE', '2024-03-09', '2024-01-12 00:00:00', '2024-01-15 23:59:59', 70.00, '中小学教师资格考试笔试，分为综合素质、教育知识与能力等科目。', 2, 0);

INSERT INTO `level_exam_signup` (`id`, `exam_id`, `student_id`, `signup_time`, `pay_status`, `status`) VALUES
(1, 1, 11, '2024-03-05 10:30:00', 1, 1),
(2, 1, 12, '2024-03-06 14:20:00', 1, 1),
(3, 1, 13, '2024-03-07 09:15:00', 1, 1),
(4, 1, 14, '2024-03-08 16:00:00', 0, 1),
(5, 1, 15, '2024-03-10 11:30:00', 1, 1),
(6, 1, 17, '2024-03-12 08:45:00', 1, 1),
(7, 1, 19, '2024-03-15 15:20:00', 1, 1),
(8, 2, 11, '2024-03-05 10:35:00', 1, 1),
(9, 2, 13, '2024-03-07 09:20:00', 1, 1),
(10, 3, 14, '2024-09-05 10:00:00', 0, 1),
(11, 3, 16, '2024-09-06 14:30:00', 1, 1),
(12, 3, 18, '2024-09-08 09:00:00', 1, 1),
(13, 3, 20, '2024-09-10 16:45:00', 0, 1),
(14, 4, 11, '2024-09-05 10:05:00', 1, 1),
(15, 4, 12, '2024-09-06 11:20:00', 1, 1),
(16, 4, 15, '2024-09-08 08:30:00', 0, 1),
(17, 5, 11, '2024-01-15 10:00:00', 1, 1),
(18, 5, 12, '2024-01-16 14:30:00', 1, 1),
(19, 5, 13, '2024-01-18 09:00:00', 1, 1),
(20, 5, 17, '2024-01-20 16:00:00', 1, 1),
(21, 6, 14, '2024-06-20 10:30:00', 1, 1),
(22, 6, 16, '2024-06-22 15:00:00', 0, 1),
(23, 6, 18, '2024-06-25 11:00:00', 1, 1),
(24, 6, 19, '2024-07-01 09:30:00', 1, 1),
(25, 6, 20, '2024-07-05 14:00:00', 0, 1),
(26, 7, 19, '2024-04-05 10:00:00', 1, 1),
(27, 7, 20, '2024-04-06 11:30:00', 1, 1),
(28, 8, 13, '2024-01-12 10:00:00', 1, 1),
(29, 8, 15, '2024-01-13 14:00:00', 1, 1);

-- ============================================================================
-- 校历数据
-- ============================================================================

INSERT INTO `school_calendar` (`id`, `school_id`, `semester`, `event_name`, `event_date`, `end_date`, `event_type`, `description`) VALUES
(1, 1, '2024-2025-1', '新生报到', '2024-08-31', '2024-08-31', 4, '2024级新生报到注册'),
(2, 1, '2024-2025-1', '老生注册', '2024-09-01', '2024-09-01', 4, '老生返校注册'),
(3, 1, '2024-2025-1', '开学典礼', '2024-09-02', '2024-09-02', 3, '2024-2025学年秋季学期开学典礼'),
(4, 1, '2024-2025-1', '正式上课', '2024-09-02', '2024-09-02', 4, '秋季学期正式开始上课'),
(5, 1, '2024-2025-1', '中秋节放假', '2024-09-15', '2024-09-17', 1, '中秋节放假3天'),
(6, 1, '2024-2025-1', '国庆节放假', '2024-10-01', '2024-10-07', 1, '国庆节放假7天'),
(7, 1, '2024-2025-1', '期中考试周', '2024-11-04', '2024-11-08', 2, '2024-2025学年第一学期期中考试'),
(8, 1, '2024-2025-1', '校运动会', '2024-11-15', '2024-11-16', 3, '2024年秋季运动会'),
(9, 1, '2024-2025-1', '全国计算机等级考试', '2024-09-21', '2024-09-22', 2, 'NCRE全国计算机等级考试'),
(10, 1, '2024-2025-1', '大学英语四六级考试', '2024-12-14', '2024-12-14', 2, 'CET4/CET6考试'),
(11, 1, '2024-2025-1', '期末考试周', '2025-01-06', '2025-01-17', 2, '2024-2025学年第一学期期末考试'),
(12, 1, '2024-2025-1', '寒假开始', '2025-01-18', '2025-02-23', 1, '寒假，共37天'),
(13, 1, '2024-2025-2', '学生返校', '2025-02-23', '2025-02-23', 4, '春季学期学生返校报到'),
(14, 1, '2024-2025-2', '正式上课', '2025-02-24', '2025-02-24', 4, '春季学期正式开始上课'),
(15, 1, '2024-2025-2', '清明节放假', '2025-04-04', '2025-04-06', 1, '清明节放假3天'),
(16, 1, '2024-2025-2', '期中考试周', '2025-04-21', '2025-04-25', 2, '2024-2025学年第二学期期中考试'),
(17, 1, '2024-2025-2', '劳动节放假', '2025-05-01', '2025-05-05', 1, '五一劳动节放假5天'),
(18, 1, '2024-2025-2', '校园文化艺术节', '2025-05-10', '2025-05-25', 3, '第十五届校园文化艺术节'),
(19, 1, '2024-2025-2', '大学英语四六级考试', '2025-06-14', '2025-06-14', 2, 'CET4/CET6考试'),
(20, 1, '2024-2025-2', '端午节放假', '2025-05-31', '2025-06-02', 1, '端午节放假3天'),
(21, 1, '2024-2025-2', '毕业典礼', '2025-06-20', '2025-06-20', 3, '2025届毕业生毕业典礼'),
(22, 1, '2024-2025-2', '期末考试周', '2025-06-23', '2025-07-04', 2, '2024-2025学年第二学期期末考试'),
(23, 1, '2024-2025-2', '暑假开始', '2025-07-05', '2025-08-30', 1, '暑假，共57天'),
(24, 1, '2023-2024-2', '学生返校', '2024-02-25', '2024-02-25', 4, '春季学期学生返校报到'),
(25, 1, '2023-2024-2', '正式上课', '2024-02-26', '2024-02-26', 4, '春季学期正式开始上课'),
(26, 1, '2023-2024-2', '清明节放假', '2024-04-04', '2024-04-06', 1, '清明节放假3天'),
(27, 1, '2023-2024-2', '期中考试周', '2024-04-22', '2024-04-26', 2, '期中考试'),
(28, 1, '2023-2024-2', '劳动节放假', '2024-05-01', '2024-05-05', 1, '五一劳动节放假5天'),
(29, 1, '2023-2024-2', '大学英语四六级考试', '2024-06-15', '2024-06-15', 2, 'CET4/CET6考试'),
(30, 1, '2023-2024-2', '期末考试周', '2024-06-24', '2024-07-05', 2, '期末考试'),
(31, 1, '2023-2024-2', '毕业典礼', '2024-06-21', '2024-06-21', 3, '2024届毕业生毕业典礼'),
(32, 1, '2023-2024-2', '暑假开始', '2024-07-06', '2024-08-30', 1, '暑假');

-- ============================================================================
-- 完成提示
-- ============================================================================

SELECT '=====================================================' AS info;
SELECT '  数据库初始化完成！' AS message;
SELECT '=====================================================' AS info;
SELECT '测试账号信息（密码均为：123456）：' AS info;
SELECT '  超级管理员: admin' AS account;
SELECT '  校级管理员: schooladmin' AS account;
SELECT '  院级管理员: collegeadmin1, collegeadmin2' AS account;
SELECT '  辅导员: counselor1, counselor2, counselor3' AS account;
SELECT '  教师: teacher1, teacher2, teacher3' AS account;
SELECT '  学生: 2022001001~2022001006, 2022002001~2, 2023001001~2' AS account;
SELECT '  家长: parent1, parent2, parent3' AS account;
SELECT '  社区: community1, community2' AS account;
SELECT '=====================================================' AS info;
