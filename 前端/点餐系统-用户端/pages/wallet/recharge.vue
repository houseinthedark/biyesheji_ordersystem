<template>
  <view class="wallet-page">
    <!-- 顶部黑金余额卡片 -->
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
            <text class="balance-card__id-value">{{ memberCode }}</text>
          </view>
          <u-icon name="reload" color="#FFE082" size="30" @click="onRefresh"></u-icon>
        </view>
      </view>
    </view>

    <!-- 充值档位 -->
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
            v-for="option in topUpOptions"
            :key="option.id"
            class="topup-card"
            :class="{
              'topup-card--active': option.id === selectedOptionId,
              'topup-card--custom': option.isCustom
            }"
            @click="selectOption(option)"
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

            <view v-else class="topup-card__main" @click.stop>
              <view class="topup-card__amount">自定义金额</view>
              <view class="topup-card__input-wrap">
                <u-input
                  v-model="customAmountInput"
                  type="number"
                  placeholder="输入金额"
                  border="none"
                  input-align="center"
                />
              </view>
              <view class="topup-card__desc">单笔最低 ¥1 起充</view>
            </view>

            <view
              v-if="option.id === selectedOptionId"
              class="topup-card__check"
            >
              <u-icon name="checkmark" color="#FFC107" size="24" />
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 底部功能入口 -->
    <view class="wallet-footer-links">
      <u-cell-group>
        <u-cell-item
          icon="order"
          title="交易明细"
          @click="goHistory"
        ></u-cell-item>
        <u-cell-item
          icon="lock"
          title="支付密码管理"
          @click="showComingSoon"
        ></u-cell-item>
        <u-cell-item
          icon="question-circle"
          title="常见问题"
          @click="showFaq"
        ></u-cell-item>
      </u-cell-group>
    </view>

    <view class="wallet-bottom-space"></view>

    <!-- 底部充值行动条 -->
    <view class="wallet-bottom-fixed">
      <view class="payment-action">
        <view class="payment-action__agreement" @click="toggleAgree">
          <u-icon
            :name="agreed ? 'checkmark-circle-fill' : 'circle'"
            :color="agreed ? '#FFC107' : '#CCCCCC'"
            size="26"
          />
          <text class="payment-action__agreement-text">
            我已阅读并同意
            <text class="payment-action__link">《储值服务协议》</text>
          </text>
        </view>

        <view v-if="payAmount > 0" class="payment-action__tip">
          本次充值预计到账
          <text class="payment-action__tip-strong">
            ¥{{ totalArrive.toFixed(2) }}
          </text>
        </view>

        <view class="payment-action__button-wrap">
          <u-button
            type="warning"
            shape="circle"
            :disabled="!canSubmit"
            :loading="paying"
            @click="handlePay"
          >
            {{ buttonText }}
          </u-button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getWalletBalance, getRechargePackages, recharge as apiRecharge } from '@/common/api.js';
export default {
  name: 'WalletRecharge',
  data() {
    return {
      walletInfo: {
        balance: 0,
        totalRecharged: 0,
        currency: 'CNY'
      },
      topUpOptions: [],
      selectedOptionId: '',
      customAmountInput: '',
      agreed: false,
      paying: false,
      countKey: 0
    }
  },
  onLoad(options) {
    this.loadBalance();
    this.loadPackages().then(() => {
      this.applyPresetAmount(options);
    });
  },
  onShow() {
    this.loadBalance();
  },
  computed: {
    customAmount() {
      const num = parseFloat(this.customAmountInput)
      return isNaN(num) ? 0 : num
    },
    selectedOption() {
      return this.topUpOptions.find(item => item.id === this.selectedOptionId) || null
    },
    payAmount() {
      if (!this.selectedOption) return 0
      if (this.selectedOption.isCustom) {
        return this.customAmount > 0 ? this.customAmount : 0
      }
      return this.selectedOption.amount
    },
    bonusAmount() {
      if (!this.selectedOption) return 0
      return this.selectedOption.isCustom ? 0 : this.selectedOption.bonus || 0
    },
    totalArrive() {
      return this.payAmount + this.bonusAmount
    },
    buttonText() {
      if (this.payAmount <= 0) return '请选择充值金额'
      return `立即充值 ¥${this.payAmount.toFixed(2)}`
    },
    canSubmit() {
      return this.payAmount > 0 && this.agreed && !this.paying
    },
    memberCode() {
      const ui = uni.getStorageSync('userInfo') || {};
      const idPart = ui.id != null ? String(ui.id).padStart(4, '0') : '0000';
      const phone = String(ui.phone || '');
      const tail = phone.length >= 4 ? phone.slice(-4) : '0000';
      return `QY-${idPart} ${tail}`;
    }
  },
  methods: {
    applyPresetAmount(options) {
      const amount = Number(options && options.presetAmount);
      if (!amount || amount <= 0) return;
      const matched = this.topUpOptions.find((item) => !item.isCustom && Number(item.amount) === amount);
      if (matched) {
        this.selectedOptionId = matched.id;
        return;
      }
      this.selectedOptionId = 'custom';
      this.customAmountInput = String(amount);
    },
    async loadBalance() {
      try {
        const data = await getWalletBalance();
        this.walletInfo.balance = Number(data.balance || 0);
        this.walletInfo.totalRecharged = Number(data.totalRecharge != null ? data.totalRecharge : data.totalRecharged || 0);
        this.countKey += 1;
        const ui = uni.getStorageSync('userInfo') || {};
        uni.setStorageSync('userInfo', {
          ...ui,
          balance: this.walletInfo.balance,
          totalRecharge: this.walletInfo.totalRecharged
        });
      } catch (e) {
        if (uni.getStorageSync('token')) uni.showToast({ title: '加载余额失败', icon: 'none' });
      }
    },
    async loadPackages() {
      try {
        const list = await getRechargePackages();
        const options = (list || []).map((p) => ({
          id: String(p.id),
          amount: Number(p.payAmount != null ? p.payAmount : p.amount || 0),
          bonus: Number(p.giftAmount != null ? p.giftAmount : p.bonus || 0),
          tag: p.tag || ''
        }));
        options.push({ id: 'custom', amount: 0, bonus: 0, isCustom: true });
        this.topUpOptions = options;
        if (options.length > 1 && !this.selectedOptionId) this.selectedOptionId = options[0].id;
      } catch (e) {
        this.topUpOptions = [{ id: 'custom', amount: 0, bonus: 0, isCustom: true }];
      }
    },
    selectOption(option) {
      this.selectedOptionId = option.id
      if (option.isCustom && !this.customAmountInput) this.customAmountInput = ''
    },
    toggleAgree() {
      this.agreed = !this.agreed
    },
    async onRefresh() {
      await this.loadBalance();
      uni.showToast({ title: '已刷新', icon: 'none' });
    },
    async handlePay() {
      if (!this.canSubmit) {
        uni.showToast({ title: '请先选择金额并勾选协议', icon: 'none' });
        return;
      }
      this.paying = true;
      try {
        await apiRecharge(this.payAmount);
        await this.loadBalance();
        uni.showToast({ title: '充值成功', icon: 'success' });
      } catch (e) {
        uni.showToast({ title: e.message || '充值失败', icon: 'none' });
      } finally {
        this.paying = false;
      }
    },
    goHistory() {
      uni.navigateTo({
        url: '/pages/wallet/history'
      })
    },
    showComingSoon() {
      uni.showToast({
        title: '支付密码功能暂未开通',
        icon: 'none'
      })
    },
    showFaq() {
      uni.showModal({
        title: '储值常见问题',
        content:
          '1. 储值金额仅限本店使用；\n2. 充值赠送部分不可提现；\n3. 如需退款，请联系门店客服处理。',
        showCancel: false
      })
    }
  }
}
</script>

<style scoped lang="scss">
.wallet-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  padding-bottom: 180rpx;
}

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

.wallet-footer-links {
  margin: 18rpx 30rpx 0;
}

.wallet-bottom-space {
  height: 140rpx;
}

.wallet-bottom-fixed {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(180deg, rgba(245, 247, 250, 0), #f5f7fa);
}

.payment-action {
  padding: 12rpx 30rpx 32rpx;
  background-color: #f5f7fa;

  &__agreement {
    display: flex;
    align-items: center;
  }

  &__agreement-text {
    margin-left: 10rpx;
    font-size: 22rpx;
    color: #666666;
  }

  &__link {
    color: #ff7043;
  }

  &__tip {
    margin-top: 10rpx;
    font-size: 22rpx;
    color: #999999;
  }

  &__tip-strong {
    color: #ff7043;
    font-weight: 600;
  }

  &__button-wrap {
    margin-top: 18rpx;
  }
}
</style>
