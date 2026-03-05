<template>
	<view v-if="authChecked && isLoggedIn">
		<view class="content" v-for="(item, index) in orderList" :key="item.id || index">
			<view class="content__header">
				<view class="flex">
					<view class="content__vip">{{ orderTypeMap[item.type] || item.type }}</view>
					<view class="content__address">
						{{
							item.type === 'dine_in'
								? (item.tableNo ? ('餐桌号 ' + item.tableNo) : '私房菜（万达广场店）')
								: ((item.tableNo ? ('餐桌号 ' + item.tableNo) : (item.addressSnapshot || item.address)) || '—')
						}}
					</view>
				</view>
				<view class="content__status">{{ orderStatusMap[item.status] || item.status }}</view>
			</view>

			<view class="menulist" v-if="item.items && item.items.length">
				<image class="item-menu-image" :src="assetUrl((item.items[0] && item.items[0].productImage) || '')"
					mode="aspectFill"></image>
				<view class="item-menu-name">
					<view class="item-menu-name__name">
						{{ ((item.items[0] && item.items[0].productName) || '—') }}
					</view>
					<view class="item-menu-name__desc">
						共 {{ item.items.length }} 件
					</view>
				</view>
			</view>

			<view class="total-price">合计：￥{{ (item.payAmount != null ? item.payAmount : item.totalAmount || 0) }}</view>
			<view class="again-btn" @click="orderDetail(item)">
				<u-tag text="查看详情" mode="plain" shape="circle" type="info" />
			</view>
			<view class="again-btn" @click="oneMore">
				<u-tag text="再来一单" mode="plain" shape="circle" type="info" />
			</view>
		</view>
		<view v-if="orderList.length === 0 && !loading" class="empty-order">暂无订单</view>
	</view>
</template>

<script>
	import { getMyOrders } from '@/common/api.js';
	export default {
		data() {
			return {
				authChecked: false,
				isLoggedIn: false,
				loading: false,
				orderStatusMap: {
					pending: '待支付',
					paid: '已支付',
					preparing: '制作中',
					delivering: '配送中',
					completed: '已完成',
					cancelled: '已取消',
					refunded: '已退款'
				},
				orderTypeMap: {
					dine_in: '堂食',
					takeaway: '外卖自提',
					delivery: '外卖配送'
				},
				orderList: []
			}
		},
		onLoad() {
			this.checkLoginState();
		},
		onShow() {
			this.checkLoginState();
			if (this.isLoggedIn) this.loadOrders();
		},
		methods: {
			checkLoginState() {
				const isLoggedIn = uni.getStorageSync('isLoggedIn');
				this.isLoggedIn = !!isLoggedIn;
				this.authChecked = true;
				if (!this.isLoggedIn) {
					uni.navigateTo({ url: '/pages/login/login-choice' });
					return false;
				}
				return true;
			},
			async loadOrders() {
				this.loading = true;
				try {
					const res = await getMyOrders({ page: 1, pageSize: 50 });
					const list = res && res.list ? res.list : [];
					this.orderList = Array.isArray(list) ? list.filter((item) => !!item) : [];
				} catch (e) {
					this.orderList = [];
				} finally {
					this.loading = false;
				}
			},
			orderDetail(item) {
				if (!item) return;
				const id = item.id || item.orderId;
				if (id) {
					uni.navigateTo({ url: '/subPack/order/orderDetail?id=' + id });
				}
			},
			oneMore() {
				uni.switchTab({ url: '/pages/menu/menu' });
			}
		}
	}
</script>

<style lang="scss">
	.flex {
		display: flex;
	}

	.content {
		margin: 30rpx;
		padding: 20rpx;
		box-shadow: 2px 0px 8px 0px rgba(243, 244, 246, 0.95);

		&__header {
			display: flex;
			justify-content: space-between;
		}

		&__address {
			font-weight: bold;
			font-size: 28rpx;
		}

		&__status {
			font-size: 24rpx;
			color: $u-type-info;
		}

		&__vip {
			background-color: #EE2F37;
			color: white;
			padding: 5rpx 0;
			width: 77rpx;
			text-align: center;
			border-radius: 7rpx;
			font-size: 20rpx;
			margin-right: 10rpx;
		}
	}

	.menulist {
		display: flex;
		margin-top: 30rpx;
	}

	.item-menu-name {
		display: flex;
		flex-direction: column;
		margin-left: 20rpx;
		width: 100%;

		&__name {
			font-size: 26rpx;
			font-weight: bold;
		}

		&__desc {
			margin: 10rpx 0;
			font-size: 22rpx;
			font-weight: bold;
			color: $u-type-info;
		}
	}

	.item-menu-image {
		width: 100rpx;
		height: 100rpx;
		border-radius: 20rpx;
	}

	.item-menu-price {
		display: flex;
		justify-content: space-between;

		&__color {
			font-weight: bold;
			font-size: 24rpx;
			color: #EE2F37;
		}

		&__num {
			color: $u-type-info;
			font-size: 22rpx;
		}
	}

	.total-price {
		text-align: right;
		font-size: 22rpx;
		font-weight: bold;
		margin-top: 30rpx;
	}

	.again-btn {
		display: flex;
		justify-content: flex-end;
		margin-top: 30rpx;
	}

	.empty-order {
		text-align: center;
		padding: 80rpx;
		color: #999;
		font-size: 28rpx;
	}
</style>