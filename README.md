# 🧠 MindCare 心理健康AI助手

> 基于 Spring Boot + Vue 3 全栈开发的 AI 心理健康咨询平台

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.0-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3.4-4FC08D)
![Java](https://img.shields.io/badge/Java-17-orange)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![License](https://img.shields.io/badge/License-MIT-green)

---

## 📋 项目简介

**MindCare** 是一个结合 AI 大模型与心理咨询专业知识的全栈平台，为用户提供即时、便捷、可及的心理健康支持服务。平台融合 AI 即时对话、专业心理测评、情绪跟踪、放松训练等多种工具，帮助用户更好地了解和维护自身的心理健康。

### 核心亮点

- 🤖 **AI 心理咨询** — 对接 DeepSeek 大模型，专业心理咨询师角色设定，SSE 流式对话
- 🔍 **情绪感知** — AI 对话中实时分析用户情绪，生成情绪报告与趋势图表
- 🚨 **危机干预** — 自动检测自杀/自伤倾向关键词，触发预警通知管理员
- 📊 **情绪可视化** — ECharts 驱动的数据看板，情绪变化一目了然
- 🧘 **放松训练** — 交互式呼吸法、正念冥想、渐进式肌肉放松引导
- 📝 **心理测评** — 内置 SDS 抑郁量表、SAS 焦虑量表，自动计分解读

---

## 🏗 技术栈

### 后端

| 技术 | 用途 |
|------|------|
| **Java 17** | 开发语言 |
| **Spring Boot 3.3** | Web 框架 |
| **Spring Security + JWT** | 安全认证与鉴权 |
| **MyBatis Plus 3.5** | ORM 持久层 |
| **MySQL 8.0** | 关系数据库 |
| **Spring Data Redis** | 缓存中间件 |
| **Spring AI** | AI 大模型接入（DeepSeek） |
| **Spring AOP** | 日志与异常处理 |
| **Hutool** | Java 工具库 |

### 前端

| 技术 | 用途 |
|------|------|
| **Vue 3 (Composition API)** | 前端框架 |
| **Vite 5** | 构建工具 |
| **Vue Router 4** | 路由管理 |
| **Pinia** | 状态管理 |
| **Element Plus** | UI 组件库 |
| **ECharts + Vue-ECharts** | 数据可视化 |
| **wangEditor** | 富文本编辑器 |
| **SCSS** | 样式预处理 |
| **Axios** | HTTP 请求 |

---

## ✨ 功能模块

### 🔐 用户系统
- 注册 / 登录（JWT Token 鉴权）
- 个人信息编辑
- 角色权限（用户、咨询师、管理员）
- 隐私协议确认

### 💬 AI 咨询
- SSE 流式对话
- 多会话管理（创建/切换/历史）
- 心理咨询师角色设定
- 对话上下文记忆（Redis 缓存）
- AI 情绪标签识别
- 危机关键词自动检测

### 📝 心情日记
- 富文本编辑（wangEditor）
- 心情标签 + 评分（1-10）
- 日历视图心情分布
- 7 天心情趋势

### 📋 心理测评
- SDS 抑郁自评量表
- SAS 焦虑自评量表
- 自动计分 + 等级判定
- 专业解读建议
- 历史记录对比

### 🧘 放松训练
- 4-7-8 呼吸法练习
- 正念身体扫描
- 渐进式肌肉放松
- 步骤引导 + 倒计时动画
- 练习前后心情对比

### 📊 数据看板
- 对话/日记/测评统计
- 情绪分布饼图
- 心情变化趋势
- 每周情绪报告

### 📖 心理知识库
- 文章分类浏览
- 按分类筛选（心理知识/自助技巧/案例分析）
- 阅读量统计

### 🛡 管理后台（管理员）
- 危机预警处理中心
- 用户管理（禁用/启用）
- 咨询师审核（通过/拒绝）
- 文章 CRUD 管理
- 系统通知广播

### 🔔 通知系统
- 站内通知
- 未读红点实时提示
- 分类通知（危机/系统/预约）
- 全部已读功能

---

## 🚀 快速开始

### 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Redis 7+（或 Memurai，Windows 推荐）
- Maven 3.8+

### 1. 克隆项目

```bash
git clone https://github.com/yourusername/mindcare.git
cd mindcare
```

### 2. 数据库初始化

```sql
-- 执行建表脚本
source sql/init.sql;
source sql/v2_migration.sql;
```

### 3. 配置后端

修改 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mindcare
    username: root
    password: your_password
  
  ai:
    openai:
      api-key: your_deepseek_api_key  # 替换为你的 DeepSeek API Key
```

### 4. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端启动于 `http://localhost:8080`

### 5. 启动前端

```bash
cd frontend
npm install --registry=https://registry.npmmirror.com
npm run dev
```

前端启动于 `http://localhost:3000`

### 6. 访问系统

打开浏览器访问 `http://localhost:3000`

**默认管理员账号：** admin / admin123

---

## 📁 项目结构

```
mindcare/
├── backend/                          # 后端 Spring Boot
│   ├── src/main/java/com/mindcare/
│   │   ├── MindcareApplication.java  # 启动入口
│   │   ├── common/                   # 统一响应、状态码、异常
│   │   ├── config/                   # 配置类（MyBatis/Redis/Security/CORS）
│   │   ├── security/                 # JWT 认证 + Spring Security
│   │   ├── entity/                   # 数据实体（16个）
│   │   ├── mapper/                   # MyBatis Mapper（16个）
│   │   ├── service/                  # 服务接口
│   │   ├── service/impl/             # 服务实现
│   │   ├── controller/               # REST API 控制器（12个）
│   │   └── aop/                      # AOP 日志 + 全局异常处理
│   ├── src/main/resources/
│   │   └── application.yml           # 应用配置
│   └── pom.xml
├── frontend/                         # 前端 Vue 3
│   ├── src/
│   │   ├── api/                      # Axios 封装 + API 接口
│   │   ├── router/                   # 路由配置 + 路由守卫
│   │   ├── stores/                   # Pinia 状态管理
│   │   ├── views/                    # 页面组件
│   │   │   ├── auth/                 # 登录/注册/个人中心
│   │   │   ├── chat/                 # AI 对话
│   │   │   ├── dashboard/            # 首页看板
│   │   │   ├── diary/                # 心情日记
│   │   │   ├── assessment/           # 心理测评 + 知识库
│   │   │   ├── relaxation/           # 放松训练
│   │   │   ├── notification/         # 消息通知
│   │   │   └── admin/                # 管理后台
│   │   ├── layouts/                  # 主布局
│   │   └── styles/                   # 全局样式
│   ├── package.json
│   └── vite.config.js
└── sql/
    ├── init.sql                      # 数据库初始建表
    └── v2_migration.sql              # v2.0 新增功能迁移
```

---

## 🧪 API 概览

| 模块 | 端点 | 说明 |
|------|------|------|
| **认证** | `POST /api/auth/login` | 用户登录 |
| | `POST /api/auth/register` | 用户注册 |
| **用户** | `GET /api/user/profile` | 获取用户信息 |
| **对话** | `GET /api/chat/sessions/{id}/stream` | SSE 流式 AI 对话 |
| | `GET /api/chat/sessions` | 获取会话列表 |
| **日记** | `POST /api/diary/create` | 创建心情日记 |
| | `GET /api/diary/list` | 日记列表 |
| **测评** | `POST /api/assessment/submit` | 提交测评答案 |
| | `GET /api/assessment/list` | 获取量表列表 |
| **文章** | `GET /api/article/list` | 文章列表 |
| **放松** | `GET /api/relaxation/list` | 放松训练列表 |
| | `POST /api/relaxation/start` | 开始练习 |
| **通知** | `GET /api/notification/list` | 通知列表 |
| **管理** | `GET /api/admin/stats` | 管理统计 |
| | `GET /api/admin/crisis-alerts` | 危机预警列表 |
| | `PUT /api/admin/users/{id}/status` | 用户状态管理 |
| **健康** | `GET /api/public/health` | 健康检查 |

---

## 📄 开源协议

本项目基于 MIT 协议开源。

## 👥 贡献

欢迎提交 Issue 和 Pull Request 来帮助改进项目。
