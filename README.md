# CET-Master：大学生英语四六级在线学习与考试平台

CET-Master 是一款专为大学生准备英语四六级考试而设计的全栈 Web 应用。系统支持在线练习、模拟考试、听力训练、错题集管理及多维度的学习数据统计，旨在通过前后端分离的技术架构提供流畅的备考体验。

## ✨ 核心功能

### 👨‍🎓 学生端
- **在线备考**：支持四六级真题/模拟题在线练习。
- **全真模考**：模拟真实考试环境，支持倒计时、听力音频在线播放、答题卡自动保存。
- **智能评分**：客观题自动批改，实时计算得分并展示详尽解析。
- **错题复习**：系统自动记录错题，支持根据错误频次生成“专项错题卷”。
- **学习统计**：通过雷达图和折线图展示听力、阅读、写作等各项能力的成长曲线。
- **备考笔记**：支持对题目进行标注和记录个人笔记。

### 👨‍💼 管理端
- **题库管理**：支持单选题、多选题、填空题等多种题型的录入与批量导入。
- **试卷编排**：支持从题库抽题组卷，灵活配置各板块分值。
- **多媒体管理**：内置音频上传与管理模块，用于听力题库建设。
- **用户监控**：管理学生信息，查看全校/全班的学习统计报告。
- **公告系统**：发布备考资讯和考试提醒。

## 🛠️ 技术栈

### 后端 (Backend)
- **架构**：Spring Boot 3.x + Java 17
- **安全认证**：Spring Security + JWT (无状态认证)
- **数据库**：MySQL 8.0 + MyBatis-Plus (持久层)
- **工具**：Lombok, HuTool (辅助工具), EasyExcel (报表导入导出)

### 前端 (Frontend)
- **框架**：Vue 3 (Composition API)
- **构建工具**：Vite
- **状态管理**：Pinia
- **组件库**：Element Plus
- **数据可视化**：ECharts (统计图表)
- **多媒体**：原生 HTML5 Audio 自定义播放器

## 📂 仓库目录结构

```text
CET-Master/
├── backend/            # Spring Boot 后端项目
│   ├── src/            # 核心业务逻辑
│   ├── uploads/        # 听力音频及资源文件存放目录
│   └── pom.xml         # Maven 配置
├── frontend/           # Vue 3 前端项目
│   ├── src/            # 页面、组件与 API 配置
│   └── vite.config.js  # Vite 配置
└── cet_platform.sql    # 数据库全量结构与初始化数据

##  🚀部署指南

###   1. 环境准备
JDK 17 及以上
MySQL 8.0
Node.js 18+
Maven 3.6+

###   2. 数据库配置
创建数据库 cet_platform。
运行根目录下的 cet_platform.sql 文件。
检查 backend/src/main/resources/application.yml 中的数据源配置。

###   3. 启动后端
cd backend
mvn clean install
mvn spring-boot:run

###   4. 启动前端
cd frontend
npm install
npm run dev

前端默认访问地址：http://localhost:5173
后端 API 基准地址：http://localhost:8080
