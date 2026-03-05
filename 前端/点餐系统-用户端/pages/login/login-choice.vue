<template>
	<view class="login-choice-container">
		<view class="login-choice-content">
			<view class="login-header">
				<view class="header-back" @click="backToDefault">
					<u-icon name="arrow-left" size="28" color="#333"></u-icon>
				</view>
				<view class="header-title">账户登录</view>
			</view>
			<view class="login-banner">
				<view class="banner-illustration">
					<image :src="assetUrl('/static/index/banner.jpg')" mode="aspectFill" style="width: 100%; height: 300rpx; border-radius: 16rpx;"></image>
				</view>
				<view class="banner-text">首次登录<br/>领新人专享券包</view>
			</view>
			
			<view class="login-buttons">
				<view class="phone-login-btn" @click="goToPhoneLogin">手机号安全登录</view>
				<view class="one-click-login-btn" @click="oneClickLogin">一键登录</view>
			</view>
			
			<view class="login-agreement">
				<checkbox-group @change="toggleAgreement" class="agreement-content">
					<checkbox value="agree" :checked="isAgreed" class="agreement-checkbox"></checkbox>
					<text class="agreement-text">我已阅读并同意</text>
					<text class="agreement-link">《七云菜馆用户协议》</text>
					<text class="agreement-text">、</text>
					<text class="agreement-link">《七云菜馆隐私政策》</text>
				</checkbox-group>
			</view>
		</view>
	</view>
</template>

<script>
	import { login as loginByCode } from '@/common/api.js'

	export default {
		data() {
			return {
				isAgreed: false
			}
		},
		methods: {
			toggleAgreement(e) {
				this.isAgreed = e.detail.value.length > 0;
			},
			goToPhoneLogin() {
				if (!this.isAgreed) {
					uni.showToast({
						title: '请阅读并同意用户协议和隐私政策',
						icon: 'none'
					});
					return;
				}
				uni.navigateTo({
					url: '/pages/login/login'
				});
			},
			backToDefault() {
				uni.switchTab({
					url: '/pages/index/index'
				});
			},
			oneClickLogin() {
				if (!this.isAgreed) {
					uni.showToast({
						title: '请阅读并同意用户协议和隐私政策',
						icon: 'none'
					});
					return;
				}
				const defaultPhone = '15184456250'
				const mockCode = '666666'
				loginByCode(defaultPhone, mockCode).then((data) => {
					uni.setStorageSync('token', data.token);
					uni.setStorageSync('isLoggedIn', true);
					uni.setStorageSync('userInfo', data.userInfo || {
						phone: defaultPhone,
						name: '用户' + defaultPhone.slice(-6),
						nickname: '用户' + defaultPhone.slice(-6),
						avatar: ''
					});
					uni.showToast({
						title: '登录成功',
						icon: 'success'
					});
					setTimeout(() => {
						uni.switchTab({
							url: '/pages/my/my'
						});
					}, 500);
				}).catch((err) => {
					uni.showToast({
						title: (err && err.message) || '登录失败',
						icon: 'none'
					});
				});
			}
		}
	}
</script>

<style lang="scss">
	.login-choice-container {
		background-color: #f8f8f8;
		min-height: 100vh;
		padding: 40rpx;
	}
	
	.login-choice-content {
		width: 100%;
	}
	
	.login-header {
		display: flex;
		align-items: center;
		margin-bottom: 40rpx;
		
		.header-back {
			margin-right: 40rpx;
		}
		
		.header-title {
			font-size: 32rpx;
			font-weight: bold;
			color: #333;
		}
	}
	
	.login-banner {
		margin-bottom: 80rpx;
		
		.banner-illustration {
			margin-bottom: 40rpx;
		}
		
		.banner-text {
			font-size: 36rpx;
			font-weight: bold;
			color: #333;
			line-height: 1.5;
		}
	}
	
	.login-buttons {
		margin-bottom: 60rpx;
		
		.phone-login-btn {
			background-color: #1E88E5;
			color: white;
			font-size: 32rpx;
			height: 88rpx;
			border-radius: 44rpx;
			margin-bottom: 24rpx;
			box-shadow: 0 4rpx 16rpx rgba(30, 136, 229, 0.3);
			display: flex;
			align-items: center;
			justify-content: center;
			border: none;
			padding: 0 32rpx;
			touch-action: manipulation;
		}
		
		.one-click-login-btn {
			background-color: #4CAF50;
			color: white;
			font-size: 32rpx;
			height: 88rpx;
			border-radius: 44rpx;
			box-shadow: 0 4rpx 16rpx rgba(76, 175, 80, 0.3);
			display: flex;
			align-items: center;
			justify-content: center;
			border: none;
			padding: 0 32rpx;
			touch-action: manipulation;
		}
	}
	
	.login-agreement {
		font-size: 20rpx;
		color: #666;
		margin-top: 40rpx;
		
		.agreement-content {
			display: flex;
			align-items: flex-start;
			flex-wrap: wrap;
		}
		
		.agreement-checkbox {
			margin-top: 4rpx;
			margin-right: 8rpx;
			transform: scale(0.8);
		}
		
		.agreement-text {
			color: #666;
			margin: 0 4rpx;
		}
		
		.agreement-link {
			color: #1E88E5;
			margin: 0 4rpx;
		}
	}
</style>