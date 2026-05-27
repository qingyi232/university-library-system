# 高校图书馆管理系统 - API文档

## 📋 API概述

本文档描述了高校图书馆管理系统的RESTful API接口，包括用户管理、图书管理、借阅管理、统计分析和系统管理等模块的所有API端点。

### API基础信息
- **Base URL**: `http://your-domain.com/api`
- **API版本**: v1.0
- **认证方式**: JWT Bearer Token
- **数据格式**: JSON
- **字符编码**: UTF-8

### 通用响应格式
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": "2025-01-21T10:30:00"
}
```

### HTTP状态码
- `200` - 请求成功
- `201` - 创建成功
- `400` - 请求参数错误
- `401` - 未授权访问
- `403` - 权限不足
- `404` - 资源不存在
- `500` - 服务器内部错误

---

## 🔐 认证授权

### 1. 用户注册
**POST** `/auth/register`

**请求体**:
```json
{
  "username": "student001",
  "password": "Password123",
  "realName": "张三",
  "email": "zhangsan@example.com",
  "phone": "13800138000",
  "role": "STUDENT"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "注册成功",
  "data": null
}
```

### 2. 用户登录
**POST** `/auth/login`

**请求体**:
```json
{
  "username": "student001",
  "password": "Password123"
}
```

**响应**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "user": {
      "id": 1,
      "username": "student001",
      "realName": "张三",
      "email": "zhangsan@example.com",
      "role": "STUDENT",
      "status": "ACTIVE"
    }
  }
}
```

### 3. 刷新Token
**POST** `/auth/refresh`

**Header**: `Authorization: Bearer {token}`

**响应**:
```json
{
  "code": 200,
  "message": "Token刷新成功",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9..."
  }
}
```

### 4. 退出登录
**POST** `/auth/logout`

**Header**: `Authorization: Bearer {token}`

**响应**:
```json
{
  "code": 200,
  "message": "退出成功"
}
```

---

## 👤 用户管理

### 1. 获取用户信息
**GET** `/users/info`

**Header**: `Authorization: Bearer {token}`

**响应**:
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "username": "student001",
    "realName": "张三",
    "email": "zhangsan@example.com",
    "phone": "13800138000",
    "role": "STUDENT",
    "status": "ACTIVE",
    "createdTime": "2025-01-15T08:30:00"
  }
}
```

### 2. 更新用户信息
**PUT** `/users/info`

**Header**: `Authorization: Bearer {token}`

**请求体**:
```json
{
  "realName": "张三",
  "email": "zhangsan@example.com",
  "phone": "13800138000"
}
```

### 3. 修改密码
**PUT** `/users/password`

**Header**: `Authorization: Bearer {token}`

**请求体**:
```json
{
  "oldPassword": "OldPassword123",
  "newPassword": "NewPassword123"
}
```

### 4. 用户列表 (管理员)
**POST** `/users/list`

**Header**: `Authorization: Bearer {token}`
**权限**: `admin`

**请求体**:
```json
{
  "keyword": "张三",
  "role": "STUDENT",
  "status": "ACTIVE",
  "current": 1,
  "size": 10
}
```

**响应**:
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "username": "student001",
        "realName": "张三",
        "role": "STUDENT",
        "status": "ACTIVE",
        "createdTime": "2025-01-15T08:30:00"
      }
    ],
    "total": 1,
    "current": 1,
    "size": 10
  }
}
```

### 5. 更新用户状态 (管理员)
**PUT** `/users/status`

**Header**: `Authorization: Bearer {token}`
**权限**: `admin`

**请求体**:
```json
{
  "userId": 1,
  "status": "DISABLED"
}
```

---

## 📚 图书管理

### 1. 图书搜索
**POST** `/books/search`

**请求体**:
```json
{
  "keyword": "Java",
  "categoryId": 1,
  "status": "NORMAL",
  "availableOnly": true,
  "current": 1,
  "size": 10,
  "sortField": "created_time",
  "sortOrder": "desc"
}
```

**响应**:
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "title": "Java核心技术 卷I：基础知识",
        "subtitle": "第12版",
        "author": "Cay S. Horstmann",
        "publisher": "机械工业出版社",
        "isbn": "9787111689637",
        "categoryId": 1,
        "categoryName": "计算机科学",
        "totalQuantity": 10,
        "availableQuantity": 8,
        "borrowedQuantity": 2,
        "price": 128.00,
        "status": "NORMAL",
        "location": "A区1楼",
        "coverUrl": "http://example.com/cover/1.jpg",
        "createdTime": "2025-01-15T08:30:00"
      }
    ],
    "total": 1,
    "current": 1,
    "size": 10
  }
}
```

### 2. 图书详情
**GET** `/books/{id}`

**响应**:
```json
{
  "code": 200,
  "data": {
    "id": 1,
    "title": "Java核心技术 卷I：基础知识",
    "subtitle": "第12版",
    "author": "Cay S. Horstmann",
    "translator": "",
    "publisher": "机械工业出版社",
    "publishDate": "2023-01-01",
    "isbn": "9787111689637",
    "pages": 896,
    "price": 128.00,
    "binding": "平装",
    "language": "中文",
    "categoryId": 1,
    "categoryName": "计算机科学",
    "totalQuantity": 10,
    "availableQuantity": 8,
    "borrowedQuantity": 2,
    "reservedQuantity": 0,
    "status": "NORMAL",
    "location": "A区1楼",
    "callNumber": "TP312JA001",
    "coverUrl": "http://example.com/cover/1.jpg",
    "summary": "本书是Java技术经典参考书...",
    "keywords": "Java,编程,计算机",
    "createdTime": "2025-01-15T08:30:00",
    "updatedTime": "2025-01-20T15:20:00"
  }
}
```

### 3. 添加图书 (管理员)
**POST** `/books`

**Header**: `Authorization: Bearer {token}`
**权限**: `book:write`

**请求体**:
```json
{
  "title": "Java核心技术 卷II：高级特性",
  "subtitle": "第12版",
  "author": "Cay S. Horstmann",
  "publisher": "机械工业出版社",
  "publishDate": "2023-06-01",
  "isbn": "9787111689644",
  "pages": 1024,
  "price": 138.00,
  "binding": "平装",
  "language": "中文",
  "categoryId": 1,
  "totalQuantity": 5,
  "location": "A区1楼",
  "callNumber": "TP312JA002",
  "summary": "本书详细介绍了Java的高级特性...",
  "keywords": "Java,高级编程,多线程"
}
```

### 4. 更新图书 (管理员)
**PUT** `/books/{id}`

**Header**: `Authorization: Bearer {token}`
**权限**: `book:write`

### 5. 删除图书 (管理员)
**DELETE** `/books/{id}`

**Header**: `Authorization: Bearer {token}`
**权限**: `book:delete`

### 6. 图书分类列表
**GET** `/categories`

**响应**:
```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "name": "计算机科学",
      "code": "CS",
      "parentId": 0,
      "level": 1,
      "sort": 1,
      "description": "计算机相关图书",
      "children": [
        {
          "id": 11,
          "name": "编程语言",
          "code": "PL",
          "parentId": 1,
          "level": 2,
          "sort": 1
        }
      ]
    }
  ]
}
```

### 7. 添加分类 (管理员)
**POST** `/categories`

**Header**: `Authorization: Bearer {token}`
**权限**: `category:write`

**请求体**:
```json
{
  "name": "数据库",
  "code": "DB",
  "parentId": 1,
  "sort": 3,
  "description": "数据库相关图书"
}
```

---

## 📖 借阅管理

### 1. 借阅图书
**POST** `/borrows`

**Header**: `Authorization: Bearer {token}`

**请求体**:
```json
{
  "bookId": 1,
  "borrowDays": 30
}
```

**响应**:
```json
{
  "code": 200,
  "message": "借阅成功",
  "data": {
    "id": 1,
    "bookTitle": "Java核心技术 卷I：基础知识",
    "borrowDate": "2025-01-21",
    "dueDate": "2025-02-20"
  }
}
```

### 2. 归还图书
**POST** `/borrows/{id}/return`

**Header**: `Authorization: Bearer {token}`

**请求体**:
```json
{
  "condition": "GOOD",
  "notes": "图书完好"
}
```

### 3. 续借图书
**POST** `/borrows/{id}/renew`

**Header**: `Authorization: Bearer {token}`

**请求体**:
```json
{
  "renewDays": 30
}
```

### 4. 我的借阅
**GET** `/borrows/my`

**Header**: `Authorization: Bearer {token}`

**查询参数**:
- `status`: 借阅状态 (BORROWED, RETURNED, OVERDUE)
- `current`: 页码
- `size`: 每页数量

**响应**:
```json
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "bookId": 1,
        "bookTitle": "Java核心技术 卷I：基础知识",
        "bookAuthor": "Cay S. Horstmann",
        "borrowDate": "2025-01-15",
        "dueDate": "2025-02-14",
        "returnDate": null,
        "status": "BORROWED",
        "renewTimes": 0,
        "fineAmount": 0.0,
        "isOverdue": false
      }
    ],
    "total": 1
  }
}
```

### 5. 借阅历史
**GET** `/borrows/history`

**Header**: `Authorization: Bearer {token}`

### 6. 借阅记录管理 (管理员)
**POST** `/borrows/list`

**Header**: `Authorization: Bearer {token}`
**权限**: `borrow:read`

**请求体**:
```json
{
  "keyword": "张三",
  "status": "BORROWED",
  "userRole": "STUDENT",
  "overdue": true,
  "startDate": "2025-01-01",
  "endDate": "2025-01-31",
  "current": 1,
  "size": 20
}
```

### 7. 图书预约
**POST** `/reservations`

**Header**: `Authorization: Bearer {token}`

**请求体**:
```json
{
  "bookId": 1,
  "validDays": 3
}
```

### 8. 我的预约
**GET** `/reservations/my`

**Header**: `Authorization: Bearer {token}`

### 9. 取消预约
**DELETE** `/reservations/{id}`

**Header**: `Authorization: Bearer {token}`

---

## 📊 统计分析

### 1. 仪表板数据
**GET** `/statistics/dashboard`

**Header**: `Authorization: Bearer {token}`

**响应**:
```json
{
  "code": 200,
  "data": {
    "metrics": {
      "totalBooks": 1523,
      "booksGrowth": 45,
      "totalUsers": 3456,
      "usersGrowth": 128,
      "totalBorrows": 8745,
      "borrowsGrowth": 567,
      "currentBorrows": 456
    },
    "trendData": [
      {
        "date": "01-15",
        "borrowCount": 45,
        "returnCount": 38
      }
    ],
    "categoryStats": [
      {
        "categoryId": 1,
        "categoryName": "计算机科学",
        "bookCount": 435,
        "borrowCount": 870,
        "percentage": 28.5
      }
    ],
    "popularBooks": [
      {
        "bookId": 1,
        "title": "Java核心技术 卷I：基础知识",
        "author": "Cay S. Horstmann",
        "borrowCount": 156,
        "rank": 1
      }
    ],
    "recentActivities": [
      {
        "id": 1,
        "userName": "张三",
        "action": "借阅了",
        "bookTitle": "Java核心技术",
        "time": "2025-01-21T10:30:00"
      }
    ]
  }
}
```

### 2. 核心指标
**GET** `/statistics/metrics`

**Header**: `Authorization: Bearer {token}`
**权限**: `statistics:read`

### 3. 趋势数据
**POST** `/statistics/trend`

**Header**: `Authorization: Bearer {token}`
**权限**: `statistics:read`

**请求体**:
```json
{
  "period": "month",
  "startDate": "2025-01-01",
  "endDate": "2025-01-31"
}
```

### 4. 热门图书
**POST** `/statistics/popular-books`

**Header**: `Authorization: Bearer {token}`
**权限**: `statistics:read`

**请求体**:
```json
{
  "limit": 10,
  "startDate": "2025-01-01",
  "endDate": "2025-01-31"
}
```

### 5. 用户活跃度
**GET** `/statistics/user-activity`

**Header**: `Authorization: Bearer {token}`
**权限**: `statistics:read`

### 6. 月度报表
**GET** `/statistics/monthly-report/{year}`

**Header**: `Authorization: Bearer {token}`
**权限**: `statistics:read`

### 7. 导出报告
**POST** `/statistics/export`

**Header**: `Authorization: Bearer {token}`
**权限**: `statistics:export`

**请求体**:
```json
{
  "reportType": "monthly",
  "startDate": "2025-01-01",
  "endDate": "2025-01-31",
  "format": "excel",
  "metrics": ["borrows", "returns", "users"]
}
```

---

## ⚙️ 系统管理

### 1. 系统信息
**GET** `/system/info`

**Header**: `Authorization: Bearer {token}`
**权限**: `admin`

**响应**:
```json
{
  "code": 200,
  "data": {
    "systemName": "高校图书馆管理系统",
    "version": "1.0.0",
    "buildTime": "2025-01-20 12:00:00",
    "javaVersion": "17.0.1",
    "springBootVersion": "3.2.1",
    "startTime": "2025-01-20T08:30:00",
    "uptime": 86400,
    "serverInfo": "Linux 4.18.0",
    "resource": {
      "memory": {
        "total": 8589934592,
        "used": 3435973836,
        "free": 5153960756,
        "usageRate": 40.0
      },
      "disk": {
        "total": 107374182400,
        "used": 53687091200,
        "free": 53687091200,
        "usageRate": 50.0
      },
      "cpu": {
        "name": "x86_64",
        "cores": 4,
        "usage": 25.5
      }
    }
  }
}
```

### 2. 健康检查
**GET** `/system/health`

**响应**:
```json
{
  "code": 200,
  "data": {
    "status": "UP",
    "components": {
      "database": {
        "status": "UP",
        "message": "数据库连接正常",
        "details": {
          "responseTime": "15ms",
          "connections": 10
        }
      },
      "redis": {
        "status": "UP",
        "message": "Redis连接正常",
        "details": {
          "responseTime": "5ms",
          "memory": "256MB"
        }
      }
    }
  }
}
```

### 3. 系统配置列表
**GET** `/system/configs`

**Header**: `Authorization: Bearer {token}`
**权限**: `admin`

### 4. 更新配置
**PUT** `/system/config`

**Header**: `Authorization: Bearer {token}`
**权限**: `admin`

**请求体**:
```json
{
  "configKey": "borrow.max_books",
  "configValue": "10",
  "description": "最大借阅图书数"
}
```

### 5. 系统日志
**POST** `/system/logs`

**Header**: `Authorization: Bearer {token}`
**权限**: `admin`

**请求体**:
```json
{
  "logType": "operation",
  "logLevel": "info",
  "keyword": "登录",
  "startTime": "2025-01-20T00:00:00",
  "endTime": "2025-01-21T23:59:59",
  "current": 1,
  "size": 20
}
```

### 6. 数据备份
**POST** `/system/backup`

**Header**: `Authorization: Bearer {token}`
**权限**: `admin`

**请求体**:
```json
{
  "backupName": "daily_backup_20250121",
  "backupType": "full",
  "description": "每日全量备份",
  "compress": true
}
```

### 7. 缓存管理
**GET** `/system/cache`

**Header**: `Authorization: Bearer {token}`
**权限**: `admin`

### 8. 清理缓存
**DELETE** `/system/cache/clear`

**Header**: `Authorization: Bearer {token}`
**权限**: `admin`

### 9. 在线用户统计
**GET** `/system/online-users`

**Header**: `Authorization: Bearer {token}`
**权限**: `admin`

---

## 🔧 错误码说明

### 业务错误码
- `1001` - 用户名已存在
- `1002` - 用户不存在
- `1003` - 密码错误
- `1004` - 账号被禁用
- `1005` - Token已过期
- `1006` - Token无效

- `2001` - 图书不存在
- `2002` - ISBN已存在
- `2003` - 图书分类不存在
- `2004` - 图书库存不足
- `2005` - 图书已被借阅

- `3001` - 借阅数量超限
- `3002` - 图书不可借阅
- `3003` - 续借次数超限
- `3004` - 借阅记录不存在
- `3005` - 图书已逾期

- `4001` - 权限不足
- `4002` - 操作被禁止
- `4003` - 资源不存在
- `4004` - 参数验证失败

### 示例错误响应
```json
{
  "code": 1001,
  "message": "用户名已存在",
  "data": null,
  "timestamp": "2025-01-21T10:30:00"
}
```

---

## 📋 请求示例

### cURL示例

#### 用户登录
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

#### 搜索图书
```bash
curl -X POST http://localhost:8080/api/books/search \
  -H "Content-Type: application/json" \
  -d '{
    "keyword": "Java",
    "current": 1,
    "size": 10
  }'
```

#### 借阅图书
```bash
curl -X POST http://localhost:8080/api/borrows \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..." \
  -d '{
    "bookId": 1,
    "borrowDays": 30
  }'
```

### JavaScript示例

```javascript
// 用户登录
const login = async (username, password) => {
  const response = await fetch('/api/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ username, password })
  });
  return response.json();
};

// 搜索图书
const searchBooks = async (keyword, page = 1, size = 10) => {
  const response = await fetch('/api/books/search', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({
      keyword,
      current: page,
      size
    })
  });
  return response.json();
};

// 借阅图书
const borrowBook = async (bookId, token) => {
  const response = await fetch('/api/borrows', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify({
      bookId,
      borrowDays: 30
    })
  });
  return response.json();
};
```

---

## 📝 更新日志

### v1.0.0 (2025-01-21)
- 初始版本发布
- 实现用户管理、图书管理、借阅管理API
- 添加统计分析和系统管理功能
- 支持JWT身份认证
- 完整的权限控制系统

---

**API文档版本**: v1.0.0  
**最后更新**: 2025年1月21日  
**维护团队**: 高校图书馆管理系统开发团队

*本文档随API版本更新而持续维护。如有疑问请联系技术支持。*
