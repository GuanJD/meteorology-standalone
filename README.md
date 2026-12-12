# meteorology-standalone

独立气象服务：将原 `meteorology-server`（yudao 2.4.1）中的 `yudao-module-analysis` 与 `yudao-module-download`
核心气象逻辑抽取出来，并封装为**可独立部署的 Spring Boot 服务**，内置 H2 数据库与 Vue3 管理界面。

保留了原始的气象核心算法、数据下载与分析逻辑，去除了 yudao 框架耦合（Controller 分层由本工程重写，
移除租户、权限、缓存、Swagger、操作日志等）。

## 技术栈

后端：

- Java 17+（本工程以 `release 17` 编译，实际使用 JDK 21 构建）
- Spring Boot 4.0.6（Spring MVC / Spring Data JPA / Jackson 3）
- 本地 H2 文件数据库（`ddl-auto=update` 自动建表）
- NetCDF-Java `netcdfAll 5.5.2`（解析 NetCDF / GRIB2）
- Hutool、Guava、Apache Commons Lang3、Apache HttpClient、Quartz、Apache POI
- 动态调度：Spring `TaskScheduler` + Quartz 6/7 段 Cron

前端：

- Vue 3 + Vite 6
- Element Plus（中文语言包）
- Axios
- Vue Router（hash 路由）

> `netcdfAll` 未发布到 Maven Central，`pom.xml` 中已配置 Unidata 官方仓库：
> `https://artifacts.unidata.ucar.edu/repository/unidata-all/`

## 目录结构

```
src/main/java/cn/iocoder/meteorology
├── MeteorologyApplication.java          # 启动类
├── common                                # 统一响应 / 分页 / 异常 / 工具
├── config                                # Spring 配置、静态配置注入、Web 配置
├── persistence                           # JPA 实体与 Repository
├── service                               # 业务服务（策略 CRUD、执行、概览、配置）
├── web                                   # REST Controller
├── download                              # 核心：下载 URL 构建、并发下载、Cron、参数解析
└── analysis                              # 核心：天气预测、区域过滤分析、Excel 报告
```

前端位于 `web/`：

```
web/src
├── api/index.js        # Axios 封装与全部 REST API
├── router/index.js     # hash 路由
├── layouts/MainLayout.vue
└── views/              # 服务概览 / 天气预测 / 分析策略 / 分析记录 / 下载策略 / 下载记录 / 系统配置
```

## 快速启动

### 1. 启动后端

```bash
# 使用本机已安装的 JDK 21 与 Maven
mvn -DskipTests spring-boot:run
```

默认端口 `8080`，启动后访问：

- 管理界面：<http://localhost:8080/>
- H2 控制台：<http://localhost:8080/h2-console>
  - JDBC URL：`jdbc:h2:file:./data/meteorology`
  - 用户名：`sa`，密码为空

### 2. 前端开发模式

```bash
cd web
npm install
npm run dev        # http://localhost:5173 ，/api 代理到 8080
```

### 3. 前端生产构建

```bash
cd web
npm run build      # 输出到 web/dist
```

构建产物可直接复制到 `src/main/resources/static`（本仓库已内置一份构建结果），
随后 `mvn -DskipTests package` 打包出的 jar 即包含前端页面。

也可使用 Maven profile 一次性完成前后端构建：

```bash
mvn -Pwith-frontend -DskipTests package
```

## 数据库

- 使用本地 H2 文件库，路径 `./data/meteorology.mv.db`
- 首次启动自动建表；数据目录在 `.gitignore` 中已忽略
- 表结构：`analysis_strategy`、`analysis_record`、`download_strategy`、`download_record`、`system_config`

## 配置

`src/main/resources/application.yml`：

```yaml
meteorology:
  profile: ./data/meteorology          # 数据根目录
  ncep-path: ./data/meteorology/ncep/  # NCEP 数据目录
  ecmwf-path: ./data/meteorology/ecmwf/# ECMWF 数据目录
  upload-path: ./data/upload/          # 分析报告 / 上传目录
  thredds-host: ""                     # THREDDS OPeNDAP 服务地址
  auto-create-directory: true          # 目录不存在时自动创建
```

以上配置同时持久化到 `system_config` 表，可在「系统配置」页面在线修改，保存后立即生效。

> 注意：`MeteorologyConfig.setProfile()` 会重置 `ncepPath` / `ecmwfPath`，因此配置应用顺序必须为
> `profile → ncepPath → ecmwfPath`，`ConfigService` 已按此顺序处理。

## REST API

统一响应结构：

```json
{ "code": 0, "message": "success", "data": { }, "timestamp": 1700000000000 }
```

主要接口分组：

| 前缀 | 说明 |
| --- | --- |
| `/api/weather` | 天气预测、当前天气、区域 OPeNDAP 地址、概览、风力/风向/雾情计算 |
| `/api/analysis` | 分析策略 CRUD、启停、立即执行、执行记录、报告下载 |
| `/api/download` | 下载策略 CRUD、启停、连通性测试、立即执行、记录与进度、参数导入、Cron 预览 |
| `/api/config` | 系统配置读取与更新 |
| `/api/meta` | 模型类型、过滤条件、变量、下载方式、Cron 选项等元数据 |
| `/api/dashboard` | 首页概览汇总 |

天气预测核心仅对 `dataSource` 以 `GFS` 开头的请求返回本地 NetCDF 结果；ECMWF 主要用于 THREDDS URL 构建。

## 核心能力

### 天气预测（`WeatherForecastService`）

- 未来 5 天、每 3 小时一次的单点预测
- 当前时刻单点预测
- 区域气象数据 THREDDS OPeNDAP 下载地址构建
- 天气、降雨等级、雾情等级、温度、风向、蒲福风力等级算法

### 数据分析（`AnalysisService`）

- 根据策略组装分析任务
- 按日期范围筛选原始气象文件
- NetCDF 区域数据读取与多条件链式过滤
- 生成 Excel 分析报告
- 过滤规则比较（等于、不等于、大于、小于、包含等）

### 数据下载（`DownloadService`）

- NCEP GFS / NCEP WAVE / ECMWF AIFS 下载 URL 构建
- 下载连通性测试（HTTP 404 表示模型数据尚未发布）
- 批量并发下载、断点续传、磁盘空间检查、失败重试
- Cron 表达式生成与动态调度
- NCEP 参数模板 Excel 解析、GRIB 参数查询

## 构建与打包

```bash
# 仅后端
mvn -DskipTests package

# 含前端（先构建 web，再打包）
mvn -Pwith-frontend -DskipTests package

# 运行
java -jar target/meteorology.jar
```

本机若 Maven 默认本地仓库为空，可指定：

```bash
mvn -Dmaven.repo.local=D:/Repository/Maven -DskipTests package
```

## 说明

- `NetCDFMultiVariableReader` 会缓存已打开的 NetCDF 文件句柄，使用完毕后请调用 `closeAllCachedFiles()`。
- `CustomDownloader` 内部维护 HTTP 连接池与线程池，应用退出时可调用 `CustomDownloader.close()`。
- 下载任务由 `DownloadSchedulerService` 基于 Spring `TaskScheduler` 动态注册/注销，Cron 支持 Quartz 6/7 段格式。
- 分析策略的 `filterTime` 前端以 epoch 毫秒数组提交，后端反序列化为 `List<Date>`；响应序列化为 ISO 字符串。
- 分析过滤规则中的 `code` 使用 `NCEPVarEnum` 的变量代码（如 `TMP`、`TCDC`、`WVDIR`），后端会转换为 NetCDF 变量全名。
