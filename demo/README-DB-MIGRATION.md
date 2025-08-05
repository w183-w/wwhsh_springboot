# 数据库迁移说明

## 添加status字段到user和merchant表

为了支持账号封禁功能，需要为现有的user和merchant表添加status字段。

### 手动执行SQL迁移

请在MySQL数据库中执行以下SQL语句：

```sql
-- 为user表添加status字段
ALTER TABLE user ADD COLUMN status VARCHAR(20) DEFAULT 'normal';

-- 为merchant表添加status字段
ALTER TABLE merchant ADD COLUMN status VARCHAR(20) DEFAULT 'normal';

-- 更新现有记录的status字段为normal
UPDATE user SET status = 'normal' WHERE status IS NULL;
UPDATE merchant SET status = 'normal' WHERE status IS NULL;
```

### 字段说明

- `status`字段用于标记账号状态
- 值说明：
  - `normal`: 正常状态
  - `banned`: 被封禁状态

### 功能说明

添加status字段后，管理员可以在管理页面：
1. 查看所有用户和商家的账号状态
2. 封禁违规账号
3. 解封已封禁的账号

被封禁的用户/商家在登录时会收到"账号已被封禁，请联系管理员"的提示信息。

### 注意事项

- 执行迁移前请备份数据库
- 确保Spring Boot应用已停止运行
- 执行迁移后重启Spring Boot应用 