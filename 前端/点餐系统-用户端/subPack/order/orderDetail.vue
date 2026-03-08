<template>
	<view class="wrap" v-if="loaded">
		<view class="u-font-weight u-font-34">私房菜（万达广场店）</view>
		<view class="u-flex u-row-between u-m-t-20 u-m-b-30">
			<view class="wrap__vip">{{ orderTypeText }}</view>
			<view class="u-type-info u-font-24">{{ orderStatusText }}</view>
		</view>
		<view class="table-number" v-if="order && order.tableNo">
			<view class="u-m-b-34">餐桌号</view>
			<view class="u-font-70">{{ order.tableNo }}</view>
		</view>

		<view>
			<view class="u-font-30 u-font-weight u-m-t-30 u-p-b-30 u-border-bottom">点餐详情</view>
			<view v-for="(item, index) in list" :key="index" class="u-flex list-box">
				<view>
					<image class="item-menu-image" :src="assetUrl(item.icon || '')" mode="aspectFill"></image>
				</view>
				<view class="item-menu-name">
					<text class="u-font-26">{{ item.name }}</text>
					<view class="u-m-t-10 u-m-b-10 u-line-2 u-font-22 u-font-weight u-type-info">{{ item.desc }}</view>
					<view class="u-flex u-row-between">
						<view class="u-font-weight u-font-24" style="color: #EE2F37;">
							<text class="u-font-20">￥</text>{{ item.price }}
						</view>
						<view class="u-type-info u-font-22">x{{ item.num }}</view>
					</view>
				</view>
			</view>
			<view class="detail-summary">
				<view class="detail-summary__row">
					<text>共计 {{ totalNum }} 件，商品小计</text>
					<text class="detail-summary__money">￥{{ orderTotalAmount }}</text>
				</view>
				<view v-if="hasCouponDiscount" class="detail-summary__row detail-summary__row--discount">
					<text>{{ order.couponName ? order.couponName + ' 抵扣' : '优惠券抵扣' }}</text>
					<text class="detail-summary__discount">-￥{{ couponDiscountAmount }}</text>
				</view>
				<view class="detail-summary__row detail-summary__row--total">
					<text>合计</text>
					<text class="u-font-weight u-font-34" style="color: #EE2F37;">￥{{ totalAmount }}</text>
				</view>
			</view>
		</view>

		<view v-if="order && order.campaignReward" class="campaign-reward-section">
			<view class="u-font-30 u-font-weight u-m-t-30 u-p-b-30 u-border-bottom">活动奖励</view>
			<view class="campaign-reward-card">
				<view class="campaign-reward-card__tag">活动赠送</view>
				<view class="campaign-reward-card__title">{{ order.campaignReward.campaignTitle || '活动奖励' }}</view>
				<view class="campaign-reward-card__detail" v-if="order.campaignReward.rewardType === 'coupon'">
					赠送优惠券{{ order.campaignReward.couponName ? '：' + order.campaignReward.couponName : '' }}
				</view>
				<view class="campaign-reward-card__detail" v-else-if="order.campaignReward.rewardType === 'points'">
					赠送 {{ order.campaignReward.points || 0 }} 积分
				</view>
				<view class="campaign-reward-card__detail" v-else-if="order.campaignReward.rewardType === 'gift_product'">
					赠送菜品{{ order.campaignReward.giftProductName ? '：' + order.campaignReward.giftProductName : '' }}
				</view>
				<view class="campaign-reward-card__detail" v-else-if="order.campaignReward.rewardType === 'discount_rate'">
					享受 {{ order.campaignReward.discountRate ? (order.campaignReward.discountRate * 100).toFixed(0) + '%' : '' }} 折扣
				</view>
				<view class="campaign-reward-card__detail" v-else>
					{{ order.campaignReward.message || '活动奖励' }}
				</view>
			</view>
		</view>

		<u-gap height="20" bg-color="#f3f4f6" margin-top="30"></u-gap>

		<view>
			<view class="u-font-30 u-font-weight u-m-t-30 u-p-b-30 u-border-bottom">订单信息</view>
			<view>
				<u-cell-group :border="false">
					<u-cell-item title="订单编号" :value="order && order.orderNo" :arrow="false"></u-cell-item>
					<u-cell-item title="交易单号" :value="payTransactionText" :arrow="false"></u-cell-item>
					<u-cell-item title="支付方式" :value="payMethodText" :arrow="false"></u-cell-item>
					<u-cell-item title="下单时间" :value="order && formatTime(order.createdAt)" :arrow="false"></u-cell-item>
					<u-cell-item title="订单留言" :value="(order && order.remark) || '无'" :arrow="false" :border-bottom="false"></u-cell-item>
				</u-cell-group>
			</view>
		</view>

		<view v-if="order && order.status === 'completed' && !order.hasReviewed" class="rate-section">
			<view class="rate-card">
				<view class="rate-card__header">
					<u-icon name="star-fill" color="#FFC107" size="32"></u-icon>
					<text class="rate-card__title">订单已完成，给个好评吧～</text>
				</view>
				<view class="rate-card__desc">您的评价对我们很重要，帮助我们做得更好</view>
				<view class="rate-card__action" @click="goToRate">
					<view class="rate-card__btn">去评价</view>
				</view>
			</view>
		</view>
		<view v-else-if="order && order.status === 'completed' && order.hasReviewed" class="rate-section">
			<view class="rate-card">
				<view class="rate-card__header">
					<u-icon name="checkmark-circle-fill" color="#4CAF50" size="32"></u-icon>
					<text class="rate-card__title">该订单已完成评价</text>
				</view>
				<view class="rate-card__desc">感谢你的反馈，欢迎继续点餐～</view>
			</view>
		</view>
	</view>
	<view v-else-if="!loaded && loadError" class="u-p-30 u-type-info">加载失败</view>
	<view v-else class="u-p-30 u-type-info">加载中...</view>
</template>

<script>
	import { getOrderDetail } from '@/common/api.js';
	export default {
		data() {
			return {
				orderId: null,
				order: null,
				list: [],
				loaded: false,
				loadError: false
			}
		},
		computed: {
			orderStatusText() {
				const statusMap = {
					pending: '待支付',
					paid: '已支付',
					preparing: '制作中',
					delivering: '配送中',
					completed: '已完成',
					cancelled: '已取消',
					refunded: '已退款'
				};
				return this.order ? (statusMap[this.order.status] || this.order.status) : '';
			},
			orderTypeText() {
				const typeMap = { dine_in: '堂食', takeaway: '外卖自提', delivery: '外卖配送' };
				return this.order ? (typeMap[this.order.type] || this.order.type) : '';
			},
			payMethodText() {
				const map = { wallet: '余额支付', wechat: '微信支付', alipay: '支付宝', unionpay: '云闪付' };
				return this.order && this.order.payMethod ? (map[this.order.payMethod] || this.order.payMethod) : '—';
			},
			payTransactionText() {
				if (!this.order) return '—';
				// 历史订单可能没有交易单号，兜底展示订单编号
				return this.order.payTransactionId || this.order.orderNo || '—';
			},
			totalNum() {
				return this.list.reduce((s, i) => s + (i.num || 0), 0);
			},
			totalAmount() {
				if (this.order && (this.order.payAmount != null || this.order.totalAmount != null))
					return Number(this.order.payAmount != null ? this.order.payAmount : this.order.totalAmount).toFixed(2);
				return '0.00';
			},
			orderTotalAmount() {
				if (this.order && this.order.totalAmount != null) return Number(this.order.totalAmount).toFixed(2);
				return this.list.reduce((s, i) => s + Number(i.price || 0) * (i.num || 0), 0).toFixed(2);
			},
			hasCouponDiscount() {
				return this.order && this.order.discountAmount != null && Number(this.order.discountAmount) > 0;
			},
			couponDiscountAmount() {
				if (!this.hasCouponDiscount) return '0.00';
				return Number(this.order.discountAmount).toFixed(2);
			}
		},
		onLoad(options) {
			if (!this.checkLoginState()) return;
			this.orderId = options.id || options.orderId;
			if (this.orderId) this.fetchOrderDetail();
			else { this.loadError = true; this.loaded = true; }
		},
		methods: {
			checkLoginState() {
				const isLoggedIn = uni.getStorageSync('isLoggedIn');
				if (!isLoggedIn) {
					uni.showToast({ title: '请先登录', icon: 'none', duration: 1000 });
					setTimeout(() => uni.navigateTo({ url: '/pages/login/login-choice' }), 1000);
					return false;
				}
				return true;
			},
			formatTime(t) {
				if (!t) return '—';
				return typeof t === 'string' ? t : (t.replace && t.replace('T', ' ').slice(0, 19) || t);
			},
			async fetchOrderDetail() {
				try {
					const data = await getOrderDetail(this.orderId);
					const rawOrder = data.order || data || {};
					const items = Array.isArray(data.items) ? data.items : [];

					// 仅保留页面展示需要字段，减少 setData 体积
					this.order = {
						orderNo: rawOrder.orderNo,
						payTransactionId: rawOrder.payTransactionId,
						payMethod: rawOrder.payMethod,
						createdAt: rawOrder.createdAt,
						remark: rawOrder.remark,
						status: rawOrder.status,
						type: rawOrder.type,
						tableNo: rawOrder.tableNo,
						payAmount: rawOrder.payAmount,
						totalAmount: rawOrder.totalAmount,
						discountAmount: rawOrder.discountAmount,
						couponId: rawOrder.couponId,
						couponName: rawOrder.couponName,
						hasReviewed: !!data.hasReviewed,
						campaignId: rawOrder.campaignId,
						campaignRewardSnapshot: rawOrder.campaignRewardSnapshot
					};
					if (this.order.campaignRewardSnapshot && typeof this.order.campaignRewardSnapshot === 'string') {
						try {
							this.order.campaignReward = JSON.parse(this.order.campaignRewardSnapshot);
						} catch (e) {
							this.order.campaignReward = null;
						}
					}

					const mapped = items.map(i => ({
						icon: i.productImage,
						name: i.productName,
						desc: i.spec || '',
						price: i.price != null ? i.price : 0,
						num: i.quantity || 0
					}));
					// 分批渲染，避免一次性 setData 过大
					this.list = [];
					const chunkSize = 8;
					for (let i = 0; i < mapped.length; i += chunkSize) {
						this.list = this.list.concat(mapped.slice(i, i + chunkSize));
						await new Promise(resolve => setTimeout(resolve, 0));
					}
				} catch (e) {
					this.loadError = true;
					uni.showToast({ title: '加载失败', icon: 'none' });
				} finally {
					this.loaded = true;
				}
			},
			goToRate() {
				uni.navigateTo({ url: `/pages/my/rate?orderId=${this.orderId}` });
			}
		}
	}
</script>

<style lang="scss">
	.wrap {
		padding: 30rpx;

		&__vip {
			background-color: #EE2F37;
			color: white;
			padding: 5rpx 0;
			width: 100rpx;
			text-align: center;
			border-radius: 7rpx;
			font-size: 20rpx;
		}

		.table-number {
			text-align: center;
			border-radius: 14rpx;
			padding: 50rpx 0;
			font-weight: bold;
			box-shadow: 2px 0px 8px 0px rgba(243, 244, 246, 0.95);

			view:nth-child(2) {
				color: #EE2F37;
			}
		}

		.list-box {
			box-shadow: 2px 0px 8px 0px rgba(243, 244, 246, 0.95);
			padding: 20rpx 30rpx;
			margin-bottom: 20rpx;
			border-radius: 14rpx;
		}

		.item-menu-image {
			width: 100rpx;
			height: 100rpx;
			border-radius: 20rpx;
		}

	.item-menu-name {
		display: flex;
		flex-direction: column;
		margin-left: 20rpx;
		width: 100%;
	}

	.detail-summary {
		text-align: right;
		margin-top: 16rpx;
		font-size: 26rpx;
		color: #606266;

		&__row {
			display: flex;
			justify-content: flex-end;
			align-items: center;
			margin-bottom: 8rpx;

			&--discount {
				color: #ff7043;
			}

			&--total {
				margin-top: 8rpx;
				margin-bottom: 0;
				font-size: 30rpx;
			}
		}

		&__money {
			margin-left: 12rpx;
		}

		&__discount {
			margin-left: 12rpx;
			color: #ff7043;
			font-weight: 600;
		}
	}

	.campaign-reward-section {
		margin-top: 10rpx;
	}

	.campaign-reward-card {
		margin-top: 16rpx;
		padding: 20rpx;
		border-radius: 14rpx;
		background: linear-gradient(135deg, #fff3e0 0%, #ffffff 100%);
		border: 1rpx solid #ffe0b2;
		position: relative;

		&__tag {
			position: absolute;
			top: 0;
			right: 0;
			font-size: 20rpx;
			color: #fff;
			background: linear-gradient(135deg, #ff9800, #f57c00);
			padding: 4rpx 16rpx;
			border-radius: 0 14rpx 0 14rpx;
		}

		&__title {
			font-size: 28rpx;
			font-weight: bold;
			color: #333;
			margin-bottom: 8rpx;
		}

		&__detail {
			font-size: 24rpx;
			color: #ff7043;
		}
	}

	.rate-section {
		margin-top: 30rpx;
	}

	.rate-card {
		background: linear-gradient(135deg, #fff8e1 0%, #ffffff 100%);
		border-radius: 16rpx;
		padding: 24rpx;
		box-shadow: 0 4rpx 12rpx rgba(255, 193, 7, 0.15);
		border: 1rpx solid #ffe082;

		&__header {
			display: flex;
			align-items: center;
			margin-bottom: 8rpx;
		}

		&__title {
			margin-left: 10rpx;
			font-size: 28rpx;
			font-weight: 600;
			color: #333333;
		}

		&__desc {
			font-size: 24rpx;
			color: #999999;
			margin-bottom: 16rpx;
		}

		&__action {
			display: flex;
			justify-content: flex-end;
		}

		&__btn {
			padding: 12rpx 32rpx;
			border-radius: 999rpx;
			background: linear-gradient(135deg, #ff9800, #f57c00);
			color: #ffffff;
			font-size: 26rpx;
			font-weight: 500;
		}
	}
}
</style>