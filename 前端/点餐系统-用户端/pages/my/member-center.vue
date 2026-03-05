<template>
	<view class="member-page">
		<!-- 顶部会员卡片 -->
		<view class="member-header">
			<view class="member-header__bg"></view>
			<view class="member-header__card">
				<view class="member-header__top">
					<view class="member-header__user">
						<u-avatar :src="memberInfo.avatarUrl" size="90"></u-avatar>
						<view class="member-header__user-info">
							<view class="member-header__nickname">{{ memberInfo.nickname }}</view>
							<view class="member-header__level-tag">
								Lv{{ memberInfo.level }} {{ memberInfo.levelName }}
							</view>
						</view>
					</view>
					<view class="member-header__action" @click="showMemberCode">
						<view class="member-header__action-text">会员码</view>
						<u-icon name="scan" size="30" color="#FFC94D"></u-icon>
					</view>
				</view>

				<view class="member-header__progress">
					<view class="member-header__progress-top">
						<view class="member-header__progress-label">
							成长值 {{ memberInfo.currentExp }}/{{ memberInfo.nextLevelExp }}
						</view>
						<view class="member-header__points">
							积分 {{ memberPoints }}
						</view>
					</view>
					<u-line-progress
						:percent="expPercent"
						active-color="#FFD54F"
						inactive-color="rgba(255,255,255,0.25)"
						height="14"
						striped
					></u-line-progress>
					<view class="member-header__progress-tip">
						{{ expTipText }}
					</view>
				</view>
			</view>
		</view>

		<!-- 核心权益 -->
		<view class="section">
			<view class="section__title">我的会员权益</view>
			<view class="privilege-grid">
				<u-grid :col="4" :border="false">
					<u-grid-item
						v-for="item in privilegesWithStatus"
						:key="item.id"
						@click="onPrivilegeClick(item)"
					>
						<view class="privilege-item" :class="{ 'privilege-item--locked': !item.isUnlocked }">
							<image
								class="privilege-item__icon"
								:src="assetUrl(item.icon)"
								mode="aspectFill"
							></image>
							<view class="privilege-item__name">{{ item.name }}</view>
							<view class="privilege-item__desc">{{ item.desc }}</view>
							<view v-if="!item.isUnlocked" class="privilege-item__lock">
								<u-icon name="lock-fill" size="26" color="#FFFFFF"></u-icon>
							</view>
						</view>
					</u-grid-item>
				</u-grid>
			</view>
		</view>

		<!-- 钱包 & 充值 -->
		<view class="section">
			<view class="section__title section__title--space">
				<view>会员钱包</view>
				<view class="section__subtitle">充得多 送得多</view>
			</view>
				<view class="wallet-card">
				<view class="wallet-card__left">
					<view class="wallet-card__label">余额（元）</view>
					<view class="wallet-card__value">{{ (memberInfo.balance != null ? memberInfo.balance : 0).toFixed(2) }}</view>
				</view>
				<view class="wallet-card__right" @click="onTopUpNow">
					立即充值
				</view>
			</view>

			<scroll-view
				class="topup-scroll"
				scroll-x
				show-scrollbar="false"
			>
				<view
					class="topup-item"
					v-for="pkg in topUpPackages"
					:key="pkg.id"
					@click="onSelectPackage(pkg)"
				>
					<view class="topup-item__tag" v-if="pkg.tag">{{ pkg.tag }}</view>
					<view class="topup-item__amount">充{{ pkg.price }}得{{ pkg.amount }}</view>
					<view class="topup-item__gift" v-if="pkg.giftAmount > 0">
						含赠送 {{ pkg.giftAmount }} 元
					</view>
				</view>
			</scroll-view>
		</view>

		<!-- 会员任务 -->
		<view class="section">
			<view class="section__title">会员任务</view>
			<view class="task-list">
				<view
					class="task-item"
					v-for="task in tasks"
					:key="task.id"
				>
					<view class="task-item__info">
						<view class="task-item__title">{{ task.title }}</view>
						<view class="task-item__reward">+{{ task.rewardPoints }} 积分</view>
					</view>
					<view class="task-item__action">
						<u-tag
							v-if="task.status === 'pending'"
							text="去完成"
							type="primary"
							shape="circle"
							plain
							@click="onTaskAction(task)"
						></u-tag>
						<u-tag
							v-else-if="task.status === 'completed'"
							text="领取"
							type="warning"
							shape="circle"
							plain
							@click="onTaskAction(task)"
						></u-tag>
						<u-tag
							v-else
							text="已领取"
							type="info"
							shape="circle"
							plain
						></u-tag>
					</view>
				</view>
			</view>
		</view>

		<!-- 积分商城入口 -->
		<view class="section">
			<view class="mall-banner" @click="goToPointsMall">
				<view class="mall-banner__left">
					<view class="mall-banner__title">去积分商城逛逛</view>
					<view class="mall-banner__desc">多种好礼等你兑换</view>
				</view>
				<view class="mall-banner__right">
					<u-icon name="arrow-right" color="#FFFFFF" size="28"></u-icon>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getProfile, getRechargePackages } from '@/common/api.js';
	export default {
		data() {
			return {
				memberInfo: {
					id: '',
					nickname: '七云食客',
					avatarUrl: '/static/my/avatarurl.jpg',
					level: 1,
					levelName: '',
					currentExp: 0,
					nextLevelExp: 100,
					points: 0,
					balance: 0
				},
				memberPoints: 0,
				privileges: [
					{
						id: 'p1',
						icon: '/static/member/privilege-discount.png',
						name: '全场 9 折',
						desc: '会员下单享专属折扣',
						minLevel: 1
					},
					{
						id: 'p2',
						icon: '/static/member/privilege-delivery.png',
						name: '免配送费',
						desc: '每月赠送免配券',
						minLevel: 2
					},
					{
						id: 'p3',
						icon: '/static/member/privilege-birthday.png',
						name: '生日好礼',
						desc: '生日当月专属礼包',
						minLevel: 2
					},
					{
						id: 'p4',
						icon: '/static/member/privilege-points.png',
						name: '双倍积分',
						desc: '指定时段积分加倍',
						minLevel: 3
					},
					{
						id: 'p5',
						icon: '/static/member/privilege-refund.png',
						name: '极速退款',
						desc: '售后优先处理',
						minLevel: 3
					},
					{
						id: 'p6',
						icon: '/static/member/privilege-seat.png',
						name: '优先排号',
						desc: '门店排队优先',
						minLevel: 2
					},
					{
						id: 'p7',
						icon: '/static/member/privilege-coupon.png',
						name: '专属券包',
						desc: '每周推送券包',
						minLevel: 1
					},
					{
						id: 'p8',
						icon: '/static/member/privilege-more.png',
						name: '更多权益',
						desc: '持续上新中',
						minLevel: 1
					}
				],
				topUpPackages: [
					{
						id: 't1',
						price: 100,
						amount: 110,
						giftAmount: 10,
						tag: '入门'
					},
					{
						id: 't2',
						price: 300,
						amount: 350,
						giftAmount: 50,
						tag: '热销'
					},
					{
						id: 't3',
						price: 500,
						amount: 620,
						giftAmount: 120,
						tag: '超值'
					}
				],
				tasks: [
					{
						id: 'task1',
						title: '每日签到',
						rewardPoints: 5,
						status: 'pending',
						actionUrl: ''
					},
					{
						id: 'task2',
						title: '完善个人资料',
						rewardPoints: 20,
						status: 'pending',
						actionUrl: '/pages/my/profile'
					},
					{
						id: 'task3',
						title: '首单下单',
						rewardPoints: 50,
						status: 'pending',
						actionUrl: '/pages/menu/menu'
					}
				]
			}
		},
		onLoad() {
			this.loadMemberInfo();
			this.loadTopUpPackages();
		},
		onShow() {
			this.loadMemberInfo();
			this.loadTopUpPackages();
		},
		computed: {
			expPercent() {
				if (!this.memberInfo.nextLevelExp) return 0;
				const percent = (this.memberInfo.currentExp / this.memberInfo.nextLevelExp) * 100;
				return percent > 100 ? 100 : Number(percent.toFixed(1));
			},
			expTipText() {
				const diff = this.memberInfo.nextLevelExp - this.memberInfo.currentExp;
				if (diff <= 0) {
					return '已达到当前等级上限，继续点餐可解锁更高等级~';
				}
				return `还差 ${diff} 成长值可升级到更高等级，点餐越多升级越快~`;
			},
			privilegesWithStatus() {
				return this.privileges.map(item => ({
					...item,
					isUnlocked: this.memberInfo.level >= item.minLevel
				}));
			}
		},
		methods: {
			async loadMemberInfo() {
				try {
					const p = await getProfile();
					if (p) {
						this.memberInfo.nickname = p.nickname || p.name || '七云食客';
						this.memberInfo.avatarUrl = this.assetUrl(p.avatar || '/static/my/avatarurl.jpg');
						this.memberInfo.level = p.level != null ? p.level : 1;
						this.memberInfo.currentExp = p.currentExp != null ? p.currentExp : 0;
						this.memberInfo.nextLevelExp = p.nextLevelExp != null ? p.nextLevelExp : 100;
						this.memberInfo.points = p.points != null ? p.points : 0;
						this.memberInfo.balance = p.balance != null ? Number(p.balance) : 0;
						this.memberPoints = this.memberInfo.points;
						if (p.id) this.memberInfo.id = p.id;
					}
				} catch (e) {
					const ui = uni.getStorageSync('userInfo') || {};
					this.memberInfo.points = ui.points != null ? ui.points : 0;
					this.memberInfo.balance = ui.balance != null ? Number(ui.balance) : 0;
					this.memberPoints = this.memberInfo.points;
				}
			},
			async loadTopUpPackages() {
				try {
					const list = await getRechargePackages();
					const mapped = (list || []).map((p) => {
						const pay = Number(p.payAmount != null ? p.payAmount : p.amount || 0);
						const gift = Number(p.giftAmount != null ? p.giftAmount : p.bonus || 0);
						return {
							id: String(p.id),
							price: pay,
							amount: Number((pay + gift).toFixed(2)),
							giftAmount: gift,
							tag: p.tag || ''
						};
					});
					if (mapped.length) this.topUpPackages = mapped;
				} catch (e) {}
			},
			showMemberCode() {
				uni.showToast({
					title: '会员码功能暂未开通',
					icon: 'none'
				});
			},
			onPrivilegeClick(item) {
				if (item.isUnlocked) {
					uni.showModal({
						title: item.name,
						content: item.desc || '会员下单时将自动为您使用此权益',
						showCancel: false
					});
				} else {
					uni.showModal({
						title: '暂未解锁',
						content: `升级到更高等级即可解锁「${item.name}」，多点几单就能解锁啦~`,
						showCancel: false
					});
				}
			},
			onTopUpNow() {
				uni.navigateTo({
					url: '/pages/wallet/recharge'
				});
			},
			onSelectPackage(pkg) {
				uni.navigateTo({
					url: `/pages/wallet/recharge?presetAmount=${encodeURIComponent(pkg.price)}`
				});
			},
			onTaskAction(task) {
				if (task.status === 'pending' && task.actionUrl) {
					uni.navigateTo({
						url: task.actionUrl
					});
					return;
				}
				if (task.status === 'completed') {
					uni.showToast({
						title: '积分已发放',
						icon: 'success'
					});
					task.status = 'claimed';
					return;
				}
				uni.showToast({
					title: '任务已完成',
					icon: 'none'
				});
			},
			goToPointsMall() {
				uni.navigateTo({
					url: '/pages/mall/index'
				});
			}
		}
	}
</script>

<style lang="scss">
	.member-page {
		background-color: #f5f5f5;
		min-height: 100vh;
		padding-bottom: 40rpx;
	}

	.member-header {
		position: relative;

		&__bg {
			height: 380rpx;
			background: linear-gradient(135deg, #ff7043 0%, #d32f2f 40%, #111111 100%);
		}

		&__card {
			position: absolute;
			left: 0;
			right: 0;
			top: 120rpx;
			margin: 0 30rpx;
			border-radius: 24rpx;
			padding: 30rpx;
			background: linear-gradient(135deg, #2c2c2c 0%, #3c3c3c 40%, #ffd54f 120%);
			box-shadow: 0 16rpx 40rpx rgba(0, 0, 0, 0.25);
			color: #ffffff;
		}

		&__top {
			display: flex;
			justify-content: space-between;
			align-items: center;
		}

		&__user {
			display: flex;
			align-items: center;
		}

		&__user-info {
			margin-left: 20rpx;
		}

		&__nickname {
			font-size: 32rpx;
			font-weight: bold;
			margin-bottom: 6rpx;
		}

		&__level-tag {
			display: inline-flex;
			align-items: center;
			padding: 6rpx 14rpx;
			border-radius: 999rpx;
			font-size: 22rpx;
			background: rgba(0, 0, 0, 0.35);
		}

		&__action {
			align-items: center;
			justify-content: center;
			padding: 10rpx 20rpx;
			border-radius: 999rpx;
			background: rgba(0, 0, 0, 0.45);
			display: flex;
		}

		&__action-text {
			margin-right: 8rpx;
			font-size: 24rpx;
		}

		&__progress {
			margin-top: 30rpx;
		}

		&__progress-top {
			display: flex;
			justify-content: space-between;
			align-items: center;
			margin-bottom: 10rpx;
		}

		&__progress-label {
			font-size: 24rpx;
			opacity: 0.9;
		}

		&__points {
			font-size: 24rpx;
			font-weight: bold;
		}

		&__progress-tip {
			margin-top: 10rpx;
			font-size: 22rpx;
			opacity: 0.9;
		}
	}

	.section {
		margin: 40rpx 30rpx 0;

		&:first-of-type {
			/* 第一块需要从会员卡片下方开始，保留一定呼吸感 */
			margin-top: 220rpx;
		}

		&__title {
			font-size: 30rpx;
			font-weight: bold;
			margin-bottom: 16rpx;

			&--space {
				display: flex;
				justify-content: space-between;
				align-items: baseline;
			}
		}

		&__subtitle {
			font-size: 22rpx;
			color: #999999;
		}
	}

	.privilege-grid {
		background-color: #ffffff;
		border-radius: 20rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.03);
		padding: 10rpx 0 20rpx;
	}

	.privilege-item {
		position: relative;
		padding: 20rpx 0;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;

		&__icon {
			width: 72rpx;
			height: 72rpx;
			border-radius: 999rpx;
			margin-bottom: 12rpx;
		}

		&__name {
			font-size: 24rpx;
			font-weight: bold;
			margin-bottom: 4rpx;
		}

		&__desc {
			font-size: 20rpx;
			color: #999999;
		}

		&__lock {
			position: absolute;
			top: 12rpx;
			right: 24rpx;
			width: 36rpx;
			height: 36rpx;
			border-radius: 999rpx;
			background: rgba(0, 0, 0, 0.35);
			display: flex;
			align-items: center;
			justify-content: center;
		}

		&--locked {
			opacity: 0.55;
		}
	}

	.wallet-card {
		margin-top: 10rpx;
		padding: 24rpx 26rpx;
		border-radius: 20rpx;
		background: linear-gradient(135deg, #ffe082 0%, #ffca28 40%, #ffb300 100%);
		display: flex;
		justify-content: space-between;
		align-items: center;
		box-shadow: 0 8rpx 24rpx rgba(255, 179, 0, 0.35);

		&__left {
			color: #8d6e63;
		}

		&__label {
			font-size: 22rpx;
			margin-bottom: 6rpx;
		}

		&__value {
			font-size: 40rpx;
			font-weight: bold;
		}

		&__right {
			background-color: #ff7043;
			color: #ffffff;
			padding: 14rpx 30rpx;
			border-radius: 999rpx;
			font-size: 26rpx;
			font-weight: bold;
		}
	}

	.topup-scroll {
		margin-top: 16rpx;
		white-space: nowrap;
	}

	.topup-item {
		display: inline-block;
		width: 220rpx;
		padding: 20rpx 18rpx;
		margin-right: 16rpx;
		border-radius: 18rpx;
		background-color: #ffffff;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.03);
		position: relative;

		&__tag {
			position: absolute;
			right: 20rpx;
			top: 16rpx;
			font-size: 20rpx;
			color: #ff7043;
			background-color: #fff3e0;
			padding: 4rpx 10rpx;
			border-radius: 999rpx;
		}

		&__amount {
			font-size: 26rpx;
			font-weight: bold;
			margin-bottom: 8rpx;
		}

		&__gift {
			font-size: 22rpx;
			color: #999999;
		}
	}

	.task-list {
		background-color: #ffffff;
		border-radius: 20rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.03);
		padding: 10rpx 0;
	}

	.task-item {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 20rpx 26rpx;
		border-bottom: 1rpx solid #f2f2f2;

		&:last-child {
			border-bottom-width: 0;
		}

		&__info {
			flex: 1;
		}

		&__title {
			font-size: 26rpx;
			font-weight: bold;
			margin-bottom: 6rpx;
		}

		&__reward {
			font-size: 22rpx;
			color: #ff7043;
		}

		&__action {
			margin-left: 20rpx;
		}
	}

	.mall-banner {
		margin-top: 16rpx;
		border-radius: 20rpx;
		padding: 22rpx 26rpx;
		background: linear-gradient(135deg, #ff7043 0%, #ffb300 60%);
		display: flex;
		justify-content: space-between;
		align-items: center;
		color: #ffffff;
		box-shadow: 0 8rpx 24rpx rgba(255, 112, 67, 0.35);

		&__title {
			font-size: 28rpx;
			font-weight: bold;
			margin-bottom: 6rpx;
		}

		&__desc {
			font-size: 22rpx;
		}
	}
</style>

