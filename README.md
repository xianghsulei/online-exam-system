# 在线考试系统（online-exam-system）

基于 Spring Boot 的在线考试系统后端。登录后区分教师端和学生端：教师管理课程考题、查看学生成绩；学生在线考试、交卷后由服务端自动批改并返回成绩，支持重考且保留全部历史成绩。

## 技术栈

| 技术 | 版本 | 说明 |
|---|---|---|
| Spring Boot | 2.7.18 | JDK 8 |
| MyBatis-Plus | 3.5.3.2 | 单表 CRUD 提效 |
| MySQL | 8 | 数据库 online_exam |
| Lombok | — | 简化样板代码 |
| 鉴权 | 内存 TokenStore + LoginInterceptor | token 校验与角色校验统一收口拦截器 |

## 快速启动

```bash
# 1. 初始化数据库（建表 + 演示数据，可重复执行）
# ⚠️ 必须带 --default-character-set=utf8mb4，否则 Windows 客户端按 GBK 读文件，中文会入库成乱码
mysql --default-character-set=utf8mb4 -uroot -p123456 < init.sql

# 2. 启动服务（端口 3800，接口前缀 /api）
mvn spring-boot:run

# 3. 数据层验证（可选）
mvn test
```

Apifox 基础地址：`http://localhost:3800/api`

## 演示账号（密码均为 123456）

| 账号 | 角色 | 姓名 | 说明 |
|---|---|---|---|
| teacher01 | 教师 | 王建国 | 教 Java程序设计、数据库原理 |
| teacher02 | 教师 | 李芳 | 教计算机网络（用于越权校验演示） |
| student01 | 学生 | 张三 | 选 2 门课；Java 已考 2 次（80→95），数据库原理未考 |
| student02 | 学生 | 李四 | 选 2 门课；各考 1 次（60、70） |

## 项目结构

```
com.onlineexam
├── controller    接口层（只做参数接收和返回包装，零鉴权代码）
├── service       业务层（业务规则校验、批改逻辑）
├── mapper        数据访问层（BaseMapper 提效 + 7 个手写 SQL）
├── entity        实体类（与 5 张表一一对应）
├── dto           请求参数（含参数校验注解）
├── vo            返回结构（按接口定制，结构性隔离敏感字段）
├── common        Result 统一返回 / BizException / 全局异常处理 / TokenStore
├── config        LoginInterceptor 统一鉴权 + WebConfig 注册
└── util          Md5Util 密码加密
```

## 数据库设计（5 张表）

| 表 | 说明 | 核心设计点 |
|---|---|---|
| user | 教师学生共表，role 区分 | 工号/学号分列 |
| course | 课程，归属一位教师 | teacher_id 外键 |
| student_course | 选课关系（多对多中间表） | (student_id, course_id) 联合唯一 |
| question | 单选题 A/B/C/D | answer 存正确选项，score 可不同分值 |
| exam_record | 考试成绩 | **每次考试插入一条新记录，重考=再插一条，历史全保留** |

## 接口清单（14 个）

| # | 方法 | 路径 | 说明 |
|---|---|---|---|
| 1 | POST | /auth/login | 登录，返回 token + 角色 |
| 2 | GET | /teacher/info | 教师个人信息（含教授课程） |
| 3 | GET | /teacher/courses | 我教的课程列表 |
| 4 | GET | /teacher/courses/{courseId}/questions | 某课考题列表（含答案） |
| 5 | POST | /teacher/questions | 新增考题 |
| 6 | PUT | /teacher/questions/{questionId} | 修改考题 |
| 7 | DELETE | /teacher/questions/{questionId} | 删除考题 |
| 8 | GET | /teacher/exam-records | 全部考生成绩列表 |
| 9 | GET | /teacher/exam-records/student/{sid}/course/{cid} | 某学生某课程全部成绩（重考历史） |
| 10 | GET | /student/info | 学生个人信息（含所选课程） |
| 11 | PUT | /student/info | 修改个人信息（学号不可改） |
| 12 | GET | /student/courses | 课程列表（含考试状态：次数/最高分） |
| 13 | GET | /student/courses/{courseId}/exam | 开始考试（题目不含答案） |
| 14 | POST | /student/courses/{courseId}/submit | 交卷（服务端批改，保存成绩，返回分数） |

## 鉴权设计

- 登录成功后发放 token（UUID，存内存 TokenStore），后续请求放在请求头 `token` 中
- **LoginInterceptor 统一拦截** `/teacher/**` 和 `/student/**`：校验 token（无效→401）、按路径前缀校验角色（学生访问教师接口→403）
- 业务接口**零鉴权代码**：拦截器校验通过后把当前用户放入 request，接口用 `@RequestAttribute("currentUser")` 取用
- 越权规则（如"教师只能操作自己课程的题"）在业务层统一收口私有方法校验

## 手写 SQL（7 个，@Select 注解方式）

| # | 位置 | 说明 |
|---|---|---|
| 1 | CourseMapper.selectByTeacherId | 条件查询 + ORDER BY |
| 2 | QuestionMapper.selectByCourseId | 条件查询 + ORDER BY |
| 3 | ExamRecordMapper.selectAllWithNames | **三表 INNER JOIN**（成绩+用户+课程） |
| 4 | ExamRecordMapper.selectByStudentAndCourse | 双参数 + ORDER BY（重考历史） |
| 5 | StudentCourseMapper.selectWithExamStatus | **LEFT JOIN + GROUP BY + COUNT/MAX 聚合**（考试状态） |
| 6 | ExamRecordMapper.selectAttemptCount | COUNT 聚合（重考门槛） |
| +1 | StudentCourseMapper.selectCoursesByStudentId | 两表 INNER JOIN（所选课程） |

## 答辩演示脚本（Apifox，按顺序演示）

> 环境配置（token 自动携带）见《Apifox案例清单.md》第〇节。

1. **登录 teacher01**（123456）→ 拿到 token，role=teacher
2. **GET /teacher/info** → 王建国，工号 T1001，2 门教授课程；JSON 无 password 字段
3. **GET /teacher/courses** → 2 门课
4. **GET /teacher/courses/1/questions** → Java 10 道题，含正确答案（教师可见）
5. **POST /teacher/questions** 建一道题 → 200；**PUT** 改它 → 200；**DELETE** 删它 → 200（演示增删改查闭环）
6. **GET /teacher/exam-records** → 4 条成绩，含姓名和课程名，按时间倒序
7. **GET /teacher/exam-records/student/2/course/1** → 张三 Java 两次成绩 80→95（重考历史）
8. **登录 student01** → role=student
9. **GET /student/info** → 张三，学号 S2024001，2 门所选课程
10. **PUT /student/info**：请求体塞 `"studentNo":"S9999999"` → 200，但学号不变（结构性不可改）
11. **GET /student/courses** → Java 已考 2 次/最高 95 分；数据库原理 0 次/未考
12. **GET /student/courses/2/exam** → 数据库原理 10 题，**没有答案字段**
13. **POST /student/courses/2/submit** 答 8 对 2 错（答案见清单题库速查）→ 80 分
14. 再交一次（retake=false）→ 400 "已参加过该课程考试，请点击重考"
15. **POST submit** retake=true 全对 → 100 分
16. 教师端 **GET /teacher/exam-records/student/2/course/2** → 80、100 两次成绩（重考历史完整）
17. **越权演示**：学生 token 调 GET /teacher/courses → 403；不带 token 调 → 401
18. 收尾（可选）：执行 `DELETE FROM exam_record WHERE id > 4;` 恢复初始演示数据
