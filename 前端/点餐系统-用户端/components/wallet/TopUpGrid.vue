<template>
  <view class="topup-grid">
    <view class="topup-grid__header">
      <view class="topup-grid__title-row">
        <text class="topup-grid__title">充值优惠</text>
        <view class="topup-grid__tag">
          <u-icon name="fire" color="#FF7043" size="26" />
          <text class="topup-grid__tag-text">热门推荐</text>
        </view>
      </view>
      <text class="topup-grid__subtitle">充得越多，赠送越多</text>
    </view>

    <view class="topup-grid__content">
      <view class="topup-grid__row">
        <view
          v-for="option in options"
          :key="option.id"
          class="topup-card"
          :class="{
            'topup-card--active': option.id === selectedId,
            'topup-card--custom': option.isCustom
          }"
          @click="handleSelect(option)"
        >
          <view class="topup-card__tag" v-if="option.tag">
            <text class="topup-card__tag-text">{{ option.tag }}</text>
          </view>

          <view v-if="!option.isCustom" class="topup-card__main">
            <view class="topup-card__amount">充 ¥{{ option.amount }}</view>
            <view class="topup-card__bonus" v-if="option.bonus > 0">
              送 ¥{{ option.bonus }}
            </view>
            <view class="topup-card__desc" v-else>无额外赠送</view>
          </view>

          <view v-else class="topup-card__main">
            <view class="topup-card__amount">自定义金额</view>
            <view class="topup-card__input-wrap">
              <u-input
                v-model="innerCustomAmount"
                type="number"
                placeholder="输入金额"
                border="none"
                input-align="center"
                @input="onCustomInput"
              />
            </view>
            <view class="topup-card__desc">单笔最低 ¥1 起充</view>
          </view>

          <view
            v-if="option.id === selectedId"
            class="topup-card__check"
          >
            <u-icon name="checkmark" color="#FFC107" size="24" />
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  name: 'TopUpGrid',
  props: {
    options: {
      type: Array,
      default: () => []
    },
    selectedId: {
      type: String,
      default: ''
    },
    customAmount: {
      type: Number,
      default: 0
    }
  },
  data() {
    return {
      innerCustomAmount: this.customAmount ? String(this.customAmount) : ''
    }
  },
  watch: {
    customAmount(newVal) {
      this.innerCustomAmount = newVal ? String(newVal) : ''
    }
  },
  methods: {
    handleSelect(option) {
      this.$emit('update:selectedId', option.id)
      if (!option.isCustom) return
      if (!this.innerCustomAmount) {
        this.$emit('update:customAmount', 0)
      }
    },
    onCustomInput(val) {
      const num = Number(val)
      this.innerCustomAmount = val
      this.$emit('update:selectedId', 'custom')
      this.$emit('update:customAmount', isNaN(num) ? 0 : num)
    }
  }
}
</script>

<style scoped lang="scss">
.topup-grid {
  margin: 8rpx 30rpx 10rpx;

  &__header {
    margin-bottom: 12rpx;
  }

  &__title-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 4rpx;
  }

  &__title {
    font-size: 30rpx;
    font-weight: 600;
    color: #333333;
  }

  &__tag {
    padding: 4rpx 12rpx;
    border-radius: 999rpx;
    background-color: #fff3e0;
    display: flex;
    align-items: center;
  }

  &__tag-text {
    margin-left: 4rpx;
    font-size: 22rpx;
    color: #ff7043;
  }

  &__subtitle {
    font-size: 22rpx;
    color: #999999;
  }

  &__content {
    margin-top: 8rpx;
  }

  &__row {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
  }
}

.topup-card {
  position: relative;
  width: 31%;
  margin-bottom: 16rpx;
  padding: 18rpx 10rpx 16rpx;
  border-radius: 18rpx;
  background-color: #ffffff;
  border-width: 2rpx;
  border-style: solid;
  border-color: #eeeeee;
  box-sizing: border-box;
  box-shadow: 0 4rpx 10rpx rgba(0, 0, 0, 0.02);

  &__main {
    align-items: center;
    display: flex;
    flex-direction: column;
  }

  &__amount {
    font-size: 26rpx;
    font-weight: 600;
    color: #333333;
    margin-bottom: 6rpx;
  }

  &__bonus {
    font-size: 24rpx;
    color: #e53935;
    margin-bottom: 4rpx;
  }

  &__desc {
    font-size: 20rpx;
    color: #999999;
  }

  &__input-wrap {
    margin: 4rpx 0 2rpx;
    width: 100%;
    padding: 6rpx 8rpx;
    border-radius: 12rpx;
    background-color: #f5f7fa;
  }

  &__tag {
    position: absolute;
    right: 0;
    top: 0;
    padding: 4rpx 12rpx 4rpx 10rpx;
    border-radius: 0 16rpx 0 12rpx;
    background: linear-gradient(135deg, #ff7043, #ff5252);
  }

  &__tag-text {
    font-size: 20rpx;
    color: #ffffff;
  }

  &__check {
    position: absolute;
    right: 8rpx;
    bottom: 8rpx;
  }
}

.topup-card--active {
  border-color: #ffc107;
  background-color: #fff8e1;
}

.topup-card--custom .topup-card__amount {
  font-size: 24rpx;
}
</style>

