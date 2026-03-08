# 领券中心页面空白 Bug - 直接证据与修复

## 发现方法（如何定位到根因）

1. **插桩输出日志**
   - 在 `loadData()` 的 `finally` 中增加：`console.log('[coupon-center] loadData done: ' + JSON.stringify({ loading: this.loading, couponsLength: this.coupons.length }))`，便于在微信开发者工具控制台直接复制查看。
   - 复现后得到：`loadData done: {"loading":false,"couponsLength":1}`。
   - **结论**：数据层正确（loading 已变为 false、coupons 长度为 1），排除接口或赋值逻辑问题，问题在**视图未随数据更新**。

2. **查看编译产物**
   - 打开 uni-app 编译输出：`前端/点餐系统-用户端/unpackage/dist/dev/mp-weixin/pages/coupon-center/index.wxml`。
   - 搜索列表/空状态相关条件，发现模板中的 `v-else-if="coupons.length > 0"` 被编译为 `wx:if="{{$root.g0>0}}"`，即依赖**代理变量 `$root.g0`**，而非直接绑定 `coupons.length`。
   - **结论**：小程序端依赖的 `$root.g0` 在异步更新后未正确更新或未挂到 data，导致列表与空状态都不渲染。

3. **归纳**
   - 通过「插桩日志」确认数据正确，通过「查看编译后 WXML」确认条件被编译成代理变量导致不更新，二者结合得到根因与修复方向（改用 data 显式布尔驱动）。

## 直接证据

### 1. 编译产物

编译后的 **`unpackage/dist/dev/mp-weixin/pages/coupon-center/index.wxml`** 中，列表/空状态的显示条件被编译为：

```xml
<block wx:else>
  <block wx:if="{{$root.g0>0}}">
    <view class="coupon-list-inner"> ... 列表 ...
  </block>
  <block wx:else>
    <view class="coupon-empty"> ... 暂无可领优惠券 ...
  </block>
</block>
```

即：**列表是否展示由 `$root.g0>0` 决定**，而不是由页面里的 `coupons.length > 0` 直接绑定。

### 2. 根因

- 模板里写的是 `v-else-if="coupons.length > 0"`，uni-app 编译到小程序时会把该表达式转成**代理变量 `$root.g0`**（或类似内部变量）。
- 在小程序运行时，**`$root.g0` 未随 `this.coupons` 的异步更新而更新**，或未正确挂到 data 上，导致：
  - 有数据时 `$root.g0` 仍为 0 或 undefined → 不显示列表；
  - 同时“空状态”依赖同一套条件分支，也可能不显示。
- 控制台已有 `loadData done: {"loading":false,"couponsLength":1}`，说明 **data 层正确**，问题在**模板条件在 mp 端的编译/运行方式**。

## 修复方案

改为**用 data 里的显式布尔驱动显示**，不再在模板里写 `coupons.length > 0`，避免被编译成 `$root.g0`：

1. **data 增加**
   - `showList: false`
   - `showEmpty: true`

2. **loadData 的 finally 里同步更新**
   - `this.showList = this.coupons.length > 0`
   - `this.showEmpty = this.coupons.length === 0`

3. **模板改为**
   - `v-else-if="showList"` 显示列表；
   - `v-else` 显示空状态（不再用 `coupons.length` 或任何会变成 `$root.g0` 的表达式）。

这样编译后条件会绑定到 `showList` / `showEmpty` 等普通 data 字段，小程序能正确响应数据更新，列表与“暂无可领优惠券”都会按数据正常显示。

## 涉及文件

- `前端/点餐系统-用户端/pages/coupon-center/index.vue`：data、loadData、模板条件。
