<template>
  <view class="balance-card">
    <view class="balance-card__bg"></view>
    <view class="balance-card__content">
      <view class="balance-card__top-row">
        <view>
          <view class="balance-card__label">当前余额</view>
          <view class="balance-card__amount-row">
            <text class="balance-card__currency">¥</text>
            <u-count-to
              :key="countKey"
              class="balance-card__amount"
              :start-val="0"
              :end-val="walletInfo.balance"
              :decimals="2"
              duration="800"
            />
          </view>
        </view>
        <view class="balance-card__meta">
          <view class="balance-card__meta-label">累计充值</view>
          <view class="balance-card__meta-value">¥{{ walletInfo.totalRecharged.toFixed(2) }}</view>
        </view>
      </view>
      <view class="balance-card__bottom-row">
        <view class="balance-card__id">
          <text class="balance-card__id-label">会员ID</text>
          <text class="balance-card__id-value">{{ memberId }}</text>
        </view>
        <u-icon name="reload" color="#FFE082" size="30" @click="$emit('refresh')"></u-icon>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'BalanceCard',
  props: {
    walletInfo: {
      type: Object,
      required: true
    },
    countKey: {
      type: [Number, String],
      default: 0
    },
    memberId: {
      type: String,
      default: '1001 8888'
    }
  }
}
</script>

<style scoped lang="scss">
.balance-card {
  position: relative;
  margin: 24rpx 30rpx 16rpx;
  border-radius: 24rpx;
  overflow: hidden;

  &__bg {
    height: 220rpx;
    background: radial-gradient(circle at 0 0, #ffcc80, transparent 55%),
      radial-gradient(circle at 100% 100%, #ffe082, transparent 55%),
      linear-gradient(135deg, #212121 0%, #424242 40%, #ff9800 100%);
  }

  &__content {
    position: absolute;
    left: 0;
    right: 0;
    top: 0;
    bottom: 0;
    padding: 30rpx 28rpx 24rpx;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
  }

  &__top-row {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
  }

  &__label {
    font-size: 24rpx;
    color: #ffe0b2;
    margin-bottom: 6rpx;
  }

  &__amount-row {
    display: flex;
    align-items: baseline;
  }

  &__currency {
    font-size: 30rpx;
    color: #ffffff;
    margin-right: 4rpx;
  }

  &__amount {
    font-size: 52rpx;
    font-weight: 700;
    color: #ffffff;
  }

  &__meta {
    align-items: flex-end;
    display: flex;
    flex-direction: column;
  }

  &__meta-label {
    font-size: 22rpx;
    color: #ffecb3;
    margin-bottom: 4rpx;
  }

  &__meta-value {
    font-size: 26rpx;
    color: #ffffff;
    font-weight: 500;
  }

  &__bottom-row {
    margin-top: 20rpx;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  &__id {
    display: flex;
    flex-direction: column;
  }

  &__id-label {
    font-size: 20rpx;
    color: #ffecb3;
    margin-bottom: 2rpx;
  }

  &__id-value {
    font-size: 24rpx;
    letter-spacing: 4rpx;
    color: #ffffff;
  }
}
</style>

