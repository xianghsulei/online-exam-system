# Apifox 案例清单（在线考试系统）

> 硬性要求：每个接口保存 成功/失败/异常 三组案例。
> 失败 = 业务规则拒绝（400 类）；异常 = 未登录/越权/参数校验（401/403/400）。
> 所有期望结果均已在本地实测验证。

## 〇、Apifox 环境配置（一次性，配好后所有请求自动带 token）

1. 新建项目「在线考试系统」，环境「本地」，环境变量加：
   - 名称 `baseUrl`，值 `http://localhost:3800/api`
   - 名称 `token`，值留空
2. 接口地址都写 `{{baseUrl}}/xxx`（如 `{{baseUrl}}/auth/login`）
3. 登录接口加**后置操作**（自定义脚本）：
   ```javascript
   // 登录成功后自动把 token 存进环境变量，后续请求自动携带
   pm.environment.set("token", pm.response.json().data.token);
   ```
4. 环境「全局参数」加一条：参数名 `token`，值 `{{token}}`，位置选 **Header**。
   效果：除登录外，所有接口的请求头自动带上 token，**演示时不用再手动填**。

## 一、14 个接口 × 三组案例

### 1. 登录 POST /auth/login
| 类型 | 请求体 | 期望 |
|---|---|---|
| 成功 | `{"username":"teacher01","password":"123456"}` | 200，data.token 有值，role="teacher" |
| 成功 | `{"username":"student01","password":"123456"}` | 200，role="student" |
| 失败 | teacher01 + `"111111"` | 400 密码错误 |
| 失败 | `zhangsan` + `123456` | 400 账号不存在 |
| 异常 | `{}` | 400 账号不能为空 |

### 2. 教师个人信息 GET /teacher/info
| 类型 | 请求 | 期望 |
|---|---|---|
| 成功 | 教师 token | 200，employeeNo="T1001"，courses 2 门，**无 password 字段** |
| 异常 | 不带 token | 401 未登录，请先登录 |
| 异常 | 学生 token | 403 无权限访问教师端接口 |

### 3. 教师课程列表 GET /teacher/courses
| 类型 | 请求 | 期望 |
|---|---|---|
| 成功 | 教师 token | 200，2 门课（Java程序设计、数据库原理） |
| 异常 | 学生 token | 403 无权限访问教师端接口 |

### 4. 考题列表 GET /teacher/courses/{courseId}/questions
| 类型 | 请求 | 期望 |
|---|---|---|
| 成功 | courseId=1 | 200，10 题，**含 answer 字段**（教师端可见答案） |
| 失败 | courseId=3（teacher02 的课） | 403 只能操作自己课程的题目 |
| 失败 | courseId=999 | 400 课程不存在 |

### 5. 新增考题 POST /teacher/questions
| 类型 | 请求体 | 期望 |
|---|---|---|
| 成功 | `{"courseId":1,"content":"测试题：Java 是哪个公司发明的？","optionA":"微软","optionB":"谷歌","optionC":"Sun","optionD":"IBM","answer":"C","score":10}` | 200（演示完记得用接口 7 删掉） |
| 失败 | 同上但 `"answer":"E"` | 400 正确答案只能是A/B/C/D |
| 失败 | 同上但 `"courseId":3` | 403 只能操作自己课程的题目 |
| 异常 | content 传 `""` | 400 题干不能为空 |

### 6. 修改考题 PUT /teacher/questions/{questionId}
| 类型 | 请求 | 期望 |
|---|---|---|
| 成功 | questionId=1，改 content/answer | 200，再查列表已生效 |
| 失败 | questionId=21（teacher02 的题） | 403 只能操作自己课程的题目 |
| 失败 | questionId=999 | 400 题目不存在 |

### 7. 删除考题 DELETE /teacher/questions/{questionId}
| 类型 | 请求 | 期望 |
|---|---|---|
| 成功 | 先建一题再删它 | 200 |
| 失败 | questionId=21 | 403 只能操作自己课程的题目 |
| 失败 | questionId=999 | 400 题目不存在 |

### 8. 全部成绩列表 GET /teacher/exam-records
| 类型 | 请求 | 期望 |
|---|---|---|
| 成功 | 教师 token | 200，4 条，含 studentName/courseName，按时间倒序（95→70→60→80） |
| 异常 | 学生 token | 403 |

### 9. 某学生某课程全部成绩 GET /teacher/exam-records/student/{studentId}/course/{courseId}
| 类型 | 请求 | 期望 |
|---|---|---|
| 成功 | studentId=2, courseId=1 | 200，2 条按时间正序（80→95，重考历史） |
| 成功 | studentId=2, courseId=2 | 200，空数组（还没考过） |

### 10. 学生个人信息 GET /student/info
| 类型 | 请求 | 期望 |
|---|---|---|
| 成功 | student01 token | 200，studentNo="S2024001"，courses 2 门，无 password |
| 异常 | 教师 token | 403 无权限访问学生端接口 |

### 11. 修改学生信息 PUT /student/info
| 类型 | 请求体 | 期望 |
|---|---|---|
| 成功 | `{"name":"张三丰","gender":"男","phone":"13900139000","college":"计算机学院"}` | 200，再查已生效（记得改回） |
| 异常 | name 传 `""` | 400 姓名不能为空 |
| 彩蛋 | 请求体塞 `"studentNo":"S9999999"` | 200 但学号不变（结构性不可改） |

### 12. 学生课程列表 GET /student/courses
| 类型 | 请求 | 期望 |
|---|---|---|
| 成功 | student01 token | 200，Java：attemptCount=2, bestScore=95；数据库原理：attemptCount=0, bestScore=null |
| 异常 | 教师 token | 403 |

### 13. 开始考试 GET /student/courses/{courseId}/exam
| 类型 | 请求 | 期望 |
|---|---|---|
| 成功 | courseId=2 | 200，10 题，**JSON 里搜不到 answer 字段** |
| 失败 | courseId=3 | 403 未选修该课程，无法参加考试 |

### 14. 交卷 POST /student/courses/{courseId}/submit
| 类型 | 请求体 | 期望 |
|---|---|---|
| 成功 | courseId=2，10 题答案（8 对 2 错，retake=false） | 200，score=80, totalScore=100, correctCount=8, wrongCount=2 |
| 失败 | 同上再交一次（retake=false） | 400 已参加过该课程考试，请点击重考 |
| 成功 | retake=true，答案全对 | 200，score=100, correctCount=10 |
| 失败 | 只交 9 题 | 400 答案数量与题目数量不一致，请全部作答 |
| 失败 | 一题 questionId 写 999 | 400 答案中包含不存在的题目 |
| 异常 | courseId=3 | 403 未选修该课程，无法参加考试 |

题库答案速查（数据库原理 courseId=2 的 10 题）：11:A 12:B 13:A 14:D 15:A 16:B 17:A 18:A 19:B 20:A
（Java courseId=1 的 10 题）：1:A 2:B 3:C 4:D 5:A 6:B 7:B 8:C 9:D 10:C

## 二、全流程演示顺序（联调脚本，按这个顺序演示最顺）

1. 登录 teacher01 → 2. 教师信息（含课程） → 3. 课程列表 → 4. 看 Java 考题（含答案）
5. 登录 student01 → 6. 学生课程列表（Java 已考 2 次 95 分，数据库原理未考）
7. 开始考数据库原理（取 10 题，无答案）
8. 交卷（8 对 2 错）→ 得 80 分
9. 再交一次 → 被拒"请点击重考"
10. 重考（全对）→ 得 100 分
11. 切回教师：全部成绩列表（能看到张三的新记录）
12. 点进张三数据库原理 → 两次成绩 80 → 100（重考历史）
13. 教师建一道题 → 学生端题库可见（可选）
14. 学生 token 调教师接口 → 403（展示拦截器）

## 三、练习后恢复初始数据（下次演示还是干净的）

```sql
-- 删掉练习产生的成绩（id>4）和题目（id>23）
DELETE FROM exam_record WHERE id > 4;
DELETE FROM question WHERE id > 23;
```
