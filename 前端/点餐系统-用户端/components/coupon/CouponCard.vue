<template>
  <view class="coupon-card" :class="cardClass">
    <view class="coupon-card__main">
      <view class="coupon-card__left">
        <view class="coupon-card__amount-wrapper">
          <text v-if="coupon.type === 'cash'" class="coupon-card__currency">¥</text>
          <text class="coupon-card__amount">
            {{ displayValue }}
          </text>
          <text v-if="coupon.type === 'cash'" class="coupon-card__unit">券</text>
          <text v-else-if="coupon.type === 'discount'" class="coupon-card__unit">折</text>
        </view>
        <view class="coupon-card__limit">
          {{ coupon.subTitle }}
        </view>
      </view>

      <view class="coupon-card__divider">
        <view class="coupon-card__divider-line"></view>
        <view class="coupon-card__divider-hole coupon-card__divider-hole--top"></view>
        <view class="coupon-card__divider-hole coupon-card__divider-hole--bottom"></view>
      </view>

      <view class="coupon-card__content">
        <view class="coupon-card__title">{{ coupon.title }}</view>
        <view v-if="(channels || []).length" class="coupon-card__channels">
          <text
            v-for="(ch, idx) in (channels || [])"
            :key="idx"
            class="coupon-card__channel-tag"
          >{{ ch.label != null ? ch.label : (ch.name || '') }}</text>
        </view>
        <view class="coupon-card__desc">
          {{ rangeText }}
        </view>
        <view class="coupon-card__time" v-if="coupon.endTime">
          有效期至 {{ coupon.endTime }}
        </view>

        <view v-if="coupon.percentageClaimed" class="coupon-card__progress">
          <u-line-progress
            :percent="coupon.percentageClaimed"
            height="16"
            active-color="#ff7043"
            :show-percent="false"
            :striped="true"
          />
          <text class="coupon-card__progress-text">{{ coupon.percentageClaimed }}% 已抢</text>
        </view>
      </view>

      <view class="coupon-card__action">
        <u-button
          :type="buttonType || 'default'"
          :plain="isPlain"
          size="mini"
          :disabled="isDisabled"
          :loading="loading"
          shape="circle"
          @click.stop="onClick"
        >
          {{ buttonText }}
        </u-button>
        <view class="coupon-card__tag" v-if="statusTag">
          <text class="coupon-card__tag-text">{{ statusTag }}</text>
        </view>
      </view>
    </view>

    <view
      v-if="coupon.description"
      class="coupon-card__footer"
      @click="toggleDetail"
    >
      <view class="coupon-card__footer-left">
        <text class="coupon-card__footer-text">使用规则</text>
        <u-icon
          :name="showDetail ? 'arrow-up' : 'arrow-down'"
          size="28"
          color="#999"
        ></u-icon>
      </view>
      <view v-if="showDetail" class="coupon-card__detail">
        {{ coupon.description }}
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'CouponCard',
  props: {
    coupon: {
      type: Object,
      required: true
    },
    channels: {
      type: Array,
      default: () => []
    },
    loading: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      showDetail: false
    }
  },
  computed: {
    displayValue() {
      if (this.coupon.type === 'discount') {
        return (this.coupon.value * 10).toFixed(1)
      }
      return this.coupon.value
    },
    rangeText() {
      return this.coupon.subTitle || '全场通用'
    },
    cardClass() {
      return `coupon-card--${this.coupon.status}`
    },
    buttonText() {
      if (this.coupon.status === 'claimed') return '去使用'
      if (this.coupon.status === 'fully_claimed') return '已抢完'
      if (this.coupon.status === 'expired') return '已过期'
      if (this.coupon.status === 'can_claim' && this.coupon.primaryChannel) {
        if (this.coupon.primaryChannel.action === 'exchange') return '积分兑换'
        if (this.coupon.primaryChannel.action === 'activity') return '去参与'
      }
      return '立即领取'
    },
    buttonType() {
      const status = this.coupon && this.coupon.status
      if (status === 'claimed') return 'primary'
      if (status === 'can_claim') return 'error'
      return 'default'
    },
    isPlain() {
      return this.coupon.status === 'claimed'
    },
    isDisabled() {
      return this.coupon.status === 'fully_claimed' || this.coupon.status === 'expired'
    },
    statusTag() {
      if (this.coupon.status === 'claimed') return '已领取'
      if (this.coupon.status === 'fully_claimed') return '已抢光'
      if (this.coupon.status === 'expired') return '已失效'
      return ''
    }
  },
  methods: {
    onClick() {
      if (this.isDisabled) return
      this.$emit('action', this.coupon)
    },
    toggleDetail() {
      this.showDetail = !this.showDetail
    }
  }
}
</script>

<style scoped lang="scss">
/* 券卡片模板：仅负责单卡展示，间距固定，由父级列表 v-for 调用即可 */
.coupon-card {
  margin-bottom: 24rpx;
  border-radius: 24rpx;
  overflow: hidden;
  background-color: #ffffff;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.06);

  &__main {
    flex-direction: row;
    display: flex;
    align-items: stretch;
    min-height: 160rpx;
    padding: 28rpx 24rpx;
  }

  &__left {
    width: 180rpx;
    flex-shrink: 0;
    padding-right: 20rpx;
    display: flex;
    flex-direction: column;
    justify-content: center;
  }

  &__amount-wrapper {
    flex-direction: row;
    display: flex;
    align-items: baseline;
  }

  &__currency {
    font-size: 28rpx;
    color: #ffffff;
    margin-right: 4rpx;
  }

  &__amount {
    font-size: 50rpx;
    font-weight: bold;
    color: #ffffff;
  }

  &__unit {
    font-size: 22rpx;
    color: #ffe0b2;
    margin-left: 4rpx;
  }

  &__limit {
    font-size: 22rpx;
    color: #ffebee;
    margin-top: 10rpx;
  }

  &__divider {
    width: 2rpx;
    flex-shrink: 0;
    position: relative;
    margin-right: 20rpx;
  }

  &__divider-line {
    border-left-width: 2rpx;
    border-left-style: dashed;
    border-left-color: rgba(255, 255, 255, 0.6);
    height: 100%;
  }

  &__divider-hole {
    position: absolute;
    left: -18rpx;
    width: 36rpx;
    height: 36rpx;
    border-radius: 50%;
    background-color: #f5f7fa;
  }

  &__divider-hole--top {
    top: -18rpx;
  }

  &__divider-hole--bottom {
    bottom: -18rpx;
  }

  &__content {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    justify-content: center;
  }

  &__title {
    font-size: 28rpx;
    font-weight: 600;
    color: #333333;
    margin-bottom: 8rpx;
  }

  &__desc {
    font-size: 24rpx;
    color: #999999;
    margin-bottom: 6rpx;
  }

  &__channels {
    display: flex;
    flex-wrap: wrap;
    gap: 8rpx;
    margin-top: 8rpx;
  }

  &__channel-tag {
    font-size: 20rpx;
    color: rgba(255, 255, 255, 0.95);
    background: rgba(255, 255, 255, 0.2);
    padding: 6rpx 12rpx;
    border-radius: 8rpx;
  }

  &__time {
    font-size: 22rpx;
    color: #bbbbbb;
  }

  &__progress {
    margin-top: 12rpx;
    display: flex;
    align-items: center;
  }

  &__progress-text {
    font-size: 22rpx;
    color: #ff7043;
    margin-left: 12rpx;
  }

  &__action {
    width: 170rpx;
    flex-shrink: 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
  }

  &__tag {
    margin-top: 12rpx;
    padding: 6rpx 12rpx;
    border-radius: 999rpx;
    background-color: rgba(255, 255, 255, 0.2);
  }

  &__tag-text {
    font-size: 20rpx;
    color: #ffffff;
  }

  &__footer {
    padding: 12rpx 24rpx 20rpx;
    background-color: #ffffff;
    border-top-width: 1rpx;
    border-top-style: solid;
    border-top-color: #f0f0f0;
  }

  &__footer-left {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  &__footer-text {
    font-size: 24rpx;
    color: #999999;
  }

  &__detail {
    font-size: 22rpx;
    color: #999999;
    margin-top: 10rpx;
    line-height: 1.6;
  }
}

.coupon-card--can_claim {
  background: linear-gradient(135deg, #ff7043, #ff5252);

  .coupon-card__desc {
    color: rgba(255, 255, 255, 0.95);
  }

  .coupon-card__time {
    color: rgba(255, 255, 255, 0.85);
  }
}

.coupon-card--claimed {
  background: linear-gradient(135deg, #1976d2, #64b5f6);

  .coupon-card__limit {
    color: #e3f2fd;
  }
}

.coupon-card--fully_claimed,
.coupon-card--expired {
  background: #f0f0f0;

  .coupon-card__amount,
  .coupon-card__currency,
  .coupon-card__unit,
  .coupon-card__limit {
    color: #b0bec5;
  }

  .coupon-card__divider-line {
    border-left-color: rgba(255, 255, 255, 0.5);
  }
}
</style>

