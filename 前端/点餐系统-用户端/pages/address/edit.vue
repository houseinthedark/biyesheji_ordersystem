<template>
	<view class="edit-address-container">
		<view class="edit-header">
			<view class="header-back" @click="goBack">
				<u-icon name="arrow-left" size="28" color="#333"></u-icon>
			</view>
			<view class="header-title">{{ addressId ? '编辑地址' : '新增地址' }}</view>
			<view class="header-placeholder"></view>
		</view>
		
		<view class="import-section">
			<button 
				class="import-btn" 
				open-type="chooseAddress"
				@chooseaddress="onChooseAddress"
			>
				<u-icon name="weixin" color="#1AAD19" size="32"></u-icon>
				<text class="import-text">一键导入微信地址</text>
			</button>
		</view>
		
		<view class="form-section">
			<view class="form-item">
				<view class="form-label">联系人</view>
				<input 
					class="form-input" 
					v-model="formData.name" 
					placeholder="请输入联系人姓名"
					maxlength="20"
				/>
			</view>
			
			<view class="form-item">
				<view class="form-label">手机号</view>
				<input 
					class="form-input" 
					v-model="formData.phone" 
					placeholder="请输入手机号"
					type="number"
					maxlength="11"
				/>
			</view>
			
				<view class="form-item" @click="showRegionPicker = true">
				<view class="form-label">所在地区</view>
				<view class="form-value">
					<text class="value-text" :class="{ 'placeholder': !regionDisplayText }">
						{{ regionDisplayText || '请选择所在地区' }}
					</text>
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
			<u-picker
				v-model="showRegionPicker"
				mode="region"
				:params="regionParams"
				:default-region="regionDefault"
				@confirm="onRegionConfirm"
			></u-picker>
			
			<view class="form-item">
				<view class="form-label">详细地址</view>
				<input 
					class="form-input" 
					v-model="formData.address" 
					placeholder="请输入街道、门牌号等详细地址"
					maxlength="100"
				/>
			</view>
			
			<view class="form-item">
				<view class="form-label">地址标签</view>
				<view class="tag-list">
					<view 
						class="tag-item" 
						v-for="tag in tagList" 
						:key="tag"
						:class="{ 'active': formData.tag === tag }"
						@click="selectTag(tag)"
					>
						{{ tag }}
					</view>
				</view>
			</view>
			
			<view class="form-item">
				<view class="form-label">设为默认地址</view>
				<switch 
					:checked="formData.isDefault" 
					@change="toggleDefault"
					color="#1976D2"
				/>
			</view>
		</view>
		
		<view class="save-btn" @click="saveAddress">保存</view>
	</view>
</template>

<script>
	import { getAddresses, addAddress, updateAddress } from '@/common/api.js';
	export default {
		data() {
			return {
				addressId: null,
				showRegionPicker: false,
				regionParams: { province: true, city: true, area: true },
				formData: {
					name: '',
					phone: '',
					province: '',
					city: '',
					district: '',
					address: '',
					fullAddress: '',
					tag: '',
					isDefault: false
				},
				tagList: ['家', '公司', '学校', '其他'],
				saving: false
			}
		},
		computed: {
			regionDisplayText() {
				const p = this.formData.province || '';
				const c = this.formData.city || '';
				const d = this.formData.district || '';
				if (!p && !c && !d) return '';
				return p + c + d;
			},
			regionDefault() {
				const p = this.formData.province || '';
				const c = this.formData.city || '';
				const d = this.formData.district || '';
				if (!p && !c && !d) return [];
				return [p, c, d];
			}
		},
		onLoad(options) {
			if (options.id) {
				this.addressId = parseInt(options.id, 10);
				this.loadAddress();
			}
		},
		methods: {
			goBack() {
				uni.navigateBack();
			},
			async loadAddress() {
				try {
					const list = await getAddresses();
					const address = (list || []).find(item => item.id === this.addressId);
					if (address) {
						this.formData = {
							name: address.name || '',
							phone: address.phone || '',
							province: address.province || '',
							city: address.city || '',
							district: address.district || '',
							address: address.address || '',
							fullAddress: [address.province, address.city, address.district, address.address].filter(Boolean).join(''),
							tag: address.tag || '',
							isDefault: !!address.isDefault || address.isDefault === 1
						};
					}
				} catch (e) {
					uni.showToast({ title: '加载地址失败', icon: 'none' });
				}
			},
			onChooseAddress(e) {
				if (e.detail.errMsg === 'chooseAddress:ok') {
					const address = e.detail;
					this.formData.name = address.userName || '';
					this.formData.phone = address.telNumber || '';
					this.formData.province = address.provinceName || '';
					this.formData.city = address.cityName || '';
					this.formData.district = address.countyName || '';
					this.formData.address = address.detailInfo || '';
					this.formData.fullAddress = `${address.provinceName}${address.cityName}${address.countyName}${address.detailInfo}`;
					
					uni.showToast({
						title: '地址已导入',
						icon: 'success'
					});
				}
			},
			onRegionConfirm(res) {
				const province = (res.province && res.province.label) ? res.province.label : (res.province || '');
				const city = (res.city && res.city.label) ? res.city.label : (res.city || '');
				const area = (res.area && res.area.label) ? res.area.label : (res.area || '');
				this.formData.province = province;
				this.formData.city = city;
				this.formData.district = area;
				this.formData.fullAddress = province + city + area;
			},
			selectTag(tag) {
				this.formData.tag = this.formData.tag === tag ? '' : tag;
			},
			toggleDefault(e) {
				this.formData.isDefault = e.detail.value;
			},
			validateForm() {
				if (!this.formData.name.trim()) {
					uni.showToast({ title: '请输入联系人姓名', icon: 'none' });
					return false;
				}
				if (!this.formData.phone.trim()) {
					uni.showToast({ title: '请输入手机号', icon: 'none' });
					return false;
				}
				if (!/^1[3-9]\d{9}$/.test(this.formData.phone)) {
					uni.showToast({ title: '请输入正确的手机号', icon: 'none' });
					return false;
				}
				if (!this.formData.fullAddress) {
					uni.showToast({ title: '请选择所在地区', icon: 'none' });
					return false;
				}
				if (!this.formData.address.trim()) {
					uni.showToast({ title: '请输入详细地址', icon: 'none' });
					return false;
				}
				return true;
			},
			async saveAddress() {
				if (!this.validateForm() || this.saving) return;
				this.formData.fullAddress = `${this.formData.province || ''}${this.formData.city || ''}${this.formData.district || ''}${this.formData.address || ''}`.trim();
				const payload = {
					name: this.formData.name.trim(),
					phone: this.formData.phone.trim(),
					province: this.formData.province,
					city: this.formData.city,
					district: this.formData.district,
					address: this.formData.address.trim(),
					isDefault: this.formData.isDefault ? 1 : 0
				};
				this.saving = true;
				try {
					if (this.addressId) {
						await updateAddress(this.addressId, payload);
					} else {
						await addAddress(payload);
					}
					uni.showToast({ title: '保存成功', icon: 'success' });
					setTimeout(() => uni.navigateBack(), 1500);
				} catch (e) {
					uni.showToast({ title: e.message || '保存失败', icon: 'none' });
				} finally {
					this.saving = false;
				}
			}
		}
	}
</script>

<style lang="scss">
	.edit-address-container {
		background-color: #f5f5f5;
		min-height: 100vh;
		padding-bottom: 40rpx;
	}
	
	.edit-header {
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
	
	.import-section {
		padding: 30rpx;
		background-color: white;
		margin-top: 20rpx;
	}
	
	.import-btn {
		width: 100%;
		background-color: #E8F5E9;
		border: 2rpx dashed #4CAF50;
		border-radius: 16rpx;
		padding: 30rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
		font-size: 28rpx;
		color: #4CAF50;
		
		.import-text {
			font-weight: 500;
		}
	}
	
	.form-section {
		background-color: white;
		margin-top: 20rpx;
	}
	
	.form-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 30rpx;
		border-bottom: 1rpx solid #f0f0f0;
		
		&:last-child {
			border-bottom: none;
		}
		
		.form-label {
			width: 160rpx;
			font-size: 28rpx;
			color: #333;
		}
		
		.form-input {
			flex: 1;
			font-size: 28rpx;
			color: #333;
		}
		
		.form-value {
			flex: 1;
			display: flex;
			align-items: center;
			justify-content: flex-end;
			
			.value-text {
				font-size: 28rpx;
				color: #333;
				
				&.placeholder {
					color: #999;
				}
			}
		}
	}
	
	.tag-list {
		flex: 1;
		display: flex;
		gap: 20rpx;
		flex-wrap: wrap;
	}
	
	.tag-item {
		padding: 12rpx 24rpx;
		border: 2rpx solid #e0e0e0;
		border-radius: 8rpx;
		font-size: 26rpx;
		color: #666;
		
		&.active {
			border-color: #1976D2;
			background-color: #E3F2FD;
			color: #1976D2;
		}
	}
	
	.save-btn {
		background-color: #1976D2;
		color: white;
		font-size: 32rpx;
		font-weight: 500;
		height: 88rpx;
		line-height: 88rpx;
		border-radius: 44rpx;
		margin: 60rpx 30rpx 0;
		text-align: center;
	}
</style>
