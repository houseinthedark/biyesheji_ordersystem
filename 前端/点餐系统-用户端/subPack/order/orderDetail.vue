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
			<view class="u-text-right">
				共计 {{ totalNum }} 件，合计<text class="u-font-22 u-m-l-10" style="color: #EE2F37;">￥</text>
				<text class="u-font-weight u-font-34" style="color: #EE2F37;">{{ totalAmount }}</text>
			</view>
		</view>

		<u-gap height="20" bg-color="#f3f4f6" margin-top="30"></u-gap>

		<view>
			<view class="u-font-30 u-font-weight u-m-t-30 u-p-b-30 u-border-bottom">订单信息</view>
			<view>
				<u-cell-group :border="false">
					<u-cell-item title="订单编号" :value="order && order.orderNo" :arrow="false"></u-cell-item>
					<u-cell-item title="交易单号" :value="order && order.payTransactionId || '—'" :arrow="false"></u-cell-item>
					<u-cell-item title="支付方式" :value="payMethodText" :arrow="false"></u-cell-item>
					<u-cell-item title="下单时间" :value="order && formatTime(order.createdAt)" :arrow="false"></u-cell-item>
					<u-cell-item title="订单留言" :value="(order && order.remark) || '无'" :arrow="false" :border-bottom="false"></u-cell-item>
				</u-cell-group>
			</view>
		</view>

		<view v-if="order && order.status === 'completed'" class="rate-section">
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
				const map = { wallet: '余额支付', wechat: '微信支付' };
				return this.order && this.order.payMethod ? (map[this.order.payMethod] || this.order.payMethod) : '—';
			},
			totalNum() {
				return this.list.reduce((s, i) => s + (i.num || 0), 0);
			},
			totalAmount() {
				if (this.order && (this.order.payAmount != null || this.order.totalAmount != null))
					return Number(this.order.payAmount != null ? this.order.payAmount : this.order.totalAmount).toFixed(2);
				return '0.00';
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
					const order = data.order || data;
					const items = data.items || [];
					this.order = order;
					this.list = items.map(i => ({
						icon: i.productImage,
						name: i.productName,
						desc: i.spec || '',
						price: i.price != null ? i.price : 0,
						num: i.quantity || 0
					}));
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