<template>
	<view class="setting-container">
		<!-- 自定义导航栏 -->
		<view class="setting-header">
			<view class="header-back" @click="goBack">
				<u-icon name="arrow-left" size="28" color="#333"></u-icon>
			</view>
			<view class="header-title">通用设置</view>
			<view class="header-placeholder"></view>
		</view>
		
		<!-- 清除缓存 -->
		<view class="setting-section">
			<view class="setting-item" @click="clearCache">
				<view class="item-label">清除缓存</view>
				<view class="item-value">
					<text class="value-text">{{ cacheSize }}</text>
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
		</view>
		
		<!-- 消息通知 -->
		<view class="setting-section">
			<view class="setting-item">
				<view class="item-label">接收订单消息</view>
				<switch 
					:checked="orderNotification" 
					@change="toggleOrderNotification"
					color="#1976D2"
				/>
			</view>
			
			<view class="setting-item">
				<view class="item-label">接收活动推送</view>
				<switch 
					:checked="activityNotification" 
					@change="toggleActivityNotification"
					color="#1976D2"
				/>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				cacheSize: '0MB',
				orderNotification: true,
				activityNotification: true
			}
		},
		onLoad() {
			this.calculateCacheSize();
			this.loadNotificationSettings();
		},
		methods: {
			goBack() {
				uni.navigateBack();
			},
			calculateCacheSize() {
				// 计算缓存大小（模拟）
				// 实际应该调用 uni.getStorageInfo() 计算
				try {
					const storageInfo = uni.getStorageInfoSync();
					const keys = storageInfo.keys || [];
					// 简单估算：每个 key-value 约 1KB
					const size = keys.length * 1;
					this.cacheSize = size > 0 ? `${size.toFixed(1)}MB` : '0MB';
				} catch (e) {
					this.cacheSize = '0MB';
				}
			},
			loadNotificationSettings() {
				this.orderNotification = uni.getStorageSync('orderNotification') !== false;
				this.activityNotification = uni.getStorageSync('activityNotification') !== false;
			},
			clearCache() {
				uni.showModal({
					title: '清除缓存',
					content: `当前缓存 ${this.cacheSize}，确定要清除吗？`,
					success: (res) => {
						if (res.confirm) {
							// 清除缓存（保留登录信息）
							const token = uni.getStorageSync('token');
							const userInfo = uni.getStorageSync('userInfo');
							const isLoggedIn = uni.getStorageSync('isLoggedIn');
							
							uni.clearStorageSync();
							
							// 恢复登录信息
							if (token) uni.setStorageSync('token', token);
							if (userInfo) uni.setStorageSync('userInfo', userInfo);
							if (isLoggedIn) uni.setStorageSync('isLoggedIn', isLoggedIn);
							
							this.cacheSize = '0MB';
							uni.showToast({
								title: '缓存已清除',
								icon: 'success'
							});
						}
					}
				});
			},
			toggleOrderNotification(e) {
				this.orderNotification = e.detail.value;
				uni.setStorageSync('orderNotification', this.orderNotification);
			},
			toggleActivityNotification(e) {
				this.activityNotification = e.detail.value;
				uni.setStorageSync('activityNotification', this.activityNotification);
			}
		}
	}
</script>

<style lang="scss">
	.setting-container {
		background-color: #f5f5f5;
		min-height: 100vh;
	}
	
	.setting-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 20rpx 30rpx;
		background-color: white;
		border-bottom: 1rpx solid #f0f0f0;
		
		.header-back,
		.header-placeholder {
			width: 60rpx;
		}
		
		.header-title {
			flex: 1;
			text-align: center;
			font-size: 32rpx;
			font-weight: bold;
			color: #333;
		}
	}
	
	.setting-section {
		background-color: white;
		margin-top: 20rpx;
		
		&:first-of-type {
			margin-top: 0;
		}
	}
	
	.setting-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
		
		&:last-child {
			border-bottom: none;
		}
		
		.item-label {
			font-size: 28rpx;
			color: #333;
		}
		
		.item-value {
			display: flex;
			align-items: center;
			gap: 12rpx;
		}
		
		.value-text {
			font-size: 26rpx;
			color: #999;
		}
	}
</style>
