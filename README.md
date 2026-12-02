# 聊天网站（ChatWeb）

一个前后端分离的课程级聊天网站，支持登录注册、个人资料、好友/群聊/消息、音乐播放与分享四大模块。

## 一、功能清单

| 模块 | 功能 |
|---|---|
| 登录模块 | 注册（自动生成十位数字账号）、登录、未登录拦截 |
| 个人信息模块 | 查看自己/他人资料（昵称、账号、头像、个人介绍、性别）、编辑资料、上传头像 |
| 聊天模块 | 加好友、一对一私聊、群聊（建群/邀请/退群）、好友名片推荐、消息轮询 |
| 音乐播放模块 | 上传音乐、播放、歌单管理（增删改名）、歌曲移除/移动/复制、聊天中分享音乐、好友保存到歌单 |

## 二、技术栈

- **后端**：JDK 8 + Spring Boot 2.7.18 + MyBatis-Plus 3.5.3.1 + MySQL 8 + JWT(jjwt) + BCrypt
- **前端**：Vue 3 + Vite 5 + Element Plus + Pinia + Vue Router + Axios

> 更详细的技术栈讲解（本质、定义、为什么选、结合代码、SQL 注入等要点）见 [技术栈说明文档](./技术栈说明文档.md)。

## 三、环境要求

| 工具 | 版本 | 说明 |
|---|---|---|
| JDK | 8 | 必须 1.8 |
| Maven | 3.6+ | 后端构建 |
| MySQL | 8.0 | 数据库 |
| Node.js | 18+ | 前端运行（本项目开发环境为 v26） |
| IDE | IntelliJ IDEA / VS Code | IDEA 需装 Lombok 插件并开启 Annotation Processing |

## 四、目录结构

```
chatweb/
├─ chatweb-server/        # 后端（Spring Boot，Maven）
│  ├─ pom.xml
│  └─ src/main/
│     ├─ java/com/example/chat/
│     │  ├─ ChatWebApplication.java   # 启动类
│     │  ├─ common/       # Result、异常、错误码
│     │  ├─ config/       # WebMvc、MyBatis-Plus、Bean 配置
│     │  ├─ interceptor/  # JWT 登录拦截器
│     │  ├─ util/         # JwtUtil、UserContext、FileUtil
│     │  ├─ entity/       # 数据库实体
│     │  ├─ mapper/       # MyBatis-Plus Mapper
│     │  ├─ dto/          # 入参对象
│     │  ├─ vo/           # 出参对象
│     │  ├─ service/ + impl/   # 业务层
│     │  └─ controller/   # 接口层
│     └─ resources/
│        ├─ application.yml      # 配置文件（改数据库密码在这里）
│        └─ mapper/              # 自定义 SQL（本项目用 Service 层拼装，暂无 XML）
├─ chatweb-web/           # 前端（Vue 3，Vite）
│  ├─ package.json  vite.config.js  index.html
│  └─ src/
│     ├─ main.js  App.vue
│     ├─ router/     # 路由 + 登录守卫
│     ├─ api/        # axios 封装 + 各模块接口
│     ├─ stores/     # Pinia 状态（user/chat/player）
│     ├─ layout/     # MainLayout 主布局
│     ├─ views/      # Login/Chat/Contacts/Music/Profile
│     ├─ components/ # PlayerBar/MessageItem
│     └─ styles/
├─ sql/schema.sql         # 建库建表脚本
├─ uploads/               # 上传文件目录（运行时自动创建 avatar/、music/）
├─ 技术栈说明文档.md        # 技术栈深度讲解
└─ README.md
```

## 五、快速启动

### 1. 初始化数据库

用 Navicat / MySQL Workbench / 命令行执行 `sql/schema.sql`：

```bash
mysql -uroot -p < sql/schema.sql
```

它会自动创建数据库 `chat_web` 和 10 张表。**不预置任何账号**，请注册 3 个账号用于演示。

### 2. 配置后端

打开 `chatweb-server/src/main/resources/application.yml`，把 `spring.datasource.password` 改成你本机 MySQL 的 root 密码：

```yaml
spring:
  datasource:
    username: root
    password: 123456   # 改成你的密码
```

### 3. 启动后端

在 IDEA 里打开 `chatweb-server`，运行 `ChatWebApplication` 的 main 方法；或用命令行：

```bash
cd chatweb-server
mvn spring-boot:run
```

后端启动后监听 `http://localhost:8080`。

### 4. 启动前端

```bash
cd chatweb-web
npm install
npm run dev
```

浏览器打开 `http://localhost:5173` 即可。

## 六、前后端如何衔接（重要）

- 后端只提供 `/api/**` JSON 接口和 `/uploads/**` 静态文件，端口 8080。
- 前端 dev server 端口 5173，`vite.config.js` 里配置了代理：访问 `/api`、`/uploads` 的请求自动转发到 8080。
- 因为走了代理，前端所有请求用**相对路径**，**不需要配 CORS**，也不写死 `http://localhost:8080`。
- 登录态：登录拿 token → 存 `localStorage` → axios 拦截器自动加 `Authorization: Bearer xxx` → 后端拦截器解析出 userId。

## 七、演示流程（验收主线）

1. 打开 `http://localhost:5173`，注册 A（记住弹窗里的账号）→ 退出 → 再注册 B、C。
2. A 登录 → 通讯录 → 搜索 B 的账号 → 加好友。
3. B 登录 → 通讯录「新的朋友」红点 → 同意。
4. A 的会话列表出现 B → 发"在吗"，B 端 2 秒内收到并回复。
5. A → 通讯录 → 群聊 → 新建群「三人行」→ 选 B、C → 群里发消息，B/C 都能收到。
6. A 在私聊窗口 → 工具栏「推荐好友」→ 选 C → 发名片；B 点名片 → 加好友。
7. A → 音乐 → 上传 1 首 mp3 → 新建歌单「我的最爱」→ 复制歌曲进去 → 播放。
8. A 在聊天窗口「分享音乐」发给 B → B 点卡片播放 → 「保存到歌单」→ 选「我的音乐」→ 去音乐页确认。
9. 刷新页面：登录态、聊天记录、歌单全部保留。

## 八、轮询说明（答辩要点）

本项目采用**轮询（Polling）**接收消息：前端每 2 秒调用一次 `/api/messages/poll`，后端一次性返回「新消息 + 会话列表 + 待处理好友申请数」。

- **优点**：实现简单、无需长连接、断网恢复后自动继续、可控。
- **缺点**：实时性受轮询间隔限制（最多延迟 2 秒）；空闲时也会产生无效请求。
- **改进方向**：WebSocket / SSE（本项目按题目要求采用轮询）。

未读数计算：`t_chat_read` 表记录每个会话的已读游标 `last_read_id`，未读 = 该会话中 `id > last_read_id` 且非本人发送的消息条数。

## 九、常见问题（FAQ）

1. **端口被占用**：8080 或 5173 被占用，改 `application.yml` 的 `server.port` 或 `vite.config.js` 的 `port`。
2. **MySQL 时区报错**：确保连接串有 `serverTimezone=Asia/Shanghai`（已配置）。
3. **上传后图片/音乐 404**：确认后端启动目录下有 `uploads/` 目录，且 `app.upload-dir` 配置正确；确认前端代理 `/uploads` 已生效。
4. **Node 版本过低**：需要 Node 18+，`node -v` 查看版本。
5. **Lombok 报错（找不到 getter/setter）**：IDEA 安装 Lombok 插件，并在 Settings → Build → Compiler → Annotation Processors 勾选 Enable annotation processing。
6. **中文乱码**：确认数据库字符集为 utf8mb4，连接串有 `characterEncoding=utf8`（已配置）。
7. **注册的账号忘了**：账号在注册成功弹窗里显示，也可在「我的」页面查看。

## 十、部署（可选，不强制）

把前端 `npm run build` 生成的 `dist` 交给 Nginx，并反向代理 `/api` 与 `/uploads` 到后端 8080 即可。本项目课程阶段不需要 Docker。
