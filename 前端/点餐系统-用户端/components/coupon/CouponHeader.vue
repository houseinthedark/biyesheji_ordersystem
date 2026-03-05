<template>
  <view class="coupon-header">
    <view class="coupon-header__card">
      <view class="coupon-header__title-row">
        <text class="coupon-header__title">领券中心</text>
        <view class="coupon-header__tag">
          <text class="coupon-header__tag-text">今日好券</text>
        </view>
      </view>
      <view class="coupon-header__subtitle">
        今日好券已更新，最高省 ¥50
      </view>
      <view class="coupon-header__banner">
        <view class="coupon-header__banner-left">
          <text class="coupon-header__banner-main">下单前先领券</text>
          <text class="coupon-header__banner-sub">平均每单可省 ¥12.6</text>
        </view>
        <view class="coupon-header__banner-right">
          <view class="coupon-header__badge">
            <text class="coupon-header__badge-text">省钱攻略</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'CouponHeader'
}
</script>

<style lang="scss" scoped>
.coupon-header {
  padding: 24rpx 30rpx 16rpx;

  &__card {
    background: #ffffff;
    border-radius: 24rpx;
    padding: 32rpx 28rpx 26rpx;
    box-shadow: 0 12rpx 32rpx rgba(0, 0, 0, 0.04);
  }

  &__title-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12rpx;
  }

  &__title {
    font-size: 34rpx;
    font-weight: bold;
    color: #333333;
  }

  &__tag {
    padding: 4rpx 14rpx;
    border-radius: 999rpx;
    background: linear-gradient(135deg, #ff7043, #ff5252);
  }

  &__tag-text {
    font-size: 20rpx;
    color: #ffffff;
  }

  &__subtitle {
    font-size: 24rpx;
    color: #999999;
    margin-bottom: 18rpx;
  }

  &__banner {
    border-radius: 20rpx;
    padding: 18rpx 20rpx;
    background: linear-gradient(135deg, #ffe0b2, #fff3e0);
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  &__banner-left {
    display: flex;
    flex-direction: column;
  }

  &__banner-main {
    font-size: 26rpx;
    font-weight: 600;
    color: #e65100;
    margin-bottom: 6rpx;
  }

  &__banner-sub {
    font-size: 22rpx;
    color: #a1887f;
  }

  &__banner-right {
    display: flex;
    align-items: center;
  }

  &__badge {
    padding: 10rpx 20rpx;
    border-radius: 999rpx;
    background-color: #ffffff;
  }

  &__badge-text {
    font-size: 22rpx;
    font-weight: 500;
    color: #ff7043;
  }
}
</style>

