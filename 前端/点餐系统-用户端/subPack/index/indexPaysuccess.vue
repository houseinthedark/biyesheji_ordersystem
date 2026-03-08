<template>
	<view class="u-flex-col u-col-center">
		<!-- body start -->
		<view class="icon">
			<u-icon name="checkmark-circle-fill" color="#13D269" size="150"></u-icon>
		</view>
		<view class="u-font-38 u-font-weight u-m-b-30">{{ pageTitle }}</view>
		<view class="u-type-info">{{ pageSubtitle }}</view>
		<view class="pay-info-card">
			<view class="pay-info-row">
				<text class="pay-info-label">支付方式</text>
				<text class="pay-info-value">{{ payMethodText }}</text>
			</view>
			<view class="pay-info-row">
				<text class="pay-info-label">交易单号</text>
				<text class="pay-info-value">{{ payTransactionText }}</text>
			</view>
			<view v-if="isRechargeScene" class="pay-info-row">
				<text class="pay-info-label">充值金额</text>
				<text class="pay-info-value">￥{{ rechargeAmount.toFixed(2) }}</text>
			</view>
			<view v-if="isRechargeScene && giftAmount > 0" class="pay-info-row">
				<text class="pay-info-label">赠送金额</text>
				<text class="pay-info-value">￥{{ giftAmount.toFixed(2) }}</text>
			</view>
			<view v-if="isRechargeScene" class="pay-info-row">
				<text class="pay-info-label">到账金额</text>
				<text class="pay-info-value">￥{{ arriveAmount.toFixed(2) }}</text>
			</view>
		</view>
		<view class="u-m-t-170 u-flex u-row-between">
			<view class="return-home" @click="backHome">返回首页</view>
			<view class="check-order" @click="checkOrder">{{ actionButtonText }}</view>
		</view>
		<!-- body end -->
	</view>
</template>

<script>
	export default {
		data() {
			return {
				scene: 'order',
				orderId: null,
				payMethod: '',
				payTransactionId: '',
				rechargeAmount: 0,
				giftAmount: 0,
				arriveAmount: 0
			}
		},
		async onLoad(options) {
			if (!this.checkLoginState()) {
				return;
			}
			this.scene = options && options.scene ? String(options.scene) : 'order';
			this.orderId = options && (options.id || options.orderId) || null;
			this.payMethod = options && (options.payMethod || '') || '';
			this.payTransactionId = options && (options.payTransactionId || '') || '';
			this.rechargeAmount = Number(options && options.rechargeAmount ? options.rechargeAmount : 0) || 0;
			this.giftAmount = Number(options && options.giftAmount ? options.giftAmount : 0) || 0;
			this.arriveAmount = Number(options && options.arriveAmount ? options.arriveAmount : (this.rechargeAmount + this.giftAmount)) || 0;
			if (!this.isRechargeScene && this.orderId && (!this.payMethod || !this.payTransactionId)) {
				await this.loadOrderPayInfo();
			}
		},
		computed: {
			isRechargeScene() {
				return this.scene === 'recharge';
			},
			pageTitle() {
				return this.isRechargeScene ? '充值成功' : '支付成功';
			},
			pageSubtitle() {
				return this.isRechargeScene ? '余额已更新，可前往钱包查看明细' : '正在为您全力备餐，请耐心等待哦！';
			},
			actionButtonText() {
				return this.isRechargeScene ? '查看钱包' : '查看订单';
			},
			payMethodText() {
				const map = {
					wallet: '钱包余额',
					wechat: '微信支付',
					alipay: '支付宝',
					unionpay: '云闪付'
				}
				return map[this.payMethod] || '未知'
			},
			payTransactionText() {
				return this.payTransactionId || (this.orderId ? ('ORDER-' + this.orderId) : '--')
			}
		},
		methods: {
			async loadOrderPayInfo() {
				try {
					const getOrderDetail = (await import('@/common/api.js')).getOrderDetail;
					const data = await getOrderDetail(this.orderId);
					const order = data && data.order ? data.order : {};
					if (!this.payMethod && order.payMethod) this.payMethod = order.payMethod;
					if (!this.payTransactionId && order.payTransactionId) this.payTransactionId = order.payTransactionId;
				} catch (e) {}
			},
			checkLoginState() {
				const isLoggedIn = uni.getStorageSync('isLoggedIn');
				if (!isLoggedIn) {
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 1000
					});
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/login/login-choice'
						});
					}, 1000);
					return false;
				}
				return true;
			},
			// backHome
			backHome() {
				uni.switchTab({
					url: "/pages/index/index"
				})
			},
			// checkOrder
			checkOrder() {
				if (this.isRechargeScene) {
					uni.navigateTo({ url: "/pages/wallet/history" })
					return
				}
				if (this.orderId) {
					uni.navigateTo({
						url: "/subPack/order/orderDetail?id=" + this.orderId
					})
				} else {
					uni.switchTab({ url: "/pages/order/order" })
				}
			}
		}
	}
</script>

<style lang="scss">
	.icon {
		margin: 50% 0 8% 0;
	}

	.pay-info-card {
		width: 86%;
		background: #f5f7fa;
		border-radius: 16rpx;
		padding: 24rpx 26rpx;
		margin-top: 26rpx;
	}

	.pay-info-row {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 8rpx 0;
	}

	.pay-info-label {
		color: #909399;
		font-size: 24rpx;
	}

	.pay-info-value {
		color: #303133;
		font-size: 26rpx;
		font-weight: 600;
		max-width: 62%;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.return-home,
	.check-order {
		font-size: 34rpx;
		padding: 30rpx 80rpx;
		border-radius: 14rpx;
	}

	.return-home {
		background-color: #f4f4f5;
	}

	.check-order {
		background-color: #2BA0C6;
		color: white;
		margin-left: 100rpx;
	}
</style>