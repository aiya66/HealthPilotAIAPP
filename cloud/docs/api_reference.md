# HealthPilot Cloud API 端云联通说明

## 目标
支持 APP 完成注册/登录、数据同步、数据备份与知识图谱查询的端云联通。

## 必需云端能力
1. 账号体系与令牌认证（注册、登录、Bearer Token 鉴权）
2. 数据同步与脱敏处理（过滤敏感字段）
3. 数据备份（按用户拉取历史记录）
4. 知识图谱查询（按关键词检索实体）

## Base URL
http://<host>/api/v1

## 接口清单

### 1) 用户注册
POST /auth/register  
Content-Type: application/json

Body:
```json
{
  "username": "demo",
  "password": "demo1234"
}
```

Response:
```json
{
  "token": "string",
  "expires_at": 1700000000
}
```

### 2) 用户登录
POST /auth/login  
Content-Type: application/json

Body:
```json
{
  "username": "demo",
  "password": "demo1234"
}
```

Response:
```json
{
  "token": "string",
  "expires_at": 1700000000
}
```

### 3) 脱敏数据同步
POST /sync/data  
Authorization: Bearer <token>

Body:
```json
{
  "module": "DIET",
  "payload": {
    "summary": "早餐记录",
    "calorie": 320,
    "phone": "will_be_removed"
  }
}
```

Response:
```json
{
  "record_id": 1,
  "created_at": 1700000000
}
```

脱敏规则：过滤字段 name、phone、id_card、email。

### 4) 脱敏数据备份
GET /backup/data  
Authorization: Bearer <token>

Response:
```json
{
  "items": [
    {
      "module": "DIET",
      "payload": {
        "summary": "早餐记录",
        "calorie": 320
      },
      "created_at": 1700000000
    }
  ]
}
```

### 5) 知识图谱查询
GET /kg/query?keyword=燕麦  
Authorization: Bearer <token>

Response:
```json
{
  "results": [
    {
      "name": "燕麦",
      "labels": [
        "Food"
      ],
      "n": {
        "name": "燕麦"
      }
    }
  ]
}
```

## 模块类型
- DIET
- EXERCISE
- SLEEP
- INTERVENTION

## 端侧调用对应
APP 端已封装接口调用与字段解析，使用以下端点：
- /auth/register
- /auth/login
- /sync/data
- /backup/data
- /kg/query
