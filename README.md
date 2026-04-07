# 企业产品及案例展示系统

前后端分离的展示与管理系统：登录页、目录页、管理后台（分类 / 产品配置）。

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3、TypeScript、Vite、Naive UI、Vue Router、Pinia、Axios |
| 后端 | Spring Boot 3、Spring Data JPA、MySQL、sa-token |

## 目录结构

```
where/
  frontend/    # 前端（Vite）
  backend/     # 后端（Maven）
  docs/        # 补充文档
  README.md
```

## 环境要求

- **JDK** 17+
- **Node.js** 18+（建议 LTS）
- **MySQL** 8.x，并创建数据库 `where`（或在 `backend/src/main/resources/application.yml` 中修改连接）

## 后端启动

1. 创建 MySQL 数据库，默认配置：

   - URL: `jdbc:mysql://localhost:3306/where`
   - 用户名 / 密码: `root` / `root`（请按本地环境修改）

2. 编译并运行：

   ```bash
   cd backend
   mvn spring-boot:run
   ```

   默认端口：**8080**。

## 前端启动

```bash
cd frontend
npm install
npm run dev
```

- 开发服务器绑定 **`0.0.0.0`**，局域网可访问；端口由 Vite 指定（默认 **5173**）。
- 已将 `/api` 代理到 `http://localhost:8080`，与后端联调时请先启动后端。

生产构建：

```bash
cd frontend
npm run build
npm run preview
```

## API 前缀说明

- 公开接口：`/api/auth/*`、`/api/categories/tree`、`/api/products` 等。
- 管理端接口：`/api/admin/**`（需登录，sa-token 拦截）。

当前仓库为**基本框架**：业务逻辑多为占位（TODO），后续迭代中补充。
