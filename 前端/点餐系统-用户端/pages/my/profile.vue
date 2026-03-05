<template>
	<view class="profile-container">
		<!-- 自定义导航栏 -->
		<view class="profile-header">
			<view class="header-back" @click="goBack">
				<u-icon name="arrow-left" size="28" color="#333"></u-icon>
			</view>
			<view class="header-title">个人资料</view>
			<view class="header-more" @click="goToSettings">
				<u-icon name="setting" size="28" color="#333"></u-icon>
			</view>
		</view>
		
		<!-- 基础资料模块 -->
		<view class="profile-section">
			<view class="profile-item" @click="editAvatar">
				<view class="item-label">头像</view>
				<view class="item-value">
					<u-avatar :src="assetUrl(userInfo.avatar || '/static/my/avatarurl.jpg')" size="60"></u-avatar>
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
			
			<view class="profile-item" @click="editUsername">
				<view class="item-label">用户名</view>
				<view class="item-value">
					<text class="value-text">{{ userInfo.nickname || userInfo.name || '用户' }}</text>
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
			
			<view class="profile-item" @click="editGender">
				<view class="item-label">性别</view>
				<view class="item-value">
					<text class="value-text">{{ genderText }}</text>
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
			
			<view class="profile-item" @click="editLuckyDay">
				<view class="item-label">我的幸运日</view>
				<view class="item-value">
					<text class="value-text" :class="{ 'blue-text': !userInfo.birthday }">
						{{ userInfo.birthday ? formatBirthday(userInfo.birthday) : '完善信息' }}
					</text>
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
			
			<view class="profile-item" @click="editPhone">
				<view class="item-label">关联手机</view>
				<view class="item-value">
					<text class="value-text">{{ maskedPhone }}</text>
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
		</view>
		
		<!-- 收货地址模块 -->
		<view class="profile-section">
			<view class="profile-item" @click="goToAddress">
				<view class="item-label">收货地址</view>
				<view class="item-value">
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
		</view>
		
		<!-- 账号与安全模块 -->
		<view class="profile-section">
			<view class="profile-item" @click="goToAccountManage">
				<view class="item-label">账号管理</view>
				<view class="item-value">
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
			
			<view class="profile-item" @click="toggleNoPasswordPay">
				<view class="item-label">免密支付</view>
				<view class="item-value">
					<text class="value-text" :class="{ 'green-text': noPasswordPayEnabled }">
						{{ noPasswordPayEnabled ? '已开启' : '未开通' }}
					</text>
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
		</view>
		
		<!-- 设置与退出模块 -->
		<view class="profile-section">
			<view class="profile-item" @click="goToGeneralSetting">
				<view class="item-label">通用设置</view>
				<view class="item-value">
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
			
			<view class="profile-item" @click="goToAgreement">
				<view class="item-label">协议与说明</view>
				<view class="item-value">
					<u-icon name="arrow-right" size="24" color="#999"></u-icon>
				</view>
			</view>
		</view>
		
		<!-- 退出登录按钮 -->
		<view class="logout-btn" @click="handleLogout">退出登录</view>
		
		<!-- 生日选择弹层（uni 无 showDatePicker，用 picker 替代） -->
		<view class="birthday-mask" v-if="showBirthdayPicker" @click="showBirthdayPicker = false">
			<view class="birthday-popup" @click.stop>
				<view class="birthday-popup-title">请选择生日</view>
				<picker 
					mode="date" 
					:value="birthdayPickerValue" 
					start="1920-01-01" 
					end="2030-12-31"
					@change="onBirthdayChange"
				>
					<view class="birthday-picker-trigger">{{ birthdayPickerValue || '选择日期' }}</view>
				</picker>
				<view class="birthday-popup-btns">
					<view class="btn-cancel" @click="showBirthdayPicker = false">取消</view>
					<view class="btn-ok" @click="confirmBirthdayPicker">确定</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	import { getProfile, updateProfile } from '@/common/api.js';
	export default {
		data() {
			return {
				userInfo: {
					id: null,
					nickname: '',
					name: '',
					avatar: '',
					gender: 0, // 0-未知，1-男，2-女
					birthday: null,
					phone: ''
				},
				noPasswordPayEnabled: false, // 免密支付状态
				showBirthdayPicker: false,
				birthdayPickerValue: '', // 临时选择的日期，格式 YYYY-MM-DD
				birthdayPending: null // 待确认的 MM-DD
			}
		},
		computed: {
			genderText() {
				const genderMap = { 0: '未知', 1: '男', 2: '女' };
				return genderMap[this.userInfo.gender] || '未知';
			},
			maskedPhone() {
				if (!this.userInfo.phone) return '151****2657';
				const phone = this.userInfo.phone.toString();
				if (phone.length === 11) {
					return phone.substring(0, 3) + '****' + phone.substring(7);
				}
				return phone;
			}
		},
		onLoad() {
			this.checkLoginState();
			this.getUserInfo();
			this.loadNoPasswordPayStatus();
		},
		methods: {
			checkLoginState() {
				const isLoggedIn = uni.getStorageSync('isLoggedIn');
				if (!isLoggedIn) {
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 1500
					});
					setTimeout(() => {
						uni.navigateBack();
					}, 1500);
					return false;
				}
				return true;
			},
			goBack() {
				uni.navigateBack();
			},
			goToSettings() {
				// 跳转到更多设置页面（可选）
				uni.showToast({
					title: '更多设置功能开发中',
					icon: 'none'
				});
			},
			async getUserInfo() {
				// 先用本地缓存兜底
				const localUserInfo = uni.getStorageSync('userInfo');
				if (localUserInfo) {
					this.userInfo = { ...this.userInfo, ...localUserInfo };
				}
				// 已登录则从后端拉取最新资料
				if (!uni.getStorageSync('token')) return;
				try {
					const data = await getProfile();
					if (data) {
						this.userInfo = {
							id: data.id,
							nickname: data.nickname || '',
							name: data.nickname || '',
							avatar: data.avatar || '',
							gender: data.gender !== undefined ? data.gender : 0,
							birthday: data.birthday || null,
							phone: data.phone || ''
						};
						uni.setStorageSync('userInfo', this.userInfo);
					}
				} catch (e) {
					console.error('获取用户信息失败', e);
				}
			},
			loadNoPasswordPayStatus() {
				// 从本地存储加载免密支付状态
				const status = uni.getStorageSync('noPasswordPayEnabled');
				this.noPasswordPayEnabled = status === true;
			},
			// 将当前个人资料同步到后端
			async syncProfileToBackend() {
				if (!uni.getStorageSync('token')) return;
				try {
					await updateProfile({
						nickname: this.userInfo.nickname || undefined,
						avatar: (this.userInfo.avatar && (
							this.userInfo.avatar.startsWith('http') ||
							this.userInfo.avatar.startsWith('data:image')
						)) ? this.userInfo.avatar : undefined,
						gender: this.userInfo.gender,
						birthday: this.userInfo.birthday || undefined,
						noPasswordPayEnabled: this.noPasswordPayEnabled
					});
				} catch (e) {
					console.warn('同步个人资料失败', e);
				}
			},
			formatBirthday(birthday) {
				if (!birthday) return '';
				// 如果是日期字符串，格式化为 MM-DD
				if (typeof birthday === 'string') {
					const date = new Date(birthday);
					if (!isNaN(date.getTime())) {
						const month = String(date.getMonth() + 1).padStart(2, '0');
						const day = String(date.getDate()).padStart(2, '0');
						return `${month}-${day}`;
					}
					// 如果已经是 MM-DD 格式
					if (birthday.includes('-') && birthday.length <= 5) {
						return birthday;
					}
				}
				return birthday;
			},
			// 编辑头像
			editAvatar() {
				uni.chooseImage({
					count: 1,
					sizeType: ['compressed'],
					sourceType: ['album', 'camera'],
					success: (res) => {
						const tempFilePath = res.tempFilePaths[0];
						// 统一策略：前端将图片转为 base64，再入库
						// #ifdef MP-WEIXIN
						try {
							const fs = uni.getFileSystemManager();
							fs.readFile({
								filePath: tempFilePath,
								encoding: 'base64',
								success: (readRes) => {
									const base64 = `data:image/jpeg;base64,${readRes.data}`;
									this.userInfo.avatar = base64;
									uni.setStorageSync('userInfo', this.userInfo);
									this.syncProfileToBackend();
									uni.showToast({ title: '头像已更新', icon: 'success' });
								},
								fail: () => {
									uni.showToast({ title: '头像转换失败', icon: 'none' });
								}
							});
						} catch (e) {
							uni.showToast({ title: '头像转换失败', icon: 'none' });
						}
						// #endif
						// #ifndef MP-WEIXIN
						// 非小程序端保留原行为（可按需再补全 base64 转换）
						this.userInfo.avatar = tempFilePath;
						uni.setStorageSync('userInfo', this.userInfo);
						this.syncProfileToBackend();
						uni.showToast({ title: '头像已更新', icon: 'success' });
						// #endif
					}
				});
			},
			// 编辑用户名
			editUsername() {
				uni.showModal({
					title: '修改用户名',
					editable: true,
					placeholderText: '请输入用户名',
					content: this.userInfo.nickname || '',
					success: (res) => {
						if (res.confirm && res.content) {
							const newName = res.content.trim();
							if (newName) {
								this.userInfo.nickname = newName;
								this.userInfo.name = newName;
								uni.setStorageSync('userInfo', this.userInfo);
								this.syncProfileToBackend();
								uni.showToast({
									title: '用户名已更新',
									icon: 'success'
								});
							}
						}
					}
				});
			},
			// 编辑性别
			editGender() {
				uni.showActionSheet({
					itemList: ['男', '女'],
					success: (res) => {
						const genderMap = { 0: 1, 1: 2 }; // 男=1, 女=2
						this.userInfo.gender = genderMap[res.tapIndex];
						uni.setStorageSync('userInfo', this.userInfo);
						this.syncProfileToBackend();
						uni.showToast({
							title: '性别已更新',
							icon: 'success'
						});
					}
				});
			},
			// 编辑幸运日（生日）（uni 无 showDatePicker，用 picker 弹层）
			editLuckyDay() {
				if (this.userInfo.birthday) {
					uni.showToast({
						title: '生日已设置，不可修改',
						icon: 'none'
					});
					return;
				}
				this.birthdayPickerValue = this.userInfo.birthday ? `2020-${this.userInfo.birthday}` : '2020-01-01';
				this.birthdayPending = null;
				this.showBirthdayPicker = true;
			},
			onBirthdayChange(e) {
				this.birthdayPickerValue = e.detail.value;
				const date = new Date(e.detail.value);
				const month = String(date.getMonth() + 1).padStart(2, '0');
				const day = String(date.getDate()).padStart(2, '0');
				this.birthdayPending = `${month}-${day}`;
			},
			confirmBirthdayPicker() {
				if (this.birthdayPending) {
					this.userInfo.birthday = this.birthdayPending;
				} else if (this.birthdayPickerValue) {
					const date = new Date(this.birthdayPickerValue);
					const month = String(date.getMonth() + 1).padStart(2, '0');
					const day = String(date.getDate()).padStart(2, '0');
					this.userInfo.birthday = `${month}-${day}`;
				}
				uni.setStorageSync('userInfo', this.userInfo);
				this.showBirthdayPicker = false;
				this.birthdayPending = null;
				this.syncProfileToBackend();
				uni.showToast({ title: '生日已设置', icon: 'success' });
			},
			// 编辑手机号
			editPhone() {
				// 微信小程序可以使用 button open-type="getPhoneNumber"
				// 这里先模拟
				uni.showModal({
					title: '重新绑定手机号',
					content: '将调用微信手机号授权，是否继续？',
					success: (res) => {
						if (res.confirm) {
							// TODO: 调用微信手机号授权
							// <button open-type="getPhoneNumber" @getphonenumber="onGetPhoneNumber">
							uni.showToast({
								title: '手机号授权功能开发中',
								icon: 'none'
							});
						}
					}
				});
			},
			// 跳转到收货地址
			goToAddress() {
				uni.navigateTo({
					url: '/pages/address/address-list'
				});
			},
			// 跳转到账号管理
			goToAccountManage() {
				uni.navigateTo({
					url: '/pages/my/account-manage'
				});
			},
			// 切换免密支付
			toggleNoPasswordPay() {
				if (this.noPasswordPayEnabled) {
					// 已开启，显示解约提示
					uni.showModal({
						title: '解约免密支付',
						content: '确定要解约免密支付吗？',
						success: (res) => {
							if (res.confirm) {
								this.noPasswordPayEnabled = false;
								uni.setStorageSync('noPasswordPayEnabled', false);
								this.syncProfileToBackend();
								uni.showToast({
									title: '已解约',
									icon: 'success'
								});
							}
						}
					});
				} else {
					// 未开通，显示开通提示
					uni.showModal({
						title: '开通免密支付',
						content: '是否开通微信小额免密支付？',
						success: (res) => {
							if (res.confirm) {
								this.noPasswordPayEnabled = true;
								uni.setStorageSync('noPasswordPayEnabled', true);
								this.syncProfileToBackend();
								uni.showToast({
									title: '已开通',
									icon: 'success'
								});
							}
						}
					});
				}
			},
			// 跳转到通用设置
			goToGeneralSetting() {
				uni.navigateTo({
					url: '/pages/my/general-setting'
				});
			},
			// 跳转到协议与说明（使用协议页，避免不存在的 webview 页）
			goToAgreement() {
				uni.navigateTo({
					url: '/pages/agreement/index'
				});
			},
			// 退出登录
			handleLogout() {
				uni.showModal({
					title: '退出登录',
					content: '确定要退出登录吗？',
					confirmColor: '#1976D2',
					success: (res) => {
						if (res.confirm) {
							// 清除所有登录相关数据
							uni.removeStorageSync('token');
							uni.removeStorageSync('isLoggedIn');
							uni.removeStorageSync('userInfo');
							uni.removeStorageSync('noPasswordPayEnabled');
							
							// 跳转到首页
							uni.reLaunch({
								url: '/pages/index/index'
							});
						}
					}
				});
			}
		}
	}
</script>

<style lang="scss">
	.profile-container {
		background-color: #f5f5f5;
		min-height: 100vh;
		padding-bottom: 40rpx;
	}
	
	.profile-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 20rpx 30rpx;
		background-color: white;
		border-bottom: 1rpx solid #f0f0f0;
		
		.header-back,
		.header-more {
			width: 60rpx;
			display: flex;
			justify-content: center;
		}
		
		.header-title {
			flex: 1;
			text-align: center;
			font-size: 32rpx;
			font-weight: bold;
			color: #333;
		}
	}
	
	.profile-section {
		background-color: white;
		margin-top: 20rpx;
		
		&:first-of-type {
			margin-top: 0;
		}
	}
	
	.profile-item {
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
			font-size: 28rpx;
			color: #999;
			
			&.blue-text {
				color: #1976D2;
			}
			
			&.green-text {
				color: #4CAF50;
			}
		}
	}
	
	.logout-btn {
		background-color: #1976D2;
		color: white;
		font-size: 32rpx;
		font-weight: 500;
		height: 88rpx;
		line-height: 88rpx;
		border-radius: 44rpx;
		margin: 60rpx 30rpx 0;
		text-align: center;
		touch-action: manipulation;
	}
	
	.birthday-mask {
		position: fixed;
		left: 0;
		right: 0;
		top: 0;
		bottom: 0;
		background: rgba(0,0,0,0.5);
		z-index: 999;
		display: flex;
		align-items: flex-end;
		justify-content: center;
	}
	.birthday-popup {
		width: 100%;
		background: #fff;
		border-radius: 24rpx 24rpx 0 0;
		padding: 30rpx 30rpx 60rpx;
	}
	.birthday-popup-title {
		font-size: 32rpx;
		color: #333;
		text-align: center;
		margin-bottom: 24rpx;
	}
	.birthday-picker-trigger {
		padding: 24rpx;
		background: #f5f5f5;
		border-radius: 12rpx;
		font-size: 28rpx;
		color: #333;
		text-align: center;
	}
	.birthday-popup-btns {
		display: flex;
		justify-content: space-between;
		margin-top: 30rpx;
		gap: 24rpx;
	}
	.birthday-popup-btns .btn-cancel,
	.birthday-popup-btns .btn-ok {
		flex: 1;
		height: 80rpx;
		line-height: 80rpx;
		text-align: center;
		font-size: 30rpx;
		border-radius: 40rpx;
	}
	.birthday-popup-btns .btn-cancel {
		background: #f0f0f0;
		color: #666;
	}
	.birthday-popup-btns .btn-ok {
		background: #1976D2;
		color: #fff;
	}
</style>
