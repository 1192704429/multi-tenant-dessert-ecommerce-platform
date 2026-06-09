# 基于SpringBoot与Vue的多租户甜品电商平台的设计与实现

> 本文围绕一个融合智能客服与在线支付功能的多租户甜品电商平台，详细介绍了其基于Java SpringBoot后端、Vue前端、MySQL数据库和Redis缓存的技术架构设计与功能模块实现。

## 一、项目背景

本系统面向甜品电商行业，旨在解决传统甜品销售模式中商家入驻流程繁琐、商品审核机制缺失、用户购物体验单一以及平台缺乏统一监管等问题。系统构建了一个多租户架构的在线商城，为平台管理员、入驻商家和普通消费者提供差异化的操作界面与功能支持，实现从商家入驻、商品上架、用户选购、订单处理到平台监管的完整业务闭环。

## 二、功能模块介绍

系统划分为三个主要端：用户PC端、商家端和平台管理员端。每个端对应不同的角色与功能权限。

| 系统端 | 角色 | 功能概述 |
| --- | --- | --- |
| 用户PC端 | 用户 | 浏览商品、下单购买、智能问答、个人中心管理 |
| 商家端 | 商家 | 店铺管理、商品发布、订单处理、库存管理、FAQ管理 |
| 平台管理员端 | 管理员 | 用户管理、商家审核、商品审核、订单监管、数据统计 |


![功能模块图](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/azhou_promotion/img/module_structure/func_module_c73e0ab3b4d64914a7114ed6892f0511.png)


## 三、技术栈说明

前端：Vue + Element UI

后端：Java + SpringBoot

数据库与中间件：MySQL + Redis

## 四、核心模块介绍

###### 用户PC端

###### 用户

- 功能点表格

| 功能模块 | 功能点描述 |
| --- | --- |
| 首页 | 轮播图展示、商品推荐列表 |
| 商品列表 | 按分类浏览甜品商品 |
| 商品详情 | 商品信息展示、商品评论、商品收藏、店铺信息、智能问答机器人 |
| 购物车 | 商品数量与规格确认、提交订单 |
| 订单中心 | 全部订单、待支付、待发货、待收货、已完成、已取消 |
| 用户登录 | 账号密码登录 |
| 公告 | 查看平台公告 |
| 用户中心 | 商品收藏管理、商品评价、个人信息编辑、密码修改、收货地址管理 |

##### 界面展示

登录页：用户输入账号密码登录臻甜云商城

![登录页：用户输入账号密码登录臻甜云商城](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/8c839384-a203-42ca-850d-9ac1c388731a.png)

注册页：填写注册信息，创建个人用户账号

![注册页：填写注册信息，创建个人用户账号](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/ffa821bc-34a9-403b-8844-205f5102a03a.png)

首页：展示推荐甜品商品，供用户浏览选购

![首页：展示推荐甜品商品，供用户浏览选购](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/aa382748-2cdd-4c44-8625-87b6a9e3ae0c.png)

首页：展示推荐店铺和甜品商品，供用户浏览选购

![首页：展示推荐店铺和甜品商品，供用户浏览选购](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/794493ea-b345-4a8b-813e-3675f12c1cf9.png)

首页：展示甜品分类与推荐商品，供用户浏览选购

![首页：展示甜品分类与推荐商品，供用户浏览选购](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/6ff7121c-fd08-4c88-8c1a-06cb1f2f67e9.png)

公告列表页：展示平台各类公告，供用户查看平台通知

![公告列表页：展示平台各类公告，供用户查看平台通知](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/b282064f-32c8-40e7-894d-5e3dd43b361b.png)

商品详情页：展示该甜品商品的所有用户评价内容

![商品详情页：展示该甜品商品的所有用户评价内容](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/0e13c6d6-9a6a-434f-8fa8-f1b0a90c4768.png)

商品详情页：向智能客服咨询甜品相关售后问题

![商品详情页：向智能客服咨询甜品相关售后问题](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/e0b3618d-8c03-4082-8376-1e9045d1d1cc.png)

商品详情页：展示全麦吐司商品信息，支持选购下单

![商品详情页：展示全麦吐司商品信息，支持选购下单](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/8e5ea145-2188-42fc-860f-e019b535cfa6.png)

智能客服页：用户向店铺智能客服咨询甜品配送问题

![智能客服页：用户向店铺智能客服咨询甜品配送问题](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/193714ce-68c9-47f5-8f2f-451ad529676d.png)

购物车：查看购物车中的商品，确认后准备结算

![购物车：查看购物车中的商品，确认后准备结算](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/67828a1b-68e1-4894-89ac-e106dcf9b1e2.png)

订单页：选择收货地址，确认订单后进行支付

![订单页：选择收货地址，确认订单后进行支付](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/2648effa-4b74-4454-8667-5b3355450383.png)

订单页：查看个人不同状态的订单信息

![订单页：查看个人不同状态的订单信息](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/4bbe56ce-0318-48c5-8930-22982f7f4f2e.png)

个人中心页：查看并修改个人基本信息

![个人中心页：查看并修改个人基本信息](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/aaa4ae07-e39d-4ece-80f0-ca931f2489e2.png)

收货地址管理页：管理个人收货地址，支持新增、编辑、删除操作

![收货地址管理页：管理个人收货地址，支持新增、编辑、删除操作](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/1e9ad30c-b23d-4fe4-856b-7e7fa4d77412.png)


###### 商家端

###### 商家

- 功能点表格

| 功能模块 | 功能点描述 |
| --- | --- |
| 商家入驻（注册） | 提交店铺信息与资质注册 |
| 商家登录 | 账号密码登录 |
| 商品管理 | 发布甜品商品（名称、分类、图片、价格、库存、单位、详情） |
| 订单处理 | 接收新订单通知、查看订单明细、发货操作 |
| 库存管理 | 记录当前库存量、库存单位、告警量，库存预警提示 |
| 店铺信息 | 店铺基本信息维护、账号修改 |
| 本店铺数据统计 | 商品销售情况、订单数量、库存情况统计 |
| 问答机器人FAQ管理 | 管理智能问答知识库 |

##### 界面展示

商家入驻页：填写商家入驻账号信息，提交入驻申请

![商家入驻页：填写商家入驻账号信息，提交入驻申请](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/0b337ef9-edf0-4916-8021-d21293aca168.png)

商家入驻页：填写店铺资料，提交商家入驻申请

![商家入驻页：填写店铺资料，提交商家入驻申请](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/7de87d23-4e60-4971-8345-b87790ee0bd3.png)

登录页：商家填写信息登录臻甜云运营平台

![登录页：商家填写信息登录臻甜云运营平台](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/058fc6c9-d81e-44ac-8de1-81875b0ffd94.png)

首页：展示店铺经营概览与待办提醒，提供快捷入口

![首页：展示店铺经营概览与待办提醒，提供快捷入口](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/c23fea2e-456f-480e-878f-e2b62a9a908f.png)

店铺信息管理页：查看已审核通过的商家店铺详细信息

![店铺信息管理页：查看已审核通过的商家店铺详细信息](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/a5158d54-b2d8-48da-8eee-abc7d66ac6a7.png)

商品管理：查看并管理本店铺的各类甜品商品

![商品管理：查看并管理本店铺的各类甜品商品](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/0b07e540-e59e-43ed-85c5-62cb6dce55f9.png)

商品管理：填写商品信息，提交新增甜品商品

![商品管理：填写商品信息，提交新增甜品商品](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/22b4efe2-7a96-4017-879a-8336d55cd9e7.png)

商品管理：填写商品信息，新增甜品商品

![商品管理：填写商品信息，新增甜品商品](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/58092967-7951-48f7-84f9-322cd5bc8e68.png)

订单管理页：查看店铺订单，对待发货订单进行发货处理

![订单管理页：查看店铺订单，对待发货订单进行发货处理](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/922fdb96-b429-4941-8e9e-40eeecd2b9f5.png)

库存预警页：查看店铺商品库存，展示库存预警状态

![库存预警页：查看店铺商品库存，展示库存预警状态](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/67a1177a-f59b-4cfe-8893-0856c49a6304.png)

店铺数据统计页：查看本店订单、商品的销售统计数据

![店铺数据统计页：查看本店订单、商品的销售统计数据](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/0b6cf4c3-3d79-406d-82b4-3eb7ca5b8668.png)

FAQ管理页：管理店铺智能问答机器人的常见问题

![FAQ管理页：管理店铺智能问答机器人的常见问题](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/244bd15f-5cf0-4135-8035-a6500a82e61a.png)


###### 平台管理员端

###### 管理员

- 功能点表格

| 功能模块 | 功能点描述 |
| --- | --- |
| 管理员登录 | 账号密码登录 |
| 用户管理 | 管理平台用户信息 |
| 商品分类 | 维护商品分类体系 |
| 商家管理 | 审核商家入驻申请 |
| 商品管理 | 管理所有商品并审核上架 |
| 订单监管 | 查看平台所有订单状态 |
| 数据统计 | 平台订单、商家、商品、用户数据统计 |
| 轮播图管理 | 管理平台广告位轮播图 |
| 公告管理 | 发布和管理平台公告 |

##### 界面展示

首页：展示平台数据概览与常用功能快捷入口

![首页：展示平台数据概览与常用功能快捷入口](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/cfc84eeb-2152-4496-86d6-4af619583ab0.png)

用户管理：展示系统用户列表，支持查询和管理用户

![用户管理：展示系统用户列表，支持查询和管理用户](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/31a06e27-00c5-435a-8ca8-e59375e79bde.png)

商家审核：对商家提交的入驻申请进行审核

![商家审核：对商家提交的入驻申请进行审核](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/d09a6237-6408-4eba-806e-e9f321a45f11.png)

商家审核：查看待审核商家信息，进行入驻资质审核

![商家审核：查看待审核商家信息，进行入驻资质审核](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/43017dbe-0cd4-4ea8-8d33-a9b47eeecd60.png)

商家列表页：查看商家信息与审核状态，管理商家账号

![商家列表页：查看商家信息与审核状态，管理商家账号](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/974fd182-9284-4ee6-872f-ec4a40f65892.png)

商品分类管理：管理员管理维护平台的商品分类信息

![商品分类管理：管理员管理维护平台的商品分类信息](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/a17150e5-c2b7-4868-8eab-afd2d7ad20a6.png)

商品管理：管理员查看和管理全平台所有商品

![商品管理：管理员查看和管理全平台所有商品](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/e9809fcb-35f6-489f-8077-09a1aca82876.png)

商品审核：审核商家提交的待审核甜品商品

![商品审核：审核商家提交的待审核甜品商品](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/d56b7f31-2a49-4d7e-81f8-c8802938a981.png)

订单管理：监管平台所有订单，可查看订单详情

![订单管理：监管平台所有订单，可查看订单详情](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/09ad2010-f41b-4128-83e6-1f61073d84df.png)

公告管理页：管理平台公告，可进行增删改查操作

![公告管理页：管理平台公告，可进行增删改查操作](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/e0d4fe46-c406-4c44-821c-13757c40b525.png)

轮播图管理：管理员管理平台的轮播图广告位

![轮播图管理：管理员管理平台的轮播图广告位](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/af956c6b-bb34-4d1e-8852-f3dfa86b15b2.png)

数据统计页：展示平台各类运营统计数据与销售趋势

![数据统计页：展示平台各类运营统计数据与销售趋势](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/2bc4442d-f68a-40ae-8646-a113ef2896c3.png)

数据统计页：展示平台各类运营统计数据，供管理员查看

![数据统计页：展示平台各类运营统计数据，供管理员查看](https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2026-06-09/2faa48b6-0524-43f4-8184-a0cc718bd8b0.png)


## 五、主要业务流程

1. 商家提交入驻申请信息，账号默认为待审核状态。
2. 平台管理员在后台审核商家资质，审核通过后商家账号启用。
3. 商家登录系统维护店铺信息并发布甜品商品，商品进入待审核状态。
4. 平台管理员审核商品，审核通过后商品在用户端展示。
5. 用户浏览商品详情页，可收藏、加入购物车或直接购买。
6. 用户在购物车确认商品和收货地址后提交订单，订单进入待支付状态。
7. 用户完成支付后，订单状态变为待发货。
8. 商家接收订单通知，确认订单后发货并扣减库存。
9. 当库存低于告警量时，系统向商家发出库存预警。
10. 用户确认收货后订单进入已完成状态，可对商品进行评价。
11. 平台管理员对整个流程进行统一监管与数据统计。

## 六、项目拓展性

本系统未来可从以下方向进行扩展：增加移动端应用（微信小程序或APP）以覆盖更多用户场景；引入分布式架构和微服务拆分以支撑高并发访问；接入更多第三方支付渠道提升支付便利性；基于用户行为数据构建个性化推荐系统；开放API接口支持与第三方物流平台对接。

## 代码说明 
本仓库为项目的 **后端核心代码部分** 主要用于展示系统的业务设计思路与后端实现方式 出于学习展示与版权保护考虑 前端实现、完整数据库脚本及部署配置未在本仓库中公开 

##  项目交流 
本项目用于学习展示 如需项目完整功能演示、答辩说明或技术交流 请前往作者 GitHub 主页查看联系方式