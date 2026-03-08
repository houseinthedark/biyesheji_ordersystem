<template>
	<view class="address-container">
		<view class="address-header">
			<view class="header-back" @click="goBack">
				<u-icon name="arrow-left" size="28" color="#333"></u-icon>
			</view>
			<view class="header-title">收货地址</view>
			<view class="header-placeholder"></view>
		</view>
		
		<view class="address-list" v-if="addressList.length > 0">
			<view 
				class="address-item" 
				v-for="(item, index) in addressList" 
				:key="index"
				@click="selectAddress(item)"
			>
				<view class="address-content">
					<view class="address-info">
						<view class="address-name-phone">
							<text class="name">{{ item.name }}</text>
							<text class="phone">{{ item.phone }}</text>
							<text class="tag" v-if="item.tag">{{ item.tag }}</text>
							<text class="default-tag" v-if="item.isDefault">默认</text>
						</view>
						<view class="address-detail">{{ item.fullAddress }}</view>
					</view>
					<view class="address-actions">
						<view class="action-btn" @click.stop="setDefault(item.id)">
							<u-icon name="checkmark-circle" :color="item.isDefault ? '#1976D2' : '#999'" size="40"></u-icon>
						</view>
						<view class="action-btn" @click.stop="editAddress(item)">
							<u-icon name="edit-pen" color="#666" size="36"></u-icon>
						</view>
						<view class="action-btn" @click.stop="deleteAddress(item.id, index)">
							<u-icon name="trash" color="#666" size="36"></u-icon>
						</view>
					</view>
				</view>
			</view>
		</view>
		
		<view class="empty-state" v-else>
			<u-icon name="map" size="120" color="#ccc"></u-icon>
			<text class="empty-text">暂无收货地址</text>
		</view>
		
		<view class="add-btn" @click="addAddress">
			<u-icon name="plus" color="white" size="32"></u-icon>
			<text class="add-btn-text">新增地址</text>
		</view>
	</view>
</template>

<script>
	import { getAddresses, updateAddress, deleteAddress as apiDeleteAddress } from '@/common/api.js';
	export default {
		data() {
			return {
				addressList: [],
				selectMode: false,
				loading: false
			}
		},
		onLoad(options) {
			if (options.select === 'true') this.selectMode = true;
			this.loadAddressList();
		},
		onShow() {
			this.loadAddressList();
		},
		methods: {
			/** 下拉刷新：重新拉取地址列表并渲染 */
			loadData() {
				return this.loadAddressList();
			},
			goBack() {
				uni.navigateBack();
			},
			async loadAddressList() {
				this.loading = true;
				try {
					const list = await getAddresses();
					this.addressList = (list || []).map(item => ({
						...item,
						fullAddress: [item.province, item.city, item.district, item.address].filter(Boolean).join(''),
						isDefault: !!item.isDefault || item.isDefault === 1
					}));
				} catch (e) {
					this.addressList = [];
					if (uni.getStorageSync('token')) uni.showToast({ title: '加载地址失败', icon: 'none' });
				} finally {
					this.loading = false;
				}
			},
			addAddress() {
				uni.navigateTo({
					url: '/pages/address/edit'
				});
			},
			editAddress(item) {
				uni.navigateTo({
					url: `/pages/address/edit?id=${item.id}`
				});
			},
			selectAddress(item) {
				if (this.selectMode) {
					const pages = getCurrentPages();
					const prevPage = pages[pages.length - 2];
					if (prevPage) {
						prevPage.$vm.selectedAddress = item;
					}
					uni.navigateBack();
				}
			},
			async setDefault(id) {
				const item = this.addressList.find(a => a.id === id);
				if (!item) return;
				try {
					await updateAddress(id, { name: item.name, phone: item.phone, province: item.province, city: item.city, district: item.district, address: item.address, isDefault: 1 });
					await this.loadAddressList();
					uni.showToast({ title: '已设为默认地址', icon: 'success' });
				} catch (e) {
					uni.showToast({ title: e.message || '设置失败', icon: 'none' });
				}
			},
			deleteAddress(id, index) {
				uni.showModal({
					title: '删除地址',
					content: '确定要删除这个地址吗？',
					success: async (res) => {
						if (res.confirm) {
							try {
								await apiDeleteAddress(id);
								await this.loadAddressList();
								uni.showToast({ title: '已删除', icon: 'success' });
							} catch (e) {
								uni.showToast({ title: e.message || '删除失败', icon: 'none' });
							}
						}
					}
				});
			}
		}
	}
</script>

<style lang="scss">
	.address-container {
		background-color: #f5f5f5;
		min-height: 100vh;
		padding-bottom: 120rpx;
	}
	
	.address-header {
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
	
	.address-list {
		padding: 20rpx;
	}
	
	.address-item {
		background-color: white;
		border-radius: 16rpx;
		margin-bottom: 20rpx;
		padding: 30rpx;
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
	}
	
	.address-content {
		display: flex;
		justify-content: space-between;
		align-items: flex-start;
	}
	
	.address-info {
		flex: 1;
	}
	
	.address-name-phone {
		display: flex;
		align-items: center;
		margin-bottom: 12rpx;
		
		.name {
			font-size: 30rpx;
			font-weight: 500;
			color: #333;
			margin-right: 20rpx;
		}
		
		.phone {
			font-size: 28rpx;
			color: #666;
			margin-right: 12rpx;
		}
		
		.tag {
			background-color: #E3F2FD;
			color: #1976D2;
			font-size: 22rpx;
			padding: 4rpx 12rpx;
			border-radius: 4rpx;
			margin-right: 8rpx;
		}
		
		.default-tag {
			background-color: #1976D2;
			color: white;
			font-size: 22rpx;
			padding: 4rpx 12rpx;
			border-radius: 4rpx;
		}
	}
	
	.address-detail {
		font-size: 28rpx;
		color: #666;
		line-height: 1.6;
	}
	
	.address-actions {
		display: flex;
		align-items: center;
		gap: 20rpx;
		margin-left: 20rpx;
	}
	
	.action-btn {
		padding: 8rpx;
	}
	
	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 200rpx 0;
		
		.empty-text {
			margin-top: 30rpx;
			font-size: 28rpx;
			color: #999;
		}
	}
	
	.add-btn {
		position: fixed;
		bottom: 0;
		left: 0;
		right: 0;
		background-color: #1976D2;
		color: white;
		height: 100rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
		font-size: 32rpx;
		font-weight: 500;
		box-shadow: 0 -2rpx 8rpx rgba(0, 0, 0, 0.1);
	}
</style>
