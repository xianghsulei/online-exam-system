-- ============================================
-- 在线考试系统 - 数据库初始化脚本
-- 执行方式：mysql --default-character-set=utf8mb4 -uroot -p123456 < init.sql
-- ⚠️ 必须带 --default-character-set=utf8mb4：
--    Windows 的 mysql 客户端默认按 GBK 读取文件，直接导入会把中文存成乱码
-- 可重复执行（IF NOT EXISTS / INSERT IGNORE 保证幂等）
-- ============================================

-- 双保险：会话强制 UTF-8（防止客户端默认 GBK 导致中文乱码）
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS online_exam DEFAULT CHARACTER SET utf8mb4;
USE online_exam;

-- ------------------------------------------------------------
-- 1. 用户表（教师和学生共表，role 区分；教师填 employee_no，学生填 student_no）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录账号',
    password    VARCHAR(64)  NOT NULL COMMENT '登录密码（MD5 加密存储）',
    role        VARCHAR(20)  NOT NULL COMMENT '角色：teacher-教师 / student-学生',
    name        VARCHAR(50)  NOT NULL COMMENT '姓名',
    gender      VARCHAR(10)  DEFAULT NULL COMMENT '性别',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    college     VARCHAR(50)  DEFAULT NULL COMMENT '所在学院',
    employee_no VARCHAR(20)  DEFAULT NULL COMMENT '工号（教师专用）',
    student_no  VARCHAR(20)  DEFAULT NULL COMMENT '学号（学生专用）',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '用户表';

-- ------------------------------------------------------------
-- 2. 课程表（每门课归属一位教师）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS course (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名',
    teacher_id  BIGINT       NOT NULL COMMENT '授课教师ID（user表）',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '课程表';

-- ------------------------------------------------------------
-- 3. 学生选课表（学生-课程 多对多关系）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS student_course (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    student_id BIGINT NOT NULL COMMENT '学生ID（user表）',
    course_id  BIGINT NOT NULL COMMENT '课程ID（course表）',
    UNIQUE KEY uk_student_course (student_id, course_id) COMMENT '同一学生同一课程只选一次'
) COMMENT '学生选课表';

-- ------------------------------------------------------------
-- 4. 考题表（单选题：A/B/C/D 四选一）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS question (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    course_id  BIGINT       NOT NULL COMMENT '所属课程ID',
    content    VARCHAR(500) NOT NULL COMMENT '题干',
    option_a   VARCHAR(200) NOT NULL COMMENT '选项A',
    option_b   VARCHAR(200) NOT NULL COMMENT '选项B',
    option_c   VARCHAR(200) NOT NULL COMMENT '选项C',
    option_d   VARCHAR(200) NOT NULL COMMENT '选项D',
    answer     CHAR(1)      NOT NULL COMMENT '正确答案：A/B/C/D',
    score      INT          NOT NULL DEFAULT 10 COMMENT '分值',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '考题表';

-- ------------------------------------------------------------
-- 5. 考试成绩表（每次考试插入一条新记录：重考=再插一条，历史成绩全部保留）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS exam_record (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    student_id  BIGINT   NOT NULL COMMENT '学生ID（user表）',
    course_id   BIGINT   NOT NULL COMMENT '课程ID（course表）',
    score       INT      NOT NULL COMMENT '得分',
    total_score INT      NOT NULL COMMENT '满分（交卷时题目分值总和）',
    submit_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '交卷时间'
) COMMENT '考试成绩表';

-- ============================================================
-- 演示数据
-- 所有账号密码均为 123456（MD5：e10adc3949ba59abbe56e057f20f883e）
-- ============================================================

-- 用户：1 名教师 + 2 名学生
INSERT IGNORE INTO `user` (id, username, password, role, name, gender, phone, college, employee_no, student_no) VALUES
(1, 'teacher01', 'e10adc3949ba59abbe56e057f20f883e', 'teacher', '王建国', '男', '13800138000', '计算机学院', 'T1001', NULL),
(2, 'student01', 'e10adc3949ba59abbe56e057f20f883e', 'student', '张三',   '男', '13900139000', '计算机学院', NULL, 'S2024001'),
(3, 'student02', 'e10adc3949ba59abbe56e057f20f883e', 'student', '李四',   '女', '13700137000', '计算机学院', NULL, 'S2024002');

-- 课程：王建国老师教 2 门课
INSERT IGNORE INTO course (id, course_name, teacher_id) VALUES
(1, 'Java程序设计', 1),
(2, '数据库原理',   1);

-- 选课：张三、李四都选了 2 门课
INSERT IGNORE INTO student_course (id, student_id, course_id) VALUES
(1, 2, 1),
(2, 2, 2),
(3, 3, 1),
(4, 3, 2);

-- 考题：每门课 10 道单选题，每题 10 分，满分 100
INSERT IGNORE INTO question (id, course_id, content, option_a, option_b, option_c, option_d, answer, score) VALUES
-- Java程序设计（course_id=1）
(1,  1, 'Java 中用于定义常量的关键字是？', 'final', 'const', 'static', 'define', 'A', 10),
(2,  1, '下列哪个不是 Java 的基本数据类型？', 'int', 'String', 'char', 'boolean', 'B', 10),
(3,  1, 'int 类型在 Java 中占多少位？', '8位', '16位', '32位', '64位', 'C', 10),
(4,  1, 'Java 源文件编译后生成的文件扩展名是？', '.java', '.txt', '.exe', '.class', 'D', 10),
(5,  1, '下面哪个关键字用于类的继承？', 'extends', 'implements', 'inherit', 'super', 'A', 10),
(6,  1, '下列哪个集合允许存储重复元素？', 'Set', 'List', 'TreeSet', 'HashSet', 'B', 10),
(7,  1, 'String 类中用于比较两个字符串内容是否相等的方法是？', '==', 'equals()', 'compare()', 'length()', 'B', 10),
(8,  1, 'Java 中所有类的根类（祖先类）是？', 'Class', 'Root', 'Object', 'Main', 'C', 10),
(9,  1, '下列哪个修饰符表示可以被所有类访问？', 'private', 'protected', 'default', 'public', 'D', 10),
(10, 1, 'try-catch 结构中，无论是否发生异常都会执行的代码块是？', 'try', 'catch', 'finally', 'throw', 'C', 10),
-- 数据库原理（course_id=2）
(11, 2, 'SQL 中用于查询数据的语句是？', 'SELECT', 'INSERT', 'UPDATE', 'DELETE', 'A', 10),
(12, 2, '关系型数据库中，表中的一行通常称为？', '字段', '记录', '主键', '索引', 'B', 10),
(13, 2, '用于保证表中数据唯一性的约束是？', '主键约束', '外键约束', '检查约束', '默认值', 'A', 10),
(14, 2, '下列哪个不是 SQL 的聚合函数？', 'COUNT', 'SUM', 'AVG', 'LEFT', 'D', 10),
(15, 2, '用于向表中插入新数据的语句是？', 'INSERT INTO', 'ADD INTO', 'CREATE', 'UPDATE', 'A', 10),
(16, 2, '事务 ACID 特性中，C 代表什么？', '原子性', '一致性', '隔离性', '持久性', 'B', 10),
(17, 2, 'SQL 中用于连接两个表的关键字是？', 'JOIN', 'LINK', 'CONNECT', 'UNION', 'A', 10),
(18, 2, '数据库索引的主要作用是？', '提高查询速度', '节省存储空间', '加密数据', '备份数据', 'A', 10),
(19, 2, '删除表中所有数据但保留表结构的语句是？', 'DROP TABLE', 'TRUNCATE TABLE', 'DELETE TABLE', 'REMOVE', 'B', 10),
(20, 2, 'MySQL 中查看所有数据库列表的命令是？', 'SHOW DATABASES', 'LIST DATABASES', 'SELECT DATABASES', 'VIEW DATABASES', 'A', 10);

-- 考试成绩（预置数据，方便教师端演示）：
-- 张三：Java 考了 2 次（80 → 95，演示重考历史）；数据库原理未考（演示首次考试）
-- 李四：Java、数据库原理各考 1 次
INSERT IGNORE INTO exam_record (id, student_id, course_id, score, total_score, submit_time) VALUES
(1, 2, 1, 80, 100, '2026-11-10 10:00:00'),
(2, 2, 1, 95, 100, '2026-11-20 14:30:00'),
(3, 3, 1, 60, 100, '2026-11-15 09:20:00'),
(4, 3, 2, 70, 100, '2026-11-18 16:45:00');

-- 补充演示数据（Day5 新增）：第二位教师 teacher02 + 她的课和题，
-- 用于演示"只能操作自己课程的题目"越权校验（teacher01 动她的题会被 403）
INSERT IGNORE INTO `user` (id, username, password, role, name, gender, phone, college, employee_no, student_no) VALUES
(4, 'teacher02', 'e10adc3949ba59abbe56e057f20f883e', 'teacher', '李芳', '女', '13600136000', '计算机学院', 'T1002', NULL);

INSERT IGNORE INTO course (id, course_name, teacher_id) VALUES
(3, '计算机网络', 4);

INSERT IGNORE INTO question (id, course_id, content, option_a, option_b, option_c, option_d, answer, score) VALUES
(21, 3, 'OSI 七层模型中，网络层的主要设备是？', '集线器', '路由器', '交换机', '中继器', 'B', 10),
(22, 3, 'HTTP 协议默认使用的端口是？', '21', '25', '80', '443', 'C', 10),
(23, 3, 'IP 地址 192.168.1.1 属于哪类地址？', 'A类', 'B类', 'C类', 'D类', 'C', 10);
