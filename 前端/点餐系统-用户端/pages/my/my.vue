<template>
	<view>
		<!-- header start-->
		<view class="header">
			<view class="header__bg"></view>
			<view class="header__con">
				<view v-if="isLoggedIn">
					<view @click="goToProfile" class="user-info">
						<view class="user-info-left">
							<view class="header__name">{{ userInfo.name || userInfo.nickname || '用户' }}</view>
							<view class="user-level">Lv{{ userInfo.level != null ? userInfo.level : 1 }}{{ userInfo.levelName || '' }}</view>
						</view>
						<view class="user-info-right">
							<u-avatar :src="assetUrl(userInfo.avatar || '/static/my/avatarurl.jpg')" size="100"></u-avatar>
							<u-icon name="arrow-right" size="24" color="#999" style="margin-left: 16rpx;"></u-icon>
						</view>
					</view>
					
					<view class="points-info">
						<view class="points-value">{{ userPoints }}</view>
						<view class="points-label">积分</view>
						<view class="points-benefit" @click="goToMemberCenter">
							查看我的权益
							<u-icon name="arrow-right" size="20" color="#4a4a4a"></u-icon>
						</view>
					</view>
				</view>
				<view v-else class="login-prompt">
					<view class="login-text" @click="goToLogin">登录/注册</view>
					<view class="welcome-text">欢迎~七云新朋友</view>
				</view>
			</view>
		</view>
		<!-- header end -->

		<!-- content start-->
		<view class="content">我的服务</view>
		<view class="grid-box">
			<u-grid :col="4" :border="false">
				<u-grid-item @click="checkLoginStatus('points')">
						<u-image :src="assetUrl('/static/my/icon-1.png')" :width="50" :height="50"></u-image>
					<view class="grid-box__text">积分签到</view>
				</u-grid-item>
				<u-grid-item @click="checkLoginStatus('mall')">
						<u-image :src="assetUrl('/static/my/icon-2.png')" :width="50" :height="50"></u-image>
					<view class="grid-box__text">积分商城</view>
				</u-grid-item>
				<u-grid-item @click="checkLoginStatus('coupons')">
						<u-image :src="assetUrl('/static/my/icon-3.png')" :width="50" :height="50"></u-image>
					<view class="grid-box__text">领劵中心</view>
				</u-grid-item>
				<u-grid-item @click="openServicePopup">
						<u-image :src="assetUrl('/static/my/icon-4.png')" :width="50" :height="50"></u-image>
					<view class="grid-box__text">联系客服</view>
				</u-grid-item>
			</u-grid>
		</view>
		<!-- content end -->

		<!-- cell start -->
		<view class="u-m-l-30 u-m-r-30">
			<u-cell-group>
				<u-cell-item icon="rmb-circle" title="我的钱包" @click="checkLoginStatus('wallet')"></u-cell-item>
				<u-cell-item icon="order" title="我的订单" @click="checkLoginStatus('order')"></u-cell-item>
				<u-cell-item icon="coupon" title="我的优惠劵" @click="checkLoginStatus('myCoupons')"></u-cell-item>
				<u-cell-item icon="edit-pen" title="意见反馈" @click="checkLoginStatus('feedback')"></u-cell-item>
				<u-cell-item icon="server-fill" title="接口健康检查" @click="goApiHealth"></u-cell-item>
			</u-cell-group>
		</view>
		<!-- cell end -->
		
		<!-- 联系客服弹窗 -->
		<u-popup
			v-model="servicePopupVisible"
			mode="bottom"
			border-radius="20"
			closeable
			height="auto"
		>
			<view class="service-popup">
				<view class="service-popup__header">
					<view class="service-popup__title">联系客服</view>
					<view class="service-popup__subtitle">服务时间：09:00 - 22:00</view>
				</view>
				<view class="service-popup__options">
					<button
						open-type="contact"
						class="service-popup__btn service-popup__btn--online"
					>
						<view class="service-popup__btn-inner">
							<u-icon name="server-fill" color="#1AAD19" size="40"></u-icon>
							<view class="service-popup__btn-texts">
								<text class="service-popup__btn-title">在线咨询</text>
								<text class="service-popup__btn-desc">微信客服，实时回复</text>
							</view>
						</view>
					</button>
					<view
						class="service-popup__btn service-popup__btn--phone"
						@click="callStore"
					>
						<view class="service-popup__btn-inner">
							<u-icon name="phone-fill" color="#1976D2" size="40"></u-icon>
							<view class="service-popup__btn-texts">
								<text class="service-popup__btn-title">拨打门店电话</text>
								<text class="service-popup__btn-desc">010-12345678</text>
							</view>
						</view>
					</view>
				</view>
				<view class="service-popup__footer" @click="servicePopupVisible = false">
					<text class="service-popup__cancel">取消</text>
				</view>
			</view>
		</u-popup>
	</view>
</template>

<script>
	import { getProfile } from '@/common/api.js';
	export default {
		data() {
			return {
				isLoggedIn: false,
				userInfo: { name: '', avatar: '', level: 1, points: 0 },
				userPoints: 0,
				servicePopupVisible: false
			}
		},
		onLoad() {
			this.checkLoginState();
		},
		onShow() {
			this.checkLoginState();
			this.syncUserPoints();
		},
		methods: {
			/** 下拉刷新：重新拉取用户信息与积分并渲染 */
			loadData() {
				return this.syncUserPoints();
			},
			checkLoginState() {
				const isLoggedIn = uni.getStorageSync('isLoggedIn');
				const userInfo = uni.getStorageSync('userInfo') || {};
				this.isLoggedIn = !!isLoggedIn;
				this.userInfo = { ...this.userInfo, ...userInfo };
				this.userPoints = userInfo.points != null ? userInfo.points : 0;
			},
			async syncUserPoints() {
				if (!this.isLoggedIn) return;
				try {
					const p = await getProfile();
					if (p && (p.points != null)) {
						this.userPoints = p.points;
						this.userInfo = { ...this.userInfo, ...p };
						uni.setStorageSync('userInfo', { ...uni.getStorageSync('userInfo') || {}, ...p });
					}
				} catch (e) {}
			},
			goToPointsMall() {
				if (!this.isLoggedIn) {
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 1500
					});
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/login/login-choice'
						});
					}, 1500);
					return;
				}
				uni.navigateTo({
					url: '/pages/mall/index'
				});
			},
			goToMemberCenter() {
				if (!this.isLoggedIn) {
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 1500
					});
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/login/login-choice'
						});
					}, 1500);
					return;
				}
				uni.navigateTo({
					url: '/pages/my/member-center'
				});
			},
			goToLogin() {
				uni.navigateTo({
					url: '/pages/login/login-choice'
				});
			},
			goToProfile() {
				uni.navigateTo({
					url: '/pages/my/profile'
				});
			},
			openServicePopup() {
				this.servicePopupVisible = true;
			},
			callStore() {
				uni.makePhoneCall({
					phoneNumber: '01012345678'
				});
			},
			goApiHealth() {
				uni.navigateTo({
					url: '/pages/tools/api-health'
				});
			},
			checkLoginStatus(route) {
				if (!this.isLoggedIn) {
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 1500
					});
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/login/login-choice'
						});
					}, 1500);
					return;
				}
				// 登录后根据不同路由执行不同操作
				switch (route) {
					case 'wallet':
						uni.navigateTo({
							url: '/pages/wallet/recharge'
						});
						break;
					case 'points':
						uni.navigateTo({
							url: '/pages/activity/index'
						});
						break;
					case 'order':
						uni.switchTab({ url: '/pages/order/order' });
						break;
					case 'member':
						this.goToMemberCenter();
						break;
					case 'mall':
						this.goToPointsMall();
						break;
					case 'activity':
						uni.navigateTo({
							url: '/pages/activity/index'
						});
						break;
					case 'coupons':
						uni.navigateTo({
							url: '/pages/coupon-center/index'
						});
						break;
					case 'myCoupons':
						uni.navigateTo({
							url: '/pages/coupon/my-coupons'
						});
						break;
					case 'feedback':
						uni.navigateTo({
							url: '/pages/my/feedback'
						});
						break;
					default:
						uni.showToast({
							title: '功能开发中',
							icon: 'none'
						});
						break;
				}
			}
		}
	}
</script>

<style lang="scss">
	.header {
		&__bg {
			height: 450rpx;
			background: #2c2c2c;
		}

		&__con {
			background-color: white;
			width: 90%;
			margin: -150rpx auto 0 auto;
			border-radius: 14rpx;
			padding: 40rpx 30rpx;
			box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.1);
		}
	}

	.user-info {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 30rpx;
		
		.user-info-left {
			flex: 1;
		}
		
		.header__name {
			font-weight: bold;
			font-size: 34rpx;
			color: #333;
			margin-bottom: 8rpx;
		}
		
		.user-level {
			font-size: 24rpx;
			color: #666;
		}
		
		.user-info-right {
			display: flex;
			align-items: center;
		}
	}

	.points-info {
		margin-top: 20rpx;
		
		.points-value {
			font-size: 48rpx;
			font-weight: bold;
			color: #2c2c2c;
			margin-bottom: 8rpx;
		}
		
		.points-label {
			font-size: 24rpx;
			color: #666;
			margin-bottom: 16rpx;
		}
		
		.points-benefit {
			font-size: 24rpx;
			color: #4a4a4a;
			display: flex;
			align-items: center;
		}
	}

	.login-prompt {
		margin-top: 20rpx;
		
		.login-text {
			font-size: 34rpx;
			font-weight: bold;
			color: #4a4a4a;
			margin-bottom: 8rpx;
		}
		
		.welcome-text {
			font-size: 24rpx;
			color: #666;
		}
	}

	.content {
		font-weight: bold;
		font-size: 30rpx;
		margin: 100rpx 30rpx 30rpx 30rpx;
	}

	.grid-box {
		margin: 0 30rpx;
		box-shadow: 2px 0px 8px 0px rgba(243, 244, 246, 0.95);
		border-radius: 14rpx;

		&__text {
			margin-top: 20rpx;
			font-size: 24rpx;
			font-weight: bold;
		}
	}
	
	.service-popup {
		padding: 24rpx 30rpx 34rpx;
		
		&__header {
			margin-bottom: 16rpx;
		}
		
		&__title {
			font-size: 30rpx;
			font-weight: 600;
			color: #333333;
			margin-bottom: 4rpx;
		}
		
		&__subtitle {
			font-size: 22rpx;
			color: #999999;
		}
		
		&__options {
			margin-top: 8rpx;
		}
		
		&__btn {
			margin-bottom: 16rpx;
			border-radius: 18rpx;
			background-color: #f5f7fa;
			padding: 18rpx 16rpx;
		}
		
		&__btn-inner {
			display: flex;
			align-items: center;
		}
		
		&__btn-texts {
			margin-left: 14rpx;
			display: flex;
			flex-direction: column;
		}
		
		&__btn-title {
			font-size: 26rpx;
			color: #333333;
			margin-bottom: 4rpx;
		}
		
		&__btn-desc {
			font-size: 22rpx;
			color: #999999;
		}
		
		&__btn--online {
			background-color: #e8f5e9;
		}
		
		&__btn--phone {
			background-color: #e3f2fd;
		}
		
		&__footer {
			margin-top: 6rpx;
			align-items: center;
			justify-content: center;
			display: flex;
		}
		
		&__cancel {
			font-size: 24rpx;
			color: #999999;
		}
	}
</style>