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
        {{ subtitleText }}
      </view>
      <view class="coupon-header__banner">
        <view class="coupon-header__banner-left">
          <text class="coupon-header__banner-main">下单前先领券</text>
          <text class="coupon-header__banner-sub">{{ avgSavingText }}</text>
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
  name: 'CouponHeader',
  props: {
    /** 当前可领券中的最高面额（元），用于展示“最高省 ¥xx” */
    maxSaving: { type: Number, default: 0 },
    /** 当前可领券的平均面额（元），用于展示“平均每单可省 ¥xx” */
    avgSaving: { type: Number, default: 0 }
  },
  computed: {
    subtitleText() {
      const n = this.maxSaving != null && this.maxSaving > 0 ? Number(this.maxSaving) : 0
      if (n > 0) {
        const str = n % 1 === 0 ? String(n) : n.toFixed(2)
        return '今日好券已更新，最高省 ¥' + str
      }
      return '今日好券已更新，先领再用更划算'
    },
    avgSavingText() {
      const n = this.avgSaving != null && this.avgSaving > 0 ? Number(this.avgSaving) : 0
      if (n > 0) {
        const str = n % 1 === 0 ? String(n) : n.toFixed(2)
        return '平均每单可省 ¥' + str
      }
      return '领券下单立减'
    }
  }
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

