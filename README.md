

摸鱼低代码平台后端
🧱架构图
[![架构图](https://mfish-pic.pages.dev/frame.png)](https://mfish-pic.pages.dev/frame.png)

🐟项目介绍
摸鱼低代码平台，是一款致力于 **让开发像摸鱼一样轻松** 的低代码/无代码平台。我们希望打破技术门槛，让程序员和非程序员都能快速构建业务系统，提升效率，释放创造力。

这不仅是程序员偷闲时的效率神器，更是职场小白的建站利器，甚至是领导画原型的秘密武器！

🧠我们的愿景
打造一个真正让人省心省力的开发平台：

- 对程序员来说，是加速上线、复用逻辑、快速交付的开发利器
- 对业务人员来说，是所见即所得、拖拖拽拽就能搞定的效率工具

🚀核心特点
- 低代码 + 无代码统一平台：灵活切换，按需使用
- 即可快速生成业务代码，也可以无代码生成API接口和可视化大屏
- 单实例微服务一体化架构：支持单体服务和微服务两种开发部署模式，一套代码解决两种架构，开箱即用
- 权限解耦：企业级的权限控制，安全可靠与业务代码完全解耦，通过注解控制权限

🎯适用场景
- 企业内部系统搭建（ERP、CRM、OA等）
- 快速原型设计与验证
- 数据展示看板等轻应用开发快速集成

💡技术栈
- 后端基于SpringBoot3, Spring Cloud Alibaba，实现微服务、单体服务代码一体化架构
- 前端采用VUE3+AntDesign
- 注册中心、配置中心采用nacos（作为单体服务时无需使用注册中心）
- 支持oauth2统一认证接入，支持多种登录方式（账号密码登录、手机短信登录、微信扫码登录）
- 支持租户切换，租户可以自己管理自己的人员、组织、角色

🛡️安全报告
[![Security Status](https://www.murphysec.com/platform3/v31/badge/1796428877999906816.svg)](https://www.murphysec.com/console/report/1672256253122600960/1796428877999906816)

🌐前端源码地址
[![github](https://img.shields.io/badge/前端地址-github-black.svg)](https://github.com/mfish-qf/mfish-nocode-view)
[![gitee](https://img.shields.io/badge/前端地址-gitee-ad312d.svg)](https://gitee.com/qiufeng9862/mfish-nocode-view)
[![gitcode](https://img.shields.io/badge/前端地址-gitcode-be3642.svg)](https://gitcode.com/mfish-qf/mfish-nocode-view.git)

🌐后端源码地址
[![github](https://img.shields.io/badge/后端地址-github-black.svg)](https://github.com/mfish-qf/mfish-nocode)
[![gitee](https://img.shields.io/badge/后端地址-gitee-ad312d.svg)](https://gitee.com/qiufeng9862/mfish-nocode)
[![gitcode](https://img.shields.io/badge/后端地址-gitcode-be3642.svg)](https://gitcode.com/mfish-qf/mfish-nocode.git)

📖文档地址
[文档地址](http://www.mfish.com.cn)
[在线预览](http://app.mfish.com.cn:11119)

🎭平台交流
### 微信:
![微信](https://oscimg.oschina.net/oscnet/up-aaf63a91b96c092ad240b2e9755d926ba62.png)

### QQ群:
[![加入QQ群](https://img.shields.io/badge/522792773-blue.svg)](https://jq.qq.com/?_wv=1027&k=0A2bxoZX)

🧩功能模块
```
├─ChatGpt
│  ├─聊天
├─驾驶舱
│  ├─大屏配置教学
├─导入导出
│  ├─数据导入
│  ├─数据导出
├─系统日志
│  ├─日志记录
├─代码生成
│  ├─数据库表结构生成代码
│  ├─代码生成到本地
├─数据库连接
│  ├─支持多类型数据库连接
│  ├─支持数据库表结构查看
├─可视化配置
│  ├─菜单权限配置
│  ├─角色权限配置
│  ├─数据权限配置
├─定时任务
│  ├─任务管理
│  ├─任务日志
│  ├─任务调度
├─文件存储
│  ├─本地存储
│  ├─七牛云存储
│  ├─阿里云存储
│  ├─minio存储
├─微信小程序
│  ├─微信绑定
│  ├─微信登录
│  ├─微信扫码
```

项目截图
![登录界面](https://mfish-pic.pages.dev/login.png)
![菜单界面](https://mfish-pic.pages.dev/menu.png)
![文件界面](https://mfish-pic.pages.dev/file.png)
![日志界面](https://mfish-pic.pages.dev/log.png)

数据库信息
| 文件名             | 描述       |
|------------------|----------|
| `mf_config.sql`  | nacos数据库 |
| `mf_oauth.sql`   | 认证数据库   |
| `mf_system.sql` | 系统数据库   |
| `mf_scheduler.sql` | 定时任务数据库 |
| `mf_nocode.sql`  | 无代码数据库  |

单实例启动
* 初始化SQL脚本 mfish-nocode.sql
* 在目录mf-start/mf-start-boot中找到MfNoCodeStart启动

微服务启动
* 请查看 [部署文档](http://www.mfish.com.cn)

swagger访问地址
http://localhost:8888/swagger-ui/index.html

账号密码
* 账号：admin
* 密码：!QAZ2wsx