# 个人学习任务管理系统

一个前后端分离的个人学习任务管理系统。项目围绕 `task_item` 任务对象完成完整 CRUD 流程，并支持分页查询、关键词搜索、状态筛选、优先级筛选、标记完成、统一接口返回、全局异常处理和 Redis 详情缓存。

这个项目的定位是 Java 后端入门到实习项目的练习项目，重点不是功能堆叠，而是把数据库、后端分层、接口设计、前端联调和缓存处理串成一个完整闭环。

## 技术栈

后端：

- Java 17
- Spring Boot 3
- MyBatis
- MySQL
- Redis
- Maven
- Lombok

前端：

- Vue 3
- Vite
- Axios
- JavaScript

开发与测试：

- IntelliJ IDEA
- Apifox
- Git

## 核心功能

- 任务新增、编辑、删除、详情查看
- 分页查询任务列表
- 关键词搜索任务标题和描述
- 按任务状态筛选
- 按任务优先级筛选
- 标记任务完成
- 统一接口返回格式 `Result<T>`
- 全局异常处理
- Redis 缓存任务详情
- Vue3 前端页面与后端接口联调

## 项目亮点

1. 使用 Controller、Service、Mapper 分层开发，Controller 负责接收请求，Service 负责业务逻辑，Mapper 负责数据库访问。
2. 使用 MyBatis XML 和动态 SQL 实现分页、关键词搜索、状态筛选和优先级筛选。
3. 分页接口同时返回 `total` 和 `list`，前端可以基于总数计算总页数。
4. 封装 `Result<T>` 统一接口返回结构，减少前端处理不同响应格式的成本。
5. 使用 `@RestControllerAdvice` 和 `@ExceptionHandler` 统一处理运行时异常。
6. 引入 Redis 缓存任务详情接口，缓存未命中时查询 MySQL，并在编辑、删除、标记完成后主动删除缓存，避免脏数据。
7. 前端封装 `request.js` 和 `task.js`，统一管理请求地址和任务接口，降低页面代码耦合。

## 项目结构

```text
myself_system
├── src/main/java/com/example/myself_system
│   ├── common                 # 统一返回结果
│   ├── controller             # 接口控制层
│   ├── dto                    # 请求和响应 DTO
│   ├── entity                 # 实体类
│   ├── exception              # 全局异常处理
│   ├── mapper                 # MyBatis Mapper 接口
│   └── service                # 业务层
├── src/main/resources
│   ├── mapper                 # MyBatis XML
│   └── application.properties # 项目配置
├── frontend                   # Vue3 前端项目
└── docs/images                # 项目截图
```

## 页面截图

> 截图还未添加。建议后续补充以下 3 到 5 张图片，放到 `docs/images` 目录。

```text
docs/images/task-list.png      # 任务列表页
docs/images/task-create.png    # 新增任务
docs/images/task-detail.png    # 任务详情
docs/images/api-test.png       # Apifox 接口测试
docs/images/redis-cache.png    # Redis 缓存命中测试，可选
```

添加截图后，可以取消下面几行的注释式占位，改成真实图片展示：

```md
![任务列表](docs/images/task-list.png)
![新增任务](docs/images/task-create.png)
![任务详情](docs/images/task-detail.png)
```

## 启动方式

### 1. 启动后端

启动前需要准备：

- MySQL
- Redis
- Java 17
- Maven Wrapper，项目已包含 `mvnw.cmd`

修改 `src/main/resources/application.properties` 中的数据库配置：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/你的数据库名?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=你的数据库密码

spring.data.redis.host=localhost
spring.data.redis.port=6379
```

启动 Redis 后，在项目根目录运行：

```powershell
.\mvnw.cmd spring-boot:run
```

后端默认地址：

```text
http://localhost:8080
```

### 2. 启动前端

进入前端目录：

```powershell
cd frontend
npm install
npm run dev
```

前端默认地址：

```text
http://localhost:5173
```

## 数据表说明

核心表：`task_item`

| 字段 | 说明 |
|---|---|
| id | 任务 ID |
| title | 任务标题 |
| describtion | 任务描述 |
| state | 任务状态，0 表示未完成，1 表示已完成 |
| priority | 优先级，1 低，2 中，3 高 |
| deadline | 截止时间 |
| create_time | 创建时间 |
| update_time | 更新时间 |

> 说明：当前项目中描述字段使用的是 `describtion`，需要保证数据库字段、Java 实体、DTO、Mapper XML 和前端字段保持一致。

## 统一返回格式

后端接口统一返回：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

错误示例：

```json
{
  "code": 500,
  "message": "任务不存在",
  "data": null
}
```

前端通过 `res.data.data` 获取真实业务数据：

```js
const res = await getTaskPage(params)
taskList.value = res.data.data.list
total.value = res.data.data.total
```

## 接口文档

### 新增任务

```text
POST /tasks
```

请求体：

```json
{
  "title": "学习 MyBatis",
  "describtion": "完成 Mapper XML 和动态 SQL",
  "state": 0,
  "priority": 2,
  "deadline": "2026-06-20T18:00:00"
}
```

### 分页查询

```text
GET /tasks?pageNum=1&pageSize=5&keyword=Vue&state=0&priority=2
```

参数说明：

| 参数 | 是否必填 | 说明 |
|---|---|---|
| pageNum | 否 | 当前页，默认 1 |
| pageSize | 否 | 每页条数，默认 5 |
| keyword | 否 | 关键词，匹配标题或描述 |
| state | 否 | 状态，0 未完成，1 已完成 |
| priority | 否 | 优先级，1 低，2 中，3 高 |

响应示例：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 12,
    "list": []
  }
}
```

### 查看详情

```text
GET /tasks/{id}
```

说明：该接口接入 Redis 缓存。第一次查询 Redis 未命中时会查询 MySQL，并将结果写入 Redis；后续查询同一任务优先从 Redis 返回。

### 编辑任务

```text
PUT /tasks/{id}
```

请求体：

```json
{
  "title": "学习 Redis",
  "describtion": "为任务详情接口增加 Redis 缓存",
  "state": 0,
  "priority": 3,
  "deadline": "2026-06-22T18:00:00"
}
```

### 删除任务

```text
DELETE /tasks/{id}
```

说明：删除任务后会清理对应 Redis 详情缓存。

### 标记完成

```text
PUT /tasks/{id}/done
```

说明：将任务状态更新为已完成，并清理对应 Redis 详情缓存。

## Redis 缓存设计

任务详情接口使用 Redis 缓存：

- 缓存 key：`task:detail:{id}`
- 缓存 value：`TaskItem` 序列化后的 JSON 字符串
- 缓存过期时间：10 分钟

读取流程：

```text
GET /tasks/{id}
-> 查询 Redis
-> 命中则直接返回
-> 未命中则查询 MySQL
-> 查询成功后写入 Redis
-> 返回任务详情
```

更新流程：

```text
编辑任务 / 删除任务 / 标记完成
-> 先更新 MySQL
-> 再删除 task:detail:{id} 缓存
```

这样可以避免任务详情被修改后，前端仍然读到 Redis 中的旧数据。

## 前端请求封装

前端将请求拆成两层：

```text
src/api/request.js  # 统一配置 baseURL 和 timeout
src/api/task.js     # 统一封装任务相关接口
```

调用示例：

```js
import { getTaskPage, createTaskApi } from './api/task'

const res = await getTaskPage({
  pageNum: 1,
  pageSize: 5,
  keyword: '',
  state: '',
  priority: ''
})
```

这样页面组件只关心业务动作，不直接散落大量接口地址。

## 后续优化方向

- 使用 Bean Validation 完善后端参数校验
- 使用统一业务异常类替代直接抛出 `RuntimeException`
- 将前端页面拆分为搜索区、表格、表单、分页等组件
- 增加登录认证和用户维度的数据隔离
- 补充单元测试和接口测试用例
