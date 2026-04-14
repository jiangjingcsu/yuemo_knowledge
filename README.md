# Yuemo Knowledge - 个人知识库系统

一款基于 Spring Boot + Vue 3 构建的个人知识库管理系统，支持知识节点树形结构、Markdown 内容编辑、图片/视频上传、AI 智能问答等功能。

## 项目概述

Yuemo Knowledge 是一款面向个人的知识管理工具，采用树形结构组织知识节点，支持在节点中编写 Markdown 格式的内容，并集成了图片、视频等多媒体文件的上传存储能力，以及基于 AI 的智能问答功能。

## 核心功能亮点

### 1. 知识节点管理
- 树形层级结构，支持多级节点分类
- 支持节点的增删改查操作
- 节点搜索功能，快速定位知识内容
- 节点拖拽排序（规划中）

### 2. 内容编辑
- Markdown 格式内容编写
- 支持在内容中插入图片和视频
- 实时预览渲染效果
- 富文本编辑体验

### 3. 文件上传与存储
- 支持图片上传（最大 20MB）
- 支持视频上传（最大 500MB）
- 基于 MinIO 对象存储服务
- 阿里云 OSS 集成支持（规划中）

### 4. AI 智能助手
- 基于知识库内容的 AI 问答
- 支持多轮对话上下文
- RAG（检索增强生成）架构
- 支持通义千问等大语言模型

### 5. 用户与安全
- JWT 无状态认证
- 密码加密存储（BCrypt）
- 邮箱验证注册流程
- 密码找回功能

## 技术栈说明

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 编程语言 |
| Spring Boot | 3.3.5 | 应用框架 |
| Spring Security | 6.x | 安全框架 |
| MyBatis-Plus | 3.5.5 | ORM 框架 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | - | 缓存数据库 |
| MinIO | - | 对象存储 |
| Milvus | - | 向量数据库（AI） |
| JWT | 0.12.5 | Token 认证 |
| Jasypt | 3.0.5 | 配置加密 |
| SpringDoc | 2.3.0 | API 文档 |
| Hutool | 5.8.26 | 工具库 |
| Spring AI Alibaba | 1.0.0.4 | AI 集成 |

### 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4 | 渐进式框架 |
| Vue Router | 4.3 | 路由管理 |
| Pinia | 2.1 | 状态管理 |
| Ant Design Vue | 4.1 | UI 组件库 |
| Axios | 1.6 | HTTP 客户端 |
| ECharts | 5.5 | 图表库 |
| Markdown-it | 14.1 | Markdown 解析 |
| Vite | 5.1 | 构建工具 |

### 基础设施

| 技术 | 说明 |
|------|------|
| MySQL | 主数据库 |
| Redis | 缓存与 Session 存储 |
| MinIO | 文件对象存储 |
| Milvus | 向量数据库（知识检索） |

## MinIO 图片上传功能说明

### 架构设计

系统采用 MinIO 作为对象存储服务，用于存储用户上传的图片和视频文件。

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Frontend  │────▶│   Backend   │────▶│    MinIO    │
│   (Vue 3)   │     │(Spring Boot)│     │ (S3兼容存储) │
└─────────────┘     └─────────────┘     └─────────────┘
```

### 核心组件

1. **MinioConfig** - MinIO 客户端配置
   - 配置 MinIO 服务器地址、访问密钥、存储桶名称
   - 通过 `@ConfigurationProperties` 绑定 application.yml 中的配置

2. **FileUploadService** - 文件上传服务
   - `uploadImage()` - 图片上传接口
   - `uploadVideo()` - 视频上传接口
   - 自动生成 UUID 文件名，避免冲突
   - 支持文件类型校验

3. **MinioInitListener** - 启动初始化监听器
   - 应用启动时自动检查并创建存储桶
   - 确保存储桶存在后再提供上传服务

### 上传流程

1. 前端通过 API 上传文件到后端
2. 后端接收 MultipartFile 文件流
3. 验证文件类型（image/* 或 video/*）
4. 生成唯一对象名称：`{type}/{uuid}.{ext}`
5. 调用 MinIO Client 上传到指定存储桶
6. 返回预签名 URL 供前端访问

### 配置说明

在 `application-dev.yml` 中配置：

```yaml
minio:
  endpoint: ${MINIO_ENDPOINT:http://192.168.0.111:9000}
  access-key: ${MINIO_ACCESS_KEY:admin}
  secret-key: ${MINIO_SECRET_KEY:jiangjing}
  bucket-name: ${MINIO_BUCKET_NAME:knowledge-images}
```

### 注意事项

- 生产环境请务必修改默认的 access-key 和 secret-key
- 建议配置独立的 MinIO 实例或使用阿里云 OSS
- 文件上传大小限制在 Spring 配置中定义（当前为 500MB）

## 环境配置与安装步骤

### 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Redis
- MinIO
- Milvus（可选，用于 AI 功能）

### 1. 数据库配置

```sql
-- 创建数据库
CREATE DATABASE IF NOT EXISTS knowledge_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
```

执行 SQL 脚本初始化表结构：

```bash
mysql -u root -p knowledge_db < sql/新增_knowledge_db_20260414100000.sql
```

### 2. 后端配置

修改 `backend/src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://your-mysql-host:3306/knowledge_db
    username: your-username
    password: your-password
  data:
    redis:
      host: your-redis-host
      port: 6379
      password: your-redis-password
  ai:
    vectorstore:
      milvus:
        client-host: your-milvus-host

minio:
  endpoint: http://your-minio-host:9000
  access-key: your-minio-access-key
  secret-key: your-minio-secret-key
  bucket-name: knowledge-images

jwt:
  secret: your-jwt-secret-key
```

### 3. 前端配置

修改 `frontend/src/utils/request.js` 中的 baseURL：

```javascript
const service = axios.create({
  baseURL: 'http://localhost:8090',
  timeout: 30000
})
```

### 4. 构建与运行

**后端启动：**

```bash
cd backend
mvn clean package -DskipTests
java -jar target/knowledge-1.0.0.jar --spring.profiles.active=dev
```

**前端启动：**

```bash
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5566` 即可使用系统。

## 使用指南和基本操作流程

### 用户注册与登录

1. 访问系统首页，自动跳转到登录页面
2. 点击"注册"创建新账户
3. 输入用户名、邮箱、密码
4. 登录成功后进入知识库主界面

### 知识节点操作

1. **创建根节点**：点击右上角"新增大纲"按钮
2. **创建子节点**：在节点右侧操作栏点击"+"图标
3. **编辑节点**：点击节点右侧的编辑图标
4. **删除节点**：点击删除图标，确认后删除
5. **查看详情**：点击节点名称查看节点内容

### 内容编辑

1. 选择要编辑的节点
2. 点击"编辑"按钮进入编辑模式
3. 支持以下操作：
   - 直接输入 Markdown 文本
   - 点击"上传图片"插入图片
   - 点击"上传视频"插入视频
4. 编辑完成后点击"保存"

### AI 问答

1. 点击右上角"AI 对话"按钮
2. 在对话框中输入问题
3. AI 将基于知识库内容回答
4. 支持多轮对话

## 项目目录结构

```
yuemo_knowledge/
├── backend/                      # 后端项目
│   ├── src/main/java/com/yuemo/knowledge/
│   │   ├── config/               # 配置类
│   │   │   ├── MinioConfig.java      # MinIO 配置
│   │   │   ├── SecurityConfig.java   # 安全配置
│   │   │   ├── CorsProperties.java   # CORS 配置
│   │   │   └── MybatisPlusConfig.java # MyBatis-Plus 配置
│   │   ├── constant/             # 常量定义
│   │   │   ├── ApiConstants.java     # API 路径常量
│   │   │   └── ResultCode.java       # 结果码常量
│   │   ├── controller/           # 控制器层
│   │   │   ├── UserController.java       # 用户接口
│   │   │   ├── KnowledgeNodeController.java # 知识节点接口
│   │   │   └── NodeContentController.java  # 内容接口
│   │   ├── dto/                  # 数据传输对象
│   │   │   ├── LoginRequest.java
│   │   │   ├── RegisterRequest.java
│   │   │   ├── NodeRequest.java
│   │   │   └── ContentRequest.java
│   │   ├── entity/               # 实体类
│   │   │   ├── User.java
│   │   │   ├── KnowledgeNode.java
│   │   │   └── NodeContent.java
│   │   ├── exception/             # 异常处理
│   │   │   ├── BaseException.java
│   │   │   ├── BusinessException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   ├── mapper/                # MyBatis Mapper 接口
│   │   │   ├── UserMapper.java
│   │   │   ├── KnowledgeNodeMapper.java
│   │   │   └── NodeContentMapper.java
│   │   ├── service/               # 服务层接口
│   │   │   ├── UserService.java
│   │   │   ├── KnowledgeNodeService.java
│   │   │   ├── NodeContentService.java
│   │   │   └── FileUploadService.java  # 文件上传服务
│   │   ├── service/impl/          # 服务层实现
│   │   ├── listener/               # 监听器
│   │   │   └── MinioInitListener.java  # MinIO 初始化
│   │   ├── util/                   # 工具类
│   │   ├── vo/                     # 视图对象
│   │   └── filter/                 # 过滤器
│   │       └── JwtAuthenticationFilter.java
│   └── src/main/resources/
│       ├── application.yml         # 主配置文件
│       ├── application-dev.yml     # 开发环境配置
│       ├── application-prod.yml    # 生产环境配置
│       └── mapper/                 # MyBatis XML 映射文件
│
├── frontend/                      # 前端项目
│   ├── src/
│   │   ├── api/                   # API 接口调用
│   │   ├── router/                # 路由配置
│   │   ├── stores/                 # Pinia 状态管理
│   │   ├── utils/                  # 工具函数
│   │   ├── views/                  # 页面组件
│   │   │   ├── Home.vue            # 知识库主页
│   │   │   ├── Login.vue           # 登录页
│   │   │   ├── Register.vue        # 注册页
│   │   │   ├── ResetPassword.vue   # 密码重置
│   │   │   └── ChangePassword.vue  # 修改密码
│   │   ├── styles/                # 全局样式
│   │   ├── App.vue                # 根组件
│   │   └── main.js                # 入口文件
│   ├── package.json
│   ├── vite.config.js
│   └── index.html
│
├── sql/                          # SQL 脚本
│   └── 新增_knowledge_db_20260414100000.sql
│
└── README.md                     # 项目文档
```

## 可能的扩展方向与未来规划

### 功能扩展

1. **知识分享**
   - 支持将知识节点分享为公开链接
   - 支持导出为 PDF、Word 等格式

2. **协作功能**
   - 支持多用户协作编辑
   - 评论和讨论功能

3. **标签系统**
   - 为知识节点添加标签
   - 基于标签的分类和筛选

4. **智能推荐**
   - 基于用户行为的知识推荐
   - 相似内容推荐

### 技术升级

1. **微服务架构**
   - 将系统拆分为多个微服务
   - 引入服务注册与发现

2. **容器化部署**
   - Docker 镜像构建
   - Kubernetes 部署支持

3. **性能优化**
   - 引入 Redis 缓存热点数据
   - 数据库读写分离

4. **监控与日志**
   - 引入 SkyWalking 链路追踪
   - ELK 日志收集与分析

### AI 增强

1. **多模型支持**
   - 支持 OpenAI、Claude 等模型
   - 模型对比和选择

2. **知识图谱**
   - 自动构建知识图谱
   - 实体关系可视化

3. **自动摘要**
   - 自动生成知识摘要
   - 关键词提取

## 许可证

本项目仅供个人学习使用，未经授权禁止用于商业用途。

## 联系方式

如有问题或建议，请通过项目仓库提交 Issue。
