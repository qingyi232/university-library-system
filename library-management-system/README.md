# 高校图书馆借阅管理系统

## 项目简介
基于Spring Boot + Vue 3的现代化图书馆管理系统，支持图书管理、借阅管理、用户管理、统计分析等功能。

## 技术栈

### 后端
- Spring Boot 2.7.18
- MyBatis Plus 3.5.5
- MySQL 8.0
- JWT认证
- Spring Security

### 前端
- Vue 3
- Element Plus
- Vite
- Pinia
- Vue Router

## 项目结构
```
library-management-system/
├── backend/                 # 后端项目
│   ├── src/                # 源代码
│   ├── pom.xml            # Maven配置
│   └── mvnw.cmd           # Maven Wrapper
├── frontend/               # 前端项目
│   ├── src/               # 源代码
│   ├── package.json       # NPM配置
│   └── vite.config.js     # Vite配置
├── database/              # 数据库脚本
│   └── init_database.sql  # 数据库初始化脚本
└── docs/                  # 项目文档
```

## 快速开始

### 1. 数据库初始化
```bash
mysql -u root -p < database/init_database.sql
```

### 2. 启动后端
```bash
cd backend
mvnw.cmd spring-boot:run
```
后端服务运行在: http://localhost:8080

### 3. 启动前端
```bash
cd frontend
npm install
npm run dev
```
前端服务运行在: http://localhost:3000

## 默认账户

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 图书管理员 | librarian | admin123 |
| 教师 | teacher01 | admin123 |
| 学生 | student01 | admin123 |

## 主要功能

### 学生端
- 图书检索与浏览
- 在线借阅申请
- 借阅记录查询
- 图书预约
- 个人信息管理

### 管理端
- 图书管理（增删改查）
- 借阅审批
- 用户管理
- 统计分析
- 系统配置

## 开发说明

### 后端开发
- 使用Java 17
- 遵循RESTful API设计规范
- 使用MyBatis Plus简化数据库操作
- JWT Token认证

### 前端开发
- 使用Vue 3 Composition API
- Element Plus UI组件库
- Pinia状态管理
- Vue Router路由管理

## 许可证
MIT License
