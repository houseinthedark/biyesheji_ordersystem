<template>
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

    <view v-if="amount > 0" class="payment-action__tip">
      本次充值预计到账
      <text class="payment-action__tip-strong"> ¥{{ totalArrive.toFixed(2) }} </text>
    </view>

    <view class="payment-action__button-wrap">
      <u-button
        type="warning"
        shape="circle"
        :disabled="!canSubmit"
        :loading="loading"
        @click="onSubmit"
      >
        {{ buttonText }}
      </u-button>
    </view>
  </view>
</template>

<script>
export default {
  name: 'PaymentAction',
  props: {
    amount: {
      type: Number,
      default: 0
    },
    totalArrive: {
      type: Number,
      default: 0
    },
    agreed: {
      type: Boolean,
      default: false
    },
    loading: {
      type: Boolean,
      default: false
    },
    canSubmit: {
      type: Boolean,
      default: false
    },
    buttonText: {
      type: String,
      default: '请选择充值金额'
    }
  },
  methods: {
    toggleAgree() {
      this.$emit('update:agreed', !this.agreed)
    },
    onSubmit() {
      if (!this.canSubmit || this.loading) return
      this.$emit('submit')
    }
  }
}
</script>

<style scoped lang="scss">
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

