# meteorology-standalone

从原 `meteorology-server`（yudao 2.4.1）的 `yudao-module-analysis` 与 `yudao-module-download` 中抽取的**气象核心逻辑**独立工程。

本工程只保留与气象业务直接相关的能力，不包含 Controller、数据库 DO/Mapper、yudao 框架集成、租户、权限、缓存、Swagger 等内容，可作为纯 Java 工具库直接依赖，也便于后续迁移到任意框架。

## 技术栈

- Java 8
- Maven
- NetCDF-Java `netcdfAll 5.5.2`（解析 NetCDF / GRIB2）
- Hutool、Guava、Apache Commons Lang3
- Apache HttpClient（断点续传 / 批量下载）
- Quartz（Cron 表达式与调度）
- Apache POI（Excel 报告 / 参数模板）
- SLF4J + Logback
- Lombok

> `netcdfAll` 未发布到 Maven Central，`pom.xml` 中已配置 Unidata 官方仓库：
> `https://artifacts.unidata.ucar.edu/repository/unidata-all/`

## 目录结构

```
src/main/java/cn/iocoder/meteorology
├── common
│   ├── config/MeteorologyConfig.java          # 数据目录 / THREDDS 地址配置
│   ├── exception/                             # 统一异常、模型数据未发布异常
│   └── util/
│       ├── BooleanExpressionEvaluator.java    # 过滤规则 "true && false || true" 求值
│       └── ThreadPoolFactory.java             # 线程池工厂
├── download
│   ├── constant/DownloadConstants.java        # NCEP/ECMWF 地址模板与常量
│   ├── enums/                                 # 模型类型、下载方式、参数枚举
│   ├── model/                                 # CronInfo、下载配置、策略、批量下载参数
│   ├── service/DownloadService.java           # 下载服务门面
│   └── util/
│       ├── CustomDownloader.java              # HTTP 断点续传 / 批量下载
│       ├── CronUtil.java                      # Cron 生成 / 解析 / 描述
│       ├── DownloadScheduleUtil.java          # Quartz 任务调度
│       ├── DownloadUrlBuilder.java            # 下载 URL 构建、测试连接
│       ├── NcepParameterQuery.java            # NCEP GRIB 参数查询
│       └── ParameterExcelParser.java          # 参数模板 Excel 解析
└── analysis
    ├── constant/AnalysisConstants.java        # 分析常量、NCEP 变量全名
    ├── enums/                                 # 变量枚举、条件、执行状态、模型路径
    ├── model/                                 # 分析策略、任务、天气预测请求/结果
    ├── service/
    │   ├── WeatherForecastService.java        # 天气预测核心算法
    │   └── AnalysisService.java               # 分析过滤 + Excel 报告
    └── util/
        ├── NetCDFMultiVariableReader.java     # NetCDF 单点读取
        ├── WeatherDataParser.java             # NetCDF 区域 / 筛选解析
        └── Grib2VariableExtractor.java        # GRIB2 变量缩写提取
```

## 核心能力

### 1. 天气预测（`WeatherForecastService`）

- 未来 5 天、每 3 小时一次的单点预测（`queryWeatherForecast`）
- 当前时刻单点预测（`forecastLocation`）
- 区域气象数据 THREDDS OPeNDAP 下载地址构建（`forecastNCFile`）
- 时间索引 / 未来日期推算（`calculateIndex`、`calculateWeatherForecastDate`、`getCurrentTimeIndex`）
- 天气、降雨等级、雾情等级、温度、风向、蒲福风力等级算法

### 2. 数据分析（`AnalysisService`）

- 根据策略组装分析任务（`buildTask`）
- 按日期范围筛选原始气象文件（`getFilterFile`）
- NetCDF 区域数据读取与多条件链式过滤（`processSingleTask`）
- 生成 Excel 分析报告（坐标、日期、各气象变量列）
- 过滤规则比较（等于、不等于、大于、小于、包含等）

### 3. 数据下载（`DownloadService`）

- NCEP GFS / NCEP WAVE / ECMWF AIFS 下载 URL 构建
- 下载连通性测试（HTTP 404 抛出 `ModelDataNotReadyException`）
- 批量并发下载、断点续传、磁盘空间检查、失败重试
- Cron 表达式生成与 Quartz 调度
- NCEP 参数模板 Excel 解析、GRIB 参数查询

## 配置

原项目通过 Spring `FileResourceConfig` 读取路径，本工程改为静态配置：

```java
MeteorologyConfig.setProfile("D:/data/meteorology"); // 数据根目录
MeteorologyConfig.setNcepPath("D:/data/meteorology/ncep/");
MeteorologyConfig.setEcmwfPath("D:/data/meteorology/ecmwf/");
MeteorologyConfig.setUploadPath("D:/temp/meteorology/upload");
MeteorologyConfig.setThreddsHost("http://your-thredds-host/");
```

默认值：

| 配置 | Linux | Windows |
| --- | --- | --- |
| `profile` | `/data/meteorology/testdata` | `D:/data/meteorology` |
| `ncepPath` | `{profile}/ncep/` | `{profile}/ncep/` |
| `ecmwfPath` | `{profile}/ecmwf/` | `{profile}/ecmwf/` |
| `uploadPath` | `/temp/meteorology/upload` | `D:/temp/meteorology/upload` |

## 使用示例

### 天气预测

```java
WeatherForecastService service = new WeatherForecastService("http://thredds-host/");
WeatherForecastRequest request = new WeatherForecastRequest();
request.setDataSource("GFS");
request.setLatitude(32.0);
request.setLongitude(118.0);
request.setHeight(100000);

List<WeatherForecastResult> forecast = service.queryWeatherForecast(request);
```

### 数据分析

```java
AnalysisService analysisService = new AnalysisService();
AnalysisTask task = analysisService.buildTask(strategy);
AnalysisResult result = analysisService.processSingleTask(task);
System.out.println(result.getExcelPath());
```

### 数据下载

```java
DownloadService downloadService = new DownloadService();
DownloadStrategy strategy = new DownloadStrategy();
strategy.setModelType("NCEP_GFS");
strategy.setDownloadMethod("grib");
strategy.setDataType("system");

DownloadConfig config = downloadService.buildDownloadConfig(strategy);
DownloadSimpleParam param = downloadService.download(config, null);
```

## 构建

```bash
mvn clean package
```

本机若 Maven 默认本地仓库为空，可指定：

```bash
mvn -Dmaven.repo.local=D:/Repository/Maven clean package
```

## 与原项目的差异

| 原依赖 | 处理方式 |
| --- | --- |
| `FileResourceConfig` | 替换为 `MeteorologyConfig` |
| `ServiceExceptionUtil.exception` / `ErrorCode` | 替换为标准异常 / `MeteorologyException` |
| `SecurityFrameworkUtils` / `TenantContextHolder` / `TenantIgnore` | 移除 |
| `BeanUtils` / `PageResult` / `BaseMapperX` | 移除 |
| `CacheService` / Redis | 移除，改为进程内缓存或直接返回 |
| `AdminUserApi` / 操作日志 | 移除 |
| `DownloadStrategyDO` | 改为轻量 `DownloadStrategy` |
| `CONNECT_MODEL_DATA_NOT_EXISTS` | 改为 `ModelDataNotReadyException` |
| Spring SpEL | 改为 `BooleanExpressionEvaluator` |
| Spring `ThreadPoolTaskExecutor` | 改为 `ThreadPoolFactory` |

## 说明

- 本工程为工具库，未提供 `main` 启动类；由调用方负责生命周期与配置。
- `NetCDFMultiVariableReader` 会缓存已打开的 NetCDF 文件句柄，使用完毕后请调用 `closeAllCachedFiles()`。
- `CustomDownloader` 内部维护 HTTP 连接池与线程池，应用退出时可调用 `CustomDownloader.close()`。
- `WeatherForecastService` 内部线程池可通过 `shutdown()` 关闭。
