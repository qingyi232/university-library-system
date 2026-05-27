-- =============================================
-- 高校图书馆借阅管理系统 - 完整数据库初始化脚本

-- 使用方法: mysql -u root -p < init_database.sql
-- =============================================

-- =============================================
-- 第一部分：创建数据库
-- =============================================

-- 删除旧数据库（如果存在）
DROP DATABASE IF EXISTS `library_management`;

-- 创建新数据库
CREATE DATABASE `library_management` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `library_management`;

-- =============================================
-- 第二部分：用户相关表
-- =============================================

-- 用户表
CREATE TABLE `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(255) NOT NULL COMMENT '密码(加密)',
  `email` varchar(100) NOT NULL COMMENT '邮箱',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `student_id` varchar(20) DEFAULT NULL COMMENT '学号/工号',
  `role` enum('ADMIN','LIBRARIAN','TEACHER','STUDENT') NOT NULL DEFAULT 'STUDENT' COMMENT '用户角色',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态(0:禁用 1:启用)',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像URL',
  `department` varchar(100) DEFAULT NULL COMMENT '院系/部门',
  `grade` varchar(20) DEFAULT NULL COMMENT '年级',
  `max_borrow_books` int(11) NOT NULL DEFAULT 5 COMMENT '最大借阅数量',
  `borrow_days` int(11) NOT NULL DEFAULT 30 COMMENT '借阅天数',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '删除标记(0:未删除 1:已删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_role` (`role`),
  KEY `idx_status` (`status`),
  KEY `idx_student_id` (`student_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 第三部分：图书相关表
-- =============================================

-- 图书分类表
CREATE TABLE `book_category` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(100) NOT NULL COMMENT '分类名称',
  `code` varchar(20) NOT NULL COMMENT '分类编码',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父分类ID',
  `level` tinyint(2) NOT NULL DEFAULT 1 COMMENT '分类层级',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序',
  `description` text COMMENT '分类描述',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_level` (`level`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书分类表';

-- 图书表
CREATE TABLE `book` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '图书ID',
  `isbn` varchar(20) DEFAULT NULL COMMENT 'ISBN号',
  `title` varchar(255) NOT NULL COMMENT '书名',
  `subtitle` varchar(255) DEFAULT NULL COMMENT '副标题',
  `author` varchar(255) NOT NULL COMMENT '作者',
  `translator` varchar(255) DEFAULT NULL COMMENT '译者',
  `publisher` varchar(100) NOT NULL COMMENT '出版社',
  `publish_date` date DEFAULT NULL COMMENT '出版日期',
  `pages` int(11) DEFAULT NULL COMMENT '页数',
  `price` decimal(10,2) DEFAULT NULL COMMENT '价格',
  `binding` varchar(20) DEFAULT NULL COMMENT '装帧',
  `language` varchar(20) NOT NULL DEFAULT '中文' COMMENT '语言',
  `category_id` bigint(20) NOT NULL COMMENT '分类ID',
  `call_number` varchar(50) DEFAULT NULL COMMENT '索书号',
  `location` varchar(100) DEFAULT NULL COMMENT '馆藏位置',
  `total_quantity` int(11) NOT NULL DEFAULT 1 COMMENT '总数量',
  `available_quantity` int(11) NOT NULL DEFAULT 1 COMMENT '可借数量',
  `borrowed_quantity` int(11) NOT NULL DEFAULT 0 COMMENT '已借数量',
  `reserved_quantity` int(11) NOT NULL DEFAULT 0 COMMENT '预约数量',
  `cover_url` varchar(255) DEFAULT NULL COMMENT '封面图片URL',
  `summary` text COMMENT '内容简介',
  `keywords` varchar(255) DEFAULT NULL COMMENT '关键词',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态(0:下架 1:正常 2:维护中)',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_isbn` (`isbn`),
  KEY `idx_title` (`title`),
  KEY `idx_author` (`author`),
  KEY `idx_publisher` (`publisher`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_call_number` (`call_number`),
  KEY `idx_status` (`status`),
  KEY `idx_category_status` (`category_id`, `status`),
  CONSTRAINT `fk_book_category` FOREIGN KEY (`category_id`) REFERENCES `book_category` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';

-- =============================================
-- 第四部分：借阅相关表
-- =============================================

-- 借阅记录表
CREATE TABLE `borrow_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '借阅记录ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `book_id` bigint(20) NOT NULL COMMENT '图书ID',
  `borrow_date` datetime NOT NULL COMMENT '借阅日期',
  `due_date` datetime NOT NULL COMMENT '应还日期',
  `return_date` datetime DEFAULT NULL COMMENT '实际归还日期',
  `renew_times` int(11) NOT NULL DEFAULT 0 COMMENT '续借次数',
  `status` enum('PENDING','BORROWED','RETURNED','OVERDUE','REJECTED','LOST') NOT NULL DEFAULT 'PENDING' COMMENT '借阅状态(PENDING:待审批 BORROWED:借阅中 RETURNED:已归还 OVERDUE:已逾期 REJECTED:已拒绝 LOST:丢失)',
  `fine_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '罚金金额',
  `fine_paid` tinyint(1) NOT NULL DEFAULT 0 COMMENT '罚金是否已支付',
  `notes` text COMMENT '备注',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_borrow_date` (`borrow_date`),
  KEY `idx_due_date` (`due_date`),
  KEY `idx_status` (`status`),
  KEY `idx_user_status` (`user_id`, `status`),
  KEY `idx_book_status` (`book_id`, `status`),
  CONSTRAINT `fk_borrow_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `fk_borrow_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅记录表';

-- 预约记录表
CREATE TABLE `reservation_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '预约记录ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `book_id` bigint(20) NOT NULL COMMENT '图书ID',
  `reservation_date` datetime NOT NULL COMMENT '预约日期',
  `expire_date` datetime NOT NULL COMMENT '预约到期日期',
  `status` enum('ACTIVE','CANCELLED','FULFILLED','EXPIRED') NOT NULL DEFAULT 'ACTIVE' COMMENT '预约状态',
  `notes` text COMMENT '备注',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '删除标记',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_book_id` (`book_id`),
  KEY `idx_reservation_date` (`reservation_date`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_reservation_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`),
  CONSTRAINT `fk_reservation_book` FOREIGN KEY (`book_id`) REFERENCES `book` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约记录表';

-- =============================================
-- 第五部分：系统管理表
-- =============================================

-- 系统配置表
CREATE TABLE `sys_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` text NOT NULL COMMENT '配置值',
  `config_type` varchar(20) NOT NULL DEFAULT 'string' COMMENT '配置类型',
  `description` varchar(255) DEFAULT NULL COMMENT '配置描述',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 操作日志表
CREATE TABLE `sys_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `operation` varchar(100) NOT NULL COMMENT '操作类型',
  `module` varchar(50) NOT NULL COMMENT '模块名称',
  `description` varchar(255) DEFAULT NULL COMMENT '操作描述',
  `request_url` varchar(255) DEFAULT NULL COMMENT '请求URL',
  `request_method` varchar(10) DEFAULT NULL COMMENT '请求方法',
  `request_params` text COMMENT '请求参数',
  `response_result` text COMMENT '响应结果',
  `ip_address` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` text COMMENT '用户代理',
  `execute_time` int(11) DEFAULT NULL COMMENT '执行时间(毫秒)',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '操作状态(0:失败 1:成功)',
  `error_message` text COMMENT '错误信息',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_operation` (`operation`),
  KEY `idx_module` (`module`),
  KEY `idx_created_time` (`created_time`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志表';

-- 通知消息表
CREATE TABLE `notification` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `type` varchar(20) NOT NULL COMMENT '通知类型',
  `title` varchar(255) NOT NULL COMMENT '通知标题',
  `content` text NOT NULL COMMENT '通知内容',
  `is_read` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `created_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_type` (`type`),
  KEY `idx_is_read` (`is_read`),
  CONSTRAINT `fk_notification_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知消息表';

-- =============================================
-- 第六部分：初始化数据 - 系统配置
-- =============================================

INSERT INTO `sys_config` (`config_key`, `config_value`, `config_type`, `description`) VALUES
('system.name', '高校图书馆借阅管理系统', 'string', '系统名称'),
('system.version', '1.0.0', 'string', '系统版本'),
('borrow.max_books', '5', 'int', '默认最大借阅数量'),
('borrow.max_days', '30', 'int', '默认借阅天数'),
('borrow.renew_days', '15', 'int', '续借天数'),
('borrow.max_renew_times', '2', 'int', '最大续借次数'),
('fine.per_day', '1.00', 'decimal', '每天罚金金额'),
('reservation.expire_days', '3', 'int', '预约到期天数'),
('upload.max_size', '10485760', 'long', '上传文件最大大小(字节)'),
('upload.allowed_types', 'jpg,jpeg,png,gif,pdf', 'string', '允许上传的文件类型');

-- =============================================
-- 第七部分：初始化数据 - 图书分类
-- =============================================

INSERT INTO `book_category` (`id`, `name`, `code`, `parent_id`, `level`, `sort`, `description`) VALUES
(1, '马克思主义、列宁主义、毛泽东思想、邓小平理论', 'A', 0, 1, 1, '政治理论'),
(2, '哲学、宗教', 'B', 0, 1, 2, '哲学与宗教'),
(3, '社会科学总论', 'C', 0, 1, 3, '社会科学'),
(4, '政治、法律', 'D', 0, 1, 4, '政治法律'),
(5, '军事', 'E', 0, 1, 5, '军事科学'),
(6, '经济', 'F', 0, 1, 6, '经济学'),
(7, '文化、科学、教育、体育', 'G', 0, 1, 7, '文化教育'),
(8, '语言、文字', 'H', 0, 1, 8, '语言文字学'),
(9, '文学', 'I', 0, 1, 9, '文学艺术'),
(10, '艺术', 'J', 0, 1, 10, '艺术'),
(11, '历史、地理', 'K', 0, 1, 11, '历史地理'),
(12, '自然科学总论', 'N', 0, 1, 12, '自然科学'),
(13, '数理科学和化学', 'O', 0, 1, 13, '数理化学'),
(14, '天文学、地球科学', 'P', 0, 1, 14, '天文地学'),
(15, '生物科学', 'Q', 0, 1, 15, '生物学'),
(16, '医药、卫生', 'R', 0, 1, 16, '医学'),
(17, '农业科学', 'S', 0, 1, 17, '农业'),
(18, '工业技术', 'T', 0, 1, 18, '工业技术'),
(19, '交通运输', 'U', 0, 1, 19, '交通运输'),
(20, '航空、航天', 'V', 0, 1, 20, '航空航天'),
(21, '环境科学、安全科学', 'X', 0, 1, 21, '环境科学'),
(22, '综合性图书', 'Z', 0, 1, 22, '综合类');

-- =============================================
-- 第八部分：初始化数据 - 用户账户
-- =============================================

-- 默认用户账户 (所有密码都是: admin123)
-- 密码使用BCrypt加密: $2a$10$7JB720yubVSoCvFx1.0.xeJUYZcWfLY8QXpGwFAGS5YThgEe2JZXa
INSERT INTO `sys_user` (`id`, `username`, `password`, `email`, `real_name`, `role`, `status`, `department`) VALUES
(1, 'admin', '$2a$10$7JB720yubVSoCvFx1.0.xeJUYZcWfLY8QXpGwFAGS5YThgEe2JZXa', 'admin@library.com', '系统管理员', 'ADMIN', 1, '图书馆管理部'),
(2, 'librarian', '$2a$10$7JB720yubVSoCvFx1.0.xeJUYZcWfLY8QXpGwFAGS5YThgEe2JZXa', 'librarian@library.com', '图书管理员', 'LIBRARIAN', 1, '图书馆'),
(3, 'teacher01', '$2a$10$7JB720yubVSoCvFx1.0.xeJUYZcWfLY8QXpGwFAGS5YThgEe2JZXa', 'teacher@library.com', '张教授', 'TEACHER', 1, '计算机学院'),
(4, 'student01', '$2a$10$7JB720yubVSoCvFx1.0.xeJUYZcWfLY8QXpGwFAGS5YThgEe2JZXa', 'student@library.com', '李同学', 'STUDENT', 1, '计算机学院');

-- =============================================
-- 第九部分：初始化数据 - 示例图书
-- =============================================

-- 插入图书数据（使用本地封面图片）
INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `pages`, `price`, `category_id`, `call_number`, `location`, `total_quantity`, `available_quantity`, `cover_url`, `summary`, `keywords`, `status`) VALUES
-- 计算机类图书
('9787111689637', 'Java核心技术 卷I：基础知识（原书第12版）', 'Cay S. Horstmann', '机械工业出版社', '2023-01-01', 912, 149.00, 18, 'TP312JA/001', '图书馆三楼', 5, 3, '/images/books/9787111689637.svg', '本书是Java技术权威指南，全面介绍了Java语言的核心概念、语法、面向对象编程、异常处理、泛型、集合、并发等内容。', 'Java,编程,核心技术', 1),
('9787115547914', 'Spring Boot实战', 'Craig Walls', '人民邮电出版社', '2022-08-01', 328, 89.00, 18, 'TP312SP/001', '图书馆三楼', 8, 5, '/images/books/9787115547914.svg', '深入浅出讲解Spring Boot的核心特性和实战技巧，帮助读者快速掌握Spring Boot开发。', 'Spring Boot,Java,Web开发', 1),
('9787115428028', 'Vue.js权威指南', '张耀春', '人民邮电出版社', '2021-05-01', 512, 99.00, 18, 'TP312VU/001', '图书馆三楼', 6, 4, '/images/books/9787115428028.svg', 'Vue.js框架的权威指南，详细介绍了Vue.js的核心概念、组件系统、路由、状态管理等内容。', 'Vue.js,前端开发,JavaScript', 1),
('9787111544937', '算法导论（原书第3版）', 'Thomas H. Cormen', '机械工业出版社', '2020-12-01', 780, 128.00, 18, 'TP301AL/001', '图书馆三楼', 10, 7, '/images/books/9787111544937.svg', '算法领域的经典教材，全面介绍了算法设计与分析的基础知识。', '算法,数据结构,计算机科学', 1),
('9787111544906', '深入理解计算机系统（原书第3版）', 'Randal E. Bryant', '机械工业出版社', '2021-03-01', 736, 139.00, 18, 'TP301CS/001', '图书馆三楼', 7, 4, '/images/books/9787111544906.svg', '从程序员的视角深入理解计算机系统的工作原理，是计算机专业的必读经典。', '计算机系统,操作系统,编程', 1),
('9787115537898', 'Python编程：从入门到实践（第2版）', 'Eric Matthes', '人民邮电出版社', '2020-10-01', 564, 99.00, 18, 'TP312PY/001', '图书馆三楼', 12, 8, '/images/books/9787115537898.svg', 'Python编程的入门经典，通过大量实例帮助读者快速掌握Python编程。', 'Python,编程,入门', 1),
('9787115428462', 'JavaScript高级程序设计（第4版）', 'Matt Frisbie', '人民邮电出版社', '2020-09-01', 888, 129.00, 18, 'TP312JS/001', '图书馆三楼', 9, 6, '/images/books/9787115428462.svg', 'JavaScript编程的权威指南，全面介绍了JavaScript的核心概念和高级特性。', 'JavaScript,Web开发,前端', 1),
('9787111685685', '数据库系统概念（原书第7版）', 'Abraham Silberschatz', '机械工业出版社', '2021-06-01', 752, 139.00, 18, 'TP311DB/001', '图书馆三楼', 8, 5, '/images/books/9787111685685.svg', '数据库领域的经典教材，系统介绍了数据库系统的基本概念和原理。', '数据库,SQL,数据管理', 1),
('9787111628285', '计算机网络：自顶向下方法（原书第7版）', 'James F. Kurose', '机械工业出版社', '2019-06-01', 628, 89.00, 18, 'TP393/001', '图书馆三楼', 6, 4, '/images/books/9787111628285.svg', '计算机网络领域的优秀教材，采用自顶向下的方法讲解网络原理。', '计算机网络,网络协议,通信', 1),
('9787302535799', '人工智能：一种现代方法（第4版）', 'Stuart Russell', '清华大学出版社', '2020-11-01', 1152, 168.00, 18, 'TP18/001', '图书馆四楼', 5, 3, '/images/books/9787302535799.svg', '人工智能领域的经典教材，全面介绍了AI的理论和实践。', '人工智能,机器学习,AI', 1),
('9787302423287', '机器学习', '周志华', '清华大学出版社', '2016-01-01', 425, 88.00, 18, 'TP181/001', '图书馆四楼', 10, 7, '/images/books/9787302423287.svg', '机器学习领域的优秀中文教材，系统讲解机器学习的基本理论和方法。', '机器学习,人工智能,数据挖掘', 1),

-- 文学艺术类图书
('9787020008735', '活着', '余华', '作家出版社', '2012-08-01', 191, 20.00, 9, 'I247.57/001', '图书馆二楼', 15, 10, '/images/books/9787020008735.svg', '余华代表作，讲述了一个人和他命运之间的友情，这是最为感人的友情。', '当代文学,小说,余华', 1),
('9787020002207', '平凡的世界', '路遥', '人民文学出版社', '2012-03-01', 1376, 99.00, 9, 'I247.57/002', '图书馆二楼', 12, 8, '/images/books/9787020002207.svg', '茅盾文学奖获奖作品，全景式地表现了中国当代城乡社会生活。', '当代文学,小说,路遥', 1),
('9787544253994', '百年孤独', '加西亚·马尔克斯', '南海出版公司', '2011-06-01', 360, 39.50, 9, 'I775.45/001', '图书馆二楼', 10, 6, '/images/books/9787544253994.svg', '魔幻现实主义文学的代表作，讲述了布恩迪亚家族七代人的传奇故事。', '外国文学,魔幻现实主义,马尔克斯', 1),
('9787020002931', '红楼梦', '曹雪芹', '人民文学出版社', '2008-07-01', 1606, 59.70, 9, 'I242.47/001', '图书馆二楼', 20, 15, '/images/books/9787020002931.svg', '中国古典四大名著之首，是一部具有世界影响力的人情小说。', '古典文学,四大名著,曹雪芹', 1),
('9787020033997', '三体', '刘慈欣', '重庆出版社', '2008-01-01', 302, 23.00, 9, 'I247.55/001', '图书馆二楼', 18, 12, '/images/books/9787020033997.svg', '雨果奖获奖作品，中国科幻文学的里程碑之作。', '科幻小说,刘慈欣,三体', 1),

-- 自然科学类图书
('9787535799197', '时间简史（插图版）', '史蒂芬·霍金', '湖南科学技术出版社', '2011-10-01', 256, 45.00, 14, 'P159/001', '图书馆四楼', 8, 5, '/images/books/9787535799197.svg', '霍金的科普经典，探讨宇宙的起源和命运。', '物理学,宇宙学,科普', 1),
('9787508660752', '人类简史：从动物到上帝', '尤瓦尔·赫拉利', '中信出版社', '2014-11-01', 440, 68.00, 11, 'K02/001', '图书馆四楼', 10, 7, '/images/books/9787508660752.svg', '从认知革命、农业革命到科学革命，讲述人类的发展历程。', '历史,人类学,科普', 1),
('9787508660769', '未来简史：从智人到智神', '尤瓦尔·赫拉利', '中信出版社', '2017-02-01', 424, 68.00, 11, 'K02/002', '图书馆四楼', 8, 6, '/images/books/9787508660769.svg', '探讨人类的未来发展方向，思考科技对人类的影响。', '未来学,科技,人类', 1),

-- 社会科学类图书
('9787508647357', '人性的弱点', '戴尔·卡耐基', '中信出版社', '2014-01-01', 288, 42.00, 3, 'C912.11/001', '图书馆五楼', 15, 10, '/images/books/9787508647357.svg', '卡耐基成功学的经典之作，教你如何与人相处，如何获得成功。', '心理学,人际关系,成功学', 1),
('9787508647364', '乌合之众：大众心理研究', '古斯塔夫·勒庞', '中信出版社', '2014-05-01', 208, 36.00, 3, 'C912.6/001', '图书馆五楼', 12, 8, '/images/books/9787508647364.svg', '群体心理学的开山之作，深刻剖析群体心理的特征。', '心理学,社会学,群体心理', 1),

-- 经济管理类图书
('9787301189528', '经济学原理（第7版）：微观经济学分册', 'N.格里高利·曼昆', '北京大学出版社', '2015-05-01', 868, 128.00, 6, 'F0/001', '图书馆五楼', 10, 6, '/images/books/9787301189528.svg', '经济学入门的经典教材，深入浅出地介绍了经济学的基本原理。', '经济学,教材,曼昆', 1),
('9787300208480', '管理学（第13版）', '斯蒂芬·罗宾斯', '中国人民大学出版社', '2017-01-01', 672, 89.00, 6, 'C93/001', '图书馆五楼', 8, 5, '/images/books/9787300208480.svg', '管理学领域的经典教材，全面介绍了管理学的基本理论和实践。', '管理学,教材,罗宾斯', 1),

-- 数学类图书
('9787040396621', '高等数学（第七版）上册', '同济大学数学系', '高等教育出版社', '2014-07-01', 403, 39.30, 13, 'O13/001', '图书馆二楼', 20, 15, '/images/books/9787040396621.svg', '高等数学经典教材，适合理工科学生使用。', '高等数学,微积分,教材', 1),
('9787040396638', '高等数学（第七版）下册', '同济大学数学系', '高等教育出版社', '2014-07-01', 341, 33.20, 13, 'O13/002', '图书馆二楼', 20, 15, '/images/books/9787040396638.svg', '高等数学经典教材下册，包含多元函数微积分等内容。', '高等数学,微积分,教材', 1),
('9787040396645', '线性代数（第六版）', '同济大学数学系', '高等教育出版社', '2014-06-01', 309, 39.30, 13, 'O151.2/001', '图书馆二楼', 18, 14, '/images/books/9787040396645.svg', '线性代数标准教材，系统讲解线性代数的基本理论。', '线性代数,矩阵,教材', 1),

-- 英语类图书
('9787544648882', '大学英语综合教程1（第三版）', '李荫华', '上海外语教育出版社', '2020-02-01', 256, 45.00, 8, 'H319/001', '图书馆一楼', 25, 20, '/images/books/9787544648882.svg', '大学英语教学用书，适合大学一年级学生使用。', '大学英语,教材,综合教程', 1),
('9787544648899', '大学英语综合教程2（第三版）', '李荫华', '上海外语教育出版社', '2020-02-01', 268, 45.00, 8, 'H319/002', '图书馆一楼', 25, 20, '/images/books/9787544648899.svg', '大学英语教学用书，适合大学一年级学生使用。', '大学英语,教材,综合教程', 1),

-- 历史类图书
('9787040453706', '中国近现代史纲要（2018年版）', '本书编写组', '高等教育出版社', '2018-04-01', 354, 28.00, 11, 'K25/001', '图书馆四楼', 15, 12, '/images/books/9787040453706.svg', '中国近现代史教材，系统讲解中国近现代历史。', '中国历史,近现代史,教材', 1);

-- =============================================
-- 第十部分：初始化数据 - 示例借阅记录
-- =============================================

-- 为student01 (id=4) 添加借阅记录
-- 当前借阅中的图书
INSERT INTO `borrow_record` (`user_id`, `book_id`, `borrow_date`, `due_date`, `status`, `notes`) VALUES
(4, 1, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 25 DAY), 'BORROWED', '正常借阅'),
(4, 2, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 27 DAY), 'BORROWED', '正常借阅'),
(4, 7, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 20 DAY), 'BORROWED', '正常借阅');

-- 已归还的历史记录
INSERT INTO `borrow_record` (`user_id`, `book_id`, `borrow_date`, `due_date`, `return_date`, `status`, `notes`) VALUES
(4, 3, DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 32 DAY), 'RETURNED', '按时归还'),
(4, 4, DATE_SUB(NOW(), INTERVAL 90 DAY), DATE_SUB(NOW(), INTERVAL 60 DAY), DATE_SUB(NOW(), INTERVAL 61 DAY), 'RETURNED', '按时归还'),
(4, 5, DATE_SUB(NOW(), INTERVAL 120 DAY), DATE_SUB(NOW(), INTERVAL 90 DAY), DATE_SUB(NOW(), INTERVAL 88 DAY), 'RETURNED', '按时归还'),
(4, 8, DATE_SUB(NOW(), INTERVAL 150 DAY), DATE_SUB(NOW(), INTERVAL 120 DAY), DATE_SUB(NOW(), INTERVAL 119 DAY), 'RETURNED', '按时归还');

-- 为teacher01 (id=3) 添加借阅记录
INSERT INTO `borrow_record` (`user_id`, `book_id`, `borrow_date`, `due_date`, `status`, `notes`) VALUES
(3, 6, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 53 DAY), 'BORROWED', '教师借阅期限60天');

-- 更新图书的可借数量
UPDATE `book` SET `available_quantity` = `available_quantity` - 1, `borrowed_quantity` = `borrowed_quantity` + 1 WHERE `id` IN (1, 2, 7);
UPDATE `book` SET `available_quantity` = `available_quantity` - 1, `borrowed_quantity` = `borrowed_quantity` + 1 WHERE `id` = 6;

INSERT INTO `borrow_record` (`user_id`, `book_id`, `borrow_date`, `due_date`, `status`) VALUES
(4, 1, '2026-01-01 10:00:00', '2026-01-31 23:59:59', 'BORROWED'),
(4, 2, '2026-01-05 14:30:00', '2026-02-04 23:59:59', 'BORROWED'),
(3, 3, '2026-01-10 09:15:00', '2026-02-09 23:59:59', 'BORROWED'),
(4, 9, '2025-12-20 16:20:00', '2026-01-19 23:59:59', 'RETURNED');

-- 更新图书可借数量
UPDATE `book` SET `available_quantity` = `available_quantity` - 1, `borrowed_quantity` = `borrowed_quantity` + 1 WHERE `id` IN (1, 2, 3);

-- =============================================
-- 第十一部分：触发器定义
-- =============================================

-- 借阅时自动更新图书数量
DELIMITER $$
CREATE TRIGGER `tr_borrow_insert` AFTER INSERT ON `borrow_record`
FOR EACH ROW
BEGIN
  IF NEW.status = 'BORROWED' THEN
    UPDATE `book` SET 
      `available_quantity` = `available_quantity` - 1,
      `borrowed_quantity` = `borrowed_quantity` + 1
    WHERE `id` = NEW.book_id;
  END IF;
END$$

-- 归还时自动更新图书数量
CREATE TRIGGER `tr_borrow_update` AFTER UPDATE ON `borrow_record`
FOR EACH ROW
BEGIN
  -- 审批通过，从待审批变为借阅中
  IF OLD.status = 'PENDING' AND NEW.status = 'BORROWED' THEN
    UPDATE `book` SET 
      `available_quantity` = `available_quantity` - 1,
      `borrowed_quantity` = `borrowed_quantity` + 1
    WHERE `id` = NEW.book_id;
  END IF;
  
  -- 归还图书
  IF OLD.status = 'BORROWED' AND NEW.status = 'RETURNED' THEN
    UPDATE `book` SET 
      `available_quantity` = `available_quantity` + 1,
      `borrowed_quantity` = `borrowed_quantity` - 1
    WHERE `id` = NEW.book_id;
  END IF;
END$$

DELIMITER ;

-- =============================================
-- 第十二部分：统计分析视图
-- =============================================

-- 借阅统计视图
CREATE VIEW `v_borrow_statistics` AS
SELECT 
  DATE(br.borrow_date) as borrow_date,
  COUNT(*) as borrow_count,
  COUNT(DISTINCT br.user_id) as user_count,
  COUNT(DISTINCT br.book_id) as book_count
FROM borrow_record br 
WHERE br.deleted = 0
GROUP BY DATE(br.borrow_date);

-- 热门图书视图
CREATE VIEW `v_popular_books` AS
SELECT 
  b.id,
  b.title,
  b.author,
  b.publisher,
  COUNT(br.id) as borrow_count,
  bc.name as category_name
FROM book b
LEFT JOIN borrow_record br ON b.id = br.book_id AND br.deleted = 0
LEFT JOIN book_category bc ON b.category_id = bc.id
WHERE b.deleted = 0
GROUP BY b.id, b.title, b.author, b.publisher, bc.name
ORDER BY borrow_count DESC;

-- 全文索引支持中文搜索（需要MySQL 5.7.6+）
ALTER TABLE `book` ADD FULLTEXT INDEX `ft_title_author` (`title`, `author`);

COMMIT;

-- =============================================
-- 初始化完成
-- =============================================
-- 数据库初始化成功！
-- 默认管理员账户: admin / admin123
-- 默认图书管理员: librarian / admin123
-- 默认教师账户: teacher01 / admin123
-- 默认学生账户: student01 / admin123
-- =============================================
