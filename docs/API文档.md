# API 文档

接口前缀：`/api`

统一响应：

```json
{
  "success": true,
  "message": "OK",
  "data": {}
}
```

## 状态码说明

- `200`：请求成功
- `400`：业务校验失败
- `401`：未登录或登录态失效
- `403`：无权限
- `500`：服务内部异常

## 1. 注册

- `POST /api/auth/register`

请求：

```json
{
  "accountType": "PHONE",
  "account": "13800138000",
  "password": "123456"
}
```

响应：

```json
{
  "success": true,
  "message": "注册成功",
  "data": {
    "token": "0c2e0d7d41c24d7bbf3b7f9dbcaaf111",
    "user": {
      "id": 2,
      "account": "13800138000",
      "accountType": "PHONE",
      "role": "PATIENT",
      "lastLoginAt": "2026-04-27 23:30:00"
    }
  }
}
```

## 2. 登录

- `POST /api/auth/login`

请求：

```json
{
  "account": "admin@example.com",
  "password": "Admin123!"
}
```

## 3. 获取当前用户

- `GET /api/me`
- 请求头：`Authorization: Bearer {token}`

## 4. 就诊人列表

- `GET /api/patient-profiles`

## 5. 新增就诊人

- `POST /api/patient-profiles`

请求：

```json
{
  "name": "张三",
  "idCard": "110101199001011234",
  "phone": "13800138000",
  "relationLabel": "本人"
}
```

## 6. 更新就诊人

- `PUT /api/patient-profiles/{id}`

## 7. 删除就诊人

- `DELETE /api/patient-profiles/{id}`

## 8. 科室列表

- `GET /api/departments?keyword=内`

响应要点：

- `doctorCount`：该科室医生数量

## 9. 医生列表

- `GET /api/doctors?departmentId=1&keyword=王`

## 10. 医生排班查询

- `GET /api/schedules?doctorId=1`

响应：

```json
{
  "success": true,
  "message": "OK",
  "data": {
    "doctor": {
      "id": 1,
      "name": "王建国",
      "title": "主任医师",
      "specialty": "高血压、糖尿病、呼吸系统疾病",
      "departmentId": 1,
      "departmentName": "内科"
    },
    "schedules": [
      {
        "id": 1,
        "scheduleDate": "2026-04-28",
        "timePeriod": "AM",
        "timePeriodLabel": "上午",
        "totalCount": 12,
        "availableCount": 12,
        "slotStatus": "AVAILABLE"
      }
    ]
  }
}
```

## 11. 提交预约

- `POST /api/appointments`

请求：

```json
{
  "patientProfileId": 1,
  "scheduleSlotId": 1
}
```

业务校验：

- 同一就诊人同一科室同一天只能预约一次
- 仅允许预约未来 7 天排班
- 号源为 0 或停诊时拒绝预约

成功响应：

```json
{
  "success": true,
  "message": "预约成功",
  "data": {
    "appointmentNo": "GH20260427233000123",
    "status": "PENDING",
    "statusLabel": "待就诊",
    "departmentName": "内科",
    "doctorName": "王建国",
    "patientName": "张三",
    "visitDate": "2026-04-28",
    "timePeriodLabel": "上午",
    "noticeSent": true
  }
}
```

## 12. 我的预约记录

- `GET /api/appointments`

返回字段包含：

- `appointmentNo`
- `status/statusLabel`
- `canCancel`
- `noticeSent`

## 13. 取消预约

- `POST /api/appointments/{id}/cancel`

请求：

```json
{
  "reason": "临时有事"
}
```

业务校验：

- 仅 `PENDING` 状态可取消
- 预约创建 30 分钟内可取消

## 14. 管理员统计面板

- `GET /api/admin/dashboard`

## 15. 管理员排班列表

- `GET /api/admin/schedules`

## 16. 管理员更新排班

- `PUT /api/admin/schedules/{id}`

请求：

```json
{
  "totalCount": 15,
  "slotStatus": "AVAILABLE"
}
```

规则：

- 新号源总数不得低于已预约数量
- `PAUSED` 表示停诊

## 17. 管理员完成预约

- `POST /api/admin/appointments/{id}/complete`
