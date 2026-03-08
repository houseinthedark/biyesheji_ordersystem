<template>
	<view class="activity-page">
		<!-- 每日签到 -->
		<view class="section">
			<view class="section__title">每日签到</view>
			<view v-if="!checkInState.hasConfig" class="checkin checkin--empty">
				<text class="checkin__empty-text">暂未开放签到，敬请期待</text>
			</view>
			<template v-else>
				<view class="checkin" :class="{ 'checkin--grid': isCheckinGrid }">
					<!-- ≤7 天：横向一排 -->
					<view v-if="!isCheckinGrid" class="checkin__row">
						<view
							v-for="item in checkInState.rewardsConfig"
							:key="item.day"
							class="checkin__item"
						>
							<view
								class="checkin__circle"
								:class="{
									'checkin__circle--done': item.day <= checkInState.continueDays,
									'checkin__circle--big': item.isBigReward
								}"
							>
								<text v-if="item.day <= checkInState.continueDays">✓</text>
								<text v-else>{{ item.day }}</text>
							</view>
							<view class="checkin__rewards">
								<view class="checkin__reward">+{{ item.points }}积分</view>
								<view v-if="item.hasCoupon" class="checkin__coupon">券</view>
							</view>
						</view>
					</view>
					<!-- >7 天：竖向网格，每行 6 个 -->
					<view v-else class="checkin__grid">
						<view
							v-for="item in checkInState.rewardsConfig"
							:key="item.day"
							class="checkin__item checkin__item--grid"
						>
							<view
								class="checkin__circle checkin__circle--grid"
								:class="{
									'checkin__circle--done': item.day <= checkInState.continueDays,
									'checkin__circle--big': item.isBigReward
								}"
							>
								<text v-if="item.day <= checkInState.continueDays">✓</text>
								<text v-else>{{ item.day }}</text>
							</view>
							<view class="checkin__rewards checkin__rewards--grid">
								<view class="checkin__reward checkin__reward--grid">+{{ item.points }}积分</view>
								<view v-if="item.hasCoupon" class="checkin__coupon checkin__coupon--grid">券</view>
							</view>
						</view>
					</view>
				</view>
				<view
					class="checkin__btn"
					:class="{ 'checkin__btn--disabled': checkInState.hasCheckedInToday }"
					@click="onCheckIn"
				>
					{{ checkInState.hasCheckedInToday ? '今日已签到' : '立即签到' }}
				</view>
			</template>
		</view>

		<!-- 活动列表 -->
		<view class="section">
			<view class="section__title">正在进行</view>
			<view class="campaign-list">
				<view
					class="campaign-item"
					v-for="item in visibleCampaigns"
					:key="item.id"
				>
					<image class="campaign-item__cover" :src="assetUrl(item.coverImage)" mode="aspectFill"></image>
					<view class="campaign-item__info">
						<view class="campaign-item__title u-line-2">{{ item.title }}</view>
						<view class="campaign-item__subtitle u-line-1">{{ item.subtitle }}</view>
						<view class="campaign-item__meta">
						<view class="campaign-item__tag" v-if="item.tag">{{ item.tag }}</view>
						<view class="campaign-item__status">
							{{ getCampaignStatus(item) }}
						</view>
					</view>
						<view class="campaign-item__action">
							<view
								v-if="item.canParticipate"
								class="campaign-item__btn"
								@click.stop="onParticipate(item)"
							>立即参与</view>
							<view v-else class="campaign-item__btn campaign-item__btn--done">已参与</view>
							<view v-if="item.maxParticipants > 0" class="campaign-item__quota">
								剩余 {{ item.maxParticipants - item.participantCount }} 名额
							</view>
						</view>
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getCampaigns, getCheckinConfig, doCheckin, participateCampaign, getProfile } from '@/common/api.js';
	export default {
		data() {
			return {
				checkInState: {
					hasCheckedInToday: false,
					continueDays: 0,
					rewardsConfig: []
				},
				campaigns: []
			}
		},
	onLoad() {
		this.loadData();
	},
	onShow() {
		this.loadData();
	},
	computed: {
		/** 大于 7 天时用竖向网格（支持 28/29/30/31 等任意天数） */
		isCheckinGrid() {
			return (this.checkInState.rewardsConfig || []).length > 7;
		},
		visibleCampaigns() {
			const now = Date.now();
			return this.campaigns.filter(c => {
				const end = new Date(c.endTime).getTime();
				return end > now;
			});
		}
	},
	methods: {
		/** 下拉刷新：重新拉取活动与签到配置并渲染 */
		async loadData() {
			await Promise.all([this.loadCampaigns(), this.loadCheckinConfig()]);
		},
		async loadCampaigns() {
			try {
				const campaigns = await getCampaigns();
				this.campaigns = (campaigns || []).map((c, idx) => ({
					id: c.id || ('c' + idx),
					title: c.title || '',
					subtitle: c.subtitle || '',
					coverImage: c.coverImage || '',
					type: c.type || '',
					startTime: c.startTime || '',
					endTime: c.endTime || '',
					tag: c.tag || '',
					reward: c.reward || {},
					participantCount: c.participantCount || 0,
					maxParticipants: c.maxParticipants || 0,
					perUserLimit: c.perUserLimit || 1,
					canParticipate: c.canParticipate !== false,
					userParticipated: c.userParticipated || 0,
					fulfillMode: c.fulfillMode || 'instant',
					targetScope: c.targetScope || 'all'
				}));
			} catch (e) {
				// ignore
			}
		},
		getCampaignStatus(item) {
			const now = Date.now();
			const start = new Date(item.startTime).getTime();
			const end = new Date(item.endTime).getTime();
			if (now < start) return '即将开始';
			if (now > end) return '已结束';
			return '进行中';
		},
		async loadCheckinConfig() {
				if (!uni.getStorageSync('token')) {
					this.checkInState.hasConfig = true;
					this.checkInState.rewardsConfig = [
						{ day: 1, points: 5, isBigReward: false, hasCoupon: false },
						{ day: 2, points: 5, isBigReward: false, hasCoupon: false },
						{ day: 3, points: 5, isBigReward: false, hasCoupon: false },
						{ day: 4, points: 5, isBigReward: false, hasCoupon: false },
						{ day: 5, points: 5, isBigReward: false, hasCoupon: false },
						{ day: 6, points: 5, isBigReward: false, hasCoupon: false },
						{ day: 7, points: 50, isBigReward: true, hasCoupon: false }
					];
					return Promise.resolve();
				}
				try {
					const data = await getCheckinConfig();
					const hasRules = data && data.rules && Array.isArray(data.rules) && data.rules.length > 0;
					this.checkInState.hasConfig = !!hasRules;
					if (hasRules) {
						const maxPoints = Math.max(...data.rules.map(r => Number(r.rewardPoints || 0)));
						this.checkInState.rewardsConfig = data.rules.map(r => {
							const couponId = r.rewardCouponId;
							const hasCoupon = couponId != null && String(couponId).trim() !== '';
							return {
								day: r.day,
								points: r.rewardPoints || 5,
								isBigReward: Number(r.rewardPoints || 0) >= maxPoints && maxPoints > 5,
								hasCoupon
							};
						});
					} else {
						this.checkInState.rewardsConfig = [];
					}
					this.checkInState.hasCheckedInToday = !!data && !!data.todayChecked;
					this.checkInState.continueDays = (data && data.consecutiveDays) || 0;
				} catch (e) {
					this.checkInState.hasConfig = false;
					this.checkInState.rewardsConfig = [];
				}
			},
			async onCheckIn() {
				if (this.checkInState.hasCheckedInToday) {
					uni.showToast({ title: '今天已经签过到啦', icon: 'none' });
					return;
				}
				if (!uni.getStorageSync('token')) {
					uni.showToast({ title: '请先登录', icon: 'none' });
					return;
				}
				try {
					const res = await doCheckin();
					this.checkInState.hasCheckedInToday = true;
					this.checkInState.continueDays = res.consecutiveDays || (this.checkInState.continueDays + 1);
					let msg = '签到成功，+' + (res.rewardPoints || 0) + '积分';
					if (res.rewardCouponId) msg += '，获得优惠券';
					uni.showToast({ title: msg, icon: 'success', duration: 2000 });
					// 拉取最新用户信息，使积分在「我的」、积分商城、钱包等全站生效
					try {
						const profile = await getProfile();
						if (profile && (profile.points != null || profile.consecutiveCheckinDays != null)) {
							const prev = uni.getStorageSync('userInfo') || {};
							uni.setStorageSync('userInfo', { ...prev, ...profile });
						}
					} catch (_) {}
				} catch (e) {
					uni.showToast({ title: (e && e.message) || '签到失败', icon: 'none' });
				}
			},
			async onParticipate(item) {
				if (!uni.getStorageSync('token')) {
					uni.showToast({ title: '请先登录', icon: 'none' });
					return;
				}
				const isUnconditional = item.targetScope === 'all' && item.fulfillMode === 'instant';
				if (isUnconditional) {
					try {
						const res = await participateCampaign(item.id);
						item.canParticipate = false;
						item.userParticipated = (item.userParticipated || 0) + 1;
						item.participantCount = (item.participantCount || 0) + 1;
						const msg = (res && res.message) || '参与成功';
						uni.showToast({ title: msg, icon: 'success', duration: 2000 });
					} catch (e) {
						uni.showToast({ title: (e && e.message) || '参与失败', icon: 'none' });
					}
				} else {
					uni.setStorageSync('pendingCampaignId', item.id);
					uni.switchTab({ url: '/pages/menu/menu' });
				}
			}
		}
	}
</script>

<style lang="scss">
	/* 与全站统一：浅色页、白卡片、炭灰强调，无金、低调沉稳 */
	.activity-page {
		min-height: 100vh;
		background: #f5f2ef;
		padding-bottom: 40rpx;
	}

	.section {
		margin: 36rpx 20rpx 0;

		&:first-of-type {
			margin-top: 0rpx;
		}

		&__title {
			color: #2c2c2c;
			font-size: 30rpx;
			font-weight: 600;
			letter-spacing: 0.5rpx;
			margin-bottom: 12rpx;
		}
	}

	.checkin {
		padding: 18rpx 18rpx 10rpx;
		border-radius: 16rpx;
		background: #ffffff;
		border: 1rpx solid rgba(0, 0, 0, 0.06);
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);

		&--empty {
			justify-content: center;
			align-items: center;
			min-height: 120rpx;
			display: flex;
		}

		&--grid {
			padding: 14rpx 10rpx 10rpx;
		}

		&__empty-text {
			color: #6b6b6b;
			font-size: 28rpx;
		}

		&__row {
			display: flex;
			justify-content: space-between;
			align-items: flex-start;
		}

		&__grid {
			display: flex;
			flex-wrap: wrap;
			justify-content: space-between;
		}

		&__item {
			align-items: center;
			display: flex;
			flex-direction: column;
			margin-bottom: 8rpx;

			&--grid {
				width: calc(100% / 6);
				box-sizing: border-box;
				flex: 0 0 calc(100% / 6);
				margin-bottom: 14rpx;
			}
		}

		&__circle {
			width: 52rpx;
			height: 52rpx;
			border-radius: 999rpx;
			background: transparent;
			border: 1rpx solid #d8d8d8;
			color: #5c5c5c;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 26rpx;
			margin-bottom: 6rpx;

			&--grid {
				width: 44rpx;
				height: 44rpx;
				font-size: 22rpx;
				margin-bottom: 4rpx;
			}
		}

		&__circle--done {
			background: #e8e8e8;
			border-color: #c8c8c8;
			color: #2c2c2c;
		}

		&__circle--big {
			background: #4a4a4a;
			border-color: #4a4a4a;
			color: #ffffff;
		}

		&__rewards {
			display: flex;
			flex-direction: column;
			align-items: center;
			gap: 2rpx;

			&--grid {
				gap: 0;
			}
		}

		&__reward {
			font-size: 20rpx;
			color: #6b6b6b;
			white-space: nowrap;

			&--grid {
				font-size: 18rpx;
			}
		}

		&__coupon {
			font-size: 18rpx;
			color: #4a4a4a;
			line-height: 1.2;

			&--grid {
				font-size: 16rpx;
			}
		}

		&__btn {
			margin-top: 14rpx;
			height: 80rpx;
			border-radius: 12rpx;
			background: #4a4a4a;
			border: none;
			display: flex;
			align-items: center;
			justify-content: center;
			color: #ffffff;
			font-size: 28rpx;
			font-weight: 500;
		}

		&__btn--disabled {
			background: #e0e0e0;
			color: #8a8a8a;
		}
	}

	.campaign-list {
		margin-top: 6rpx;
		border-radius: 16rpx;
		background: #ffffff;
		border: 1rpx solid rgba(0, 0, 0, 0.06);
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
		overflow: hidden;
	}

	.campaign-item {
		display: flex;
		padding: 20rpx 16rpx;
		border-bottom: 1rpx solid rgba(0, 0, 0, 0.06);

		&:last-child {
			border-bottom-width: 0;
		}

		&__cover {
			width: 140rpx;
			height: 100rpx;
			border-radius: 10rpx;
			margin-right: 16rpx;
			background: #f0f0f0;
		}

		&__info {
			flex: 1;
		}

		&__title {
			color: #2c2c2c;
			font-size: 26rpx;
			font-weight: 500;
			margin-bottom: 4rpx;
		}

		&__subtitle {
			color: #6b6b6b;
			font-size: 22rpx;
			margin-bottom: 6rpx;
		}

		&__meta {
			display: flex;
			justify-content: space-between;
			align-items: center;
		}

		&__tag {
			font-size: 20rpx;
			color: #5c5c5c;
		}

		&__status {
			font-size: 20rpx;
			color: #6b6b6b;
		}

		&__action {
			display: flex;
			align-items: center;
			margin-top: 8rpx;
			gap: 12rpx;
		}

		&__btn {
			font-size: 22rpx;
			padding: 6rpx 20rpx;
			border-radius: 8rpx;
			background: #4a4a4a;
			color: #ffffff;
			font-weight: 500;
		}

		&__btn--done {
			background: #e8e8e8;
			color: #6b6b6b;
		}

		&__quota {
			font-size: 20rpx;
			color: #8a8a8a;
		}
	}
</style>

