# Apifox 案例清单（新手操作版，照着点就行）

> 硬性要求：每个接口保存 成功/失败/异常 三组案例。
> 失败 = 业务规则拒绝（400 类）；异常 = 未登录/越权/参数校验（401/403/400）。
> 所有期望结果均已在本地实测验证，照抄即可。

---

## 第〇步：启动后端服务（录音例全程都要开着）

1. 打开 VSCode 终端（`Ctrl + `` `）
2. 进项目目录：`cd C:\Users\XSL\online-exam-system`
3. 启动：`mvn spring-boot:run`
4. 看到 `Started OnlineExamApplication` = 就绪
5. **终端保持开着，录完案例前不要关**

---

## 第一步：建项目（1 分钟）

1. 打开 Apifox 客户端（或网页版）
2. 看左侧"团队"树，点最上面的「**+**」按钮
3. 选「**新建项目**」
4. 名称填：`在线考试系统`，点「确定」
5. 左侧树里出现这个项目，点它进入项目页面

---

## 第二步：建环境「本地」（2 分钟）

1. 项目页面**顶部**找到环境下拉框（默认写着"默认环境"），点它
2. 点「**新建环境**」，名称填：`本地`，保存
3. 现在进入环境编辑界面，在「**变量**」区点「添加」两行：
   | 变量名 | 初始值 |
   |---|---|
   | baseUrl | http://localhost:3800/api |
   | token | （留空） |
4. 切到「**全局参数**」区（环境编辑界面的另一个页签），添加一行：
   | 参数名 | 示例值 | 位置 |
   |---|---|---|
   | token | {{token}} | Header |
5. 点「保存」，把顶部环境下拉**切换成「本地」**

> 作用：全局参数 token 会自动加进每个请求的请求头——这就是面试官说的"不需要每个请求都去输 token"。

---

## 第三步：录登录接口（含自动存 token 的脚本）

### 3.1 新建接口
1. 项目页面点「**新建接口**」
2. 接口名称填：`登录`
3. 请求方法选：`POST`
4. 请求路径填：`{{baseUrl}}/auth/login`

### 3.2 配请求体
1. 点「**Body**」页签 → 类型选「**JSON**」
2. 粘贴：
```json
{"username":"teacher01","password":"123456"}
```

### 3.3 加后置操作脚本（关键一步）
1. 点「**后置操作**」页签 → 点「添加」→ 选「**自定义脚本**」
2. 粘贴：
```javascript
// 登录成功后，自动把返回的 token 存进环境变量，之后所有请求自动携带
pm.environment.set("token", pm.response.json().data.token);
```
3. 点「**发送**」
4. 检查两件事：
   - 返回里 `code: 200`，`data.token` 是一长串字符
   - 打开环境「本地」，`token` 变量的值**已经自动填上**了（就是脚本干的活）

### 3.4 给登录接口存三个用例
方法：每次改完参数点发送，验证通过后点「发送」按钮旁边的「**保存**」下拉 → 「**保存为用例**」→ 命名。三个用例：

| 用例名 | 改哪里 | 期望返回 |
|---|---|---|
| 登录-成功 | 不用改 | 200，data.token 有值，role="teacher" |
| 登录-失败-密码错误 | Body 里 password 改成 `111111` | 400 密码错误 |
| 登录-异常-参数为空 | Body 里 username 改成 `""` | 400 账号不能为空 |

---

## 第四步：录教师端 7 个接口

> 通用流程：新建接口 → 填名称/方法/路径 → 有 Body 就配 Body → 发送验证 → 保存三组用例。
> 带 `{xxx}` 的路径填完后，「参数」页签会自动出现 Path 参数，在那里填值。

### 4.1 教师个人信息 GET `{{baseUrl}}/teacher/info`
- 不用配任何参数（token 已全局自动带）

| 用例名 | 操作 | 期望 |
|---|---|---|
| 成功 | 直接发送 | 200，employeeNo="T1001"，courses 2 门，JSON 里没有 password |
| 异常-学生token | ①先回登录接口，Body 改成 student01 发送（此时环境 token 变成学生的）②再回来发送本接口 | 403 无权限访问教师端接口 |
| 异常-无token | 见下方"录 401 案例的通用方法" | 401 未登录，请先登录 |

**录 401 案例的通用方法（做一次，之后每个接口都用它）**：
进环境「本地」→ 全局参数区 → 把 token 那一行**左侧的启用勾去掉** → 保存 → 回接口发送 → 得到 401 → **再把勾打回来**保存。（录完后务必恢复，否则后面全 401）

### 4.2 教师课程列表 GET `{{baseUrl}}/teacher/courses`

| 用例名 | 操作 | 期望 |
|---|---|---|
| 成功 | 教师 token，直接发送 | 200，2 门课 |
| 异常-学生token | 用学生 token 发送 | 403 |

### 4.3 考题列表 GET `{{baseUrl}}/teacher/courses/{courseId}/questions`
- 「参数」页签的 Path 参数 courseId 填 `1`

| 用例名 | 操作 | 期望 |
|---|---|---|
| 成功 | courseId=1 | 200，10 题，**含 answer 字段**（教师可见答案） |
| 失败-越权 | courseId 改 `3`（teacher02 的课） | 403 只能操作自己课程的题目 |
| 失败-不存在 | courseId 改 `999` | 400 课程不存在 |

### 4.4 新增考题 POST `{{baseUrl}}/teacher/questions`
Body（JSON）：
```json
{"courseId":1,"content":"测试题：Java 是哪个公司发明的？","optionA":"微软","optionB":"谷歌","optionC":"Sun","optionD":"IBM","answer":"C","score":10}
```

| 用例名 | 操作 | 期望 |
|---|---|---|
| 成功 | 原样发送（记下返回后新题的 id，稍后删除它） | 200 |
| 失败-非法答案 | answer 改成 `"E"` | 400 正确答案只能是A/B/C/D |
| 失败-越权 | courseId 改成 `3` | 403 只能操作自己课程的题目 |
| 异常-缺字段 | content 改成 `""` | 400 题干不能为空 |

### 4.5 修改考题 PUT `{{baseUrl}}/teacher/questions/{questionId}`
- Path 参数 questionId 填 `1`；Body 同上但内容随意改

| 用例名 | 操作 | 期望 |
|---|---|---|
| 成功 | questionId=1，改 content | 200，回 4.3 查列表已生效 |
| 失败-越权 | questionId 改 `21` | 403 只能操作自己课程的题目 |
| 失败-不存在 | questionId 改 `999` | 400 题目不存在 |

### 4.6 删除考题 DELETE `{{baseUrl}}/teacher/questions/{questionId}`

| 用例名 | 操作 | 期望 |
|---|---|---|
| 成功 | questionId 填 4.4 建的那道题的 id | 200 |
| 失败-越权 | questionId=21 | 403 |
| 失败-不存在 | questionId=999 | 400 题目不存在 |

### 4.7 成绩查询两个接口 GET
- 全部成绩：`{{baseUrl}}/teacher/exam-records`
  - 成功用例：200，4 条，含 studentName/courseName，按时间倒序（第一条是张三 95 分）
  - 异常用例：学生 token → 403
- 某学生某课程：`{{baseUrl}}/teacher/exam-records/student/{studentId}/course/{courseId}`
  - 成功用例：studentId=2, courseId=1 → 200，2 条（80→95 正序，重考历史）
  - 成功用例(空)：studentId=2, courseId=2 → 200，空数组

---

## 第五步：录学生端 5 个接口

> 先用登录接口拿学生 token：把登录 Body 改成 `{"username":"student01","password":"123456"}` 发送（环境 token 自动切换成学生的）。

### 5.1 学生个人信息 GET `{{baseUrl}}/student/info`
| 用例名 | 操作 | 期望 |
|---|---|---|
| 成功 | 学生 token 发送 | 200，studentNo="S2024001"，courses 2 门 |
| 异常-教师token | 用教师 token 发送 | 403 |

### 5.2 修改学生信息 PUT `{{baseUrl}}/student/info`
Body：
```json
{"name":"张三丰","gender":"男","phone":"13900139000","college":"计算机学院"}
```
| 用例名 | 操作 | 期望 |
|---|---|---|
| 成功 | 原样发送，再回 5.1 查询 | 200；名字变成张三丰（**录完记得改回"张三"**） |
| 异常-缺字段 | name 改成 `""` | 400 姓名不能为空 |
| 彩蛋-改学号 | Body 里加一行 `"studentNo":"S9999999"` | 200，但学号不变（结构性不可改） |

### 5.3 学生课程列表 GET `{{baseUrl}}/student/courses`
| 用例名 | 操作 | 期望 |
|---|---|---|
| 成功 | 学生 token 发送 | 200，Java：attemptCount=2, bestScore=95；数据库原理：attemptCount=0, bestScore=null |
| 异常-教师token | 教师 token 发送 | 403 |

### 5.4 开始考试 GET `{{baseUrl}}/student/courses/{courseId}/exam`
| 用例名 | 操作 | 期望 |
|---|---|---|
| 成功 | courseId=2 | 200，10 题，**响应里搜不到 answer 字段** |
| 失败-未选修 | courseId=3 | 403 未选修该课程，无法参加考试 |

### 5.5 交卷 POST `{{baseUrl}}/student/courses/{courseId}/submit`
Body（8 对 2 错版本）：
```json
{"retake":false,"answers":[
{"questionId":11,"answer":"A"},{"questionId":12,"answer":"B"},{"questionId":13,"answer":"A"},{"questionId":14,"answer":"B"},{"questionId":15,"answer":"A"},{"questionId":16,"answer":"B"},{"questionId":17,"answer":"A"},{"questionId":18,"answer":"A"},{"questionId":19,"answer":"A"},{"questionId":20,"answer":"A"}]}
```

| 用例名 | 操作 | 期望 |
|---|---|---|
| 成功-首考 | Path courseId=2，Body 原样 | 200，score=80, totalScore=100, correctCount=8, wrongCount=2 |
| 失败-未点重考 | 同上再发一次 | 400 已参加过该课程考试，请点击重考 |
| 成功-重考 | Body 里 retake 改 `true`，且 14 题答案改 `"D"`、19 题改 `"B"`（全对版本） | 200，score=100, correctCount=10 |
| 失败-缺题 | 删掉最后一道题的答案（剩 9 个） | 400 答案数量与题目数量不一致，请全部作答 |
| 失败-假题id | 一题的 questionId 改 `999` | 400 答案中包含不存在的题目 |
| 异常-未选修 | Path courseId=3 | 403 未选修该课程 |

题库答案速查（数据库原理 courseId=2）：11:A 12:B 13:A 14:D 15:A 16:B 17:A 18:A 19:B 20:A
（Java courseId=1）：1:A 2:B 3:C 4:D 5:A 6:B 7:B 8:C 9:D 10:C

---

## 第六步：全流程演练（按 README 18 步脚本）

所有案例录完后，按 README 的演示脚本从头到尾走一遍。此时 token 全程自动携带，你只需要：登录 → 调接口 → 看结果。演练完执行恢复数据 SQL：

```sql
DELETE FROM exam_record WHERE id > 4;
```

---

## 附录：常见报错对照表

| 现象 | 原因 | 解决 |
|---|---|---|
| 连接失败 / connect refused | 后端服务没开 | 终端重新 `mvn spring-boot:run` |
| 401 未登录 | token 没生效 | 重新发送登录接口（后置脚本会刷新 token）；检查环境全局参数那行是否被禁用 |
| 403 无权限 | 当前 token 角色不对 | 确认用的是教师还是学生 token（登录对应账号） |
| 404 | 路径拼错 | 对照接口清单检查路径大小写和拼写 |
| 请求参数格式错误 | Body 类型没选 JSON，或 JSON 少了逗号/引号 | 用文档里给的 JSON 原样粘贴 |
| 端口被占用 | 上次服务没关干净 | `netstat -ano \| findstr :3800` 找 PID → `taskkill /F /PID xxx` |
