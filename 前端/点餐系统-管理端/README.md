# 餐饮管理后台 (Restaurant Admin)

基于 Vue 3 + TypeScript + Vite + Element Plus 的餐饮小程序后台管理系统。

## 技术栈

- **框架**: Vue 3 + TypeScript
- **构建**: Vite 6
- **UI**: Element Plus
- **状态**: Pinia
- **路由**: Vue Router 4
- **图表**: ECharts 5 + vue-echarts
- **富文本**: wangEditor 5
- **HTTP**: Axios
- **权限**: RBAC (基于角色的权限控制)

## 项目结构

```
src/
├── api/                    # API 接口层 (Axios)
│   ├── index.ts            # Axios 实例 & 拦截器
│   ├── types.ts            # 通用类型 (分页等)
│   ├── auth.ts             # 认证接口
│   ├── dashboard.ts        # 仪表盘
│   ├── order.ts            # 订单 & 评价
│   ├── product.ts          # 商品 & 分类
│   ├── member.ts           # 会员/等级/权益/储值/任务
│   ├── marketing.ts        # 优惠券/积分商城/活动
│   ├── content.ts          # Banner/反馈/协议
│   └── system.ts           # 门店/管理员/角色
├── assets/styles/          # 全局样式 & SCSS变量
├── components/             # 公共组件
├── layouts/                # 布局组件 (Sidebar+Navbar+TagsView)
├── router/                 # 路由配置
├── stores/                 # Pinia 状态管理
├── utils/                  # 工具函数
└── views/                  # 页面视图
    ├── dashboard/          # 仪表盘
    ├── order/              # 订单管理 (列表/评价)
    ├── product/            # 商品菜单 (分类/菜品)
    ├── member/             # 会员CRM (列表/等级/权益/储值/任务)
    ├── marketing/          # 营销中心 (优惠券/积分商城/签到/转盘/邀请)
    ├── content/            # 内容管理 (Banner/反馈/协议)
    ├── system/             # 系统设置 (门店/管理员/角色)
    ├── login/              # 登录
    └── error/              # 错误页
```

## 启动

```bash
npm install
npm run dev       # 开发模式，默认端口 3100
npm run build     # 生产构建
```

## 环境变量

| 变量 | 说明 | 默认值 |
|------|------|--------|
| VITE_APP_TITLE | 系统标题 | 餐饮管理后台 |
| VITE_APP_BASE_API | API 基础路径 | /api |
| VITE_APP_UPLOAD_URL | 文件上传地址 | /api/upload |

开发环境通过 Vite proxy 将 `/api` 代理到 `http://localhost:8080`。

## 模块说明

### 仪表盘
- 今日营业额/订单量/新增会员/待处理事项
- 营业额趋势图 & 订单趋势图
- 快捷操作入口

### 订单管理
- 订单列表：筛选(订单号/状态/类型/日期)、接单/拒单、退款审核
- 评价管理：查看/回复评价、设为精选

### 商品菜单
- 分类管理：对应用户端点餐页左侧导航
- 菜品管理：价格/会员价/规格/加料/库存/上下架

### 会员CRM
- 会员列表：调积分/调余额/封禁
- 等级配置：等级名称/升级门槛/卡面/权益关联
- 权益库：折扣类/服务类/赠送类
- 储值规则：充值套餐/赠送金额/营销标签
- 任务管理：完善资料/邀请好友/每日首单等积分任务

### 营销中心
- 优惠券：满减/折扣/免配送费，支持多渠道投放
- 积分商城：虚拟券/实物商品/兑换记录/发货
- 签到配置：7天/30天周期，奖励规则，补签设置
- 大转盘：扇区奖品/概率/消耗规则/跑马灯
- 邀请裂变：邀请人/受邀人奖励

### 内容管理
- Banner管理：首页/会员中心/活动中心
- 意见反馈：回复/采纳并奖励积分
- 协议管理：富文本编辑器

### 系统设置
- 门店设置：名称/Logo/客服电话/营业时间
- 管理员管理：新增/编辑/重置密码
- 角色管理：RBAC权限分配

## 与用户端协同

本管理端与 `点餐系统-用户端` (uni-app) 通过统一的后端 API 协同工作。

### 关键数据模型约定

| 字段 | 枚举值 |
|------|--------|
| 订单类型 | `dine_in` / `takeaway` / `delivery` |
| 订单状态 | `pending` / `paid` / `preparing` / `delivering` / `completed` / `cancelled` / `refunded` |
| 优惠券类型 | `cash` / `discount` / `free_delivery` |
| 优惠券状态(用户侧) | `can_claim` / `claimed` / `fully_claimed` / `expired` |
| 会员等级 | 1(青铜) / 2(黄金) / 3(黑金) |
| 反馈类型 | `food` / `delivery` / `bug` / `feature` / `other` |
| 反馈状态 | `pending` / `replied` / `resolved` |
