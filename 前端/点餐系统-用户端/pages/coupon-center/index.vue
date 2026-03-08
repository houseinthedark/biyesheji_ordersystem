<template>
  <view class="page-coupon-center">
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

    <!-- 列表：用 data.coupons 直接驱动，scroll-view 内单根节点保证 mp 下正常渲染 -->
    <scroll-view
      class="coupon-list"
      scroll-y
      :style="{ height: listHeight }"
    >
      <view class="coupon-list-body">
        <view v-if="loading" class="coupon-loading">
          <u-loading mode="circle" size="40" />
          <text class="coupon-loading__text">加载中...</text>
        </view>
        <view v-else-if="showList" class="coupon-list-inner">
          <coupon-card
            v-for="item in displayCoupons"
            :key="item.id"
            :coupon="item"
            :channels="item.channels || []"
            :loading="claimingId === item.id"
            @action="handleCouponAction"
          />
        </view>
        <view v-else-if="showEmpty || !showList" class="coupon-empty">
          <u-empty
            text="暂无可领优惠券"
            mode="coupon"
          ></u-empty>
        </view>
        <view class="bottom-gap" />
      </view>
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
import {
  getCouponTemplates,
  claimCoupon,
  getMyCoupons,
  getPointsProducts,
  getMyExchangeRecords,
  getCampaigns,
  getProfile,
  getMyPrivileges,
  claimPrivilege,
  getCheckinConfig
} from '@/common/api.js'
// 显式导入并同步引用，避免微信小程序「代码依赖分析」忽略导致 CouponCard.js 无法被引用
import CouponTabs from '../../components/coupon/CouponTabs.vue'
import CouponCard from '../../components/coupon/CouponCard.vue'

export default {
  name: 'CouponCenterPage',
  components: {
    CouponTabs,
    CouponCard
  },
  data() {
    return {
      categories: [
        { id: 'recommend', name: '推荐', key: 'all' }
      ],
      activeCategoryId: 'recommend',
      coupons: [],
      myCoupons: [],
      claimingId: '',
      showSuccessModal: false,
      successAmount: 0,
      listHeight: '400px',
      loading: false,
      showList: false,
      showEmpty: true
    }
  },
  computed: {
    displayCoupons() {
      return Array.isArray(this.coupons) ? this.coupons : []
    },
    filteredCoupons() {
      return this.sortedCoupons
    },
    sortedCoupons() {
      return [...this.coupons]
    },
    soonExpireCoupon() {
      const now = Date.now()
      const threeDays = 3 * 24 * 60 * 60 * 1000
      const unused = (this.myCoupons || []).filter(
        item => item.displayStatus === 'unused' || item.status === 'unused'
      )
      const withEnd = unused
        .map(item => {
          const endStr = item.validEnd || item.valid_end
          const end = endStr ? new Date(String(endStr).replace(/-/g, '/')).getTime() : 0
          return { item, end }
        })
        .filter(x => x.end > now && x.end - now <= threeDays)
        .sort((a, b) => a.end - b.end)
      if (withEnd.length === 0) return null
      const uc = withEnd[0].item
      const val = uc.couponValue != null ? Number(uc.couponValue) : 0
      return {
        id: uc.couponId || uc.id,
        value: val % 1 === 0 ? val : val.toFixed(2),
        validEnd: withEnd[0].end
      }
    }
  },
  onLoad() {
    try {
      let h = 400
      if (typeof wx !== 'undefined' && typeof wx.getWindowInfo === 'function') {
        const win = wx.getWindowInfo()
        if (win && win.windowHeight) h = Math.max(200, win.windowHeight - 120)
      } else {
        const sys = uni.getSystemInfoSync()
        if (sys && sys.windowHeight) h = Math.max(200, sys.windowHeight - 120)
      }
      this.listHeight = h + 'px'
    } catch (e) {}
    this.loadData()
  },
  onShow() {
    this.loadData()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const [templates, myList, pointsProducts, exchangeRecords, campaigns, profile, myPrivileges, checkinConfig] = await Promise.all([
          getCouponTemplates().catch(() => []),
          getMyCoupons().catch(() => []),
          getPointsProducts().catch(() => []),
          getMyExchangeRecords().catch(() => []),
          getCampaigns().catch(() => []),
          getProfile().catch(() => ({})),
          getMyPrivileges().catch(() => []),
          getCheckinConfig().catch(() => null)
        ])
        this.myCoupons = Array.isArray(myList) ? myList : []
        const list = Array.isArray(templates) ? templates : []
        const myByCouponId = {}
        this.myCoupons.forEach(uc => {
          const cid = uc.couponId != null ? uc.couponId : uc.coupon_id
          if (cid) myByCouponId[cid] = (myByCouponId[cid] || 0) + 1
        })
        const recordsList = Array.isArray(exchangeRecords) ? exchangeRecords : (exchangeRecords && Array.isArray(exchangeRecords.list) ? exchangeRecords.list : [])
        const myExchangedProductIds = new Set(recordsList.map(r => r.productId != null ? String(r.productId) : (r.pointsProductId != null ? String(r.pointsProductId) : null)).filter(Boolean))
        const profileSafe = profile != null && typeof profile === 'object' ? profile : {}
        const userPoints = Number(profileSafe.points != null ? profileSafe.points : (uni.getStorageSync('userInfo') || {}).points) || 0

        const parseChannels = (ch) => {
          if (Array.isArray(ch)) return ch.filter(Boolean).map(String)
          if (typeof ch !== 'string' || !ch.trim()) return []
          const s = ch.trim()
          if (s === '[]') return []
          try {
            const arr = JSON.parse(s)
            return Array.isArray(arr) ? arr.filter(Boolean).map(String) : []
          } catch (e) {
            return []
          }
        }
        const byId = {}
        list.forEach(c => {
          const id = c.id != null ? c.id : c.couponId
          if (id == null) return
          const channelsArr = parseChannels(c.channels)
          const onCouponCenter = channelsArr.indexOf('coupon_center') >= 0
          if (!onCouponCenter) return
          const card = this.mapTemplateToCard(c, myByCouponId)
          const channels = []
          if (card.status === 'can_claim') {
            channels.push({ label: '领券中心', action: 'claim' })
          }
          byId[String(id)] = { ...card, channels }
        })

        const templateById = {}
        list.forEach(c => {
          const id = c.id != null ? c.id : c.couponId
          if (id != null) {
            templateById[String(id)] = c
            if (c.couponId != null && String(c.couponId) !== String(id)) templateById[String(c.couponId)] = c
          }
        })
        const pointsList = Array.isArray(pointsProducts) ? pointsProducts : (pointsProducts && Array.isArray(pointsProducts.list) ? pointsProducts.list : [])
        // 积分商城：每个可兑换项单独成卡，并用关联的券模板补全面额、门槛、标题，避免显示 0 券
        pointsList.forEach((p, pointsIdx) => {
          const pt = String(p.type || p.productType || '').toLowerCase()
          if (pt !== 'coupon') return
          const couponId = p.relatedCouponId != null ? p.relatedCouponId : p.related_coupon_id
          if (!couponId) return
          const pointsPrice = Number(p.pointsPrice != null ? p.pointsPrice : p.points_price) || 0
          const stock = Number(p.stock != null ? p.stock : 0)
          if (stock <= 0 || userPoints < pointsPrice) return
          const card = this.mapPointsProductToCard(p, myExchangedProductIds)
          let template = templateById[String(couponId)]
          if (!template) {
            template = list.find(c => String(c.id) === String(couponId) || (c.couponId != null && String(c.couponId) === String(couponId)))
          }
          if (template) {
            const typeMap = { 1: 'cash', 2: 'discount', 3: 'free_delivery' }
            card.type = typeMap[template.type] || 'cash'
            const rawValue = template.value != null ? template.value : template.face_value
            card.value = rawValue != null ? Number(rawValue) : 0
            card.title = template.name || template.title || card.title
            const rawMinSpend = template.minSpend != null ? template.minSpend : template.min_spend
            const minSpend = rawMinSpend != null ? Number(rawMinSpend) : 0
            card.subTitle = (minSpend > 0 ? '满' + minSpend + '元可用' : '无门槛') + ' · ' + pointsPrice + '积分兑换'
            const startDate = template.startDate || template.start_date
            const endDate = template.endDate || template.end_date
            if (startDate || endDate) {
              card.startTime = startDate ? String(startDate).substring(0, 10) : ''
              card.endTime = endDate ? String(endDate).substring(0, 10) : ''
            }
          } else {
            card.subTitle = pointsPrice ? pointsPrice + '积分兑换' : '积分兑换'
          }
          card.channels = [{ label: '积分商城', action: 'exchange', productId: p.id }]
          card.primaryChannel = card.channels[0]
          const productId = p.id != null ? p.id : p.productId
          const keyByProduct = 'points-' + (productId != null ? productId : pointsIdx)
          card.id = keyByProduct
          byId[keyByProduct] = card
        })

        const enrichCardFromTemplate = (card, key) => {
          let template = templateById[key]
          if (!template) template = list.find(cc => String(cc.id) === key || (cc.couponId != null && String(cc.couponId) === key))
          if (!template) return
          const typeMap = { 1: 'cash', 2: 'discount', 3: 'free_delivery' }
          card.type = typeMap[template.type] || 'cash'
          const rawValue = template.value != null ? template.value : template.face_value
          card.value = rawValue != null ? Number(rawValue) : 0
          card.title = template.name || template.title || card.title
          const rawMinSpend = template.minSpend != null ? template.minSpend : template.min_spend
          const minSpend = rawMinSpend != null ? Number(rawMinSpend) : 0
          card.subTitle = minSpend > 0 ? '满' + minSpend + '元可用' : '无门槛'
          const startDate = template.startDate || template.start_date
          const endDate = template.endDate || template.end_date
          if (startDate || endDate) {
            card.startTime = startDate ? String(startDate).substring(0, 10) : ''
            card.endTime = endDate ? String(endDate).substring(0, 10) : ''
          }
        }
        const campaignList = Array.isArray(campaigns) ? campaigns : []
        campaignList.forEach(c => {
          const rawReward = c.reward
          let reward = typeof rawReward === 'string' ? (() => { try { return JSON.parse(rawReward) || {} } catch (e) { return {} } })() : (rawReward || {})
          const couponId = reward.couponId != null ? reward.couponId : reward.coupon_id
          if (couponId == null) return
          const canParticipate = c.canParticipate !== false
          if (!canParticipate) return
          const title = c.title || '活动'
          const key = 'activity-' + (c.id != null ? c.id : campaignList.indexOf(c))
          const card = this.mapCampaignToCard(c, reward, myByCouponId)
          enrichCardFromTemplate(card, String(couponId))
          card.id = key
          card.channels = [{ label: title, action: 'activity', campaignId: c.id }]
          card.primaryChannel = card.channels[0]
          byId[key] = card
        })

        const privilegeList = Array.isArray(myPrivileges) ? myPrivileges : []
        privilegeList.forEach((p, privilegeIdx) => {
          const type = (p.type || '').toLowerCase()
          if (type !== 'discount' && type !== 'gift') return
          const couponId = p.relatedCouponId != null ? p.relatedCouponId : p.related_coupon_id
          if (!couponId) return
          const unlocked = p.unlocked === true
          const claimLimit = Number(p.claimLimit != null ? p.claimLimit : p.claim_limit) || 1
          const claimedCount = Number(p.claimedCount != null ? p.claimedCount : p.claimed_count) || 0
          if (!unlocked || claimedCount >= claimLimit) return
          const key = 'privilege-' + (p.id != null ? p.id : privilegeIdx)
          const card = this.mapPrivilegeToCard(p, myByCouponId)
          enrichCardFromTemplate(card, String(couponId))
          card.id = key
          card.channels = [{ label: '会员权益', action: 'privilege', privilegeId: p.id }]
          card.primaryChannel = card.channels[0]
          byId[key] = card
        })

        if (checkinConfig && checkinConfig.todayChecked !== true && Array.isArray(checkinConfig.rules) && checkinConfig.rules.length > 0) {
          const consecutiveDays = Number(checkinConfig.consecutiveDays != null ? checkinConfig.consecutiveDays : 0)
          const rules = checkinConfig.rules
          const cycleLen = rules.length
          const dayInCycle = (consecutiveDays % cycleLen) + 1
          const rule = rules.find(r => Number(r.day) === dayInCycle)
          const rewardCouponId = rule && (rule.rewardCouponId != null ? rule.rewardCouponId : rule.reward_coupon_id)
          if (rewardCouponId) {
            const key = String(rewardCouponId)
            if (byId[key]) {
              const has = byId[key].channels.some(ch => ch.action === 'checkin')
              if (!has) {
                byId[key].channels.push({ label: '签到', action: 'checkin' })
              }
            } else {
              const card = this.mapCheckinToCard(rewardCouponId, myByCouponId)
              card.channels = [{ label: '签到', action: 'checkin' }]
              card.primaryChannel = card.channels[0]
              byId[key] = card
            }
          }
        }

        const aggregatedList = Object.values(byId).filter(item => item.channels && item.channels.length > 0)
        aggregatedList.forEach(item => {
          item.primaryChannel = item.channels.find(ch => ch.action === 'claim') ||
            item.channels.find(ch => ch.action === 'exchange') ||
            item.channels.find(ch => ch.action === 'privilege') ||
            item.channels.find(ch => ch.action === 'checkin') ||
            item.channels.find(ch => ch.action === 'activity') ||
            item.channels[0]
        })
        this.coupons = Array.isArray(aggregatedList) ? aggregatedList : []
        const claimableList = (this.coupons || []).filter(c => c.status === 'can_claim')
        const claimSource = (ch) => {
          if (ch.action === 'claim') return '领券中心'
          if (ch.action === 'exchange') return '积分商城'
          if (ch.action === 'activity') return '活动中心-' + (ch.label || '某活动')
          if (ch.action === 'privilege') return '会员权益'
          if (ch.action === 'checkin') return '签到'
          return ch.label || '其它'
        }
        console.log('[领券中心] 当前可领取优惠券总数 =', claimableList.length)
        claimableList.forEach((c, i) => {
          const locations = (c.channels || []).map(claimSource).join('、')
          console.log('[领券中心] 券' + (i + 1) + ' 券名=' + (c.title || '-') + ' 领取地点=' + locations + ' value=' + c.value + ' subTitle=' + (c.subTitle || '') + ' type=' + (c.type || ''))
        })
      } catch (e) {
        this.coupons = []
        this.showList = false
        this.showEmpty = true
      } finally {
        this.loading = false
        const list = Array.isArray(this.coupons) ? this.coupons : []
        this.showList = list.length > 0
        this.showEmpty = list.length === 0
        this.$nextTick(() => {
          if (typeof this.$forceUpdate === 'function') this.$forceUpdate()
        })
      }
    },
    mapCampaignToCard(c, reward, myByCouponId) {
      const id = reward.couponId != null ? reward.couponId : reward.coupon_id
      // 活动卡按「是否可参与」判断，不按全局券数量，避免领券中心领同券后活动卡误标已领取
      const status = c.canParticipate === false ? 'claimed' : 'can_claim'
      const limitPerUser = Number(c.perUserLimit != null ? c.perUserLimit : c.per_user_limit) || 1
      return {
        id,
        type: 'cash',
        title: (reward && (reward.name || reward.description)) || c.title || '活动专属券',
        subTitle: '参与活动领取',
        value: 0,
        description: '限本店使用，具体以活动说明为准。',
        startTime: '',
        endTime: '',
        status,
        percentageClaimed: 0,
        limitPerUser,
        categoryKey: 'all',
        channels: []
      }
    },
    mapCheckinToCard(couponId, myByCouponId) {
      const id = couponId
      const userClaimed = myByCouponId[id] || 0
      const limitPerUser = 1
      const status = userClaimed >= limitPerUser ? 'claimed' : 'can_claim'
      return {
        id,
        type: 'cash',
        title: '签到券',
        subTitle: '签到领取',
        value: 0,
        description: '今日签到即可获得，限本店使用。',
        startTime: '',
        endTime: '',
        status,
        percentageClaimed: 0,
        limitPerUser,
        categoryKey: 'all',
        channels: []
      }
    },
    mapPrivilegeToCard(p, myByCouponId) {
      const id = p.relatedCouponId != null ? p.relatedCouponId : p.related_coupon_id
      // 会员权益按该权益的已领次数判断，不按全局券数量，避免其他渠道领同券后误标已领取
      const limitPerUser = Number(p.claimLimit != null ? p.claimLimit : p.claim_limit) || 1
      const claimedCount = Number(p.claimedCount != null ? p.claimedCount : p.claimed_count) || 0
      const status = claimedCount >= limitPerUser ? 'claimed' : 'can_claim'
      return {
        id,
        type: 'cash',
        title: p.name || '会员专属券',
        subTitle: '会员权益领取',
        value: 0,
        description: p.description || '限本店使用，具体以商家说明为准。',
        startTime: '',
        endTime: '',
        status,
        percentageClaimed: 0,
        limitPerUser,
        categoryKey: 'all',
        channels: []
      }
    },
    mapPointsProductToCard(p, myExchangedProductIds) {
      const id = p.relatedCouponId != null ? p.relatedCouponId : p.related_coupon_id
      // 积分商品按「是否已兑换过该商品」判断，不按全局券数量，避免领券中心领同券后误标已领取
      const productId = p.id != null ? p.id : p.productId
      const alreadyExchanged = myExchangedProductIds && myExchangedProductIds.has(String(productId))
      const status = alreadyExchanged ? 'claimed' : 'can_claim'
      const limitPerUser = 1
      const pointsPrice = Number(p.pointsPrice != null ? p.pointsPrice : p.points_price) || 0
      return {
        id,
        type: 'cash',
        title: p.name || '优惠券',
        subTitle: pointsPrice ? pointsPrice + '积分兑换' : '积分兑换',
        value: 0,
        description: '积分商城兑换，限本店使用。',
        startTime: '',
        endTime: '',
        status,
        percentageClaimed: 0,
        limitPerUser,
        categoryKey: 'all',
        channels: []
      }
    },
    mapTemplateToCard(c, myByCouponId) {
      const id = c.id
      const typeMap = { 1: 'cash', 2: 'discount', 3: 'free_delivery' }
      const type = typeMap[c.type] || 'cash'
      const totalCount = c.totalCount != null ? c.totalCount : 0
      const claimedCount = c.claimedCount != null ? c.claimedCount : 0
      const limitPerUser = c.limitPerUser != null ? c.limitPerUser : 1
      const userClaimed = myByCouponId[id] || 0
      let status = 'can_claim'
      if (totalCount > 0 && claimedCount >= totalCount) status = 'fully_claimed'
      else if (userClaimed >= limitPerUser) status = 'claimed'
      const percentageClaimed = totalCount > 0 ? Math.round((claimedCount / totalCount) * 100) : 0
      const value = c.value != null ? Number(c.value) : 0
      const minSpend = c.minSpend != null ? Number(c.minSpend) : 0
      const subTitle = minSpend > 0 ? '满' + minSpend + '元可用' : '无门槛'
      const startDate = c.startDate || ''
      const endDate = c.endDate || ''
      const startTime = startDate ? String(startDate).substring(0, 10) : ''
      const endTime = endDate ? String(endDate).substring(0, 10) : ''
      return {
        id,
        type,
        title: c.name || '优惠券',
        subTitle,
        value: type === 'discount' ? value : value,
        description: '限本店使用，具体以商家说明为准。',
        startTime,
        endTime,
        status,
        percentageClaimed,
        limitPerUser,
        categoryKey: 'all'
      }
    },
    async handleCouponAction(coupon) {
      if (coupon.status === 'claimed') {
        this.goOrder()
        return
      }
      if (coupon.status !== 'can_claim') return

      const primary = coupon.primaryChannel || coupon.channels?.[0]
      if (primary && primary.action === 'exchange' && primary.productId != null) {
        try {
          const { exchangePointsProduct } = await import('@/common/api.js')
          await exchangePointsProduct(primary.productId)
          uni.showToast({ title: '兑换成功，已放入我的优惠券', icon: 'success' })
          this.loadData()
        } catch (e) {
          uni.showToast({ title: (e && e.message) || '兑换失败', icon: 'none' })
        }
        return
      }
      if (primary && primary.action === 'activity' && primary.campaignId != null) {
        uni.navigateTo({ url: '/pages/activity/index?campaignId=' + primary.campaignId })
        return
      }
      if (primary && primary.action === 'checkin') {
        uni.navigateTo({ url: '/pages/activity/index' })
        return
      }
      if (primary && primary.action === 'privilege' && primary.privilegeId != null) {
        try {
          this.claimingId = coupon.id
          await claimPrivilege(primary.privilegeId)
          uni.showToast({ title: '领取成功，已放入我的优惠券', icon: 'success' })
          this.loadData()
        } catch (e) {
          uni.showToast({ title: (e && e.message) || '领取失败', icon: 'none' })
        } finally {
          this.claimingId = ''
        }
        return
      }

      this.claimingId = coupon.id
      try {
        await claimCoupon(coupon.id)
        this.successAmount = coupon.value
        this.showSuccessModal = true
        await this.loadData()
      } catch (e) {
        uni.showToast({ title: (e && e.message) || '领取失败', icon: 'none' })
      } finally {
        this.claimingId = ''
      }
    },
    goOrder() {
      uni.switchTab({
        url: '/pages/order/order'
      })
    },
    goMyCoupons() {
      uni.navigateTo({
        url: '/pages/coupon/my-coupons'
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
  background-color: #f5f2ef;
}

.coupon-list {
  padding-top: 8rpx;
  min-height: 300px;
}

.coupon-list-body {
  min-height: 100%;
  padding-bottom: 20rpx;
}

.coupon-list-inner {
  min-height: 200px;
  padding: 0 30rpx 0;
}

.coupon-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 0;

  &__text {
    margin-top: 16rpx;
    font-size: 26rpx;
    color: #999;
  }
}

.coupon-empty {
  padding: 80rpx 0;
  min-height: 280px;
  display: flex;
  align-items: center;
  justify-content: center;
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
  background: linear-gradient(180deg, rgba(245, 242, 239, 0), #f5f2ef);

  &__inner {
    height: 80rpx;
    border-radius: 999rpx;
    background: linear-gradient(135deg, #3d3d3d, #4a4a4a);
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

