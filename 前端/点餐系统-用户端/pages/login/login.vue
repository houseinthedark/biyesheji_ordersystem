<template>
	<view class="phone-login-container">
		<view class="phone-login-content">
			<view class="login-header">
				<view class="header-back" @click="goBack">
					<u-icon name="arrow-left" size="28" color="#333"></u-icon>
				</view>
				<view class="header-title">账户登录</view>
			</view>
			
			<view class="user-info">
				<u-avatar :src="assetUrl('/static/my/avatarurl.jpg')" size="120" class="user-avatar"></u-avatar>
				<view class="user-name">用户</view>
				<view class="user-welcome">欢迎回来</view>
			</view>
			
			<view class="login-form">
				<view class="form-item">
					<u-input placeholder="请输入手机号" v-model="phone" border="none" class="form-input" placeholder-style="color: #ccc;"></u-input>
				</view>
				<view class="form-divider"></view>
				
				<view class="form-item">
					<u-input placeholder="请输入手机验证码" v-model="code" border="none" class="form-input" placeholder-style="color: #ccc;"></u-input>
					<view class="get-code-btn" @click="getCode">获取验证码</view>
				</view>
				<view class="form-divider"></view>
				
				<view class="login-agreement">
					<checkbox-group @change="toggleAgreement" class="agreement-content">
						<checkbox value="agree" :checked="isAgreed" class="agreement-checkbox"></checkbox>
						<text class="agreement-text">我已阅读并同意</text>
						<text class="agreement-link">《七云菜馆用户协议》</text>
						<text class="agreement-text">、</text>
						<text class="agreement-link">《七云菜馆隐私政策》</text>
						<text class="agreement-text">未注册手机号验证后自动创建七云账号</text>
					</checkbox-group>
				</view>
				
				<view class="login-btn" @click="login">确定</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { login as loginByCode, sendLoginCode } from '@/common/api.js'

	export default {
		data() {
			return {
				phone: '',
				code: '',
				isAgreed: false,
				countdown: 0
			}
		},
		methods: {
			isValidPhone(phone) {
				return /^1\d{10}$/.test((phone || '').trim())
			},
			goBack() {
				uni.switchTab({
					url: '/pages/index/index'
				});
			},
			toggleAgreement(e) {
				this.isAgreed = e.detail.value.length > 0;
			},
			getCode() {
				if (!this.phone) {
					uni.showToast({
						title: '请输入手机号',
						icon: 'none'
					});
					return;
				}
				if (!this.isValidPhone(this.phone)) {
					uni.showToast({
						title: '手机号格式不正确',
						icon: 'none'
					});
					return;
				}
				if (this.countdown > 0) return;
				
				sendLoginCode((this.phone || '').trim()).then(() => {
					// 模拟发送验证码
					this.countdown = 60;
					const timer = setInterval(() => {
						this.countdown--;
						if (this.countdown <= 0) {
							clearInterval(timer);
						}
					}, 1000);
					uni.showToast({
						title: '验证码已发送(模拟)',
						icon: 'success'
					});
				}).catch((err) => {
					uni.showToast({
						title: (err && err.message) || '验证码发送失败',
						icon: 'none'
					});
				});
			},
			login() {
				if (!this.phone) {
					uni.showToast({
						title: '请输入手机号',
						icon: 'none'
					});
					return;
				}
				if (!this.isValidPhone(this.phone)) {
					uni.showToast({
						title: '手机号格式不正确',
						icon: 'none'
					});
					return;
				}
				if (!this.code || !String(this.code).trim()) {
					uni.showToast({
						title: '请输入验证码',
						icon: 'none'
					});
					return;
				}
				
				if (!this.isAgreed) {
					uni.showToast({
						title: '请阅读并同意用户协议和隐私政策',
						icon: 'none'
					});
					return;
				}
				
				loginByCode((this.phone || '').trim(), String(this.code).trim())
					.then((data) => {
						uni.setStorageSync('token', data.token);
						uni.setStorageSync('isLoggedIn', true);
						uni.setStorageSync('userInfo', data.userInfo || { id: data.id, nickname: data.nickname, avatar: data.avatar, phone: data.phone, level: data.level, points: data.points, balance: data.balance });
						uni.showToast({ title: '登录成功', icon: 'success' });
						setTimeout(() => {
							uni.switchTab({ url: '/pages/my/my' });
						}, 500);
					})
					.catch((err) => {
						uni.showToast({ title: (err && err.message) || '登录失败', icon: 'none' });
				});
			}
		}
	}
</script>

<style lang="scss">
	.phone-login-container {
		background-color: #f8f8f8;
		min-height: 100vh;
	}
	
	.phone-login-content {
		padding: 40rpx;
	}
	
	.login-header {
		display: flex;
		align-items: center;
		margin-bottom: 60rpx;
		
		.header-back {
			margin-right: 40rpx;
		}
		
		.header-title {
			font-size: 32rpx;
			font-weight: bold;
			color: #333;
		}
	}
	
	.user-info {
		text-align: center;
		margin-bottom: 80rpx;
		
		.user-avatar {
			margin: 0 auto 20rpx;
		}
		
		.user-name {
			font-size: 32rpx;
			font-weight: bold;
			color: #333;
			margin-bottom: 8rpx;
		}
		
		.user-welcome {
			font-size: 24rpx;
			color: #666;
		}
	}
	
	.login-form {
		background-color: white;
		border-radius: 16rpx;
		padding: 40rpx;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.05);
	}
	
	.form-item {
		display: flex;
		align-items: center;
		padding: 24rpx 0;
	}
	
	.form-input {
		flex: 1;
		font-size: 28rpx;
		color: #333;
	}
	
	.get-code-btn {
		color: #1E88E5;
		font-size: 24rpx;
		padding: 8rpx 16rpx;
	}
	
	.form-divider {
		height: 1rpx;
		background-color: #f0f0f0;
		width: 100%;
	}
	
	.login-agreement {
		font-size: 20rpx;
		color: #666;
		margin: 30rpx 0;
		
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
	
	.login-btn {
		background-color: #1E88E5;
		color: white;
		font-size: 32rpx;
		height: 88rpx;
		border-radius: 44rpx;
		margin-top: 20rpx;
		border: none;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 0 32rpx;
		touch-action: manipulation;
	}
</style>