<template>
	<view class="records-page">
		<view v-if="loading" class="loading-tip">加载中...</view>
		<view v-else-if="!records.length" class="empty-tip">暂无兑换记录</view>
		<view v-else class="record-list">
			<view class="record-card" v-for="item in records" :key="item.id">
				<view class="record-card__left">
					<image v-if="item.productImage" class="record-card__image" :src="assetUrl(item.productImage)" mode="aspectFill" />
					<view v-else class="record-card__image record-card__image--placeholder">
						<u-icon name="gift" size="40" color="#ccc" />
					</view>
				</view>
				<view class="record-card__right">
					<view class="record-card__name u-line-1">{{ item.productName }}</view>
					<view class="record-card__price">
						<text class="record-card__points">{{ item.pointsPrice }}积分</text>
						<text v-if="item.cashPrice > 0" class="record-card__cash"> + ¥{{ item.cashPrice }}</text>
					</view>
					<view class="record-card__bottom">
						<view class="record-card__status" :class="'record-card__status--' + item.status">
							{{ statusMap[item.status] || item.status }}
						</view>
						<view class="record-card__time">{{ formatTime(item.createdAt) }}</view>
					</view>
					<view v-if="item.trackingNo" class="record-card__tracking">
						物流单号：{{ item.trackingNo }}
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getMyExchangeRecords } from '@/common/api.js';
	export default {
		data() {
			return {
				loading: true,
				records: [],
				statusMap: {
					pending: '待发货',
					shipped: '已发货',
					completed: '已完成'
				}
			}
		},
		onLoad() {
			this.loadRecords();
		},
		onShow() {
			this.loadRecords();
		},
		methods: {
			/** 下拉刷新：重新拉取兑换记录并渲染 */
			loadData() {
				return this.loadRecords();
			},
			async loadRecords() {
				this.loading = true;
				try {
					const list = await getMyExchangeRecords();
					this.records = list || [];
				} catch (e) {
					this.records = [];
				}
				this.loading = false;
			},
			formatTime(t) {
				if (!t) return '';
				return String(t).replace('T', ' ').substring(0, 16);
			}
		}
	}
</script>

<style lang="scss">
	.records-page {
		min-height: 100vh;
		background: #f5f5f5;
		padding: 20rpx;
	}
	.loading-tip, .empty-tip {
		text-align: center;
		padding: 120rpx 0;
		color: #999;
		font-size: 28rpx;
	}
	.record-card {
		display: flex;
		background: #fff;
		border-radius: 16rpx;
		padding: 24rpx;
		margin-bottom: 20rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);

		&__left {
			flex-shrink: 0;
			margin-right: 20rpx;
		}
		&__image {
			width: 120rpx;
			height: 120rpx;
			border-radius: 12rpx;
			background: #f0f0f0;
			display: flex;
			align-items: center;
			justify-content: center;
		}
		&__image--placeholder {
			display: flex;
			align-items: center;
			justify-content: center;
		}
		&__right {
			flex: 1;
			min-width: 0;
		}
		&__name {
			font-size: 28rpx;
			font-weight: 600;
			color: #333;
			margin-bottom: 8rpx;
		}
		&__price {
			margin-bottom: 8rpx;
		}
		&__points {
			color: #e6a23c;
			font-weight: 600;
			font-size: 26rpx;
		}
		&__cash {
			color: #999;
			font-size: 24rpx;
		}
		&__bottom {
			display: flex;
			align-items: center;
			justify-content: space-between;
		}
		&__status {
			font-size: 24rpx;
			padding: 2rpx 12rpx;
			border-radius: 6rpx;
			&--pending {
				color: #e6a23c;
				background: #fdf6ec;
			}
			&--shipped {
				color: #409eff;
				background: #ecf5ff;
			}
			&--completed {
				color: #67c23a;
				background: #f0f9eb;
			}
		}
		&__time {
			font-size: 22rpx;
			color: #999;
		}
		&__tracking {
			margin-top: 8rpx;
			font-size: 22rpx;
			color: #666;
		}
	}
</style>
