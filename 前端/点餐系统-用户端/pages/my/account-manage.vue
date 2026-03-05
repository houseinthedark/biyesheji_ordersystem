<template>
	<view class="account-manage-container">
		<view class="account-header">
			<view class="header-back" @click="goBack">
				<u-icon name="arrow-left" size="28" color="#333"></u-icon>
			</view>
			<view class="header-title">账号管理</view>
			<view class="header-placeholder"></view>
		</view>
		
		<view class="account-section">
			<view class="account-item">
				<view class="item-left">
					<u-icon name="weixin" color="#1AAD19" size="40"></u-icon>
					<view class="item-info">
						<text class="item-title">微信</text>
						<text class="item-desc">已绑定</text>
					</view>
				</view>
				<text class="item-status">已绑定</text>
			</view>
		</view>
		
		<view class="account-section">
			<view class="account-item danger" @click="deleteAccount">
				<view class="item-left">
					<u-icon name="trash" color="#F44336" size="40"></u-icon>
					<view class="item-info">
						<text class="item-title">注销账号</text>
						<text class="item-desc">注销后将无法恢复</text>
					</view>
				</view>
				<u-icon name="arrow-right" size="24" color="#999"></u-icon>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		methods: {
			goBack() {
				uni.navigateBack();
			},
			deleteAccount() {
				uni.showModal({
					title: '注销账号',
					content: '注销账号后，您的所有数据将被永久删除且无法恢复。确定要继续吗？',
					confirmText: '确定注销',
					confirmColor: '#F44336',
					success: (res) => {
						if (res.confirm) {
							uni.navigateTo({
								url: '/pages/my/delete-account'
							});
						}
					}
				});
			}
		}
	}
</script>

<style lang="scss">
	.account-manage-container {
		background-color: #f5f5f5;
		min-height: 100vh;
	}
	
	.account-header {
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
	
	.account-section {
		background-color: white;
		margin-top: 20rpx;
		
		&:first-of-type {
			margin-top: 0;
		}
	}
	
	.account-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
		
		&:last-child {
			border-bottom: none;
		}
		
		&.danger {
			.item-title {
				color: #F44336;
			}
		}
		
		.item-left {
			display: flex;
			align-items: center;
			gap: 20rpx;
		}
		
		.item-info {
			display: flex;
			flex-direction: column;
			gap: 8rpx;
		}
		
		.item-title {
			font-size: 28rpx;
			color: #333;
		}
		
		.item-desc {
			font-size: 24rpx;
			color: #999;
		}
		
		.item-status {
			font-size: 26rpx;
			color: #4CAF50;
		}
	}
</style>
