<template>
	<view>
		<!-- header start -->
		<view>
			<u-swiper
				:list="bannerList"
				mode="rect"
				height="700"
				border-radius="0"
			></u-swiper>
		</view>
		<!-- header end -->

		<!-- body start -->
		<view class="body">
			<u-grid :col="2" :border="false">
				<u-grid-item @click="orderFood(0)">
					<u-image :src="assetUrl('/static/index/service.jpg')" width="150" height="150"></u-image>
					<view class="body__text">门店堂食</view>
				</u-grid-item>
				<u-grid-item @click="orderFood(1)">
					<u-image :src="assetUrl('/static/index/takeaway.jpg')" width="150" height="150"></u-image>
					<view class="body__text">外卖派送</view>
				</u-grid-item>
			</u-grid>
		</view>
		<!-- body end -->

		<!-- slot start -->
		<u-gap height="20" bg-color="#fafafa"></u-gap>
		<!-- slot end -->

		<!-- integral start -->
		<view class="integral">
			<view>
				<u-image :src="assetUrl('/static/index/integral.jpg')" width="200" height="200"></u-image>
			</view>
			<view>
				<view class="integral__nav">我的积分：<text>{{ userPoints }}</text></view>
				<view class="integral__desc" @click="goToPointsMall">
					可兑换现金优惠券和周边礼品 &gt;
				</view>
			</view>
		</view>
		<!-- integral end -->
		
		<!-- slot start -->
		<u-gap height="20" bg-color="#fafafa"></u-gap>
		<!-- slot end -->

		<!-- head start -->
		<view>
			<u-grid :col="3" :border="false">
				<u-grid-item @click="goToPointsMall">
					<view class="grid-text">积分商城</view>
					<view class="grid-desc">好多神秘好礼等你</view>
					<u-image :src="assetUrl('/static/index/integralShop.png')" width="120" height="120"></u-image>
				</u-grid-item>
				<u-grid-item @click="goToMemberCenter">
					<view class="grid-text">会员中心</view>
					<view class="grid-desc">享受会员的特异功能</view>
					<u-image :src="assetUrl('/static/index/vipCenter.png')" width="120" height="120"></u-image>
				</u-grid-item>
				<u-grid-item @click="goToActivityCenter">
					<view class="grid-text">活动中心</view>
					<view class="grid-desc">更多活动等你参加</view>
					<u-image :src="assetUrl('/static/index/activityCenter.png')" width="120" height="120"></u-image>
				</u-grid-item>
			</u-grid>
		</view>
		<!-- head end -->
	</view>
</template>

<script>
	import { getBanners, getProfile } from '@/common/api.js';
	export default {
		data() {
			return {
				bannerList: [],
				userPoints: 0
			}
		},
		created() {
			this.bannerList = [this.assetUrl('/static/index/banner.jpg')];
		},
		onLoad() {
			this.loadData();
		},
		onShow() {
			// 每次显示都拉数据，避免重新编译/热更新后首屏不刷新（切 tab 或恢复前台时会刷新）
			this.loadData();
		},
		methods: {
			/** 下拉刷新：重新拉取轮播与用户积分并渲染 */
			async loadData() {
				await this.loadBanners();
				await this.loadUserPoints();
			},
			async loadBanners() {
				try {
					const list = await getBanners();
					if (list && list.length) {
						this.bannerList = list.map(b => this.assetUrl(b.image || b)).filter(Boolean);
						if (!this.bannerList.length) this.bannerList = [this.assetUrl('/static/index/banner.jpg')];
					}
				} catch (e) {
					// 保持默认图
				}
			},
			async loadUserPoints() {
				const userInfo = uni.getStorageSync('userInfo') || {};
				this.userPoints = Number(userInfo.points != null ? userInfo.points : 0) || 0;
				if (uni.getStorageSync('isLoggedIn')) {
					try {
						const p = await getProfile();
						if (p && (p.points != null)) {
							this.userPoints = Number(p.points) || 0;
							const latestUserInfo = uni.getStorageSync('userInfo') || {};
							uni.setStorageSync('userInfo', { ...latestUserInfo, ...p, points: this.userPoints });
						}
					} catch (e) {}
				}
			},
			// spotmeal
			orderFood(param) {
				uni.setStorageSync('subCurrent', param);
				uni.switchTab({
					url: '/pages/menu/menu'
				})
			},
			goToPointsMall() {
				const isLoggedIn = uni.getStorageSync('isLoggedIn');
				if (!isLoggedIn) {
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
				const isLoggedIn = uni.getStorageSync('isLoggedIn');
				if (!isLoggedIn) {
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
			goToActivityCenter() {
				const isLoggedIn = uni.getStorageSync('isLoggedIn');
				if (!isLoggedIn) {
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
					url: '/pages/activity/index'
				});
			},
			// check login status
			checkLoginStatus() {
				const isLoggedIn = uni.getStorageSync('isLoggedIn');
				if (!isLoggedIn) {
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
				} else {
					uni.showToast({
						title: '功能开发中',
						icon: 'none'
					});
				}
			}
		}
	}
</script>

<style lang="scss">
	.body {
		margin: 20rpx 30rpx 0 30rpx;
		padding: 20rpx 15rpx;
		background-color: white;
		border-radius: 14rpx;

		&__text {
			font-weight: bold;
			font-size: 30rpx;
			margin-top: 15rpx;
		}
	}

	.integral {
		display: flex;
		align-items: flex-end;
		padding: 20rpx;

		&__nav {
			color: $u-main-color;
			font-weight: bold;
			margin-bottom: 20rpx;
			font-size: 30rpx;

			text {
				font-size: 38rpx;
			}
		}

		&__desc {
			font-size: 24rpx;
			color: $u-type-info;
			margin-bottom: 10rpx;
		}
	}
	
	.grid-text{
		font-size: 38rpx;
		font-weight: bold;
	}
	
	.grid-desc{
		font-size: 24rpx;
		color: $u-type-info;
		margin-bottom: 30rpx;
	}
</style>