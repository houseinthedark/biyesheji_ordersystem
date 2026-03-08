<template>
	<view class="coupon-page">
		<view class="tabs">
			<view
				v-for="tab in tabs"
				:key="tab.value"
				class="tabs__item"
				:class="{ 'tabs__item--active': currentTab === tab.value }"
				@click="currentTab = tab.value"
			>
				{{ tab.label }}
			</view>
		</view>

		<view v-if="loading" class="loading-wrap">
			<u-loading mode="circle"></u-loading>
		</view>
		<view v-else-if="filteredList.length === 0" class="empty-wrap">
			<u-icon name="file-text" size="80" color="#ccc"></u-icon>
			<text class="empty-wrap__text">{{ emptyText }}</text>
		</view>
		<view v-else class="coupon-list">
			<view
				v-for="item in filteredList"
				:key="item.id"
				class="coupon-card"
				:class="{
					'coupon-card--used': (item.displayStatus || item.status) === 'used',
					'coupon-card--expired': (item.displayStatus || item.status) === 'expired'
				}"
			>
				<view class="coupon-card__left">
					<view class="coupon-card__value">
						<text v-if="couponType(item) === 1" class="coupon-card__symbol">¥</text>
						<text class="coupon-card__amount">{{ formatValue(item) }}</text>
						<text v-if="couponType(item) === 2" class="coupon-card__unit">折</text>
					</view>
					<view class="coupon-card__condition">
						{{ conditionText(item) }}
					</view>
				</view>
				<view class="coupon-card__right">
					<view class="coupon-card__name">{{ item.couponName || item.name || '优惠券' }}</view>
					<view class="coupon-card__time">
						有效期至 {{ displayValidEnd(item) }}
					</view>
					<view v-if="(item.displayStatus || item.status) === 'unused'" class="coupon-card__action" @click.stop="goUse(item)">
						去使用
					</view>
					<view v-if="(item.displayStatus || item.status) === 'used'" class="coupon-card__stamp">已使用</view>
					<view v-else-if="(item.displayStatus || item.status) === 'expired'" class="coupon-card__stamp coupon-card__stamp--expired">已过期</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getMyCoupons } from '@/common/api.js';

	export default {
		data() {
			return {
				currentTab: 'unused',
				loading: false,
				allCoupons: [],
				tabs: [
					{ label: '可使用', value: 'unused' },
					{ label: '已使用', value: 'used' },
					{ label: '已过期', value: 'expired' }
				]
			}
		},
		computed: {
			filteredList() {
				return this.allCoupons;
			},
			emptyText() {
				const map = { unused: '暂无可用优惠券', used: '暂无已使用优惠券', expired: '暂无已过期优惠券' };
				return map[this.currentTab] || '暂无优惠券';
			}
		},
		watch: {
			currentTab() {
				this.loadData();
			}
		},
		onLoad() {
			this.loadData();
		},
		onShow() {
			this.loadData();
		},
		methods: {
			async loadData() {
				this.loading = true;
				try {
					const list = await getMyCoupons(this.currentTab);
					this.allCoupons = Array.isArray(list) ? list : [];
				} catch (e) {
					this.allCoupons = [];
				} finally {
					this.loading = false;
				}
			},
			couponType(item) {
				const t = item.couponType != null ? item.couponType : item.type;
				return Number(t);
			},
			formatValue(item) {
				const type = this.couponType(item);
				const val = this.getCouponValueNum(item);
				if (type === 2) return isNaN(val) ? 0 : val;
				return isNaN(val) ? 0 : (val % 1 === 0 ? val : val.toFixed(2));
			},
			getCouponValueNum(item) {
				const raw = item.couponValue != null ? item.couponValue : item.value;
				if (raw == null || raw === '') return 0;
				const n = Number(raw);
				return isNaN(n) ? 0 : n;
			},
			conditionText(item) {
				const minSpend = Number(item.minSpend != null ? item.minSpend : item.min_spend) || 0;
				const type = this.couponType(item);
				const val = this.getCouponValueNum(item);
				const valStr = type === 2 ? (isNaN(val) ? '0折' : `${val}折`) : (val > 0 ? `减${val}元` : '可用');
				if (minSpend <= 0) return type === 2 ? `无门槛 ${valStr}` : (val > 0 ? `无门槛${valStr}` : '无门槛');
				return `满${minSpend}元${valStr}`;
			},
			displayValidEnd(item) {
				const dt = item.validEnd != null ? item.validEnd : item.valid_end;
				const s = this.formatDate(dt);
				return (s != null && s !== 'undefined' && String(s).trim()) ? s : '--';
			},
			formatDate(dt) {
				if (dt == null || dt === undefined) return '--';
				if (typeof dt === 'string') {
					const s = dt.trim();
					if (!s || s === 'undefined') return '--';
					return s.substring(0, 10);
				}
				if (Array.isArray(dt) && dt.length >= 3) return [dt[0], String(dt[1]).padStart(2, '0'), String(dt[2]).padStart(2, '0')].join('-');
				const s = String(dt);
				if (s === 'undefined' || s === 'null') return '--';
				return s.substring(0, 10);
			},
			goUse(item) {
				if ((item.displayStatus || item.status) !== 'unused') return;
				uni.switchTab({ url: '/pages/menu/menu' });
			}
		}
	}
</script>

<style lang="scss">
	.coupon-page {
		min-height: 100vh;
		background-color: #f5f2ef;
	}

	.tabs {
		display: flex;
		background-color: #fff;
		padding: 0 20rpx;
		border-bottom: 1rpx solid #eee;

		&__item {
			flex: 1;
			text-align: center;
			padding: 24rpx 0;
			font-size: 28rpx;
			color: #666;
			position: relative;

			&--active {
				color: #4a4a4a;
				font-weight: bold;

				&::after {
					content: '';
					position: absolute;
					bottom: 0;
					left: 50%;
					transform: translateX(-50%);
					width: 60rpx;
					height: 4rpx;
					background: #4a4a4a;
					border-radius: 2rpx;
				}
			}
		}
	}

	.loading-wrap {
		display: flex;
		justify-content: center;
		padding: 100rpx 0;
	}

	.empty-wrap {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 120rpx 0;

		&__text {
			margin-top: 20rpx;
			font-size: 26rpx;
			color: #999;
		}
	}

	.coupon-list {
		padding: 20rpx;
	}

	.coupon-card {
		display: flex;
		background: #fff;
		border-radius: 16rpx;
		margin-bottom: 20rpx;
		overflow: hidden;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
		position: relative;

		&__left {
			width: 220rpx;
			background: linear-gradient(135deg, #3d3d3d 0%, #4a4a4a 100%);
			color: #fff;
			display: flex;
			flex-direction: column;
			align-items: center;
			justify-content: center;
			padding: 20rpx;
		}

		&__value {
			display: flex;
			align-items: baseline;
		}

		&__symbol {
			font-size: 28rpx;
			margin-right: 4rpx;
		}

		&__amount {
			font-size: 56rpx;
			font-weight: bold;
			line-height: 1;
		}

		&__unit {
			font-size: 24rpx;
			margin-left: 4rpx;
		}

		&__condition {
			font-size: 20rpx;
			margin-top: 8rpx;
			opacity: 0.85;
		}

		&__right {
			flex: 1;
			padding: 24rpx 20rpx;
			display: flex;
			flex-direction: column;
			justify-content: center;
		}

		&__name {
			font-size: 28rpx;
			font-weight: bold;
			margin-bottom: 8rpx;
		}

		&__time {
			font-size: 22rpx;
			color: #999;
		}

		&__action {
			margin-top: 16rpx;
			display: inline-flex;
			align-items: center;
			justify-content: center;
			padding: 10rpx 24rpx;
			font-size: 24rpx;
			color: #4a4a4a;
			border: 1rpx solid #4a4a4a;
			border-radius: 24rpx;
			align-self: flex-start;
		}

		&__stamp {
			position: absolute;
			right: 20rpx;
			top: 20rpx;
			font-size: 22rpx;
			color: #999;
			border: 2rpx solid #ccc;
			padding: 4rpx 12rpx;
			border-radius: 6rpx;
			transform: rotate(15deg);

			&--expired {
				color: #ccc;
				border-color: #e0e0e0;
			}
		}

		&--used,
		&--expired {
			opacity: 0.6;

			.coupon-card__left {
				background: linear-gradient(135deg, #bbb 0%, #ddd 100%);
			}
		}
	}
</style>
