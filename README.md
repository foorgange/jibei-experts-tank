# jibei-experts-tank

> 基于 RuoYi 的高校科技成果与专家项目管理后端，包含专家审核、项目组建、任务协作、知识产权和专利统计模块。

[![Version](https://img.shields.io/badge/version-3.7.0-2563eb?style=flat-square&labelColor=555)](pom.xml)
[![RuoYi](https://img.shields.io/badge/RuoYi-3.7.0-2F54EB?style=flat-square&labelColor=555)](pom.xml)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.5.6-6DB33F?style=flat-square&labelColor=555)](pom.xml)
[![Java](https://img.shields.io/badge/Java-8%2B-007396?style=flat-square&labelColor=555)](pom.xml)
[![MyBatis](https://img.shields.io/badge/MyBatis-Persistence-DC382D?style=flat-square&labelColor=555)](ruoyi-admin/src/main/resources/application.yml)
[![License](https://img.shields.io/badge/License-MIT-22c55e?style=flat-square&labelColor=555)](LICENSE)

**快速入口**：[核心模块](#核心模块) · [技术架构](#技术架构) · [快速开始](#快速开始) · [API 文档](#api-文档) · [许可证](#许可证)

## 项目简介

jibei-experts-tank 是一个基于若依（RuoYi）的 Maven 多模块后端项目，面向高校科技成果、专家资源和科研项目的管理场景。

项目在 RuoYi 基础模块之上增加了专家审核、项目组建、任务书、知识产权、专利与论文统计等业务模块。当前仓库只包含后端代码，不包含前端页面。

## 核心模块

| 模块 | 职责 |
|---|---|
| `gb-expert` | 专家信息、专家申请与审核、专业领域、专家类别和项目参与记录 |
| `gb-project` | 项目创建与状态流转、成员管理、任务发布、任务书上传、审核任务和操作日志 |
| `gb-property` | 知识产权类型、知识产权记录、附件和项目属性管理 |
| `jd-tecAchieve` | 专利、论文、团队、纵向课题和技术成果统计，包含占比与趋势分析 |
| `ruoyi-*` | 用户、角色、菜单、权限、文件上传、定时任务、代码生成和 Swagger 支持 |

## 技术架构

| 层次 | 实现 |
|---|---|
| 后端框架 | Spring Boot 2.5.6、Spring Security |
| 数据访问 | MyBatis、PageHelper、Druid |
| 数据存储 | MySQL、Redis |
| 认证授权 | JWT、`@PreAuthorize` 方法级权限 |
| 接口文档 | Springfox Swagger 3 |
| 构建方式 | Maven 多模块，Java 8 |

RuoYi 业务模块普遍使用统一的 `AjaxResult`、`TableDataInfo` 等返回结构，分页查询通过 PageHelper 实现。

## 项目结构

```text
jibei-experts-tank/
├── ruoyi-admin/          # Web 入口与运行配置
├── ruoyi-common/         # 通用工具、注解和返回对象
├── ruoyi-framework/      # 安全、缓存和框架配置
├── ruoyi-system/         # 用户、角色、菜单等系统模块
├── ruoyi-quartz/         # 定时任务
├── ruoyi-generator/      # 代码生成
├── gb-expert/            # 专家管理
├── gb-project/           # 项目管理
├── gb-property/          # 知识产权管理
├── jd-tecAchieve/        # 科技成果与专利统计
├── doc/                  # 部署与使用说明文档
├── infce.md              # 接口清单
└── pom.xml               # 父 POM
```

## 快速开始

### 环境要求

| 项目 | 要求 |
|---|---|
| JDK | Java 8 或更高版本 |
| 构建工具 | Maven 3.6+ |
| 数据库 | MySQL 8 |
| 缓存 | Redis |

### 部署步骤

1. 克隆仓库并进入项目目录。

   ```bash
   git clone https://github.com/foorgange/jibei-experts-tank.git
   cd jibei-experts-tank
   ```

2. 创建数据库，例如 `jibei_experts`，并导入与实体类和 Mapper 对应的表结构。当前仓库未包含 SQL 初始化脚本，需要从部署环境或历史数据库准备结构。

3. 配置环境变量，并修改 `ruoyi-admin/src/main/resources/application.yml` 中的连接地址、用户名和上传目录。

   | 环境变量 | 是否必需 | 用途 |
   |---|---|---|
   | `DB_PASSWORD` | 是 | MySQL 密码 |
   | `JWT_SECRET` | 是 | Token 签名密钥 |
   | `DRUID_PASSWORD` | 是 | Druid 监控台密码 |
   | `DRUID_USERNAME` | 否 | Druid 监控台用户名 |

   ```bash
   export DB_PASSWORD='<your-database-password>'
   export JWT_SECRET='<your-jwt-secret>'
   export DRUID_PASSWORD='<your-druid-password>'
   export DRUID_USERNAME='<your-druid-username>'
   ```

   当前 Druid 监控台只允许本机 `127.0.0.1` 访问。正式部署前应修改配置中的开发用连接信息，并不要把真实密码或密钥提交到仓库。

4. 编译项目。

   ```bash
   mvn clean package -Dmaven.test.skip=true
   ```

5. 启动应用。

   ```bash
   java -jar ruoyi-admin/target/ruoyi-admin.jar
   ```

   当前配置默认监听 `8090` 端口，context path 为 `/prod-api`，因此基础访问地址为 `http://localhost:8090/prod-api`，实际值以配置文件为准。

6. 使用部署环境预置的管理员账号登录，并在首次登录后修改密码。公开文档不提供默认账号或默认密码。

## API 文档

完整接口清单见 [infce.md](infce.md)。文档中的路径均相对于运行配置的 context path。

常用入口示例：

| 方法 | 路径 | 功能 |
|---|---|---|
| `GET` | `/expert/experts/list` | 分页查询专家 |
| `GET` | `/expert/experts/myInfo` | 查询当前专家信息 |
| `POST` | `/project/projects` | 创建项目 |
| `POST` | `/project/projects/joinProject` | 加入项目 |
| `POST` | `/project/task/uploadBook` | 上传任务书 |
| `GET` | `/tec/tecachievement/field-percentages` | 技术领域占比分析 |
| `GET` | `/api/patents/PatentCountByYearMonth` | 专利年月统计 |

项目同时集成了 Swagger，具体访问路径以启动日志和 Springfox 配置为准。

## 注意事项

- 当前上传配置默认单文件上限为 `100MB`，请求上限为 `2048MB`，可在 `application.yml` 中调整。
- 部分接口依赖登录状态或特定角色权限，权限由 Spring Security 和 `@PreAuthorize` 控制。
- 项目操作日志保存在业务数据库中，可通过项目操作日志相关接口或数据表查询。
- 正式部署前应修改配置文件中的开发用凭据，并定期备份 MySQL 数据。
- 本项目基于若依开发，基础功能继承自 RuoYi。

## 许可证

本项目基于 [MIT License](LICENSE) 开源。
