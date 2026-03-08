<template>
	<view v-if="authChecked && isLoggedIn">
		<view class="content" v-for="(item, index) in orderList" :key="item._renderKey">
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

			<view class="menulist" v-if="item.itemCount > 0">
				<image class="item-menu-image" :src="assetUrl(item.firstItemImage || '')"
					mode="aspectFill"></image>
				<view class="item-menu-name">
					<view class="item-menu-name__name">
						{{ item.firstItemName || '—' }}
					</view>
					<view class="item-menu-name__desc">
						共 {{ item.itemCount || 0 }} 件
					</view>
				</view>
			</view>

			<view class="total-price">合计：￥{{ (item.payAmount != null ? item.payAmount : item.totalAmount || 0) }}</view>
			<view v-if="item.status === 'pending'" class="action-row">
				<view class="again-btn" @click="goPay(item)">
					<u-tag text="去支付" mode="plain" shape="circle" type="warning" />
				</view>
				<view class="again-btn" @click="cancelPendingOrder(item)">
					<u-tag text="取消订单" mode="plain" shape="circle" type="info" />
				</view>
			</view>
			<view v-else class="action-row">
				<view class="again-btn" @click="orderDetail(item)">
					<u-tag text="查看详情" mode="plain" shape="circle" type="info" />
				</view>
				<view class="again-btn" @click="oneMore">
					<u-tag text="再来一单" mode="plain" shape="circle" type="info" />
				</view>
			</view>
		</view>
		<view v-if="orderList.length === 0 && !loading" class="empty-order">暂无订单</view>
	</view>
</template>

<script>
	import { getMyOrders, cancelOrder } from '@/common/api.js';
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
			/** 下拉刷新：重新拉取订单列表并渲染 */
			loadData() {
				return this.isLoggedIn ? this.loadOrders() : Promise.resolve();
			},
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
					this.orderList = Array.isArray(list)
						? list
							.filter((item) => !!item)
							.map((item, index) => ({
								...item,
								itemCount: Number(item.itemCount || 0),
								_renderKey: String((item && item.id) || (item && item.orderId) || index)
							}))
						: [];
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
			},
			goPay(item) {
				if (!item) return
				const id = item.id || item.orderId
				if (!id) return
				const amount = Number(item.payAmount != null ? item.payAmount : item.totalAmount || 0) || 0
				uni.navigateTo({
					url: '/subPack/index/payMethod?orderId=' + id + '&amount=' + encodeURIComponent(amount.toFixed(2))
				})
			},
			cancelPendingOrder(item) {
				if (!item) return
				const id = item.id || item.orderId
				if (!id) return
				uni.showModal({
					title: '取消订单',
					content: '确定要取消该待支付订单吗？',
					success: async (res) => {
						if (!res.confirm) return
						try {
							await cancelOrder(id, '用户主动取消')
							uni.showToast({ title: '订单已取消', icon: 'none' })
							this.loadOrders()
						} catch (e) {
							uni.showToast({ title: (e && e.message) || '取消失败', icon: 'none' })
						}
					}
				})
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
		margin-top: 30rpx;
		display: flex;
		justify-content: flex-end;
		margin-left: 12rpx;
	}

	.action-row {
		display: flex;
		justify-content: flex-end;
	}

	.empty-order {
		text-align: center;
		padding: 80rpx;
		color: #999;
		font-size: 28rpx;
	}
</style>