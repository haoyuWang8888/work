# Backend

后端技术栈：`Java 8 + Spring Boot 2.7 + Spring Data JPA + MySQL 8`

## 目录说明

- `src/main/java`：业务代码
- `src/main/resources/application.yml`：Spring Boot 配置
- `sql/init.sql`：数据库初始化脚本

## 启动前准备

1. 确保本机有可用的 JDK 8。
2. 确保 MySQL 可访问。
3. 先执行数据库初始化脚本。

最方便的方式：

```powershell
powershell -ExecutionPolicy Bypass -File ..\scripts\init-db.ps1
```

## 启动命令

最方便的方式：

```powershell
powershell -ExecutionPolicy Bypass -File ..\scripts\start-backend.ps1
```

或者在当前目录执行：

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk1.8.0_311'
$env:Path='C:\Program Files\Java\jdk1.8.0_311\bin;' + $env:Path
mvn spring-boot:run
```

默认端口：`8080`

## 构建命令

```powershell
powershell -ExecutionPolicy Bypass -File ..\scripts\build-backend.ps1
```

## 演示账号

- 管理员：`admin@example.com / Admin123!`

## 已实现功能

- 手机号或邮箱注册登录
- 就诊人管理
- 科室、医生、未来 7 天排班查询
- 预约挂号、重复预约校验、30 分钟取消限制
- 管理员统计看板与排班维护
