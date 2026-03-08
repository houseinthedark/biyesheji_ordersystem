# 项目 Bug 总汇

> 文档用途：沉淀项目中真实出现的缺陷案例，便于后续论文撰写、答辩展示和复盘改进。  
> 记录原则：**有现象、有证据、有根因、有方案、有验证**。

---

## Bug 01：购物车中间项减至 0 后误影响后续菜品显示

### 1. 发生位置
- 前端用户端：`前端/点餐系统-用户端/pages/menu/menu.vue`
- 触发区域：底部弹窗购物车列表（已选菜品列表中的数量增减控件）

### 1.1 代码具体位置（便于快速检索）
- 问题代码位置（修复前）：
  - 文件：`前端/点餐系统-用户端/pages/menu/menu.vue`
  - 模板区域：购物车弹窗 `v-for` 列表中的 `u-number-box`（`@change` / `v-model` 双向绑定）
  - 方法区域：`onMenuCountChange()`、`syncCartState()`
- 修复代码位置（修复后）：
  - 文件：`前端/点餐系统-用户端/pages/menu/menu.vue`
  - 模板区域：购物车弹窗 `popup-stepper`（原生 `+/-` 按钮）与数量文本 `getProductCount(item.productKey)`
  - 方法区域：`onMenuPlus()`、`onMenuMinus()`、`updateProductCount()`、`getProductCount()`、`syncCartState()`
- 检索关键词（建议全文搜索）：
  - `popup-stepper`
  - `onMenuPlus`
  - `onMenuMinus`
  - `getProductCount`
  - `menu-cart-debug`

### 2. 发生业务场景
- 业务模块：点餐购物车（微信小程序端）
- 典型操作路径：
  1. 用户在同一分类中选择多个菜品（例如 3 个菜都为 `1` 份）；
  2. 打开购物车弹窗；
  3. 对中间菜品执行“减 1 到 0”。

### 3. 问题现象
- 预期结果：仅被操作菜品从购物车中移除，后续菜品应自动上移且数量保持不变。
- 实际结果：
  - 被操作菜品移除后，后续菜品出现数量显示错乱；
  - 典型表现为后续菜品显示为 `0`，或视觉上“被连带影响”。

### 4. 发现方法（如何定位到根因）
- 在购物车增减逻辑中增加**插桩日志**：在 `onMenuMinus` / 同步逻辑处输出 `console.log('[menu-cart-debug] minus ' + JSON.stringify({ productKey, beforeSnapshot, afterSnapshot, ... }))`，复现后从微信开发者工具控制台复制日志。
- 对比日志中的 `afterSnapshot`（数据层）与界面显示：数据里后续菜品数量仍为 1，但界面显示为 0。
- **结论**：通过插桩证明**数据正确、界面错误**，将根因缩小到渲染/组件层（弹窗列表的 `u-number-box` 状态复用），而非业务计算层。

### 5. 直接证据（控制台日志）
- 调试日志（`[menu-cart-debug]`）显示：
  - 数据层 `afterSnapshot` 中，后续菜品（如“鱼香肉丝”）数量仍为 `1`；
  - 但界面显示中该菜品数量变成 `0`。
- 结论：**数据状态正确，错误发生在组件渲染/显示层**，而非业务计算层。

### 6. 根因分析
- 根因不在购物车计算逻辑，而在微信端弹窗列表内 `u-number-box` 的状态复用/显示同步问题：
  - 同一商品在主列表与弹窗列表均使用数量组件；
  - 弹窗列表在“中间项删除+列表重排”时，组件内部显示状态与外部数据存在短暂失配；
  - 导致“数据正确但显示错误”的现象。

### 7. 解决办法
- 采用“**业务逻辑保持不变，替换高风险显示组件**”策略：
  1. 保留 `onMenuPlus / onMenuMinus / syncCartState` 的数据逻辑；
  2. 将弹窗中的 `u-number-box` 替换为原生 `+/-` 按钮与文本数量展示；
  3. 数量展示统一读取真实数据源：`getProductCount(productKey)`；
  4. 保持按 `productKey` 精确更新商品数量并在 `0` 时移除该项。

### 8. 为什么这样解决有效
- 该方案直接绕开了微信端 `u-number-box` 在动态列表重排场景下的显示状态问题；
- UI 展示完全由业务数据驱动（单向读取），不再依赖组件内部缓存状态；
- 因此可保证“列表重排后显示与数据一致”，从机制上消除该类错位风险。

### 9. 修复后验证结果
- 复测场景：同分类 3 个菜品，分别对第 1 个/中间项/最后 1 项减至 0。
- 验证结果：
  - 仅当前操作项被移除；
  - 后续项正常上移；
  - 其他菜品数量不被串改；
  - Bug 消失，问题闭环。

### 10. 可复用经验（论文可引用）
- 对“**数据正确但界面错误**”问题，优先判定为渲染层/组件层问题；
- 先补充可复制日志，再做证据驱动定位，避免无效反复修改；
- 在小程序动态列表中，若第三方组件存在状态复用风险，可采用“原生控件 + 单向数据渲染”策略降低不确定性。

---

## Bug 02：优惠券创建提示「数据已存在或重复提交」

### 1. 发生位置
- 管理端：`前端/点餐系统-管理端/src/views/marketing/coupon.vue`（创建/编辑优惠券弹窗）
- 后端：`后端/order-system-back/.../CouponController.java`（创建/更新）、`GlobalExceptionHandler.java`（统一异常文案）

### 1.1 代码具体位置（便于快速检索）
- 问题根因：`CouponController.applyBody()` 未处理 `channels` 为空；表结构 `coupon.channels` 为 `NOT NULL`。
- 异常映射：`GlobalExceptionHandler.handleDuplicateException()` 将 `DuplicateKeyException` / `DataIntegrityViolationException` 统一返回为「数据已存在或重复提交，请刷新后重试」。
- 修复位置：`CouponController.createCoupon()`、`updateCoupon()` 中在 `insert`/`updateById` 前若 `channels` 为空则设为 `"[]"`。
- 检索关键词：`channels`、`DataIntegrityViolationException`、`handleDuplicateException`、`createCoupon`、`applyBody`

### 2. 发生业务场景
- 业务模块：营销中心 → 优惠券管理 → 创建优惠券 / 编辑优惠券。
- 典型操作：去掉投放渠道后，表单不再提交 `channels`，点击「确定」创建或保存。

### 3. 问题现象
- 预期：创建或保存成功。
- 实际：接口报错，前端展示「数据已存在或重复提交，请刷新后重试」。

### 4. 发现方法（如何定位到根因）
- 根据前端展示的**固定错误文案**「数据已存在或重复提交，请刷新后重试」在代码库中**全文检索**该字符串，定位到 `GlobalExceptionHandler.java` 的 `handleDuplicateException` 方法。
- 查看该方法捕获的异常类型为 `DuplicateKeyException`、`DataIntegrityViolationException`，即数据库约束违反类异常。
- 结合业务（刚去掉投放渠道、创建时未传 channels），**核对表结构**：在 `init_full_v2.sql` 中查 `coupon` 表，确认 `channels` 字段为 `NOT NULL`，且创建/更新逻辑中未对空值做默认处理。
- **结论**：通过「错误文案检索 → 异常类型 → 表结构核对」确定根因是 `channels` 非空约束违反，而非重复提交。

### 5. 根因分析
- 数据库 `coupon` 表字段 `channels` 为 `NOT NULL`，前端去掉投放渠道后不传或传空，插入/更新时该列为 null，触发约束违反。
- 后端将该类异常统一归类为「重复/数据约束」并返回上述文案，导致用户误以为是「重复点击」或「名称重复」。

### 6. 解决办法
- 后端在创建、更新优惠券时，若 `channels` 未设置或为空，则赋默认值 `"[]"`，满足 `NOT NULL` 且与「无渠道」语义一致。

### 7. 删除优惠券是否在数据库中删除
- **结论：是，当前实现为物理删除。**
- 后端：`CouponController.deleteCoupon(@PathVariable Long id)` 调用 `couponMapper.deleteById(id)`，直接删除 `coupon` 表中对应记录。
- 当前建表脚本中 `user_coupon.coupon_id` 无外键约束，删除优惠券不会因 FK 报错；已发放的 `user_coupon` 记录会保留（成为孤儿数据）。若后续为 `coupon_id` 增加外键且未设置 `ON DELETE CASCADE`，需在删除前先处理关联（如软删或先删/更新 `user_coupon`）。

---

## Bug 03：领券中心有数据但列表与空状态均不显示

### 1. 发生位置
- 前端用户端：`前端/点餐系统-用户端/pages/coupon-center/index.vue`
- 触发区域：进入领券中心页面后，中间内容区（应在 scroll-view 内显示「加载中」/ 券列表 /「暂无可领优惠券」）

### 1.1 代码具体位置（便于快速检索）
- 问题代码位置（修复前）：
  - 文件：`前端/点餐系统-用户端/pages/coupon-center/index.vue`
  - 模板：`scroll-view` 内 `v-else-if="coupons.length > 0"`、`v-else` 控制的列表与空状态区块
  - 编译产物：`unpackage/dist/dev/mp-weixin/pages/coupon-center/index.wxml` 中对应条件被编译为 `{{$root.g0>0}}`
- 修复代码位置（修复后）：
  - 同上文件：data 中增加 `showList`、`showEmpty`；`loadData` 的 finally 中赋值；模板改为 `v-else-if="showList"`、`v-else` 显示空状态
- 检索关键词：`showList`、`showEmpty`、`coupon-center`、`$root.g0`（编译产物）

### 2. 发生业务场景
- 业务模块：用户端领券中心（微信小程序）
- 典型操作：从首页或「我的」进入领券中心，页面中间大面积空白，既无券列表也无「暂无可领优惠券」提示；底部「查看我的优惠券」按钮正常显示。

### 3. 问题现象
- 预期：有可领券时显示列表，无券时显示「暂无可领优惠券」。
- 实际：有数据（接口返回 1 条可领券）时仍为空白，列表与空状态均不渲染。

### 4. 发现方法（如何定位到根因）
- **插桩输出日志**：在 `loadData()` 的 `finally` 中增加 `console.log('[coupon-center] loadData done: ' + JSON.stringify({ loading: this.loading, couponsLength: this.coupons.length }))`，在微信开发者工具控制台复现后复制日志。得到 `{"loading":false,"couponsLength":1}`，证明**数据层正确**，问题在视图未随数据更新。
- **查看编译产物**：打开 uni-app 编译输出 `unpackage/dist/dev/mp-weixin/pages/coupon-center/index.wxml`，搜索列表/空状态相关条件，发现模板中的 `v-else-if="coupons.length > 0"` 被编译为 `wx:if="{{$root.g0>0}}"`，即依赖**代理变量 `$root.g0`**；小程序运行时该代理未随 `this.coupons` 异步更新而更新，导致列表与空状态都不渲染。
- **结论**：通过「插桩日志」确认数据正确，通过「查看编译后 WXML」确认条件被编译成代理变量导致不更新，二者结合得到根因与修复方向（改用 data 显式布尔 `showList`/`showEmpty` 驱动）。

### 5. 直接证据
- 控制台日志：`[coupon-center] loadData done: {"loading":false,"couponsLength":1}`。
- 编译后 WXML 片段：`<block wx:if="{{$root.g0>0}}">` 与 `<block wx:else>` 分别控制列表与空状态，而 `$root.g0` 未与 `coupons.length` 同步更新。

### 6. 根因分析
- uni-app 将模板中的 `coupons.length > 0` 编译为小程序端的代理变量 `$root.g0`；该代理在异步赋值 `this.coupons = aggregatedList` 后未正确更新或未挂到 data，导致条件始终不满足或未触发渲染，列表与空状态均不显示。

### 7. 解决办法
- 用 data 中的显式布尔驱动显示，避免在模板中使用会被编译成代理的表达式：增加 `showList`、`showEmpty`，在 `loadData` 的 finally 中同步赋值 `this.showList = this.coupons.length > 0`、`this.showEmpty = this.coupons.length === 0`，模板改为 `v-else-if="showList"` 与 `v-else`。

### 8. 为什么这样解决有效
- 编译后条件绑定到普通 data 字段 `showList`/`showEmpty`，小程序能正确响应 setData 更新，列表与空状态按数据正确显示。

### 9. 可复用经验（论文可引用）
- 小程序/跨端编译场景下，模板中的复杂表达式（如 `array.length > 0`）可能被编译为代理变量，若运行时未同步更新会导致「数据正确但界面不更新」；可通过**插桩日志确认数据** + **查看编译产物确认绑定**定位，并改用**显式 data 布尔**驱动视图。

---

## Bug 04：领券中心页面整页空白、loadData 未执行（自定义组件未注册）

### 1. 发生位置
- 前端用户端：`前端/点餐系统-用户端/pages/coupon-center/index.vue`
- 编译产物：`unpackage/dist/dev/mp-weixin/pages/coupon-center/index.json`（usingComponents）
- 配置：`前端/点餐系统-用户端/pages.json`（easycom）

### 1.1 代码具体位置（便于快速检索）
- 问题代码位置（修复前）：
  - 文件：`前端/点餐系统-用户端/pages/coupon-center/index.vue`
  - 模板：使用 `<coupon-header />`、`<coupon-tabs>`、`<coupon-card>`，但 script 中**无**对应 `import` 与 `components` 注册
  - 编译产物：`unpackage/dist/dev/mp-weixin/pages/coupon-center/index.json` 的 `usingComponents` 仅含 `u-icon`、`u-loading`、`u-empty`、`u-modal`，**不含** coupon-header、coupon-tabs、coupon-card
- 修复代码位置（修复后）：
  - 同上文件：增加 `import CouponHeader/CouponTabs/CouponCard from '@/components/coupon/...'` 及 `components: { CouponHeader, CouponTabs, CouponCard }`
- 检索关键词：`CouponHeader`、`CouponTabs`、`CouponCard`、`usingComponents`、`easycom`

### 2. 发生业务场景
- 业务模块：用户端领券中心（微信小程序）
- 典型操作：从「我的」等入口进入领券中心，页面仅显示头部导航和底部按钮，中间内容区完全空白，无加载中、无列表、无「暂无可领优惠券」。

### 3. 问题现象
- 预期：进入页面后出现加载中 → 有券显示列表 / 无券显示「暂无可领优惠券」。
- 实际：整页中间空白；调试信息显示 `loadData状态: 未执行`、`coupons条数=undefined` 等，即 **loadData() 未在渲染该页面的实例上执行**。

### 4. 发现方法（如何定位到根因）
- **页面内调试块**：在模板中增加固定文案与 `loading`/`showList`/`showEmpty`/`loadData状态` 等输出，确认「当前领券中心源码已生效」但 `loadData状态=未执行`，说明生命周期或实例异常。
- **核对模板与注册**：检查 `index.vue` 模板使用的自定义组件（coupon-header、coupon-tabs、coupon-card），再检查 script 中是否有 `import` 与 `components` 注册 → **无**。
- **核对 easycom**：在 `pages.json` 中全文查看 easycom，仅有 `"^u-(.*)": "uview-ui/..."`，**不匹配** coupon-header 等，故不会自动注入。
- **核对编译产物**：打开 `unpackage/dist/dev/mp-weixin/pages/coupon-center/index.json`，查看 `usingComponents`，仅含 u-* 组件，**不含** coupon-header、coupon-tabs、coupon-card。
- **结论**：微信小程序要求页面用到的自定义组件必须在**该页**的 json `usingComponents` 中声明；未声明则组件无法正确创建，页面挂载异常，导致 onLoad/loadData 未在预期实例上执行或页面不完整渲染。

### 5. 直接证据
- **源码**：`pages/coupon-center/index.vue` 模板中存在 `<coupon-header />`、`<coupon-tabs>`、`<coupon-card>`，同一文件中无 `import`、无 `components: { ... }` 注册。
- **pages.json**：`"easycom": { "custom": { "^u-(.*)": "uview-ui/components/u-$1/u-$1.vue" } }`，仅匹配 u-*，不覆盖 components/coupon 下组件。
- **编译产物 index.json**：`usingComponents` 仅列出 `u-icon`、`u-loading`、`u-empty`、`u-modal`，无 coupon-header、coupon-tabs、coupon-card。

### 6. 根因分析
- 领券中心页使用了三个自定义组件（CouponHeader、CouponTabs、CouponCard），但未在页面内显式 import 并注册。
- 项目 easycom 只配置了 uview 的 `u-*`，未配置 `components/coupon` 下的组件，编译时不会自动将上述组件写入该页的 usingComponents。
- 微信小程序运行时，页面 json 中未声明的自定义组件无法正确创建，导致页面结构/挂载异常，表现为整页空白且 loadData 未执行。

### 7. 解决办法
- 在 `pages/coupon-center/index.vue` 中**显式 import 并注册**三个组件：
  - `import CouponHeader from '@/components/coupon/CouponHeader.vue'`
  - `import CouponTabs from '@/components/coupon/CouponTabs.vue'`
  - `import CouponCard from '@/components/coupon/CouponCard.vue'`
  - `components: { CouponHeader, CouponTabs, CouponCard }`
- 重新编译后，该页的 index.json 会包含上述组件，小程序能正确解析并渲染，onLoad/loadData 正常执行。

### 8. 为什么这样解决有效
- 显式注册后，uni-app 编译会把组件写入页面的 usingComponents，小程序运行时能正确创建并挂载这些组件，页面实例与生命周期恢复正常，loadData 在正确实例上执行，列表/空状态可正常显示。

### 9. 相关修复（同页其它改进）
- **数据源与展示**：领券中心已接入会员权益（getMyPrivileges）、签到（getCheckinConfig）、活动（getCampaigns，含 reward JSON 解析）、积分商城（getPointsProducts）；活动/签到仅来自该渠道的券也会建卡展示。
- **防御性写法**：profile 可能为 null 时使用 profileSafe 取积分；coupons 用 displayCoupons 计算属性保证 v-for 始终为数组；showList/showEmpty 在 finally 中用 `Array.isArray(this.coupons)` 后的 list 赋值，避免状态与数据不一致。

### 10. 可复用经验（论文可引用）
- 小程序页面若使用自定义组件，必须在**该页**的 json `usingComponents` 中声明；easycom 仅对匹配规则内的组件自动注入，未匹配的需在页面内**显式 import + components 注册**，否则会出现「页面空白、生命周期异常」等难以从业务逻辑直接推断的现象。
- 定位时可对比：模板使用的标签名 → script 是否注册 → pages.json easycom 是否覆盖 → 编译产物 json 的 usingComponents，逐项核对得到直接证据。

