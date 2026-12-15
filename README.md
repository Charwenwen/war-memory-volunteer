# 抗战记忆与和平志愿者平台

基于 **Vue 3 + Spring Boot 3 + MySQL 8** 的历史教育与众包协作网站。首页围绕“抗战历程”和“志愿者活动”展开，重点讲述南京大屠杀、九一八事变、一·二八事变、一二·九运动、日本投降等重大历史事件，并提供站内史料视频播放器、志愿者报名、活动图片与评语审核、管理员活动审批等完整流程。

## 功能

- **首页**：抗战历程总览、跑马灯历史简介、志愿活动、南京大屠杀专题入口、站内播放器、日本投降专题入口。
- **抗战历程页**：13 个详细历史节点，包含事件经过、关键人物、核心史实、历史意义与延伸来源。
- **南京大屠杀专题**：事件经过、六周时间线、张纯如/拉贝/马吉/魏特琳/程瑞芳/贝德士等人贡献、档案证据、纪念图像与站内视频。
- **抗战胜利专题**：重点介绍 1945.08.15 日本宣布无条件投降、09.02 签署投降书、09.09 中国战区南京受降。
- **站内播放器**：网站内部直接播放本地 WebM 史料影像，不跳转外部视频站。
- **开场动画**：首次进入显示精美开场动画；完成后在当前浏览器不再自动显示，可在页头手动重播。
- **角色与审核**
  - 游客：浏览历史专题、公开活动与已审核展示的图片/评语。
  - 志愿者：注册、报名参加已发布活动、查看报名状态；报名通过且活动进行中时可上传图片与评语，等待组织者审核。
  - 组织者：注册、提交志愿活动申请；管理员通过后，可审核志愿者报名与活动图片/评语。
  - 管理员：使用 `admin / 123` 登录，审核组织者提交的活动申请，通过后活动才会公开。

## 账号

| 角色 | 用户名 | 密码 | 说明 |
|---|---|---|---|
| 管理员 | `admin` | `123` | 审核组织者提交的活动申请 |
| 演示组织者 | `organizer_demo` | `123456` | 内置活动、报名与内容审核示例 |
| 演示志愿者 | `volunteer_demo` | `123456` | 已通过“和平记忆·史料整理志愿计划”报名 |

志愿者与组织者可自行在 `/register` 注册；管理员账号不开放自助注册。

## 技术架构

- `frontend/`：Vue 3 + Vue Router + Vite，纯自定义视觉系统，无重型 UI 框架。
- `backend/`：Spring Boot 3.4.5、Spring Security、Spring JDBC、MySQL Connector/J。
- `database/`：数据库初始化 SQL。
- `tools/`：阿里云 Maven 镜像配置；首次构建会自动下载 Maven 3.9.9。
- `scripts/init-mysql.ps1`：在 `127.0.0.1:3307` 启动项目专属 MySQL 8 实例，数据目录位于 `%LOCALAPPDATA%\MemorySite\mysql`，不会修改你现有的 3306 端口 MySQL。
- `legacy/`：早期单文件静态原型，正式站点不依赖它。

## 启动

在项目根目录运行：

```powershell
.\start.ps1
```

脚本会：

1. 检查并启动项目专属 MySQL（3307 端口）；
2. 未构建或未加 `-SkipBuild` 时自动构建 Vue 与 Spring Boot；
3. 启动后端并等待健康检查；
4. 输出访问地址：`http://127.0.0.1:8088/`。

如果已经构建过，可跳过构建快速启动：

```powershell
.\start.ps1 -SkipBuild
```

单独构建：

```powershell
.\build.ps1
```

停止后端：

```powershell
.\stop.ps1
```

## 开发模式

1. 初始化 MySQL：`powershell -ExecutionPolicy Bypass -File .\scripts\init-mysql.ps1`
2. 启动后端（8088）：在 `backend/` 下运行 `..\tools\apache-maven-3.9.9\bin\mvn.cmd -s ..\tools\maven-settings.xml spring-boot:run`
3. 启动前端（5173）：在 `frontend/` 下运行 `npm run dev`
4. 打开 `http://127.0.0.1:5173/`，Vite 会把 `/api` 与 `/uploads` 代理到 8088。

## 上传与审核规则

- 仅已通过组织者报名的志愿者，且仅当时间处于活动开始/结束之间时，才能上传活动记录。
- 单张图片不超过 8MB，支持 JPG、PNG、WebP。
- 图片与评语提交后状态为 `PENDING_ORGANIZER`，不会立即公开。
- 组织者审核通过后，内容才会出现在公开活动详情页。
- 组织者提交的活动状态为 `PENDING_ADMIN`，管理员 `admin / 123` 通过后才公开展示并允许报名。

## 主要接口

- `POST /api/auth/register`、`POST /api/auth/login`、`GET /api/auth/me`
- `GET /api/activities`、`GET /api/activities/{id}`
- `POST /api/volunteer/activities/{id}/apply`
- `POST /api/volunteer/activities/{id}/submissions`（multipart：`image`、`comment`）
- `GET /api/organizer/activities`、`POST /api/organizer/activities`
- `PATCH /api/organizer/applications/{id}`、`PATCH /api/organizer/submissions/{id}`
- `GET /api/admin/activities`、`PATCH /api/admin/activities/{id}`、`GET /api/admin/users`

## 史料与影像

- 国家档案局：《南京大屠杀档案选萃专题》
- UNESCO Memory of the World：Documents of Nanjing Massacre
- 远东国际军事法庭判决书第八章
- Yale Divinity School Library：Nanking Massacre Project
- Hachette Book Group：Iris Chang, *The Rape of Nanking*
- 站内影像：Open Education Center，CC BY 3.0，来源为 Wikimedia Commons

历史内容用于教育、纪念与志愿行动展示；图片、档案与影像版权归原机构与作者所有，详情见各专题页链接说明。
