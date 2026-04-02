# 后端（Spring Boot）

## 1. 启动

1) 修改 `src/main/resources/application.yml` 中 MySQL 账号密码  
2) 运行：

```bash
mvn spring-boot:run
```

## 2. Swagger

启动后访问：`http://localhost:8080/swagger-ui/index.html`

## 3. 主要接口（摘要）

### 认证
- `POST /api/auth/login`
- `GET /api/auth/me`

### 管理端（ADMIN）
- 题库：`POST /api/admin/banks`、`GET /api/admin/banks`、`POST /api/admin/banks/{id}/import-excel`
- 音频包：`POST /api/admin/audio-packs`、`GET /api/admin/audio-packs`、`POST /api/admin/audio-packs/{id}/upload`
- 组卷：`POST /api/admin/papers/bind`、`GET /api/admin/papers`
- 公告：`POST /api/admin/announcements`、`GET /api/admin/announcements`
- 报表：`GET /api/admin/reports/attempts`、`GET /api/admin/reports/attempts/export`

### 学生端（STUDENT）
- 试卷列表：`GET /api/student/papers`
- 作答：`POST /api/student/attempts/start`、`GET /api/student/attempts/{id}/detail`、`PUT /api/student/attempts/{id}/answer`、`POST /api/student/attempts/{id}/submit`
- 练习重做：`POST /api/student/attempts/{id}/reset`
- 主观题自评：`POST /api/student/attempts/{id}/self-score`
- 公告：`GET /api/student/announcements`、`GET /api/student/announcements/unread-count`、`POST /api/student/announcements/{id}/read`
- 错题：`GET /api/student/wrong-paper/wrongs`、`POST /api/student/wrong-paper/generate`
- 笔记：`GET/PUT/DELETE /api/student/questions/{qid}/note`
- 学情：`GET /api/student/stats/trend`、`GET /api/student/stats/radar`
