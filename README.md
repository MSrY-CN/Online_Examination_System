# 在线考试系统

在线考试系统是一个前后端分离的考试管理平台，面向学校、培训机构或企业内部测评场景。系统支持管理员与学生两类角色，覆盖用户与角色管理、题库维护、试卷管理、考试发布、在线作答、自动评分、成绩查询与统计分析等核心流程。

本仓库包含完整后端 Maven 多模块工程和 Vue 3 前端工程，适合作为在线考试、测评系统或权限管理类项目的开发基础。

## 功能特性

| 模块 | 角色 | 功能说明 |
| --- | --- | --- |
| 认证授权 | 管理员、学生 | 登录、注册、退出、获取当前用户信息、JWT 鉴权、角色权限控制 |
| 用户管理 | 管理员 | 用户分页查询、新增、修改、删除、启用/禁用、角色分配 |
| 角色管理 | 管理员 | 角色列表、新增、修改、删除，支持 `admin`、`student` 等角色标识 |
| 分类管理 | 管理员 | 题目分类树查询、新增、修改、删除 |
| 题库管理 | 管理员 | 题目分页查询、新增、修改、删除、批量删除、Excel 导入、模板下载 |
| 试卷管理 | 管理员 | 试卷列表、详情、新增、编辑、删除、发布、手动组卷、自动组卷 |
| 考试管理 | 管理员 | 考试列表、新增、修改、删除、分配考生 |
| 在线考试 | 学生 | 我的考试列表、考试详情、开始考试、答案保存、提交试卷 |
| 成绩管理 | 管理员、学生 | 学生成绩查询、成绩详情、管理员考试成绩列表、统计数据、分数分布 |

## 技术栈

| 层级 | 技术 |
| --- | --- |
| 后端框架 | Java 17、Spring Boot 3.2.5 |
| 后端工程 | Maven 多模块工程 |
| Web 与安全 | Spring Web、Spring Security、JWT、AOP 权限校验 |
| 数据访问 | MyBatis-Plus、MyBatis XML、MySQL |
| 接口文档 | Knife4j / OpenAPI 3 |
| 文件处理 | Apache POI |
| 前端框架 | Vue 3、Vite |
| 前端生态 | Element Plus、Pinia、Vue Router、Axios、ECharts |
| 构建工具 | Maven、npm、Vite |

## 系统架构

```text
frontend (Vue 3 + Vite)
  |
  | /api
  v
backend/exam-api (Controller、DTO、VO、启动入口)
  |
  v
backend/exam-system (Service、Mapper、Entity、MyBatis XML)
  |
  v
backend/exam-common (通用响应、异常、安全、JWT、配置、工具)
  |
  v
MySQL exam_system
```

后端采用 Maven 父工程管理三个模块：

| 模块 | 说明 |
| --- | --- |
| `backend/exam-api` | Spring Boot 启动入口、Controller、DTO、VO、环境配置、SQL 初始化脚本 |
| `backend/exam-common` | 通用响应、分页、异常、权限注解、安全配置、JWT、枚举和工具类 |
| `backend/exam-system` | 业务实体、Mapper、Service 接口与实现、MyBatis XML |

前端采用 Vite + Vue 3：

| 目录 | 说明 |
| --- | --- |
| `frontend/src/api` | 接口请求封装 |
| `frontend/src/views` | 页面视图，按管理员端、学生端和通用页面组织 |
| `frontend/src/layout` | 管理员布局和学生布局 |
| `frontend/src/router` | 路由配置 |
| `frontend/src/store` | Pinia 状态管理 |
| `frontend/src/utils` | 请求、鉴权、校验、计时等工具 |

## 环境要求

| 环境 | 建议版本 |
| --- | --- |
| JDK | 17 |
| Maven | 3.8+ |
| Node.js | 18+ |
| npm | 9+ |
| MySQL | 8.0+ |

> 命令默认从仓库根目录执行。Windows 环境使用 PowerShell 7，Linux 环境使用 Bash。

## 快速开始

### 1. 初始化数据库

创建数据库：

```sql
CREATE DATABASE exam_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

执行初始化脚本。

Windows PowerShell：

```powershell
Get-Content -Raw -Encoding UTF8 "backend\exam-api\src\main\resources\sql\schema.sql" | mysql -u root -p exam_system
```

Linux Bash：

```bash
mysql -u root -p exam_system < "backend/exam-api/src/main/resources/sql/schema.sql"
```

初始化脚本会创建系统表、基础角色、默认题目分类和默认管理员账号。

### 2. 配置环境变量

后端配置通过环境变量读取数据库账号、数据库密码和 JWT 密钥：

| 变量名 | 说明 | 示例 |
| --- | --- | --- |
| `DB_USERNAME` | MySQL 用户名 | `root` |
| `DB_PASSWORD` | MySQL 密码 | `your_password` |
| `JWT_SECRET` | JWT 签名密钥 | `please_change_me_to_a_long_secret` |

Windows PowerShell：

```powershell
$env:DB_USERNAME = "your_username"
$env:DB_PASSWORD = "your_password"
$env:JWT_SECRET = "please_change_me_to_a_long_secret"
```

Linux Bash：

```bash
export DB_USERNAME="your_username"
export DB_PASSWORD="your_password"
export JWT_SECRET="please_change_me_to_a_long_secret"
```

实际部署前请自行更换默认管理员密码，并使用足够长、不可预测的 JWT 密钥。

### 3. 启动后端

Windows PowerShell：

```powershell
Set-Location backend
mvn spring-boot:run -pl exam-api -am
```

Linux Bash：

```bash
cd backend
mvn spring-boot:run -pl exam-api -am
```

后端默认端口为 `8088`，开发环境配置文件为 `application-dev.yml`，默认连接：

```text
jdbc:mysql://localhost:3306/exam_system?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
```

### 4. 启动前端

Windows PowerShell：

```powershell
Set-Location frontend
npm install
npm run dev
```

Linux Bash：

```bash
cd frontend
npm install
npm run dev
```

前端默认访问地址：

```text
http://localhost:3000
```

Vite 开发服务器会将 `/api` 请求代理到：

```text
http://localhost:8088
```

## 默认账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `123456` |

学生账号可通过注册页面创建。

## 常用命令

### 后端命令

执行目录：`backend`。

Windows PowerShell：

```powershell
Set-Location backend
mvn test
mvn package
mvn spring-boot:run -pl exam-api -am
```

Linux Bash：

```bash
cd backend
mvn test
mvn package
mvn spring-boot:run -pl exam-api -am
```

| 命令 | 说明 |
| --- | --- |
| `mvn test` | 运行后端测试 |
| `mvn package` | 后端完整打包 |
| `mvn spring-boot:run -pl exam-api -am` | 启动后端服务 |

### 前端命令

执行目录：`frontend`。

Windows PowerShell：

```powershell
Set-Location frontend
npm install
npm run dev
npm run build
npm run preview
```

Linux Bash：

```bash
cd frontend
npm install
npm run dev
npm run build
npm run preview
```

| 命令 | 说明 |
| --- | --- |
| `npm install` | 安装前端依赖 |
| `npm run dev` | 启动前端开发服务 |
| `npm run build` | 构建静态资源 |
| `npm run preview` | 本地预览构建结果 |

### 数据库命令

Windows PowerShell：

```powershell
mysql -u root -p -e "CREATE DATABASE exam_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
Get-Content -Raw -Encoding UTF8 "backend\exam-api\src\main\resources\sql\schema.sql" | mysql -u root -p exam_system
```

Linux Bash：

```bash
mysql -u root -p -e "CREATE DATABASE exam_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p exam_system < "backend/exam-api/src/main/resources/sql/schema.sql"
```

## 接口文档

后端集成 Knife4j / OpenAPI 3。启动后端后，可优先访问：

```text
http://localhost:8088/doc.html
```

接口统一以 `/api` 为前缀，返回结构使用项目通用 `Result`：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

认证接口登录成功后返回 Token。前端会在后续请求中通过请求头携带：

```text
Authorization: Bearer <token>
```

## 权限模型

系统采用 JWT 认证与角色权限控制：

| 权限 | 说明 |
| --- | --- |
| `admin` | 管理员权限，可访问后台管理能力 |
| `student` | 学生权限，可访问个人考试、答题和成绩 |
| 登录用户 | 需要有效 Token |
| 数据归属 | 学生只能访问自己的考试记录、答题记录和成绩详情 |

后端通过 Spring Security、JWT 过滤器和 `@RequireRole` 权限注解保护接口。

## 安全说明

- 密码使用 BCrypt 加密存储。
- JWT 密钥通过 `JWT_SECRET` 环境变量配置，不应写入仓库。
- 数据库账号和密码通过 `DB_USERNAME`、`DB_PASSWORD` 环境变量配置。
- 实际部署前必须修改默认管理员密码。
- 不要在 README、源码、日志或前端静态资源中写入真实数据库密码、JWT 密钥或访问 Token。

## 开发规范

- 后端 Controller 负责接收参数、基础校验、调用 Service 和包装返回结果。
- 核心业务逻辑放在 Service/Impl，数据访问通过 Mapper 和 MyBatis XML 完成。
- 通用返回使用 `Result`，分页请求和结果优先使用 `PageRequest`、`PageResult`。
- 业务异常优先使用 `BusinessException` 与 `ErrorCode`。
- 前端 API 请求统一放在 `frontend\src\api`，请求实例复用 `frontend\src\utils\request.js`。
- 路由、权限、状态管理沿用 `frontend\src\router`、`frontend\src\store`、`frontend\src\directives`。
- 考试、答题、交卷、评分等核心流程应重点关注状态流转、幂等性、并发提交和数据归属校验。

## 部署说明

以下为通用部署流程，适用于不同服务器环境。所有敏感配置均使用占位值示例，请在目标环境中通过环境变量或安全配置系统维护。

### 1. 后端打包与运行

Windows PowerShell：

```powershell
$env:DB_USERNAME = "your_username"
$env:DB_PASSWORD = "your_password"
$env:JWT_SECRET = "please_change_me_to_a_long_secret"

Set-Location backend
mvn package
java -jar exam-api\target\exam-api-1.0.0.jar
```

Linux Bash：

```bash
export DB_USERNAME="your_username"
export DB_PASSWORD="your_password"
export JWT_SECRET="please_change_me_to_a_long_secret"

cd backend
mvn package
java -jar exam-api/target/exam-api-1.0.0.jar
```

### 2. 前端构建

如需指定后端 API 地址，可在构建前配置 `VITE_API_BASE_URL`。该值应指向目标环境的接口前缀，例如占位示例 `https://your-domain.example/api`。

Windows PowerShell：

```powershell
$env:VITE_API_BASE_URL = "https://your-domain.example/api"

Set-Location frontend
npm install
npm run build
```

Linux Bash：

```bash
export VITE_API_BASE_URL="https://your-domain.example/api"

cd frontend
npm install
npm run build
```

构建产物目录：

| 环境 | 目录 |
| --- | --- |
| Windows | `frontend\dist` |
| Linux | `frontend/dist` |

### 3. 接口转发

前端静态资源部署后，需要确保浏览器请求的 `/api` 能访问后端服务。可通过以下任一方式配置：

- 构建前设置 `VITE_API_BASE_URL`。
- 在静态资源服务器或网关层将 `/api` 转发到后端服务。

当前仓库未提供 Docker、CI/CD、Kubernetes 或服务器网关配置，部署人员可按自身环境接入。

## 待完善事项

| 项目 | 说明 |
| --- | --- |
| 管理员人工批改页面 | 后端人工批改接口已实现，前端页面和接口封装仍待补充 |
| Dashboard 统计 | 管理员 Dashboard 统计数据仍需进一步接入真实接口 |
| 前端角色守卫 | 可进一步加强路由级角色权限校验 |
| 学生个人中心 | 学生个人资料、密码修改等页面可继续完善 |
| 防作弊能力 | 可扩展切屏检测、摄像头监考、IP 限制、设备指纹等能力 |

## 常见问题

### 数据库连接失败

请检查：

- MySQL 服务是否启动。
- 是否已创建 `exam_system` 数据库。
- 是否已执行 `backend/exam-api/src/main/resources/sql/schema.sql`。
- `DB_USERNAME` 和 `DB_PASSWORD` 是否在当前终端会话中正确配置。

### JWT_SECRET 未配置

后端启动或登录鉴权异常时，检查当前终端是否设置：

Windows PowerShell：

```powershell
$env:JWT_SECRET
```

Linux Bash：

```bash
echo "$JWT_SECRET"
```

如果为空，请重新设置后再启动后端。

### 前端请求接口失败

请检查：

- 后端是否已启动并监听 `8088` 端口。
- 前端是否通过 `npm run dev` 在 `3000` 端口启动。
- `frontend/vite.config.js` 中 `/api` 代理是否指向 `http://localhost:8088`。
- 如果配置了 `VITE_API_BASE_URL`，请确认其值与后端地址一致。

### 端口被占用

如果 `8088` 或 `3000` 被占用，可分别调整：

- 后端：`backend/exam-api/src/main/resources/application.yml` 中的 `server.port`。
- 前端：`frontend/vite.config.js` 中的 `server.port`。
