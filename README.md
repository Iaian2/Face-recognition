# 人脸识别系统 (Face Recognition System)

基于 Spring Boot 微服务 + Vue.js + face-api.js 的人脸识别系统，支持浏览器端实时人脸检测与识别。

## 项目架构

```
face-recognition/
├── facesystem/              # 后端微服务 (Spring Boot)
│   ├── eurake/              # 服务注册中心 (端口 8888)
│   ├── face_corn/           # 人脸识别核心 (端口 8081)
│   ├── face_warehouse/      # 人脸库管理API (端口 8080)
│   └── common/              # 公共工具类
├── face-get/                # 用户端前端 (Vue.js + face-api.js)
│   └── public/models/       # 人脸检测AI模型文件
├── face-web/                # 管理后台前端 (Vue.js + Element UI)
└── face_warehouse.sql       # 数据库初始化脚本
```

## 工作流程

```
浏览器摄像头 → face-api.js 检测人脸 → 提取128维描述符
    → 发送到 face_warehouse (8080) → Feign 转发到 face_corn (8081)
    → Redis 中欧氏距离比对 → 返回匹配结果
```

## 环境要求

| 软件 | 版本 |
|------|------|
| JDK | 1.8+ |
| Maven | 3.x |
| MySQL | 8.0+ |
| Redis | 任意 |
| Node.js | 14+ |

## 快速开始

### 1. 初始化数据库

```sql
CREATE DATABASE face_warehouse DEFAULT CHARACTER SET utf8mb4;
-- 导入 face_warehouse.sql
```

修改 `config` 表中的 OSS 配置。

### 2. 修改后端配置

编辑 `facesystem/face_corn/src/main/resources/application.yml` 和 `facesystem/face_warehouse/src/main/resources/application.yml`：
- 数据库密码

### 4. 启动后端（按顺序）

```powershell
# 终端1 - 注册中心
cd facesystem/eurake
mvn spring-boot:run

# 终端2 - 人脸识别核心
cd facesystem/face_corn
mvn spring-boot:run

# 终端3 - 人脸库管理
cd facesystem/face_warehouse
mvn spring-boot:run
```

### 5. 启动前端

```powershell
# 用户端（人脸识别页面）
cd face-get
npm install
npm run serve

# 管理后台（可选）
cd face-web
npm install
npm run dev
```

### 6. 使用

1. 浏览器打开 `http://localhost:8082`（用户端）
2. 点击"启动摄像头" → 允许摄像头权限
3. 输入姓名 → 点击"注册人脸"
4. 摄像头对准人脸自动识别

管理后台：`http://localhost:9528`，账号 `201600001` 密码 `123456`

## 技术栈

- **后端**: Spring Boot 2.5, Spring Cloud, Eureka, Feign, JPA, Redis
- **人脸识别**: face-api.js (TinyFaceDetector + 128维描述符 + 欧氏距离)
- **前端**: Vue 2, Axios, WebRTC
- **数据库**: MySQL 8.0, Redis

## 作者

3108565030@qq.com
