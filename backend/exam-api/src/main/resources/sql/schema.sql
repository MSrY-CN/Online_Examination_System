-- 创建数据库
CREATE DATABASE IF NOT EXISTS exam_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE exam_system;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像URL',
    gender TINYINT DEFAULT 0 COMMENT '性别 0未知 1男 2女',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_username(username),
    UNIQUE KEY uk_email(email),
    INDEX idx_status(status),
    INDEX idx_create_time(create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL COMMENT '角色标识',
    description VARCHAR(255) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_role_key(role_key),
    INDEX idx_status(status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY(user_id, role_id),
    INDEX idx_role_id(role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 题目分类表
CREATE TABLE IF NOT EXISTS q_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父级分类ID',
    sort INT DEFAULT 0 COMMENT '排序号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_parent_id(parent_id),
    INDEX idx_sort(sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='题目分类表';

-- 题目表
CREATE TABLE IF NOT EXISTS q_question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    content TEXT NOT NULL COMMENT '题目内容',
    type TINYINT NOT NULL COMMENT '题型 1单选 2多选 3判断 4简答',
    options JSON COMMENT '选项JSON',
    answer TEXT NOT NULL COMMENT '正确答案',
    analysis TEXT COMMENT '解析说明',
    difficulty TINYINT DEFAULT 3 COMMENT '难度 1-5',
    score DECIMAL(5,1) DEFAULT 2.0 COMMENT '默认分值',
    category_id BIGINT COMMENT '分类ID',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    status TINYINT DEFAULT 1 COMMENT '状态',
    INDEX idx_category(category_id),
    INDEX idx_type(type),
    INDEX idx_difficulty(difficulty),
    INDEX idx_status(status),
    INDEX idx_create_time(create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='题目表';

-- 试卷表
CREATE TABLE IF NOT EXISTS e_paper (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '试卷名称',
    description TEXT COMMENT '试卷描述',
    total_score DECIMAL(5,1) NOT NULL COMMENT '总分',
    duration INT NOT NULL COMMENT '考试时长(分钟)',
    pass_score DECIMAL(5,1) COMMENT '及格分数',
    status TINYINT DEFAULT 0 COMMENT '状态 0草稿 1已发布',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_status(status),
    INDEX idx_create_by(create_by),
    INDEX idx_create_time(create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='试卷表';

-- 试卷题目关联表
CREATE TABLE IF NOT EXISTS e_paper_question (
    paper_id BIGINT NOT NULL COMMENT '试卷ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    sort INT DEFAULT 0 COMMENT '题目顺序',
    score DECIMAL(5,1) NOT NULL COMMENT '该题分值',
    PRIMARY KEY(paper_id, question_id),
    INDEX idx_question_id(question_id),
    INDEX idx_sort(sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='试卷题目关联表';

-- 考试表
CREATE TABLE IF NOT EXISTS e_exam (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    paper_id BIGINT NOT NULL COMMENT '试卷ID',
    name VARCHAR(100) NOT NULL COMMENT '考试名称',
    description TEXT COMMENT '考试说明',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    duration INT NOT NULL COMMENT '考试时长(分钟)',
    status TINYINT DEFAULT 0 COMMENT '状态 0未开始 1进行中 2已结束',
    create_by BIGINT COMMENT '创建人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_paper(paper_id),
    INDEX idx_status(status),
    INDEX idx_time(start_time, end_time),
    INDEX idx_create_time(create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考试表';

-- 考试用户关联表
CREATE TABLE IF NOT EXISTS e_exam_user (
    exam_id BIGINT NOT NULL COMMENT '考试ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    PRIMARY KEY(exam_id, user_id),
    INDEX idx_user_id(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考试用户关联表';

-- 考试记录表
CREATE TABLE IF NOT EXISTS e_exam_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    exam_id BIGINT NOT NULL COMMENT '考试ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    paper_id BIGINT NOT NULL COMMENT '试卷ID',
    score DECIMAL(5,1) COMMENT '得分',
    total_score DECIMAL(5,1) NOT NULL COMMENT '总分',
    correct_count INT DEFAULT 0 COMMENT '正确题数',
    wrong_count INT DEFAULT 0 COMMENT '错误题数',
    status TINYINT DEFAULT 0 COMMENT '状态 0答题中 1已提交 2已批改',
    start_time DATETIME COMMENT '开始时间',
    submit_time DATETIME COMMENT '提交时间',
    UNIQUE KEY uk_exam_user(exam_id, user_id),
    INDEX idx_user(user_id),
    INDEX idx_paper(paper_id),
    INDEX idx_status(status),
    INDEX idx_submit_time(submit_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考试记录表';

-- 答题记录表
CREATE TABLE IF NOT EXISTS e_answer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    record_id BIGINT NOT NULL COMMENT '考试记录ID',
    question_id BIGINT NOT NULL COMMENT '题目ID',
    question_type TINYINT NOT NULL COMMENT '题目类型',
    user_answer TEXT COMMENT '用户答案',
    correct_answer TEXT COMMENT '正确答案',
    is_correct TINYINT COMMENT '是否正确 0错误 1正确',
    score DECIMAL(5,1) COMMENT '得分',
    question_score DECIMAL(5,1) NOT NULL COMMENT '题目分值',
    INDEX idx_record(record_id),
    INDEX idx_question(question_id),
    INDEX idx_question_type(question_type),
    INDEX idx_is_correct(is_correct)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='答题记录表';

-- 成绩统计表
CREATE TABLE IF NOT EXISTS e_statistics (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    exam_id BIGINT NOT NULL COMMENT '考试ID',
    total_user INT DEFAULT 0 COMMENT '参考人数',
    submit_user INT DEFAULT 0 COMMENT '提交人数',
    max_score DECIMAL(5,1) COMMENT '最高分',
    min_score DECIMAL(5,1) COMMENT '最低分',
    avg_score DECIMAL(5,2) COMMENT '平均分',
    pass_count INT DEFAULT 0 COMMENT '通过人数',
    pass_rate DECIMAL(5,2) COMMENT '通过率',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_exam_id(exam_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成绩统计表';

-- 初始化数据
-- 插入默认角色
INSERT INTO sys_role(role_name, role_key, description, status)
VALUES
    ('管理员', 'admin', '系统管理员', 1),
    ('学生', 'student', '普通学生', 1)
ON DUPLICATE KEY UPDATE
    role_name = VALUES(role_name),
    description = VALUES(description),
    status = VALUES(status);

-- 插入默认题目分类
INSERT INTO q_category(id, name, parent_id, sort)
VALUES(1, '高数', 0, 1)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    parent_id = VALUES(parent_id),
    sort = VALUES(sort);

-- 插入默认管理员账号(密码: 123456，BCrypt加密)
INSERT INTO sys_user(username, password, real_name, status, deleted)
VALUES('admin', '$2a$10$5zU2z8k/VO06g2r574kdVOYbLEpRh1lFI.zbB5xcy7On5VGolpu9G', '系统管理员', 1, 0)
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    real_name = VALUES(real_name),
    status = VALUES(status),
    deleted = VALUES(deleted);

INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id
FROM sys_user u
JOIN sys_role r ON r.role_key = 'admin'
WHERE u.username = 'admin'
ON DUPLICATE KEY UPDATE
    role_id = VALUES(role_id);
