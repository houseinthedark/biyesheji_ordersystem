<template>
	<view class="activity-page">
		<!-- 头部氛围区 -->
		<view class="activity-header">
			<view class="activity-header__bg"></view>
			<view class="activity-header__card">
				<u-swiper
					:list="bannerListForSwiper"
					:keyName="'imageUrl'"
					height="260"
					:border-radius="18"
				></u-swiper>
				<view class="activity-header__marquee">
					<u-icon name="volume-up" color="#FFE082" size="24"></u-icon>
					<view class="activity-header__marquee-text u-line-1">
						{{ marqueeText }}
					</view>
				</view>
			</view>
		</view>

		<!-- 每日签到 -->
		<view class="section">
			<view class="section__title">每日签到</view>
			<view class="checkin">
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
					<view class="checkin__reward">
						+{{ item.points }}积分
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
		</view>

		<!-- 核心游戏区 -->
		<view class="section">
			<view class="section__title">欢乐游乐场</view>
			<view class="game-zone">
				<view class="game-card game-card--wheel" @click="openLuckyWheel">
					<view class="game-card__badge">100%中奖</view>
					<view class="game-card__title">幸运大转盘</view>
					<view class="game-card__desc">赢免单 / 大额券</view>
				</view>
				<view class="game-card game-card--scratch" @click="openScratch">
					<view class="game-card__badge">今日运势</view>
					<view class="game-card__title">手气刮刮乐</view>
					<view class="game-card__desc">轻轻一刮有惊喜</view>
				</view>
			</view>
		</view>

		<!-- 邀请裂变 -->
		<view class="section">
			<view class="section__title">邀请有礼</view>
			<view class="invite-card" @click="onInvite">
				<view class="invite-card__left">
					<view class="invite-card__title">邀请好友一起吃</view>
					<view class="invite-card__desc">你得 20 元券， TA 得新人礼包</view>
					<view class="invite-card__count">已邀请 {{ invitedCount }} 人</view>
				</view>
				<view class="invite-card__right">
					<view class="invite-card__btn">去邀请</view>
				</view>
			</view>
		</view>

		<!-- 活动列表 -->
		<view class="section">
			<view class="section__title">正在进行</view>
			<view class="campaign-list">
				<view
				class="campaign-item"
				v-for="item in visibleCampaigns"
				:key="item.id"
					@click="openCampaign(item)"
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
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getCampaigns, getBanners } from '@/common/api.js';
	export default {
		data() {
			return {
				bannerList: [],
				marqueeText: '恭喜 138****8888 刚刚抽中了 100 元现金券！',
				checkInState: {
					hasCheckedInToday: false,
					continueDays: 2,
					rewardsConfig: [
						{ day: 1, points: 5, isBigReward: false },
						{ day: 2, points: 5, isBigReward: false },
						{ day: 3, points: 15, isBigReward: true },
						{ day: 4, points: 5, isBigReward: false },
						{ day: 5, points: 5, isBigReward: false },
						{ day: 6, points: 10, isBigReward: false },
						{ day: 7, points: 30, isBigReward: true }
					]
				},
				invitedCount: 0,
			campaigns: []
			}
		},
	onLoad() {
		this.loadActivityData();
	},
	onShow() {
		this.loadActivityData();
	},
	computed: {
		bannerListForSwiper() {
			return (this.bannerList || []).map(b => ({ ...b, imageUrl: this.assetUrl(b.imageUrl) }));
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
		async loadActivityData() {
			try {
				const [banners, campaigns] = await Promise.all([
					getBanners('activity'),
					getCampaigns()
				]);
				this.bannerList = (banners || []).map((b, idx) => ({
					id: b.id || ('b' + idx),
					imageUrl: b.image || '',
					linkUrl: b.jumpUrl || '',
					title: b.title || ''
				}));
				if (!this.bannerList.length) {
					this.bannerList = [{
						id: 'fallback',
						imageUrl: '/static/activity/banner-1.jpg',
						linkUrl: '',
						title: '活动中心'
					}];
				}
				this.campaigns = (campaigns || []).map((c, idx) => ({
					id: c.id || ('c' + idx),
					title: c.title || '',
					subtitle: c.subtitle || '',
					coverImage: c.coverImage || '',
					type: c.type || '',
					startTime: c.startTime || '',
					endTime: c.endTime || '',
					tag: c.tag || '',
					reward: c.reward || {}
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
		onCheckIn() {
				if (this.checkInState.hasCheckedInToday) {
					uni.showToast({
						title: '今天已经签过到啦',
						icon: 'none'
					});
					return;
				}
				this.checkInState.hasCheckedInToday = true;
				this.checkInState.continueDays = Math.min(
					this.checkInState.continueDays + 1,
					this.checkInState.rewardsConfig.length
				);
				uni.showToast({
					title: '签到成功，积分到账',
					icon: 'success'
				});
			},
			openLuckyWheel() {
				uni.showToast({
					title: '后续可接入抽奖大转盘',
					icon: 'none'
				});
			},
			openScratch() {
				uni.showToast({
					title: '后续可接入刮刮乐玩法',
					icon: 'none'
				});
			},
			onInvite() {
				uni.showToast({
					title: '点击右上角分享给好友即可邀请',
					icon: 'none'
				});
			},
			openCampaign(item) {
				uni.showToast({
					title: item.title,
					icon: 'none'
				});
			}
		}
	}
</script>

<style lang="scss">
	.activity-page {
		min-height: 100vh;
		background: linear-gradient(180deg, #3f1c7d 0%, #8e24aa 40%, #d81b60 80%, #f4511e 100%);
		padding-bottom: 40rpx;
	}

	.activity-header {
		position: relative;

		&__bg {
			height: 320rpx;
		}

		&__card {
			position: absolute;
			left: 0;
			right: 0;
			top: 80rpx;
			margin: 0 30rpx;
			padding: 20rpx 20rpx 16rpx;
			border-radius: 22rpx;
			background: linear-gradient(135deg, rgba(255, 255, 255, 0.15), rgba(255, 255, 255, 0.05));
			box-shadow: 0 16rpx 40rpx rgba(0, 0, 0, 0.35);
			backdrop-filter: blur(10rpx);
		}

		&__marquee {
			margin-top: 14rpx;
			display: flex;
			align-items: center;
			background: rgba(0, 0, 0, 0.4);
			border-radius: 999rpx;
			padding: 6rpx 14rpx;
		}

		&__marquee-text {
			color: #fff7e6;
			font-size: 22rpx;
			margin-left: 8rpx;
		}
	}

	.section {
		margin: 220rpx 20rpx 0;

		&:first-of-type {
			margin-top: 220rpx;
		}

		&__title {
			color: #ffffff;
			font-size: 30rpx;
			font-weight: bold;
			margin-bottom: 12rpx;
		}
	}

	.checkin {
		display: flex;
		justify-content: space-between;
		padding: 18rpx 18rpx 10rpx;
		border-radius: 18rpx;
		background: rgba(0, 0, 0, 0.35);

		&__item {
			flex: 1;
			align-items: center;
			display: flex;
			flex-direction: column;
		}

		&__circle {
			width: 56rpx;
			height: 56rpx;
			border-radius: 999rpx;
			background: rgba(255, 255, 255, 0.16);
			color: #ffeb3b;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 26rpx;
			margin-bottom: 6rpx;
		}

		&__circle--done {
			background: linear-gradient(135deg, #ffd54f, #ff6f00);
			color: #4e342e;
		}

		&__circle--big {
			transform: scale(1.15);
			box-shadow: 0 0 0 4rpx rgba(255, 234, 0, 0.3);
		}

		&__reward {
			font-size: 20rpx;
			color: #ffe082;
		}

		&__btn {
			margin-top: 14rpx;
			height: 80rpx;
			border-radius: 999rpx;
			background: linear-gradient(135deg, #ffeb3b, #ff9800);
			display: flex;
			align-items: center;
			justify-content: center;
			color: #4e342e;
			font-size: 30rpx;
			font-weight: bold;
			box-shadow: 0 10rpx 25rpx rgba(255, 193, 7, 0.6);
		}

		&__btn--disabled {
			background: rgba(255, 255, 255, 0.4);
			color: #8d6e63;
			box-shadow: none;
		}
	}

	.game-zone {
		display: flex;
		margin-top: 10rpx;
	}

	.game-card {
		flex: 1;
		height: 180rpx;
		border-radius: 18rpx;
		margin-right: 12rpx;
		padding: 18rpx;
		position: relative;
		overflow: hidden;
		color: #ffffff;

		&:last-child {
			margin-right: 0;
		}

		&--wheel {
			background: radial-gradient(circle at top left, #ffeb3b, #d32f2f);
		}

		&--scratch {
			background: radial-gradient(circle at top right, #b39ddb, #7b1fa2);
		}

		&__badge {
			position: absolute;
			top: 10rpx;
			right: 14rpx;
			padding: 4rpx 10rpx;
			border-radius: 999rpx;
			background: rgba(0, 0, 0, 0.35);
			font-size: 20rpx;
		}

		&__title {
			font-size: 28rpx;
			font-weight: bold;
			margin-bottom: 4rpx;
		}

		&__desc {
			font-size: 22rpx;
			opacity: 0.9;
		}
	}

	.invite-card {
		margin-top: 6rpx;
		padding: 20rpx 22rpx;
		border-radius: 18rpx;
		background: linear-gradient(135deg, #ffcc80, #ff7043);
		display: flex;
		align-items: center;
		color: #4e342e;

		&__left {
			flex: 1;
		}

		&__title {
			font-size: 28rpx;
			font-weight: bold;
			margin-bottom: 4rpx;
		}

		&__desc {
			font-size: 22rpx;
			margin-bottom: 4rpx;
		}

		&__count {
			font-size: 20rpx;
		}

		&__right {
			margin-left: 16rpx;
		}

		&__btn {
			padding: 10rpx 18rpx;
			border-radius: 999rpx;
			border: 2rpx solid rgba(255, 255, 255, 0.85);
			color: #ffffff;
			font-size: 24rpx;
		}
	}

	.campaign-list {
		margin-top: 6rpx;
		border-radius: 18rpx;
		background: rgba(255, 255, 255, 0.06);
		backdrop-filter: blur(10rpx);
	}

	.campaign-item {
		display: flex;
		padding: 16rpx;
		border-bottom: 1rpx solid rgba(255, 255, 255, 0.08);

		&:last-child {
			border-bottom-width: 0;
		}

		&__cover {
			width: 140rpx;
			height: 100rpx;
			border-radius: 12rpx;
			margin-right: 12rpx;
		}

		&__info {
			flex: 1;
		}

		&__title {
			color: #ffffff;
			font-size: 26rpx;
			margin-bottom: 4rpx;
		}

		&__subtitle {
			color: #ffe0b2;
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
			color: #ffeb3b;
		}

		&__status {
			font-size: 20rpx;
			color: #f8bbd0;
		}
	}
</style>

