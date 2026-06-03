# MyLive 视频分享平台

## 项目简介

MyLive 是一个基于 Spring Boot 3.x 开发的视频分享平台，类似于 Bilibili 的视频社区系统。支持用户上传视频、发布弹幕、评论互动、点赞收藏等功能，同时提供后台管理系统用于内容审核和系统管理。

## 技术架构

### 核心技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.2.5 | 核心框架 |
| Java | 21 | 开发语言 |
| MyBatis | 3.0.3 | ORM 框架 |
| MySQL | 8.0.33 | 关系型数据库 |
| Redis | - | 缓存与消息队列 |
| Elasticsearch | - | 视频搜索引擎 |
| Maven | - | 项目构建工具 |

### 项目模块

```
mylive/
├── mylive-common/          # 公共模块
│   ├── entity/             # 实体类 (PO/DTO/VO/Query)
│   ├── service/            # 业务逻辑层
│   ├── mappers/            # MyBatis Mapper 接口与 XML
│   ├── component/          # 通用组件 (Redis/ES)
│   ├── utils/              # 工具类
│   └── exception/          # 自定义异常
├── mylive-web/             # 前端用户服务 (端口:7071)
│   └── controller/         # Web 接口控制器
└── mylive-admin/           # 后台管理服务 (端口:7070)
    └── controller/         # Admin 接口控制器
```

## 功能特性

### 用户端功能 (mylive-web)

- **用户系统**: 注册、登录、个人信息管理
- **视频管理**: 视频上传、编辑、删除、转码处理
- **视频播放**: 在线播放、弹幕显示、播放历史
- **互动功能**: 
  - 弹幕发送与显示
  - 评论发布与回复
  - 点赞、收藏、投币
  - 关注用户
- **内容发现**: 分类浏览、搜索、推荐视频
- **个人中心**: 
  - 我的视频/收藏/历史
  - 消息通知
  - 视频合集管理

### 管理端功能 (mylive-admin)

- **内容审核**: 视频审核、评论管理、弹幕管理
- **用户管理**: 用户查询、状态管理
- **分类管理**: 视频分类配置
- **系统配置**: 系统参数设置
- **数据统计**: 播放量、用户活跃度统计
- **ES监控**: Elasticsearch 健康检查

## 数据库设计

### 核心数据表

| 表名 | 说明 |
|------|------|
| video_info | 视频信息主表 |
| video_info_file | 视频文件信息 |
| video_info_post | 视频发布信息 |
| video_comment | 视频评论 |
| video_danmu | 视频弹幕 |
| user_action | 用户行为记录(点赞/收藏/投币) |
| user_focus | 用户关注关系 |
| user_message | 用户消息通知 |
| user_video_series | 用户视频合集 |
| category_info | 视频分类 |
| ser_info | 用户信息 |
| statistics_info | 统计数据 |
| video_play_history | 播放历史 |

## 快速开始

### 环境要求

- JDK 21+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+
- Elasticsearch 8.x (可选，用于搜索功能)

### 数据库配置

1. 创建数据库：
```sql
CREATE DATABASE mylive CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 修改配置文件中的数据库连接信息：
- `mylive-web/src/main/resources/application.yml`
- `mylive-admin/src/main/resources/application.yml`

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mylive?allowMultiQueries=true&useUnicode=true&characterEncoding=utf8
    username: root
    password: your_password
```

### 编译运行

```bash
# 1. 克隆项目
git clone <repository-url>
cd mylive

# 2. 编译打包
mvn clean install

# 3. 运行 Web 服务
mvn spring-boot:run -pl mylive-web

# 4. 运行 Admin 服务
mvn spring-boot:run -pl mylive-admin
```

### 访问服务

- 用户端 API: http://localhost:7071
- 管理端 API: http://localhost:7070/admin

## 配置说明

### 文件存储配置

```yaml
project:
  folder: e:/mylive-webser/    # 视频文件存储路径
```

### Redis 配置

```yaml
spring:
  redis:
    host: 127.0.0.1
    port: 6379
    database: 0
```

### Elasticsearch 配置 (仅 web 模块)

```yaml
es:
  host.port: 127.0.0.1:9200
  index.video.name: mylive_video
```

## API 接口概览

### Web 端主要接口

| 接口路径 | 功能 |
|----------|------|
| `/account/*` | 用户账户相关 |
| `/video/*` | 视频相关操作 |
| `/comment/*` | 评论相关操作 |
| `/danmu/*` | 弹幕相关操作 |
| `/ucenter/*` | 个人中心 |
| `/uhome/*` | 用户主页 |
| `/file/*` | 文件上传下载 |

### Admin 端主要接口

| 接口路径 | 功能 |
|----------|------|
| `/account/*` | 管理员登录 |
| `/index/*` | 首页统计 |
| `/video/*` | 视频管理 |
| `/category/*` | 分类管理 |
| `/user/*` | 用户管理 |
| `/interact/*` | 互动管理 |
| `/setting/*` | 系统设置 |
| `/esHealth/*` | ES 健康检查 |

## 开发规范

### 代码结构

- **PO (Persistent Object)**: 数据库实体类
- **DTO (Data Transfer Object)**: 数据传输对象
- **VO (View Object)**: 视图层对象
- **Query**: 查询参数对象

### 命名规范

- 控制器: `XxxController`
- 服务接口: `XxxService`
- 服务实现: `XxxServiceImpl`
- Mapper: `XxxMapper`

## 注意事项

1. **项目文件路径**: 默认配置为 `e:/mylive-webser/`，请根据实际情况修改
2. **数据库密码**: 生产环境请使用强密码并妥善保管
3. **Redis**: 确保 Redis 服务已启动，用于会话管理和缓存
4. **Elasticsearch**: 可选组件，如需搜索功能请配置 ES 服务

## 许可证

本项目仅供学习交流使用。
