<template>
  <view class="page-coupon-center">
    <!-- 头部 -->
    <coupon-header />

    <!-- 即将过期提示 -->
    <view
      v-if="soonExpireCoupon"
      class="expire-tip"
      @click="goUseSoonExpire"
    >
      <view class="expire-tip__left">
        <u-icon name="clock" color="#FF7043" size="32" />
        <view class="expire-tip__texts">
          <text class="expire-tip__title">
            您有一张 ¥{{ soonExpireCoupon.value }} 优惠券即将过期
          </text>
          <text class="expire-tip__subtitle">快去下单使用，别浪费啦～</text>
        </view>
      </view>
      <view class="expire-tip__right">
        <text class="expire-tip__action">去使用 ></text>
      </view>
    </view>

    <!-- 分类 Tabs -->
    <coupon-tabs
      :categories="categories"
      :active-id.sync="activeCategoryId"
    />

    <!-- 列表 -->
    <scroll-view
      class="coupon-list"
      scroll-y
      :style="{ height: listHeight }"
    >
      <view v-if="filteredCoupons.length">
        <coupon-card
          v-for="item in filteredCoupons"
          :key="item.id"
          :coupon="item"
          :loading="claimingId === item.id"
          @action="handleCouponAction"
        />
      </view>
      <view v-else class="coupon-empty">
        <u-empty
          text="暂无可领优惠券"
          mode="coupon"
        ></u-empty>
      </view>
      <view class="bottom-gap" />
    </scroll-view>

    <!-- 底部悬浮条 -->
    <view class="bottom-bar">
      <view class="bottom-bar__inner" @click="goMyCoupons">
        <u-icon name="coupon" color="#ffffff" size="32" />
        <text class="bottom-bar__text">查看我的优惠券</text>
      </view>
    </view>

    <!-- 领取成功弹窗 -->
    <u-modal
      v-model="showSuccessModal"
      :show-cancel-button="true"
      confirm-text="去下单"
      cancel-text="再逛逛"
      title="领取成功"
      @confirm="goOrder"
    >
      <view class="success-content">
        <text class="success-content__title">
          恭喜获得 ¥{{ successAmount }} 优惠券
        </text>
        <text class="success-content__subtitle">
          已放入“我的优惠券”，下单自动抵扣
        </text>
      </view>
    </u-modal>
  </view>
</template>

<script>
export default {
  name: 'CouponCenterPage',
  data() {
    return {
      categories: [
        { id: 'recommend', name: '推荐', key: 'all' },
        { id: 'delivery', name: '外卖专用', key: 'delivery' },
        { id: 'dinein', name: '堂食专用', key: 'dinein' },
        { id: 'new', name: '新人专享', key: 'new' },
        { id: 'flash', name: '限时秒杀', key: 'flash' }
      ],
      activeCategoryId: 'recommend',
      coupons: [],
      claimingId: '',
      showSuccessModal: false,
      successAmount: 0,
      listHeight: 'calc(100vh - 260rpx)'
    }
  },
  computed: {
    filteredCoupons() {
      const current = this.categories.find(c => c.id === this.activeCategoryId)
      if (!current || current.key === 'all') {
        return this.sortedCoupons
      }
      return this.sortedCoupons.filter(item => item.categoryKey === current.key)
    },
    sortedCoupons() {
      const soonExpireIds = this.soonExpireCoupon ? [this.soonExpireCoupon.id] : []
      const list = [...this.coupons]
      list.sort((a, b) => {
        if (soonExpireIds.includes(a.id) && !soonExpireIds.includes(b.id)) return -1
        if (!soonExpireIds.includes(a.id) && soonExpireIds.includes(b.id)) return 1
        return 0
      })
      return list
    },
    soonExpireCoupon() {
      const now = Date.now()
      const threeDays = 3 * 24 * 60 * 60 * 1000
      const claimedList = this.coupons.filter(
        item => item.status === 'claimed'
      )
      const soon = claimedList
        .map(item => {
          const end = new Date(item.endTime.replace(/-/g, '/')).getTime()
          return { item, end }
        })
        .filter(x => x.end > now && x.end - now <= threeDays)
        .sort((a, b) => a.end - b.end)
      return soon.length ? soon[0].item : null
    }
  },
  onLoad() {
    this.initMockData()
  },
  methods: {
    initMockData() {
      const today = new Date()
      const formatDate = (offset) => {
        const d = new Date(today.getTime() + offset * 24 * 60 * 60 * 1000)
        const y = d.getFullYear()
        const m = `${d.getMonth() + 1}`.padStart(2, '0')
        const day = `${d.getDate()}`.padStart(2, '0')
        return `${y}-${m}-${day}`
      }

      this.coupons = [
        {
          id: 'c1',
          type: 'cash',
          title: '全场通用立减券',
          subTitle: '满30元可用',
          value: 10,
          description: '限本店堂食/外卖订单使用，每单限用一张，不可与其他活动叠加。',
          startTime: formatDate(0),
          endTime: formatDate(7),
          status: 'can_claim',
          percentageClaimed: 85,
          limitPerUser: 1,
          categoryKey: 'delivery'
        },
        {
          id: 'c2',
          type: 'discount',
          title: '周末堂食折扣券',
          subTitle: '满100元可享 8.5 折',
          value: 0.85,
          description: '周五至周日堂食可用，酒水、套餐不参与折扣。',
          startTime: formatDate(0),
          endTime: formatDate(3),
          status: 'claimed',
          percentageClaimed: 60,
          limitPerUser: 2,
          categoryKey: 'dinein'
        },
        {
          id: 'c3',
          type: 'cash',
          title: '新人专享红包',
          subTitle: '新用户首单满20元可用',
          value: 15,
          description: '仅限注册7天内新用户使用，每人限领1次。',
          startTime: formatDate(0),
          endTime: formatDate(10),
          status: 'can_claim',
          percentageClaimed: 30,
          limitPerUser: 1,
          categoryKey: 'new'
        },
        {
          id: 'c4',
          type: 'cash',
          title: '夜宵档外卖券',
          subTitle: '满40元立减12元',
          value: 12,
          description: '每日 21:00 - 次日 02:00 可用，部分热销商品参与。',
          startTime: formatDate(0),
          endTime: formatDate(1),
          status: 'fully_claimed',
          percentageClaimed: 100,
          limitPerUser: 1,
          categoryKey: 'delivery'
        },
        {
          id: 'c5',
          type: 'cash',
          title: '限时秒杀神券',
          subTitle: '满60元立减20元',
          value: 20,
          description: '每日限量发放，先到先得，用完即止。',
          startTime: formatDate(-1),
          endTime: formatDate(2),
          status: 'can_claim',
          percentageClaimed: 92,
          limitPerUser: 1,
          categoryKey: 'flash'
        }
      ]
    },
    handleCouponAction(coupon) {
      if (coupon.status === 'claimed') {
        this.goOrder()
        return
      }
      if (coupon.status !== 'can_claim') return

      this.claimingId = coupon.id
      setTimeout(() => {
        this.coupons = this.coupons.map(item =>
          item.id === coupon.id
            ? { ...item, status: 'claimed' }
            : item
        )
        this.claimingId = ''
        this.successAmount = coupon.value
        this.showSuccessModal = true
      }, 800)
    },
    goOrder() {
      uni.switchTab({
        url: '/pages/order/order'
      })
    },
    goMyCoupons() {
      uni.switchTab({
        url: '/pages/my/my'
      })
    },
    goUseSoonExpire() {
      this.goOrder()
    }
  }
}
</script>

<style scoped lang="scss">
.page-coupon-center {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.coupon-list {
  padding-top: 8rpx;
}

.coupon-empty {
  padding: 80rpx 0;
}

.bottom-gap {
  height: 140rpx;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 16rpx 30rpx 32rpx;
  background: linear-gradient(180deg, rgba(245, 247, 250, 0), #f5f7fa);

  &__inner {
    height: 80rpx;
    border-radius: 999rpx;
    background: linear-gradient(135deg, #1976d2, #64b5f6);
    display: flex;
    align-items: center;
    justify-content: center;
  }

  &__text {
    margin-left: 12rpx;
    font-size: 26rpx;
    color: #ffffff;
    font-weight: 500;
  }
}

.expire-tip {
  margin: 0 30rpx 8rpx;
  padding: 16rpx 20rpx;
  border-radius: 18rpx;
  background-color: #fff3e0;
  display: flex;
  align-items: center;
  justify-content: space-between;

  &__left {
    display: flex;
    align-items: center;
  }

  &__texts {
    margin-left: 12rpx;
    display: flex;
    flex-direction: column;
  }

  &__title {
    font-size: 24rpx;
    color: #e65100;
    margin-bottom: 4rpx;
  }

  &__subtitle {
    font-size: 22rpx;
    color: #a1887f;
  }

  &__right {
    font-size: 24rpx;
    color: #e65100;
  }

  &__action {
    font-weight: 500;
  }
}

.success-content {
  padding: 20rpx 10rpx 10rpx;
  text-align: center;

  &__title {
    font-size: 30rpx;
    font-weight: 600;
    color: #333333;
    margin-bottom: 10rpx;
  }

  &__subtitle {
    font-size: 24rpx;
    color: #999999;
  }
}
</style>

