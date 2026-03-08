<template>
	<view class="member-page">
		<!-- 顶部会员卡片 -->
		<view class="member-header">
			<view class="member-header__bg"></view>
			<view class="member-header__card">
				<view class="member-header__top">
					<view class="member-header__user">
						<u-avatar :src="memberInfo.avatarUrl" size="84"></u-avatar>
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
						成长值 {{ memberInfo.currentExp }}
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
						:show-percent="false"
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
			<view class="section__title">
				<view>我的会员权益</view>
				<view class="section__subtitle" @click="goToCoupons">我的优惠券 ></view>
			</view>
			<view v-if="privilegesWithStatus.length > 0" class="privilege-list">
				<view
					v-for="item in privilegesWithStatus"
					:key="item.id"
					class="privilege-card"
					:class="{ 'privilege-card--locked': !item.unlocked }"
				>
					<view class="privilege-card__left">
						<image class="privilege-card__icon" :src="assetUrl(item.icon)" mode="aspectFill"></image>
						<view class="privilege-card__info">
							<view class="privilege-card__name">{{ item.name }}</view>
							<view class="privilege-card__desc">{{ item.description || '' }}</view>
							<view class="privilege-card__period">{{ periodText(item) }}</view>
						</view>
					</view>
					<view class="privilege-card__right">
						<view v-if="!item.unlocked" class="privilege-btn privilege-btn--locked" @click="onPrivilegeClick(item)">
							<u-icon name="lock-fill" size="22" color="#999"></u-icon>
							<text>未解锁</text>
						</view>
						<view v-else-if="item.claimedCount >= item.claimLimit" class="privilege-btn privilege-btn--claimed">
							已领取
						</view>
						<view v-else class="privilege-btn privilege-btn--claim" @click="onClaimPrivilege(item)">
							领取
						</view>
					</view>
				</view>
			</view>
			<view v-else class="privilege-empty">
				<u-icon name="info-circle" size="32" color="#b0b6c3"></u-icon>
				<text class="privilege-empty__text">暂无可用会员权益，请稍后再来查看</text>
			</view>
		</view>

		<!-- 钱包 & 充值 -->
		<view class="section">
			<view class="section__title">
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
	import { getProfile, getRechargePackages, getMemberTasks, getMyPrivileges, claimPrivilege } from '@/common/api.js';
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
					nextLevelExp: 1000,
					points: 0,
					balance: 0
				},
				memberPoints: 0,
				privileges: [],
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
			tasks: []
			}
		},
		onLoad() {
			this.loadMemberInfo();
			this.loadTopUpPackages();
			this.loadTasks();
			this.loadPrivileges();
		},
		onShow() {
			this.loadMemberInfo();
			this.loadTopUpPackages();
			this.loadTasks();
			this.loadPrivileges();
		},
		computed: {
			expPercent() {
				const percent = (this.memberInfo.currentExp / 1000) * 100;
				return percent > 100 ? 100 : Number(percent.toFixed(1));
			},
			expTipText() {
				const exp = this.memberInfo.currentExp || 0;
				if (exp >= 1000) {
					return '已达最高等级，继续点餐积累成长值~';
				}
				if (exp >= 500) {
					return `还差 ${1000 - exp} 成长值升级黑金会员，点餐越多升级越快~`;
				}
				if (exp >= 1) {
					return `还差 ${500 - exp} 成长值升级黄金会员，点餐越多升级越快~`;
				}
				return '开始点餐即可积累成长值，解锁更多会员权益~';
			},
			privilegesWithStatus() {
				return this.privileges;
			}
		},
		methods: {
			/** 下拉刷新：重新拉取会员信息、充值包、任务、权益并渲染 */
			loadData() {
				return Promise.all([
					this.loadMemberInfo(),
					this.loadTopUpPackages(),
					this.loadTasks(),
					this.loadPrivileges()
				]);
			},
			async loadMemberInfo() {
				try {
					const p = await getProfile();
					if (p) {
						this.memberInfo.nickname = p.nickname || p.name || '七云食客';
						this.memberInfo.avatarUrl = this.assetUrl(p.avatar || '/static/my/avatarurl.jpg');
						this.memberInfo.level = p.level != null ? p.level : 1;
						this.memberInfo.levelName = p.levelName || ['青铜', '青铜', '黄金', '黑金'][this.memberInfo.level] || '青铜';
						this.memberInfo.currentExp = p.currentExp != null ? p.currentExp : 0;
						this.memberInfo.nextLevelExp = 1000;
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
			async loadPrivileges() {
				try {
					const list = await getMyPrivileges();
					const arr = Array.isArray(list) ? list : [];
					this.privileges = arr.map(p => ({
						id: p.id,
						icon: p.icon || '',
						name: p.name || '权益',
						description: p.description || '',
						type: p.type || 'discount',
						minLevel: Number(p.minLevel || 1),
						claimPeriod: p.claimPeriod || 'monthly',
						claimLimit: Number(p.claimLimit || 1),
						claimedCount: Number(p.claimedCount || 0),
						unlocked: !!p.unlocked
					}));
				} catch (e) {
					this.privileges = [];
				}
			},
			async loadTasks() {
				try {
					const list = await getMemberTasks();
					const arr = Array.isArray(list) ? list : [];
					this.tasks = arr.map(t => ({
						id: t.id,
						title: t.name || t.title || '任务',
						rewardPoints: Number(t.rewardPoints || 0),
						status: 'pending',
						actionUrl: t.jumpUrl || '',
						description: t.description || '',
						type: t.type || '',
						dailyLimit: t.dailyLimit || 0
					}));
				} catch (e) {
					this.tasks = [];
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
			periodText(item) {
				const map = { daily: '每天', weekly: '每周', monthly: '每月', once: '仅一次' };
				const periodLabel = map[item.claimPeriod] || '每月';
				return `${periodLabel}可领${item.claimLimit}次`;
			},
			async onClaimPrivilege(item) {
				try {
					await claimPrivilege(item.id);
					uni.showToast({ title: '领取成功，优惠券已放入卡包', icon: 'none' });
					this.loadPrivileges();
				} catch (e) {
					uni.showToast({ title: (e && e.message) || '领取失败', icon: 'none' });
				}
			},
			onPrivilegeClick(item) {
				if (!item.unlocked) {
					const levelNames = { 1: '青铜', 2: '黄金', 3: '黑金' };
					uni.showModal({
						title: '暂未解锁',
						content: `升级到Lv${item.minLevel} ${levelNames[item.minLevel] || ''}即可解锁「${item.name}」，多点几单就能解锁啦~`,
						showCancel: false
					});
				}
			},
			goToCoupons() {
				uni.navigateTo({ url: '/pages/coupon/my-coupons' });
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
		background-color: #f5f2ef;
		min-height: 100vh;
		padding-bottom: 40rpx;
	}

	.member-header {
		position: relative;

		&__bg {
			height: 380rpx;
			background: linear-gradient(135deg, #2c2c2c 0%, #3d3d3d 100%);
		}

		&__card {
			position: absolute;
			left: 0;
			right: 0;
			top: auto;
			bottom: 0;
			margin: 0 30rpx;
			border-radius: 24rpx;
			padding: 26rpx 28rpx;
			background: linear-gradient(135deg, #2c2c2c 0%, #3d3d3d 100%);
			box-shadow: 0 16rpx 40rpx rgba(0, 0, 0, 0.25);
			color: #ffffff;
		}

		&__top {
			display: flex;
			justify-content: space-between;
			align-items: flex-start;
		}

		&__user {
			display: flex;
			align-items: center;
			flex: 1;
			min-width: 0;
		}

		&__user-info {
			margin-left: 20rpx;
			min-width: 0;
		}

		&__nickname {
			font-size: 32rpx;
			font-weight: bold;
			margin-bottom: 6rpx;
			max-width: 300rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;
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
			padding: 10rpx 18rpx;
			border-radius: 999rpx;
			background: rgba(0, 0, 0, 0.45);
			display: flex;
			margin-left: 18rpx;
			flex-shrink: 0;
		}

		&__action-text {
			margin-right: 8rpx;
			font-size: 24rpx;
		}

		&__progress {
			margin-top: 24rpx;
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
			white-space: nowrap;
			overflow: hidden;
			text-overflow: ellipsis;
		}
	}

	.section {
		margin: 40rpx 30rpx 0;

		&:first-of-type {
			/* 第一块需要从会员卡片下方开始，保留一定呼吸感 */
			margin-top: 40rpx;
		}

		&__title {
			font-size: 30rpx;
			font-weight: bold;
			margin-bottom: 16rpx;
			display: flex;
			justify-content: space-between;
			align-items: baseline;
		}

		&__subtitle {
			font-size: 22rpx;
			color: #999999;
		}
	}

	.privilege-list {
		background-color: #ffffff;
		border-radius: 20rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.03);
		padding: 0;
		overflow: hidden;
	}

	.privilege-card {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 24rpx 26rpx;
		border-bottom: 1rpx solid #f2f2f2;

		&:last-child {
			border-bottom: none;
		}

		&__left {
			display: flex;
			align-items: center;
			flex: 1;
			min-width: 0;
		}

		&__icon {
			width: 72rpx;
			height: 72rpx;
			border-radius: 14rpx;
			margin-right: 20rpx;
			flex-shrink: 0;
		}

		&__info {
			flex: 1;
			min-width: 0;
		}

		&__name {
			font-size: 28rpx;
			font-weight: bold;
			margin-bottom: 4rpx;
		}

		&__desc {
			font-size: 22rpx;
			color: #666;
			margin-bottom: 4rpx;
			overflow: hidden;
			text-overflow: ellipsis;
			white-space: nowrap;
		}

		&__period {
			font-size: 20rpx;
			color: #999;
		}

		&__right {
			margin-left: 16rpx;
			flex-shrink: 0;
		}

		&--locked {
			opacity: 0.55;
		}
	}

	.privilege-btn {
		padding: 10rpx 28rpx;
		border-radius: 999rpx;
		font-size: 24rpx;
		text-align: center;
		display: flex;
		align-items: center;
		gap: 6rpx;

		&--claim {
			background: linear-gradient(135deg, #3d3d3d, #4a4a4a);
			color: #fff;
			font-weight: bold;
		}

		&--claimed {
			background: #f0f0f0;
			color: #999;
		}

		&--locked {
			background: #f0f0f0;
			color: #999;
		}
	}

	.privilege-empty {
		background-color: #ffffff;
		border-radius: 20rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.03);
		padding: 36rpx 20rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		color: #b0b6c3;

		&__text {
			margin-left: 10rpx;
			font-size: 24rpx;
		}
	}

	.wallet-card {
		margin-top: 10rpx;
		padding: 24rpx 26rpx;
		border-radius: 20rpx;
		background: linear-gradient(135deg, #e8e8e8 0%, #d0d0d0 50%, #4a4a4a 100%);
		display: flex;
		justify-content: space-between;
		align-items: center;
		box-shadow: 0 8rpx 24rpx rgba(184, 134, 11, 0.2);

		&__left {
			color: #5d4e44;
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
			background-color: #4a4a4a;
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
			color: #4a4a4a;
			background-color: #f5f0e6;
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
			color: #4a4a4a;
		}

		&__action {
			margin-left: 20rpx;
		}
	}

	.mall-banner {
		margin-top: 16rpx;
		border-radius: 20rpx;
		padding: 22rpx 26rpx;
		background: linear-gradient(135deg, #2c2c2c 0%, #4a4a4a 60%);
		display: flex;
		justify-content: space-between;
		align-items: center;
		color: #ffffff;
		box-shadow: 0 8rpx 24rpx rgba(184, 134, 11, 0.25);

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

