# 密影智诊开发仓库

## Windows 11 与 Git Bash

使用已安装的 Docker Desktop，程序在 D:/Docker，镜像和容器数据在 D:/DockerData。先在 Docker Desktop 确认 WSL2 引擎已就绪。项目名固定为 privmed，数据库卷为 privmed_postgres。宿主只发布 127.0.0.1:5174。

~~~bash
cd /d/PrivMed
export PATH="$PATH:/d/Docker/resources/bin"
docker version
netstat.exe -ano | grep -E ':5174[[:space:]]'
cp -n .env.example .env
docker compose config --quiet
docker compose up --build -d
docker compose ps
~~~

若 5174 已被其他服务监听，在 .env 修改 FRONTEND_PORT 并使用新端口访问。5173 已被占用。打开 http://localhost:5174，页面显示“数据库与算法服务已连接”时，Vue、Java、Python 和 PostgreSQL 已连通。构建或启动失败时用 docker compose logs --tail 80 backend ai db frontend 查看本项目日志。暂停环境用 docker compose stop。保留数据卷，避免对共享引擎执行全局清理。

## API

Vue 统一调用 /api/v1。开发代理转发至 Spring Boot。Java 调用 Python 的 /internal/v1，Python 和数据库端口仅在 Compose 网络内可达。

| 方法和路径 | 成功 | 失败 |
|---|---|---|
| GET /api/v1/health | HTTP 200，data.status 为 UP | HTTP 503，data.status 为 DOWN |
| GET /internal/v1/health | HTTP 200，status 为 UP | 下游调用有超时 |

公开响应包含 code、message、data、requestId。新增业务接口使用 lowerCamelCase 和 ISO 8601 UTC 时间。列表统一用 page（从 1 开始）与 pageSize，资源接口由后端检查访问权限。当前入口用于开发环境连通性检查。

## 数据库迁移

Flyway 在 Spring Boot 启动时执行 backend/src/main/resources/db/migration 下的 SQL。V1 创建 sys_role 并写入基础角色。新增变更用 V2__description.sql 等递增文件，禁止修改已应用的迁移。需要纠正时追加迁移。开发凭据来自 .env，示例值仅适用于本地环境。

## 单人开发约定

main 保持可启动。按任务使用 feature/xxx 或 fix/xxx 分支，每次提交聚焦一项改动。提交前查看 git diff，核对接口、迁移和说明书的联动。锁定依赖后提交锁文件。影像、模型权重、密钥及带个人资料的申报书留在本地。向 GitHub 推送前先获取并核对远端历史。

查阅 [项目规格文档](docs/project-spec/README.md)。
