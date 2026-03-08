<template>
	<view class="pay-page">
		<view class="amount-card">
			<view class="amount-label">{{ amountLabel }}</view>
			<view class="amount-value">￥{{payAmount.toFixed(2)}}</view>
			<view v-if="isRechargeScene && giftAmount > 0" class="amount-gift-tip">
				赠送金额 ￥{{ giftAmount.toFixed(2) }}，预计到账 ￥{{ arriveAmount.toFixed(2) }}
			</view>
		</view>

		<view class="section-title">选择支付方式</view>

		<view
			v-for="item in visiblePayOptions"
			:key="item.key"
			class="pay-item"
			:class="{ 'pay-item--active': selectedPayMethod === item.key, 'pay-item--disabled': isOptionDisabled(item.key) }"
			@click="selectPayMethod(item.key)"
		>
			<view class="pay-item__left">
				<view class="pay-item__name">{{ item.name }}</view>
				<view class="pay-item__desc" v-if="item.key === 'wallet'">
					<text v-if="walletBalanceLoaded && walletEnough">余额 ￥{{ walletBalance.toFixed(2) }}</text>
					<text v-else-if="walletBalanceLoaded && !walletEnough" style="color:#909399;">余额不足，不可选择（当前￥{{ walletBalance.toFixed(2) }}）</text>
					<text v-else>正在加载余额...</text>
				</view>
				<view class="pay-item__desc" v-else>{{ item.desc }}</view>
			</view>
			<view class="pay-item__right">
				<u-icon
					:name="selectedPayMethod === item.key ? 'checkmark-circle-fill' : 'checkmark-circle'"
					:color="selectedPayMethod === item.key ? '#EE2F37' : '#C0C4CC'"
					size="38"
				></u-icon>
			</view>
		</view>

		<view class="bottom-bar">
			<view class="bottom-bar__amount">
				<text class="symbol">￥</text>{{payAmount.toFixed(2)}}
			</view>
			<view class="bottom-bar__btn" :class="{ 'bottom-bar__btn--disabled': submitting }" @click="submitPay">
				{{ submitting ? '处理中...' : submitButtonText }}
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				scene: 'order',
				orderId: '',
				payAmount: 0,
				giftAmount: 0,
				arriveAmount: 0,
				selectedPayMethod: 'wallet',
				walletBalance: 0,
				walletBalanceLoaded: false,
				submitting: false,
				payOptions: [
					{ key: 'wallet', name: '钱包余额', desc: '' },
					{ key: 'wechat', name: '微信支付', desc: '推荐使用微信快捷支付' },
					{ key: 'alipay', name: '支付宝', desc: '使用支付宝完成支付' },
					{ key: 'unionpay', name: '云闪付', desc: '支持银行卡云闪付支付' }
				]
			}
		},
		computed: {
			isRechargeScene() {
				return this.scene === 'recharge'
			},
			walletEnough() {
				return this.walletBalance >= this.payAmount
			},
			visiblePayOptions() {
				if (this.isRechargeScene) {
					return this.payOptions.filter(item => item.key !== 'wallet')
				}
				return this.payOptions
			},
			submitButtonText() {
				return this.isRechargeScene ? '确认充值' : '确认支付'
			},
			amountLabel() {
				return this.isRechargeScene ? '充值金额' : '应付金额'
			}
		},
		async onLoad(options) {
			this.scene = String(options && options.scene ? options.scene : 'order')
			this.orderId = String(options && options.orderId ? options.orderId : '')
			this.payAmount = Number(options && options.amount ? options.amount : 0) || 0
			this.giftAmount = Number(options && options.giftAmount ? options.giftAmount : 0) || 0
			this.arriveAmount = Number(options && options.arriveAmount ? options.arriveAmount : (this.payAmount + this.giftAmount)) || 0
			uni.setNavigationBarTitle({ title: this.isRechargeScene ? '选择充值方式' : '选择支付方式' })
			if (this.orderId && !this.payAmount) {
				await this.loadOrderAmount()
			}
			if (!this.isRechargeScene) {
				await this.loadWalletBalance()
			}
			if (this.isRechargeScene || !this.walletEnough) {
				this.selectedPayMethod = 'wechat'
			}
		},
		methods: {
			appendLocalWalletLogs({ payMethod, payTransactionId, rechargeAmount, giftAmount }) {
				const ts = new Date()
				const createdAt = `${ts.getFullYear()}-${String(ts.getMonth() + 1).padStart(2, '0')}-${String(ts.getDate()).padStart(2, '0')} ${String(ts.getHours()).padStart(2, '0')}:${String(ts.getMinutes()).padStart(2, '0')}:${String(ts.getSeconds()).padStart(2, '0')}`
				const methodMap = { wechat: '微信支付', alipay: '支付宝', unionpay: '云闪付', wallet: '钱包余额' }
				const methodText = methodMap[payMethod] || '支付'
				const prev = uni.getStorageSync('walletLocalLogs')
				const list = Array.isArray(prev) ? prev : []
				const next = [
					{
						id: `local-recharge-${Date.now()}`,
						type: 1,
						reason: `余额充值(${methodText})`,
						amount: Number(rechargeAmount || 0),
						createdAt,
						payTransactionId: payTransactionId || ''
					},
					...(Number(giftAmount || 0) > 0
						? [{
							id: `local-gift-${Date.now()}`,
							type: 1,
							reason: '充值赠送',
							amount: Number(giftAmount || 0),
							createdAt,
							payTransactionId: payTransactionId || ''
						}]
						: []),
					...list
				].slice(0, 100)
				uni.setStorageSync('walletLocalLogs', next)
			},
			async loadOrderAmount() {
				try {
					const getOrderDetail = (await import('@/common/api.js')).getOrderDetail
					const data = await getOrderDetail(this.orderId)
					const order = data && data.order ? data.order : {}
					const amount = Number(order.payAmount != null ? order.payAmount : order.totalAmount)
					this.payAmount = Number.isFinite(amount) ? amount : 0
				} catch (e) {}
			},
			async loadWalletBalance() {
				try {
					const getWalletBalance = (await import('@/common/api.js')).getWalletBalance
					const data = await getWalletBalance()
					this.walletBalance = Number((data && data.balance) || 0) || 0
				} catch (e) {
					this.walletBalance = 0
				} finally {
					this.walletBalanceLoaded = true
				}
			},
			isOptionDisabled(key) {
				if (key !== 'wallet') return false
				if (this.isRechargeScene) return true
				return this.walletBalanceLoaded && !this.walletEnough
			},
			selectPayMethod(key) {
				if (this.isOptionDisabled(key)) {
					uni.showToast({ title: '余额不足，不可选择钱包支付', icon: 'none' })
					return
				}
				this.selectedPayMethod = key
			},
			async submitPay() {
				if (this.submitting) return
				if (!this.visiblePayOptions.some(item => item.key === this.selectedPayMethod)) {
					uni.showToast({ title: '请选择支付方式', icon: 'none' })
					return
				}
				if (!this.isRechargeScene && this.selectedPayMethod === 'wallet' && !this.walletEnough) {
					uni.showToast({ title: '余额不足，请选择其他支付方式', icon: 'none' })
					return
				}
				this.submitting = true
				try {
					if (this.isRechargeScene) {
						const recharge = (await import('@/common/api.js')).recharge
						const result = await recharge(this.payAmount, this.selectedPayMethod)
						const payMethod = (result && result.payMethod) || this.selectedPayMethod
						const payTransactionId = (result && result.payTransactionId) || ''
						const rechargeAmount = Number((result && result.rechargeAmount) != null ? result.rechargeAmount : this.payAmount) || 0
						const giftAmount = Number((result && result.giftAmount) != null ? result.giftAmount : this.giftAmount) || 0
						const arriveAmount = Number((result && result.arriveAmount) != null ? result.arriveAmount : (rechargeAmount + giftAmount)) || 0
						this.appendLocalWalletLogs({ payMethod, payTransactionId, rechargeAmount, giftAmount })
						uni.redirectTo({
							url: '/subPack/index/indexPaysuccess?scene=recharge'
								+ '&payMethod=' + encodeURIComponent(payMethod)
								+ '&payTransactionId=' + encodeURIComponent(payTransactionId)
								+ '&rechargeAmount=' + encodeURIComponent(rechargeAmount.toFixed(2))
								+ '&giftAmount=' + encodeURIComponent(giftAmount.toFixed(2))
								+ '&arriveAmount=' + encodeURIComponent(arriveAmount.toFixed(2))
						})
						return
					}
					const body = uni.getStorageSync('settlementSubmitPayload')
					if (!this.orderId && (!body || !Array.isArray(body.items) || !body.items.length)) {
						uni.showToast({ title: '订单信息已失效，请重新下单', icon: 'none' })
						return
					}
					let order
					if (this.orderId) {
						const payOrder = (await import('@/common/api.js')).payOrder
						order = await payOrder(this.orderId, this.selectedPayMethod)
					} else {
						const createOrder = (await import('@/common/api.js')).createOrder
						const payload = {
							...body,
							payMethod: this.selectedPayMethod
						}
						order = await createOrder(payload)
						uni.removeStorageSync('settlementSubmitPayload')
						uni.removeStorageSync('dishData')
					}
					const id = order.id || order.orderId || ''
					const payMethod = order.payMethod || this.selectedPayMethod || ''
					const payTransactionId = order.payTransactionId || ''
					uni.redirectTo({
						url: '/subPack/index/indexPaysuccess?id=' + id
							+ '&payMethod=' + encodeURIComponent(payMethod)
							+ '&payTransactionId=' + encodeURIComponent(payTransactionId)
					})
				} catch (e) {
					uni.showToast({ title: e.message || '支付失败', icon: 'none' })
				} finally {
					this.submitting = false
				}
			}
		}
	}
</script>

<style lang="scss">
	.pay-page {
		min-height: 100vh;
		background: #f5f7fa;
		padding: 24rpx 24rpx 140rpx;
	}

	.amount-card {
		background: #fff;
		border-radius: 20rpx;
		padding: 28rpx;
		margin-bottom: 20rpx;
	}

	.amount-label {
		font-size: 24rpx;
		color: #909399;
	}

	.amount-value {
		margin-top: 8rpx;
		font-size: 52rpx;
		font-weight: 700;
		color: #303133;
	}

	.amount-gift-tip {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: #909399;
	}

	.section-title {
		font-size: 28rpx;
		font-weight: 600;
		color: #303133;
		margin: 12rpx 0;
	}

	.pay-item {
		background: #fff;
		border-radius: 16rpx;
		padding: 24rpx;
		margin-bottom: 16rpx;
		display: flex;
		align-items: center;
		justify-content: space-between;
		border: 2rpx solid transparent;
	}

	.pay-item--active {
		border-color: #EE2F37;
	}

	.pay-item--disabled {
		opacity: 0.45;
	}

	.pay-item__name {
		font-size: 30rpx;
		font-weight: 600;
		color: #303133;
	}

	.pay-item__desc {
		margin-top: 8rpx;
		font-size: 22rpx;
		color: #606266;
	}

	.bottom-bar {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		background: #fff;
		border-top: 1px solid #f0f0f0;
		display: flex;
		align-items: center;
	}

	.bottom-bar__amount {
		width: 70%;
		padding-left: 30rpx;
		font-size: 42rpx;
		font-weight: 700;
		color: #303133;
	}

	.bottom-bar__amount .symbol {
		font-size: 24rpx;
	}

	.bottom-bar__btn {
		width: 30%;
		height: 96rpx;
		background: #EE2F37;
		color: #fff;
		font-size: 30rpx;
		font-weight: 600;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.bottom-bar__btn--disabled {
		opacity: 0.6;
	}
</style>
