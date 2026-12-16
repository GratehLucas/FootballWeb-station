# Football Webstation

足球社区平台，包含 Vue 3 前端与 Spring Boot 后端。

## 项目结构

- `src/`、`public/`：Vue 3 + TypeScript + Vite 前端
- `backend/`：Spring Boot 3、MyBatis 后端

## 本地运行

1. 安装 Node.js 22+ 与 pnpm，在仓库根目录执行 `pnpm install`、`pnpm dev`。
2. 在 `backend/` 配置数据库、Redis 和运行所需环境变量，详见 [`backend/LOCAL_SETUP.md`](backend/LOCAL_SETUP.md)。
3. 进入 `backend/` 执行 `mvn spring-boot:run`。
4. Vite 代理默认访问 `http://192.168.120.130:8080`；本地后端地址不同可设置 `VITE_API_TARGET`。

## 构建与验证

- 前端：`pnpm build`
- 后端：`mvn -DskipTests compile`

不要提交真实密钥、个人上传文件、`node_modules`、`dist` 或 `backend/target`。
