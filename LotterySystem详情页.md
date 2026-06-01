---
title: LotterySystem 抽奖系统
description: Spring Boot + MyBatis + Redis + RabbitMQ 抽奖活动管理系统
---

![管理员登录页](docs/images/lottery-login.png)

<br>

## 项目简介

基于 **Spring Boot 3.4.12 + MyBatis + Redis + RabbitMQ** 的抽奖活动管理系统。项目采用前后端同工程部署方式，后端提供用户注册登录、奖品管理、活动创建、抽奖处理、中奖记录查询等接口，前端使用原生 HTML/CSS/JS 实现后台管理页面和抽奖页面。

系统的核心流程是：管理员维护奖品和参与人员，创建抽奖活动后将活动详情缓存到 Redis；抽奖请求进入 RabbitMQ 队列异步消费，消费端完成活动状态流转、中奖记录持久化，并通过短信和邮件通知中奖用户。

![活动列表与抽奖入口](docs/images/lottery-activity-list.png)

<br>

## 技术栈

| 层次 | 技术 |
|------|------|
| 框架 | Spring Boot 3.4.12 |
| 语言 | Java 17 |
| Web | Spring MVC |
| 持久层 | MyBatis 3.0.3 |
| 数据库 | MySQL |
| 缓存 | Redis |
| 消息队列 | RabbitMQ |
| 登录认证 | JWT |
| 参数校验 | Jakarta Validation |
| 异步任务 | ThreadPoolTaskExecutor |
| 通知能力 | Spring Mail, 阿里云短信 |
| 前端 | 原生 HTML + CSS + JavaScript + jQuery |
| 工具 | Lombok, Hutool, Jackson |

## 功能模块

**用户系统**

- 用户注册 `/register`
- 密码登录 `/password/login`
- 短信验证码发送 `/verification-Code/send`
- 短信验证码登录 `/message/login`
- 根据身份查询基础用户列表 `/base-user/find-list`
- 使用 JWT 生成登录令牌，前端通过 `user_token` 请求头携带

登录页是后台入口，页面提供密码登录和验证码登录两个 tab。密码登录会调用 `/password/login`，后端在 `UserServiceImpl` 中根据手机号或邮箱查询 `user` 表，校验密码后生成 JWT；验证码登录对应 `/message/login`，验证码由 Redis 中的 `VERIFICATION_CODE:{phoneNumber}` 完成校验。登录成功后，前端把 token 保存到 `localStorage`，后续活动、奖品、人员相关页面通过请求头 `user_token` 传给后端。

![用户注册页](docs/images/lottery-register.png)

注册页对应 `/register`，收集姓名、邮箱、手机号等基础信息。服务层会校验邮箱格式、手机号格式、身份枚举，以及邮箱和手机号是否已被占用；手机号通过 MyBatis TypeHandler 加密后写入 `user.phone_number`，密码则经过摘要处理后保存。

![人员列表页](docs/images/lottery-user-list.png)

人员列表对应 `/base-user/find-list`，按用户身份筛选管理员或普通用户。这个页面不只是管理展示页，也是创建活动时“圈选人员”的数据来源：活动创建页选择的人员最终会落到 `activity_user` 表，抽奖完成后对应人员状态从 `INIT` 流转为 `COMPLETED`。

**奖品管理**

- 创建奖品 `/prize/create`
- 奖品图片上传 `/pic/upload`
- 奖品分页查询 `/prize/find-list`
- 删除奖品 `/prize/delete`
- 图片保存到本地目录，并通过静态资源映射访问

![奖品列表页](docs/images/lottery-prize-list.png)

奖品列表页对应 `/prize/find-list`，后端分页读取 `prize` 表，展示奖品 ID、图片、名称、描述和价格。页面中的删除按钮调用 `/prize/delete`，服务层先检查奖品是否存在，再执行删除。奖品图来自 `image_url` 字段，实际文件由 `PictureServiceImpl` 保存到 `pic.local-path` 指定的本地目录。

![创建奖品页](docs/images/lottery-create-prize.png)

创建奖品页对应 `/prize/create`，使用 `multipart/form-data` 同时提交 JSON 参数和图片文件：`param` 承载奖品名称、价格、描述，`prizePic` 承载上传图片。后端先保存图片生成文件名，再把奖品基础信息写入 `prize` 表；后续创建抽奖活动时，活动奖项就是从这里维护的奖品池中选择。

**活动管理**

- 创建活动 `/activity/create`
- 活动分页查询 `/activity/find-list`
- 活动详情查询 `/activity-detail/find`
- 活动创建时关联奖品和参与用户
- 活动详情缓存到 Redis，降低重复查询数据库的成本

![创建抽奖活动页](docs/images/lottery-create-activity.png)

创建抽奖活动页是系统业务的组装入口。页面先填写活动名称和描述，再通过“圈选奖品”从奖品池中选择奖项、配置奖品数量和奖项等级，通过“圈选人员”选择参与抽奖的用户。提交 `/activity/create` 后，后端会在一个事务中写入 `activity`、`activity_prize`、`activity_user` 三组数据，并校验参与人数不能少于奖品总数。

![活动列表页](docs/images/lottery-activity-list.png)

活动列表页对应 `/activity/find-list`。前端根据活动状态展示不同操作：活动进行中时显示“去抽奖”，已完成时显示“查看中奖名单”。点击抽奖入口后进入活动详情/抽奖页面，页面会通过 `/activity-detail/find` 获取 Redis 或数据库中的活动完整信息，包括奖品列表、人员列表和状态。

**抽奖系统**

- 发起抽奖 `/draw-prize`
- 抽奖请求写入 RabbitMQ
- 消费端校验活动状态、奖品状态和中奖人数
- 状态流转涉及活动、奖品、参与用户三类实体
- 中奖记录写入 MySQL，并按活动或奖品维度缓存到 Redis

活动列表中的“去抽奖”按钮最终会走到 `/draw-prize`。控制器本身不直接完成抽奖写库，而是把抽奖参数交给 `DrawPrizeServiceImpl` 封装为 MQ 消息发送到 `DirectExchange`。这样前端操作与后端状态流转解耦，抽奖后的持久化、缓存刷新、短信和邮件通知都在 MQ 消费端完成。

**通知系统**

- 抽奖完成后异步发送短信通知
- 抽奖完成后异步发送邮件通知
- 使用线程池处理后置通知逻辑，减少 MQ 消费主流程阻塞

## 页面与后端闭环

| 页面 | 前端职责 | 后端接口 | 核心落点 |
|------|----------|----------|----------|
| `blogin.html` | 管理员登录、验证码登录切换 | `/password/login`, `/message/login` | `UserServiceImpl` 校验用户并签发 JWT |
| `register.html` | 填写姓名、邮箱、手机号 | `/register` | 写入 `user` 表，手机号经 TypeHandler 加密 |
| `user-list.html` | 展示管理员和普通用户 | `/base-user/find-list` | 为活动圈选人员提供用户池 |
| `create-prizes.html` | 填写奖品信息并上传图片 | `/prize/create` | 保存图片，写入 `prize` 表 |
| `prizes-list.html` | 分页展示奖品、删除奖品 | `/prize/find-list`, `/prize/delete` | 维护活动可选奖品池 |
| `create-activity.html` | 填写活动、圈选奖品、圈选人员 | `/activity/create` | 写入活动主表和两张关联表，刷新 Redis 活动缓存 |
| `activities-list.html` | 展示活动状态，进入抽奖或中奖名单 | `/activity/find-list` | 根据活动状态驱动前端按钮和后续流程 |
| `draw.html` | 抽奖操作、查看中奖记录 | `/activity-detail/find`, `/draw-prize`, `/winning-records/show` | MQ 异步抽奖、写入 `winning_record`、缓存中奖名单 |

这个闭环里，前端页面不是孤立的 CRUD 表单：奖品列表提供活动奖项来源，人员列表提供抽奖参与池，创建活动把两者固化为活动快照，活动列表根据状态决定进入抽奖还是查看中奖名单，抽奖结果再回写到中奖记录和缓存中，形成完整的活动生命周期。

## 抽奖处理流程

```text
前端提交抽奖请求 /draw-prize
    |
    v
DrawPrizeService 将 DrawPrizeParam 封装为 MQ 消息
    |
    v
RabbitMQ DirectExchange -> DirectQueue
    |
    v
MqReceiver 消费消息
    |
    v
校验活动是否存在、活动是否完成、奖品是否已抽取、中奖人数是否匹配
    |
    v
ActivityStatusManager 处理状态流转
    |
    +--> UserOperator：中奖用户 INIT -> COMPLETED
    +--> PrizeOperator：当前奖品 INIT -> COMPLETED
    +--> ActivityOperator：全部奖品完成后，活动 RUNNING -> COMPLETED
    |
    v
保存 winning_record 中奖记录
    |
    v
刷新 Redis 中的活动详情和中奖记录缓存
    |
    v
线程池异步发送短信和邮件通知
```

## 数据库设计

```text
user
+--------------+
| id           |
| user_name    |
| email        |
| phone_number |
| password     |
| identity     |
+--------------+
       ^
       |
       | user_id
activity_user                         activity
+-------------+                      +---------------+
| id          |                      | id            |
| activity_id |--------------------->| activity_name |
| user_id     |                      | description   |
| user_name   |                      | status        |
| status      |                      +---------------+
+-------------+                              ^
       ^                                     |
       |                                     | activity_id
       |                              activity_prize
       |                              +--------------+
       |                              | id           |
       |                              | activity_id  |
       |                              | prize_id     |
       |                              | prize_amount |
       |                              | prize_tiers  |
       |                              | status       |
       |                              +--------------+
       |                                     |
       |                                     v
       |                              prize
       |                              +-------------+
       |                              | id          |
       |                              | name        |
       |                              | image_url   |
       |                              | price       |
       |                              | description |
       |                              +-------------+
       |
       v
winning_record
+---------------------+
| id                  |
| activity_id         |
| activity_name       |
| prize_id            |
| prize_name          |
| prize_tier          |
| winner_id           |
| winner_name         |
| winner_email        |
| winner_phone_number |
| winning_time        |
+---------------------+
```

## 缓存与消息队列

**Redis 缓存**

- 活动详情缓存 key：`ACTIVITY_{activityId}`
- 中奖记录缓存 key：`WINNING_RECORDS_{activityId}`
- 奖品维度中奖记录缓存 key：`WINNING_RECORDS_{activityId}_{prizeId}`
- 验证码缓存 key：`VERIFICATION_CODE:{phoneNumber}`

**RabbitMQ 队列**

- 普通交换机：`DirectExchange`
- 普通队列：`DirectQueue`
- 路由键：`DirectRouting`
- 死信交换机：`DlxDirectExchange`
- 死信队列：`DlxDirectQueue`
- 死信路由键：`DlxDirectRouting`

## 快速开始

**环境要求**：JDK 17+、Maven 3.x、MySQL、Redis、RabbitMQ

```bash
# 1. 创建数据库
CREATE DATABASE lottery_system DEFAULT CHARACTER SET utf8mb4;

# 2. 根据 DO / Mapper 创建数据表
# 项目当前未附带独立 SQL 脚本，可参考 user、prize、activity、
# activity_user、activity_prize、winning_record 六张核心表。

# 3. 修改 src/main/resources/application.yml
# 配置 MySQL、Redis、RabbitMQ、邮箱、短信、图片上传目录。

# 4. 启动项目
mvn spring-boot:run
```

访问入口：

- 管理员登录页：`http://localhost:8080/blogin.html`
- 注册页：`http://localhost:8080/register.html`
- 后台首页：`http://localhost:8080/admin.html`
- 抽奖页：`http://localhost:8080/draw.html`

## 项目结构

```text
lottery-system
├── pom.xml
├── src/main/java/com/example/lotterysystem
│   ├── LotterySystemApplication.java
│   ├── common
│   │   ├── config/          # Web 配置、RabbitMQ 配置、线程池配置
│   │   ├── converter/       # multipart JSON 参数转换
│   │   ├── errorcode/       # 错误码
│   │   ├── exception/       # 业务异常
│   │   ├── filter/          # 日志过滤器
│   │   ├── interceptor/     # JWT 登录拦截器
│   │   ├── pojo/            # 通用响应对象
│   │   └── utils/           # JWT、Redis、短信、邮件、正则、JSON 工具
│   ├── controller
│   │   ├── ActivityController.java
│   │   ├── DrawPrizeController.java
│   │   ├── PrizeController.java
│   │   ├── UseController.java
│   │   ├── handler/         # 全局异常处理
│   │   ├── param/           # 请求参数
│   │   └── result/          # 响应结果
│   ├── dao
│   │   ├── dataobject/      # 数据库实体
│   │   ├── handler/         # MyBatis 类型处理器
│   │   └── mapper/          # MyBatis Mapper
│   └── service
│       ├── activitystatus/  # 活动状态流转管理
│       ├── dto/             # 业务 DTO
│       ├── enums/           # 业务枚举
│       ├── impl/            # Service 实现
│       └── mq/              # RabbitMQ 消费者
└── src/main/resources
    ├── application.yml
    ├── logback-spring.xml
    └── static/              # 登录、注册、活动、奖品、用户、抽奖页面
```

## API 一览

| 建议方式 | 路径 | 说明 |
|---------|------|------|
| POST | `/register` | 用户注册 |
| GET | `/verification-Code/send` | 发送短信验证码 |
| POST | `/password/login` | 密码登录 |
| POST | `/message/login` | 短信验证码登录 |
| GET | `/base-user/find-list` | 查询用户列表 |
| POST | `/pic/upload` | 上传图片 |
| POST | `/prize/create` | 创建奖品 |
| GET | `/prize/find-list` | 查询奖品列表 |
| POST | `/prize/delete` | 删除奖品 |
| POST | `/activity/create` | 创建活动 |
| GET | `/activity/find-list` | 查询活动列表 |
| GET | `/activity-detail/find` | 查询活动详情 |
| POST | `/draw-prize` | 发起抽奖 |
| POST | `/winning-records/show` | 查询中奖记录 |

> 当前 Controller 使用的是 `@RequestMapping`，代码层面没有限制 HTTP Method；上表按前端调用习惯和接口语义给出建议方式。

## 前端页面

| 页面 | 说明 |
|------|------|
| `blogin.html` | 管理员登录 |
| `register.html` | 用户注册 |
| `admin.html` | 后台首页 |
| `activities-list.html` | 活动列表 |
| `create-activity.html` | 创建活动 |
| `create-prizes.html` | 创建奖品 |
| `prizes-list.html` | 奖品列表 |
| `user-list.html` | 用户列表 |
| `draw.html` | 抽奖页面 |

## 开发与部署注意事项

- `application.yml` 中的数据库、邮箱、短信密钥建议改为环境变量或独立 profile 配置。
- JWT 登录拦截器已实现，但需要在 `AppConfig` 中注册后才会真正生效。
- 短信验证码发送路径注意大小写：当前后端路径是 `/verification-Code/send`。
- 项目当前未提供建表 SQL，部署前需要补充数据库初始化脚本。
- 抽奖消费依赖 RabbitMQ、Redis、MySQL 同时可用，联调时需先启动外部服务。

---

<!-- [GitHub 仓库](仓库URL) -->
