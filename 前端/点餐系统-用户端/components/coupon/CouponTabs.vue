<template>
  <view class="coupon-tabs">
    <u-sticky offset-top="0">
      <view class="coupon-tabs__wrapper">
        <scroll-view scroll-x class="coupon-tabs__scroll" show-scrollbar="false">
          <view class="coupon-tabs__list">
            <view
              v-for="item in categories"
              :key="item.id"
              class="coupon-tabs__item"
              :class="{ 'coupon-tabs__item--active': item.id === activeId }"
              @click="onChange(item.id)"
            >
              <text class="coupon-tabs__item-text">{{ item.name }}</text>
            </view>
          </view>
        </scroll-view>
      </view>
    </u-sticky>
  </view>
</template>

<script>
export default {
  name: 'CouponTabs',
  props: {
    categories: {
      type: Array,
      default: () => []
    },
    activeId: {
      type: String,
      default: ''
    }
  },
  methods: {
    onChange(id) {
      if (id === this.activeId) return
      this.$emit('update:activeId', id)
      this.$emit('change', id)
    }
  }
}
</script>

<style scoped lang="scss">
.coupon-tabs {
  &__wrapper {
    background-color: #f5f7fa;
    padding: 0 30rpx 12rpx;
  }

  &__scroll {
    white-space: nowrap;
  }

  &__list {
    display: flex;
    flex-direction: row;
  }

  &__item {
    padding: 14rpx 28rpx;
    margin-right: 16rpx;
    border-radius: 999rpx;
    background-color: #ffffff;
    font-size: 24rpx;
    color: #666666;
  }

  &__item--active {
    background: linear-gradient(135deg, #ff7043, #ff5252);
    color: #ffffff;
    font-weight: 600;
  }

  &__item-text {
    white-space: nowrap;
  }
}
</style>

