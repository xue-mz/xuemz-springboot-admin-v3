# xuemz-springboot-admin V3.0.0

基于 Spring Boot 的后台管理系统后端服务，提供用户、角色、菜单的 RBAC 权限管理能力，内置 JWT 认证、Redis 会话缓存与代码生成器，可配合 Vue / React 等前端管理框架使用。

## 作者

xue_mz

## 功能特性

- **RBAC 权限模型**：用户、角色、菜单三级关联，支持按角色分配菜单权限
- **JWT 无状态认证**：Spring Security + JWT，Token 缓存于 Redis，支持单点 / 多点登录控制
- **菜单树管理**：菜单字段适配前端路由（path、component、icon、keepAlive 等）
- **统一响应封装**：`ReturnData` 统一 API 返回格式，全局异常处理
- **数据库版本管理**：Flyway 自动迁移 Schema，支持已有库 baseline 接入
- **代码生成器**：基于 Velocity 模板，一键生成 Entity / Controller / Service / Mapper / PageDto
- **日志与脱敏**：AOP 请求日志记录，敏感字段自动脱敏，支持按环境开关日志详情

## 技术栈

| 类别 | 技术 |
|------|------|
| 语言 / 框架 | Java 17、Spring Boot 3.4.5 |
| 安全 | Spring Security、JWT（jjwt 0.12.6）、BCrypt |
| 持久层 | MyBatis-Plus 3.5.11、MySQL |
| 缓存 | Spring Data Redis（Lettuce 连接池） |
| 数据库迁移 | Flyway |
| 工具库 | Lombok、Hutool |
| 模板引擎 | Velocity（代码生成） |

## 项目结构

```
src/main/java/cn/xuemz/
├── XueMZSpringBootAdminJavaApplication.java   # 启动类
├── config/          # 配置（Security、Redis、MyBatis-Plus、Jackson、全局异常等）
├── controller/      # 接口层
├── service/         # 业务层
├── mapper/          # 数据访问层
├── pojo/            # entity / dto / vo
├── security/        # JWT 过滤器、认证工具类
├── cache/redis/     # Redis 缓存封装
├── generator/       # 代码生成器
├── aop/             # 日志切面
├── exception/       # 业务异常
├── result/          # 统一响应
├── enums/           # 枚举
├── constants/       # 常量
└── utils/           # 工具类

src/main/resources/
├── application.yml              # 主配置
├── application-dev.yml          # 开发环境
├── application-prod.yml         # 生产环境
├── application-local.yml.example # 本地私密配置示例
├── db/migration/                # Flyway 迁移脚本
├── velocity/                    # 代码生成模板（.vm）
└── logback-spring.xml           # 日志配置
```

## 环境要求

| 依赖 | 版本 |
|------|------|
| JDK | 17+ |
| Maven | 3.6+ |
| MySQL | 5.7+ / 8.0+ |
| Redis | 5.0+ |

## 快速开始

### 1. 安装并启动基础环境

确认本机已安装 JDK、Maven、MySQL、Redis，且 MySQL 与 Redis 服务处于运行状态：

```bash
# 验证 Java / Maven
java -version
mvn -version

# 验证 MySQL、Redis 是否可连接（按实际地址与密码调整）
mysql -h 127.0.0.1 -P 3306 -u root -p -e "SELECT 1"
redis-cli -h 127.0.0.1 -p 6379 ping
```

### 2. 获取项目代码

```bash
git clone <repository-url>
cd xuemz-springboot-admin-v3
```

### 3. 配置连接信息

在创建数据库之前，先确认数据库连接地址、账号密码、Redis 与 JWT 等配置已就绪。

**方式一：环境变量（推荐）**

```bash
# Windows PowerShell 示例
$env:SPRING_DATASOURCE_URL_XUEMZ_SPRINGBOOT_ADMIN_V3="jdbc:mysql://127.0.0.1:3306/xuemz_springboot_admin_v3?serverTimezone=Asia/Shanghai&characterEncoding=utf8&useUnicode=true&useSSL=false"
$env:SPRING_DATASOURCE_USERNAME="root"
$env:SPRING_DATASOURCE_PASSWORD="your-db-password"
$env:SPRING_REDIS_HOST="127.0.0.1"
$env:SPRING_REDIS_PORT="6379"
$env:SPRING_REDIS_PASSWORD="your-redis-password"
$env:JWT_SECRET="your-jwt-secret"
```

**方式二：本地配置文件**

复制 `src/main/resources/application-local.yml.example` 为 `application-local.yml`（该文件已在 `.gitignore` 中，不会提交到 Git），填入本地数据库 URL、用户名、密码、Redis 及 JWT 配置。

> 若数据库名、端口或 Redis 地址与默认值不同，务必在此步骤修改，确保后续建库名称与配置一致。  
> **注意**：`JWT_SECRET` 无默认值，本地开发必须通过环境变量或 `application-local.yml` 提供。

### 4. 创建数据库

配置确认无误后，在 MySQL 中创建与连接 URL 对应的数据库（默认库名 `xuemz_springboot_admin_v3`）：

```sql
CREATE DATABASE xuemz_springboot_admin_v3 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

首次启动应用时，Flyway 会自动执行 `src/main/resources/db/migration/` 下的迁移脚本：

| 脚本 | 说明 |
|------|------|
| `V1__init_schema.sql` | 建表：用户、角色、菜单、代码生成记录及关联表 |
| `V2__initData_schema.sql` | 初始化菜单、角色、超级管理员账号等基础数据 |

| 表名 | 说明 |
|------|------|
| `sys_user` | 系统用户 |
| `sys_role` | 系统角色 |
| `sys_menu` | 系统菜单 |
| `sys_user_role` | 用户-角色关联 |
| `sys_role_menu` | 角色-菜单关联 |
| `sys_codegen_log` | 代码生成操作记录 |

### 5. 启动应用

```bash
# 编译并运行
mvn spring-boot:run

# 或打包后运行
mvn clean package -DskipTests
java -jar target/xuemz-springboot-admin-v3-V3.0.0.jar
```

默认端口：**26429**，默认 Profile：**dev**。

启动成功后访问：`http://localhost:26429`

**默认登录账号**（由 `V2__initData_schema.sql` 初始化）：

| 账号 | 密码 | 角色 |
|------|------|------|
| `admin` | `123456` | 超级管理员（superAdmin） |

登录接口：`POST /sysUser/sysUserLogin`

```json
{
  "account": "admin",
  "password": "123456"
}
```

> 生产环境部署后请尽快修改默认密码。

## 配置说明

| 配置项 | 环境变量 | 默认值 | 说明 |
|--------|----------|--------|------|
| 服务端口 | `SERVER_PORT` | `26429` | HTTP 端口 |
| 运行环境 | `SPRING_PROFILES_ACTIVE` | `dev` | 可选 `dev` / `prod` |
| 数据库 URL | `SPRING_DATASOURCE_URL_XUEMZ_SPRINGBOOT_ADMIN_V3` | 见 `application.yml` | MySQL 连接地址 |
| 数据库用户名 | `SPRING_DATASOURCE_USERNAME` | `root` | |
| 数据库密码 | `SPRING_DATASOURCE_PASSWORD` | 空 | dev 环境必填 |
| Redis 地址 | `SPRING_REDIS_HOST` | `127.0.0.1` | |
| Redis 端口 | `SPRING_REDIS_PORT` | `6379` | |
| Redis 密码 | `SPRING_REDIS_PASSWORD` | 空 | |
| Redis 库 | `SPRING_REDIS_DATABASE` | `3`（prod 默认 `1`） | |
| JWT 密钥 | `JWT_SECRET` | 无默认值 | **必填，生产环境务必使用强密钥** |
| JWT 过期时间 | `JWT_EXPIRATION_MS` | `1209600000`（14 天） | 毫秒 |
| 日志目录 | `LOG_PATH` | `{项目目录}/logs` | |

### 请求日志配置

通过 `xuemz.log.request` 控制 AOP 请求日志行为（见 `application-dev.yml` / `application-prod.yml`）：

| 配置项 | 说明 | dev 默认 | prod 默认 |
|--------|------|----------|-----------|
| `enabled` | 是否启用请求日志 | `true` | `true` |
| `log-headers` | 是否记录请求头 | `true` | `false` |
| `log-params` | 是否记录请求参数 | `true` | `false` |
| `log-response` | 是否记录响应体 | `true` | `false` |

## API 接口

除登录接口外，所有请求需在 Header 中携带 Token：

```
Authorization: Bearer <jwt-token>
```

统一响应格式：

```json
{
  "code": "200",
  "msg": "成功",
  "data": {}
}
```

### 用户模块 `/sysUser`

| 方法 | 路径 | 说明 | 认证 |
|------|------|------|------|
| POST | `/sysUser/sysUserLogin` | 用户登录 | 否 |
| POST | `/sysUser/sysUserLogout` | 用户登出 | 是 |
| POST | `/sysUser/saveOrUpdateSysUserUserRole` | 新增/修改用户及角色 | 是（admin / superAdmin） |
| POST | `/sysUser/updateSysUserPassword` | 修改密码 | 是 |
| POST | `/sysUser/getSysUserAndRoleInfoByToken` | 根据 Token 获取当前用户信息 | 是 |
| POST | `/sysUser/getSysUserAndRoleInfoPage` | 用户分页查询 | 是（admin / superAdmin） |
| POST | `/sysUser/removeSysUserAndSysUserRoleByAccount` | 删除用户及角色关联 | 是（admin / superAdmin） |

### 角色模块 `/sysRole`

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/sysRole/saveOrUpdateSysRoleAndSysRoleMenu` | 新增/修改角色及菜单权限 | superAdmin |
| POST | `/sysRole/removeSysRoleAndRoleMenuAndUserRoleByRoleCode` | 删除角色及关联数据 | superAdmin |
| POST | `/sysRole/findSysRoleList` | 查询角色列表 | admin / superAdmin |

### 菜单模块 `/sysMenu`

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/sysMenu/addSysMenu` | 新增菜单 | superAdmin |
| POST | `/sysMenu/updateSysMenuById` | 修改菜单 | superAdmin |
| POST | `/sysMenu/removeSysMenuAndSysRoleMenuByMenuId` | 删除菜单及角色关联 | superAdmin |
| POST | `/sysMenu/sysMenuTree` | 获取完整菜单树 | superAdmin |
| POST | `/sysMenu/sysMenuTreeByToken` | 根据当前用户 Token 获取菜单树 | 已认证 |
| POST | `/sysMenu/getMenuIdByRoleCode` | 根据角色编码获取菜单 ID | superAdmin |

## 代码生成器

项目内置基于数据库表结构的代码生成器，支持在管理后台可视化操作，并将每次生成记录保存到 `sys_codegen_log` 表。

### Web 可视化操作（推荐）

1. 使用 `superAdmin` 账号登录管理后台
2. 进入 **开发者工具 → 代码生成**
3. 选择数据库表、填写作者、勾选生成类型后点击「生成代码」
4. 页面下方可查看历史操作记录与生成文件路径

### API 接口

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| POST | `/codeGenerator/listTables` | 查询数据库表列表 | superAdmin |
| POST | `/codeGenerator/getTableColumns` | 查询表字段信息 | superAdmin |
| POST | `/codeGenerator/checkFiles` | 检测待生成文件是否已存在 | superAdmin |
| POST | `/codeGenerator/generate` | 执行代码生成（`overwrite=true` 时覆盖已存在文件） | superAdmin |
| POST | `/codeGenerator/findCodegenLogPage` | 分页查询操作记录 | superAdmin |

### 命令行模式（已弃用）

仍保留 `cn.xuemz.generator.CodeGenerateFactory`，推荐使用 Web 页面操作。

生成文件默认输出至 `src/main/java/cn/xuemz/`，可通过 `xuemz.codegen.output-path` 配置。

**生产环境默认关闭**（`application-prod.yml` 中 `xuemz.codegen.enabled: false`），`/codeGenerator/**` 接口不会注册，避免在生产服务器上写源码。开发环境默认开启。

| 配置项 | 说明 | dev 默认 | prod 默认 |
|--------|------|----------|-----------|
| `xuemz.codegen.enabled` | 是否启用代码生成器 API | `true` | `false` |
| `xuemz.codegen.output-path` | 生成文件输出目录 | `${user.dir}/src/main/java/cn/xuemz/` | — |

## 生产部署

```bash
# 1. 配置环境变量
export SPRING_PROFILES_ACTIVE=prod
export SPRING_DATASOURCE_URL_XUEMZ_SPRINGBOOT_ADMIN_V3=jdbc:mysql://host:3306/xuemz_springboot_admin_v3?serverTimezone=Asia/Shanghai&characterEncoding=utf8&useUnicode=true&useSSL=false
export SPRING_DATASOURCE_USERNAME=your_user
export SPRING_DATASOURCE_PASSWORD=your_password
export SPRING_REDIS_HOST=your_redis_host
export SPRING_REDIS_PORT=6379
export SPRING_REDIS_PASSWORD=your_redis_password
export JWT_SECRET=your-strong-secret

# 2. 创建数据库（库名需与上方 URL 一致）
# CREATE DATABASE xuemz_springboot_admin_v3 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

# 3. 启动应用
java -jar xuemz-springboot-admin-v3-V3.0.0.jar
```

生产环境（`application-prod.yml`）要求数据库、Redis 密码及 JWT 密钥均通过环境变量注入，日志级别为 INFO。

## 开发说明

- 初始账号：`admin` / `123456`，角色为超级管理员 `superAdmin`
- 超级管理员角色标识：`superAdmin`，管理员标识：`admin`（见 `Constants`）
- Token 默认有效期 14 天，存储于 Redis
- 密码使用 BCrypt 加密存储
- 本地开发可开启 MyBatis SQL 日志（`application-dev.yml` 已配置）
- 日期格式统一为 `yyyy-MM-dd HH:mm:ss`，时区为 `GMT+8`
- V3 基于 Spring Boot 3.x，使用 Jakarta EE 命名空间（`jakarta.*`）

## 版本说明

| 版本 | 主要变化 |
|------|----------|
| V3.0.0 | 升级至 Java 17 + Spring Boot 3.4.5；MyBatis-Plus 3.5.11；Flyway 支持 baseline 接入已有库；请求日志可配置 |
| V2.0.0 | Java 8 + Spring Boot 2.7.x |

## 许可证

本项目采用 [MIT License](./LICENSE) 开源。
