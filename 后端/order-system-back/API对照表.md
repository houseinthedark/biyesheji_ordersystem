# 接口对照表（用户端 / 管理端 ↔ 后端）

## 一、用户端（小程序/H5）

| 前端调用 | 后端实现 | 说明 |
|----------|----------|------|
| POST `/api/user/auth/login` | `UserAuthController#login` | 手机号+验证码登录 |
| GET `/api/user/auth/profile` | `UserAuthController#getProfile` | 获取个人资料（需 token） |
| PUT `/api/user/auth/profile` | `UserAuthController#updateProfile` | 更新个人资料（昵称/头像/性别/生日/免密支付） |

以上在 `pages/login/login.vue`、`pages/my/profile.vue` 中调用，后端均已实现。

---

## 二、管理端（Vue + Vite，baseURL = /api/admin）

| 前端 API（相对路径） | 完整路径 | 后端实现 | 说明 |
|----------------------|----------|----------|------|
| POST `/auth/login` | /api/admin/auth/login | `AdminAuthController#login` | 管理员登录 |
| POST `/auth/logout` | /api/admin/auth/logout | `AdminAuthController#logout` | 登出（已实现） |
| GET `/auth/profile` | /api/admin/auth/profile | `AdminAuthController#getProfile` | 获取管理员信息 |
| PUT `/auth/password` | /api/admin/auth/password | `AdminAuthController#updatePassword` | 修改密码（已实现） |
| GET `/members` | /api/admin/members | `MemberController#getMembers` | 会员列表 |
| GET `/members/:id` | /api/admin/members/{id} | `MemberController#getMember` | 会员详情 |
| POST `/members/:id/points/adjust` | ... | `MemberController#adjustPoints` | 调整积分 |
| POST `/members/:id/balance/adjust` | ... | `MemberController#adjustBalance` | 调整余额 |
| PUT `/members/:id/ban` | ... | `MemberController#toggleBan` | 封禁/解封 |
| PUT `/members/:id` | ... | `MemberController#updateMember` | 更新会员资料（已实现） |

管理端其他模块（content/dashboard/marketing/order/product/system）的接口在 `src/api/*.ts` 中有定义，**当前后端仅实现上述认证与会员相关接口**；其余模块在 MOCK_MODE 下使用本地 mock 数据，关闭 MOCK 后需后端补充对应 Controller。

---

## 三、后端统一响应格式

- 成功：`{ "code": 200, "message": "操作成功", "data": ... }`
- 失败：`{ "code": 500 或 401/403, "message": "错误信息", "data": null }`

管理端 axios 拦截器在 `code === 200 || code === 0` 时返回 `data`，否则提示 `message`。

---

## 四、本地联调

- 后端默认端口：8081（见 `application.yml`）
- 管理端开发：`VITE_APP_BASE_API=/api/admin`，Vite 将 `/api` 代理到 `http://localhost:8081`
- 用户端开发：需将请求 baseUrl 指向后端（如 H5 代理 `/api` 到 8081，小程序需配置合法域名或开发时勾选不校验）
