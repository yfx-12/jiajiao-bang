-- 如果数据库不存在则创建
CREATE DATABASE IF NOT EXISTS jiajiao_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE jiajiao_db;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS `user` (
                                      `id` INT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
                                      `role` TINYINT NOT NULL COMMENT '角色：1=家长，2=教师，3=管理员',
                                      `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '加密密码',
    `phone` VARCHAR(20) UNIQUE COMMENT '手机号',
    `email` VARCHAR(100) UNIQUE COMMENT '邮箱',
    `avatar` VARCHAR(255) COMMENT '头像URL',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `last_login` DATETIME COMMENT '最后登录时间',
    `status` TINYINT DEFAULT 1 COMMENT '状态：-1待审核，1正常，0禁用',
    PRIMARY KEY (`id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 家长资料表
CREATE TABLE IF NOT EXISTS `parent_profile` (
                                                `id` INT NOT NULL AUTO_INCREMENT,
                                                `user_id` INT NOT NULL COMMENT '关联用户ID',
                                                `real_name` VARCHAR(50) COMMENT '真实姓名',
    `gender` TINYINT DEFAULT 0 COMMENT '0未知，1男，2女',
    `province` VARCHAR(50) COMMENT '省份',
    `city` VARCHAR(50) COMMENT '城市',
    `district` VARCHAR(50) COMMENT '区县',
    `address` VARCHAR(200) COMMENT '详细地址',
    `student_grade` VARCHAR(20) COMMENT '学生年级',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家长资料表';

-- 3. 教师简历表
CREATE TABLE IF NOT EXISTS `teacher_resume` (
                                                `id` INT NOT NULL AUTO_INCREMENT,
                                                `user_id` INT NOT NULL COMMENT '关联用户ID',
                                                `real_name` VARCHAR(50) COMMENT '真实姓名',
    `gender` TINYINT DEFAULT 0 COMMENT '0未知，1男，2女',
    `birth_year` INT COMMENT '出生年份',
    `education` VARCHAR(20) COMMENT '学历',
    `school` VARCHAR(100) COMMENT '毕业院校',
    `experience` TEXT COMMENT '教学经验',
    `subjects` VARCHAR(200) COMMENT '擅长科目(逗号分隔)',
    `available_time` VARCHAR(200) COMMENT '可授课时间',
    `hourly_rate` DECIMAL(10,2) COMMENT '时薪',
    `teach_area` VARCHAR(200) COMMENT '授课区域',
    `certificate` VARCHAR(500) COMMENT '证书图片路径',
    `is_public` TINYINT DEFAULT 1 COMMENT '1公开，0隐藏',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师简历表';

-- 4. 需求表
CREATE TABLE IF NOT EXISTS `demand` (
                                        `id` INT NOT NULL AUTO_INCREMENT,
                                        `parent_id` INT NOT NULL COMMENT '家长ID',
                                        `subject` VARCHAR(50) NOT NULL COMMENT '科目',
    `grade` VARCHAR(20) NOT NULL COMMENT '年级',
    `teach_mode` TINYINT NOT NULL COMMENT '0线下，1线上，2均可',
    `expected_salary` VARCHAR(50) COMMENT '期望薪酬(如 100-200/小时)',
    `location` VARCHAR(200) COMMENT '授课地点',
    `time_require` VARCHAR(200) COMMENT '时间要求',
    `description` TEXT COMMENT '详细描述',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
    `status` TINYINT DEFAULT 1 COMMENT '1开放中，2已匹配，3已关闭',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='需求表';

-- 5. 意向表
CREATE TABLE IF NOT EXISTS `intention` (
                                           `id` INT NOT NULL AUTO_INCREMENT,
                                           `demand_id` INT NOT NULL COMMENT '需求ID',
                                           `teacher_id` INT NOT NULL COMMENT '教师ID',
                                           `initiator_role` VARCHAR(20) NOT NULL COMMENT '发起方: parent/teacher',
    `status` TINYINT DEFAULT 1 COMMENT '1待确认，2已接受，3已拒绝',
    `message` VARCHAR(500) COMMENT '附言',
    `sent_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `handled_at` DATETIME COMMENT '处理时间',
    PRIMARY KEY (`id`),
    KEY `idx_demand_id` (`demand_id`),
    KEY `idx_teacher_id` (`teacher_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='意向表';

-- 6. 订单表
CREATE TABLE IF NOT EXISTS `order_info` (
                                            `id` INT NOT NULL AUTO_INCREMENT,
                                            `demand_id` INT NOT NULL,
                                            `teacher_id` INT NOT NULL,
                                            `parent_id` INT NOT NULL,
                                            `confirmed_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                            `status` TINYINT DEFAULT 1 COMMENT '1进行中，2已完成，3已取消',
                                            `completed_at` DATETIME COMMENT '完成时间',
                                            `parent_comment` TEXT COMMENT '家长评价',
                                            `teacher_comment` TEXT COMMENT '教师评价',
                                            `parent_rating` TINYINT COMMENT '1-5分',
                                            `teacher_rating` TINYINT COMMENT '1-5分',
                                            PRIMARY KEY (`id`),
    KEY `idx_demand_id` (`demand_id`),
    KEY `idx_teacher_id` (`teacher_id`),
    KEY `idx_parent_id` (`parent_id`)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 7. 字典表（省份/城市/区县/科目/年级）- 初始化部分数据
CREATE TABLE IF NOT EXISTS `dict_subject` (
                                              `code` INT NOT NULL PRIMARY KEY,
                                              `name` VARCHAR(20) NOT NULL
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科目字典';
INSERT INTO `dict_subject` (`code`, `name`) VALUES (1, '语文'), (2, '数学'), (3, '英语'), (4, '物理'), (5, '化学'), (6, '生物'), (7, '历史'), (8, '地理'), (9, '政治');

CREATE TABLE IF NOT EXISTS `dict_grade` (
                                            `code` INT NOT NULL PRIMARY KEY,
                                            `name` VARCHAR(20) NOT NULL
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='年级字典';
INSERT INTO `dict_grade` (`code`, `name`) VALUES (1, '小学一年级'), (2, '小学二年级'), (3, '小学三年级'), (4, '小学四年级'), (5, '小学五年级'), (6, '小学六年级'), (7, '初一'), (8, '初二'), (9, '初三'), (10, '高一'), (11, '高二'), (12, '高三');