<template>
	<view class="wrap">
		<!-- top start -->
		<!-- @subCurrent if true 外卖 else 堂食-->
		<view v-if="subCurrent == 1" @click="goChooseAddress">
			<view class="address">
				<view>
					<view class="u-font-weight">{{ selectedAddress ? (selectedAddress.province + selectedAddress.city + selectedAddress.district + selectedAddress.address) : '请选择收货地址' }}</view>
					<view class="u-font-24 u-type-info u-m-t-15" v-if="selectedAddress">
						<text class="u-m-r-10">{{ selectedAddress.name }}</text>
						<text>{{ selectedAddress.phone }}</text>
					</view>
				</view>
				<view>
					<u-icon name="arrow-right" color="#909399"></u-icon>
				</view>
			</view>

			<!-- slot -->
			<u-gap height="20" bg-color="#f3f4f6"></u-gap>
		</view>
		<!-- top end -->

		<!-- list start -->
		<view class="u-flex u-row-between u-m-t-30 u-m-b-30 u-m-l-30 u-m-r-30">
			<view class="u-font-24 u-font-weight u-content-color">
				私房菜（万达广场店）
			</view>
			<view>
				<u-tag :text="subCurrent == 1 ? '外卖' : '堂食'" mode="dark" bg-color="#EE2F37" size="mini" />
			</view>
		</view>
		<view v-for="(item,index) in orderList" :key="index" class="u-flex list-box">
			<view>
				<image class="item-menu-image" :src="assetUrl(item.icon)" mode="aspectFill"></image>
			</view>
			<view class="item-menu-name">
				<text class="u-font-26">{{item.name}}</text>
				<view class="u-line-2 u-font-20 u-type-info u-m-t-10 u-m-b-10">
					{{item.desc}}
				</view>
				<view class="u-flex u-row-between">
					<view class="u-font-weight u-font-24" style="color: #EE2F37;">
						<text class="u-font-20">￥</text>
						{{item.price}}
					</view>
					<view class="u-type-info u-font-22">
						x{{item.value}}
					</view>
				</view>
			</view>
		</view>
		<!-- list end -->

		<!-- cell start -->
		<view class="u-cell-box">
			<u-cell-group :border="false">
				<u-cell-item title="用餐人数" :value="form.people ? form.people+'人' : '请选择'" :title-style="titleStyle"
					:value-style="valueStyle" hover-class="none" @click="PopupModal(0)" :border-bottom="false"
					v-if="subCurrent == 0"></u-cell-item>
				<u-cell-item title="配送时间" :value="form.mealsTime ? form.mealsTime : '请选择'" :title-style="titleStyle"
					:value-style="valueStyle" hover-class="none" @click="TimerShow = true" :border-bottom="false"
					v-else></u-cell-item>
				<u-cell-item title="优惠券" :border-bottom="false" :title-style="titleStyle"
					:value="couponDisplayText"
					:value-style="selectedCoupon ? couponActiveStyle : valueStyle"
					hover-class="none" @click="showCouponPicker = true"></u-cell-item>
				<u-cell-item title="活动奖励" :border-bottom="false" :title-style="titleStyle"
					:value="campaignDisplayText"
					:value-style="selectedCampaign ? couponActiveStyle : valueStyle"
					hover-class="none" @click="showCampaignPicker = true"></u-cell-item>
				<u-cell-item title="留言" :border-bottom="false" :title-style="titleStyle"
					:value="form.leave ? (form.leave.length > 10 ? form.leave.slice(0, 10) + '...' : form.leave) : '无'"
					:value-style="valueStyle" hover-class="none" @click="PopupModal(1)"></u-cell-item>
			</u-cell-group>
		</view>
		<!-- cell end -->

		<!-- 优惠券弹窗 -->
		<u-popup v-model="showCouponPicker" mode="bottom" height="60%" border-radius="14" closeable>
			<view class="coupon-picker">
				<view class="coupon-picker__title">选择优惠券</view>
				<view v-if="availableCoupons.length === 0" class="coupon-picker__empty">
					暂无可用优惠券
				</view>
				<scroll-view v-else scroll-y class="coupon-picker__list">
					<view
						v-for="c in availableCoupons"
						:key="c.id"
						class="coupon-pick-item"
						:class="{
							'coupon-pick-item--selected': selectedCoupon && selectedCoupon.id === c.id,
							'coupon-pick-item--disabled': !c.usable
						}"
						@click="onSelectCoupon(c)"
					>
						<view class="coupon-pick-item__left">
							<view class="coupon-pick-item__value">
								<text v-if="c.couponType === 1">¥{{ c.couponValue }}</text>
								<text v-else-if="c.couponType === 2">{{ c.couponValue }}折</text>
								<text v-else>¥{{ c.couponValue }}</text>
							</view>
							<view class="coupon-pick-item__cond">
								{{ c.minSpend > 0 ? ('满' + c.minSpend + '可用') : '无门槛' }}
							</view>
						</view>
						<view class="coupon-pick-item__right">
							<view class="coupon-pick-item__name">{{ c.couponName }}</view>
							<view class="coupon-pick-item__discount" v-if="c.usable && getCouponDiscount(c) > 0">
								可省 ¥{{ getCouponDiscount(c).toFixed(2) }}
							</view>
							<view class="coupon-pick-item__tip" v-if="!c.usable">
								不满足使用条件
							</view>
						</view>
						<view v-if="selectedCoupon && selectedCoupon.id === c.id" class="coupon-pick-item__check">✓</view>
					</view>
				</scroll-view>
				<view class="coupon-picker__footer">
					<view class="coupon-picker__btn coupon-picker__btn--cancel" @click="clearCoupon">不使用优惠券</view>
					<view class="coupon-picker__btn coupon-picker__btn--confirm" @click="showCouponPicker = false">确定</view>
				</view>
			</view>
		</u-popup>

		<!-- 活动奖励弹窗 -->
		<u-popup v-model="showCampaignPicker" mode="bottom" height="60%" border-radius="14" closeable>
			<view class="coupon-picker">
				<view class="coupon-picker__title">选择活动奖励</view>
				<view v-if="matchedCampaigns.length === 0" class="coupon-picker__empty">
					暂无可参与的活动
				</view>
				<scroll-view v-else scroll-y class="coupon-picker__list">
					<view
						v-for="c in matchedCampaigns"
						:key="c.id"
						class="campaign-pick-item"
						:class="{ 'campaign-pick-item--selected': selectedCampaign && selectedCampaign.id === c.id }"
						@click="onSelectCampaign(c)"
					>
						<view class="campaign-pick-item__left">
							<view class="campaign-pick-item__icon">🎁</view>
						</view>
						<view class="campaign-pick-item__right">
							<view class="campaign-pick-item__title">{{ c.title }}</view>
							<view class="campaign-pick-item__desc">{{ getCampaignRewardDesc(c) }}</view>
							<view class="campaign-pick-item__quota" v-if="c.maxParticipants > 0">
								剩余 {{ c.maxParticipants - (c.participantCount || 0) }} 名额
							</view>
						</view>
						<view v-if="selectedCampaign && selectedCampaign.id === c.id" class="campaign-pick-item__check">✓</view>
					</view>
				</scroll-view>
				<view class="coupon-picker__footer">
					<view class="coupon-picker__btn coupon-picker__btn--cancel" @click="clearCampaign">不参与活动</view>
					<view class="coupon-picker__btn coupon-picker__btn--confirm" @click="showCampaignPicker = false">确定</view>
				</view>
			</view>
		</u-popup>

		<!-- slot -->
		<u-gap height="100"></u-gap>

		<!-- button start -->
		<view class="u-bottom">
			<view class="u-bottom__wrap">
				<view class="u-font-weight u-font-40 u-m-l-20">
					<text class="u-font-24">￥</text>
					{{actualPayAmount.toFixed(2)}}
				</view>
				<view v-if="discountAmount > 0" class="u-bottom__discount">已优惠 ¥{{discountAmount.toFixed(2)}}</view>
				<view v-if="selectedCampaign" class="u-bottom__discount">+活动奖励</view>
				<view class="u-bottom__nums">共 {{orderNum}} 件商品</view>
			</view>
			<view class="u-bottom__place" @click="confirmPay">
				确认订单
			</view>
		</view>
		<!-- button end -->

		<!-- popup start -->
		<u-popup v-model="PopupShow" mode="bottom" height="80%" border-radius="14" closeable :mask-close-able="false">
			<view v-if="!PopupPage">
				<view class="u-m-l-30 u-m-r-30 u-m-t-30">
					<view>
						<u-image :src="assetUrl('/static/menu/index-dining.png')" width="220" height="180"></u-image>
					</view>
					<view class="u-font-34 u-font-weight u-m-t-50 u-m-b-50">请选择用餐人数</view>
					<!-- content -->
					<u-grid :col="4" :border="false" hover-class="none">
						<u-grid-item v-for="item in 12" :key="item" :custom-style="customStyle"
							@click="SelectPeople(item)">
							<view class="u-font-weight">
								<!-- #ifdef MP-WEIXIN -->
								{{item+1}}
								<!-- #endif -->
								<!-- #ifdef H5 -->
								{{item}}
								<!-- #endif -->
							</view>
						</u-grid-item>
					</u-grid>
					<u-gap height="30"></u-gap>
				</view>
			</view>
			<!-- leave -->
			<view v-else>
				<view class="u-m-l-30 u-m-r-30 u-m-t-30">
					<view>
						<u-image :src="assetUrl('/static/menu/index-leave.jpg')" width="220" height="180"></u-image>
					</view>
					<view class="u-font-34 u-font-weight u-m-t-50 u-m-b-50">快捷标签</view>
					<!-- tags -->
					<u-grid :col="4" :border="false" hover-class="none">
						<u-grid-item v-for="item in tags" :key="item" :custom-style="customStyle"
							@click="SelectTags(item)">
							<view class="u-font-weight">{{item}}</view>
						</u-grid-item>
					</u-grid>
					<view class="u-font-34 u-font-weight u-m-t-50 u-m-b-50">自定义留言</view>
					<u-input type="textarea" placeholder="请填写您的需求" placeholder-style="color: #909399"
						:custom-style="inputStyle" v-model="form.leave"></u-input>
					<u-gap height="30"></u-gap>
				</view>
			</view>
		</u-popup>
		<!-- popup end -->

		<!-- timerSelect -->
		<u-picker v-model="TimerShow" mode="time" :params="TimerParams" @confirm="mealsPicker"></u-picker>
	</view>
</template>

<script>
	import { getAvailableCoupons, matchOrderCampaigns } from '@/common/api.js';

	export default {
		data() {
			return {
				subCurrent: 0,
				selectedAddress: null,
				form: {
					mealsTime: '',
					people: 0,
					leave: ''
				},
				orderList: [],
				orderPrice: 0,
				orderNum: 0,
				// coupon
				showCouponPicker: false,
				availableCoupons: [],
				selectedCoupon: null,
				// campaign
				matchedCampaigns: [],
				selectedCampaign: null,
				showCampaignPicker: false,
				// u-cell
				valueStyle: {
					fontSize: '26rpx'
				},
				couponActiveStyle: {
					fontSize: '26rpx',
					color: '#ff7043'
				},
				titleStyle: {
					fontWeight: 'bold',
					color: '#333',
					fontSize: '26rpx'
				},
				PopupShow: false,
				PopupPage: false,
				TimerShow: false,
				TimerParams: {
					year: false,
					month: false,
					day: true,
					hour: true,
					minute: true,
					second: false
				},
				customStyle: {
					border: "20rpx solid #fff",
					borderRadius: "50rpx",
					padding: '40rpx 0',
					backgroundColor: '#f4f4f5'
				},
				tags: ['不放辣', '少放辣', '多放辣', '少盐', '不吃蒜', '不吃香菜', '不吃葱', '少油'],
				inputStyle: {
					backgroundColor: '#f3f4f6',
					borderRadius: "20rpx",
					padding: "30rpx"
				},
				_pendingCampaignId: null
			}
		},
		computed: {
			discountAmount() {
				if (!this.selectedCoupon) return 0;
				return this.getCouponDiscount(this.selectedCoupon);
			},
			actualPayAmount() {
				const pay = Number(this.orderPrice || 0) - this.discountAmount;
				return pay > 0 ? pay : 0;
			},
			couponDisplayText() {
				if (this.selectedCoupon) {
					const amount = this.getCouponDiscount(this.selectedCoupon);
					if (amount > 0) return `-¥${amount.toFixed(2)}`;
					return this.selectedCoupon.couponName || '已选择';
				}
				if (this.availableCoupons.length > 0) {
					const usable = this.availableCoupons.filter(c => c.usable);
					return usable.length > 0 ? `${usable.length}张可用` : '无可用';
				}
				return '无可用';
			},
			campaignDisplayText() {
				if (this.selectedCampaign) return this.selectedCampaign.title;
				if (this.matchedCampaigns.length > 0) return this.matchedCampaigns.length + '个活动可参与';
				return '无可用';
			}
		},
		watch: {
			selectedCoupon() {
				if (this.orderList.length > 0) this.loadMatchedCampaigns();
			}
		},
		onLoad(param) {
			if (!this.checkLoginState()) return;
			this.subCurrent = param.subCurrent ? parseInt(param.subCurrent, 10) : 0;
			const pendingCampaignId = uni.getStorageSync('pendingCampaignId');
			if (pendingCampaignId) {
				uni.removeStorageSync('pendingCampaignId');
				this._pendingCampaignId = pendingCampaignId;
			}
			this.refreshSettlementData();
			if (this.subCurrent == 1) this.loadDefaultAddress();
		},
		onShow() {
			this.refreshSettlementData();
		},
		methods: {
			refreshSettlementData() {
				uni.getStorage({
					key: 'dishData',
					success: (res) => {
						this.orderList = res.data.order || [];
						this.orderNum = res.data.menuNum || 0;
						this.orderPrice = res.data.menuPrice || 0;
						this.loadAvailableCoupons();
						this.loadMatchedCampaigns();
					},
					fail: () => {
						this.orderList = [];
						this.orderNum = 0;
						this.orderPrice = 0;
						this.availableCoupons = [];
						this.matchedCampaigns = [];
						this.selectedCoupon = null;
						this.selectedCampaign = null;
					}
				});
			},
			getCouponDiscount(coupon) {
				if (!coupon) return 0;
				const orderAmount = Number(this.orderPrice || 0);
				if (orderAmount <= 0) return 0;
				const minSpend = Number(coupon.minSpend || 0);
				if (orderAmount < minSpend) return 0;
				const type = Number(coupon.couponType || 1);
				const value = Number(coupon.couponValue || 0);
				if (type === 1) {
					if (value <= 0) return 0;
					return Math.min(orderAmount, value);
				}
				if (type === 2) {
					if (value <= 0 || value >= 10) return 0;
					const discount = orderAmount * (1 - value / 10);
					return discount > 0 ? Number(discount.toFixed(2)) : 0;
				}
				const backendDiscount = Number(coupon.discount || 0);
				return backendDiscount > 0 ? backendDiscount : 0;
			},
			async loadMatchedCampaigns() {
				try {
					const productIds = this.orderList
						.map(i => Number(i.productId || i.id))
						.filter(Boolean);
					if (!productIds.length) return;
					const list = await matchOrderCampaigns(productIds, this.actualPayAmount);
					this.matchedCampaigns = Array.isArray(list) ? list : [];
					if (this.selectedCampaign) {
						const stillMatched = this.matchedCampaigns.some(c => c.id === this.selectedCampaign.id);
						if (!stillMatched) {
							this.selectedCampaign = null;
							uni.showToast({ title: '用券后不满足活动条件，已取消活动参与', icon: 'none' });
						}
					}
					if (this._pendingCampaignId) {
						const found = this.matchedCampaigns.find(c => c.id == this._pendingCampaignId);
						if (found) this.selectedCampaign = found;
						this._pendingCampaignId = null;
					}
				} catch (e) {
					this.matchedCampaigns = [];
				}
			},
			onSelectCampaign(campaign) {
				if (this.selectedCampaign && this.selectedCampaign.id === campaign.id) this.selectedCampaign = null;
				else this.selectedCampaign = campaign;
			},
			clearCampaign() {
				this.selectedCampaign = null;
				this.showCampaignPicker = false;
			},
			getCampaignRewardDesc(c) {
				if (c.rewardDescription) return c.rewardDescription;
				switch (c.rewardType) {
					case 'coupon': return '赠送优惠券' + (c.couponName ? '：' + c.couponName : '');
					case 'points': return '赠送' + (c.points || 0) + '积分';
					case 'gift_product': return '赠送菜品' + (c.giftProductName ? '：' + c.giftProductName : '');
					case 'discount_rate': return (c.discountRate ? (c.discountRate * 100) + '%' : '') + '折扣';
					default: return '活动奖励';
				}
			},
			async loadAvailableCoupons() {
				try {
					const list = await getAvailableCoupons(this.orderPrice);
					this.availableCoupons = Array.isArray(list) ? list : [];
					if (this.selectedCoupon) {
						const latest = this.availableCoupons.find(c => c.id === this.selectedCoupon.id);
						if (!latest || !latest.usable || this.getCouponDiscount(latest) <= 0) {
							this.selectedCoupon = null;
							uni.showToast({ title: '已选优惠券当前不可用，已自动取消', icon: 'none' });
						} else {
							this.selectedCoupon = latest;
						}
					}
				} catch (e) {
					this.availableCoupons = [];
				}
			},
			onSelectCoupon(coupon) {
				if (!coupon.usable) return;
				if (this.getCouponDiscount(coupon) <= 0) {
					uni.showToast({ title: '当前订单不满足该优惠券使用条件', icon: 'none' });
					return;
				}
				if (this.selectedCoupon && this.selectedCoupon.id === coupon.id) {
					this.selectedCoupon = null;
				} else {
					this.selectedCoupon = coupon;
				}
			},
			clearCoupon() {
				this.selectedCoupon = null;
				this.showCouponPicker = false;
			},
			async loadDefaultAddress() {
				try {
					const getAddresses = (await import('@/common/api.js')).getAddresses;
					const list = await getAddresses();
					const def = (list || []).find(a => a.isDefault === 1 || a.isDefault === true);
					this.selectedAddress = def || (list && list[0]) || null;
				} catch (e) {}
			},
			checkLoginState() {
				const isLoggedIn = uni.getStorageSync('isLoggedIn');
				if (!isLoggedIn) {
					uni.showToast({
						title: '请先登录',
						icon: 'none',
						duration: 1000
					});
					setTimeout(() => {
						uni.navigateTo({
							url: '/pages/login/login-choice'
						});
					}, 1000);
					return false;
				}
				return true;
			},
			PopupModal(param) {
				if (param) {
					this.PopupPage = true;
				} else {
					this.PopupPage = false;
				}
				this.PopupShow = true;
			},
			// leave
			SelectTags(param) {
				if (this.form.leave === '') {
					this.form.leave = param;
					return;
				}
				this.form.leave = this.form.leave + '，' + param;
			},
			// NumberDiners
			SelectPeople(param) {
				// #ifdef H5
				this.form.people = param;
				// #endif
				// #ifdef MP-WEIXIN
				this.form.people = param + 1;
				// #endif
				this.PopupShow = false;
			},
			// PickMealsTimer
			mealsPicker(param) {
				this.form.mealsTime = param.day + "日" + ' ' + param.hour + ":" + param.minute;
			},
			goChooseAddress() {
				uni.navigateTo({ url: '/pages/address/address-list?select=true' });
			},
			async confirmPay() {
				if (this.subCurrent == 0 && !this.form.people) {
					this.$u.toast('请选择用餐人数');
					return;
				}
				if (this.subCurrent == 1) {
					if (!this.selectedAddress) {
						this.$u.toast('请选择收货地址');
						return;
					}
					if (!this.form.mealsTime) {
						this.$u.toast('请选择配送时间');
						return;
					}
				}
				const type = this.subCurrent == 0 ? 'dine_in' : 'delivery';
				const items = this.orderList.map(i => ({
					productId: Number(i.productId || i.id),
					quantity: Number(i.value) || 1
				})).filter(i => i.productId > 0);
				if (!items.length) {
					this.$u.toast('购物车为空');
					return;
				}
				const body = {
					type,
					items,
					remark: this.form.leave || undefined
				};
				if (this.subCurrent == 0 && this.form.people) body.peopleCount = this.form.people;
				if (this.subCurrent == 1) {
					body.addressId = this.selectedAddress.id;
					if (this.form.mealsTime) body.deliveryTime = this.form.mealsTime;
				}
				if (this.selectedCoupon) {
					body.userCouponId = this.selectedCoupon.id;
				}
				if (this.selectedCampaign) {
					body.campaignId = this.selectedCampaign.id;
				}
				uni.setStorageSync('settlementSubmitPayload', body);
				uni.navigateTo({
					url: '/subPack/index/payMethod?amount=' + encodeURIComponent(Number(this.actualPayAmount || 0).toFixed(2))
				});
			}
		}
	}
</script>

<style lang="scss">
	.wrap {
		.address {
			padding: 30rpx;
			display: flex;
			justify-content: space-between;
			align-items: center;
		}

		.u-cell-box {
			border-radius: 30rpx;
			margin: 30rpx 0;
		}

		.item-menu-image {
			width: 100rpx;
			height: 100rpx;
			border-radius: 20rpx;
		}

		.item-menu-name {
			display: flex;
			flex-direction: column;
			margin-left: 20rpx;
			width: 100%;
		}

		.u-bottom {
			position: fixed;
			bottom: 0;
			width: 100%;
			left: 0;
			right: 0;
			display: flex;
			z-index: 99;

			&__nums {
				border-left: 1px solid #606266;
				font-size: 24rpx;
				margin-left: 20rpx;
				padding-left: 20rpx;
				font-weight: bold;
			}

			&__discount {
				font-size: 22rpx;
				color: #ff7043;
				margin-left: 12rpx;
			}

			&__wrap,
			&__place {
				display: flex;
				color: #fff;
			}

			&__wrap {
				width: 70%;
				padding: 30rpx 0 30rpx 30rpx;
				align-items: center;
				color: #303133;
				border-top: 1px solid #f3f4f6;
				background-color: white;
			}

			&__place {
				background-color: #EE2F37;
				width: 30%;
				text-align: center;
				flex-direction: column;
				justify-content: center;
				font-size: 32rpx;
				font-weight: bold;
			}
		}

		.list-box {
			padding: 20rpx 30rpx;
			margin: 0 30rpx 20rpx 30rpx;
			margin-bottom: 20rpx;
			border-radius: 14rpx;
			box-shadow: 2px 0px 8px 0px rgba(243, 244, 246, 0.95);
		}
	}

	.coupon-picker {
		padding: 30rpx;

		&__title {
			font-size: 32rpx;
			font-weight: bold;
			text-align: center;
			margin-bottom: 20rpx;
		}

		&__empty {
			text-align: center;
			color: #999;
			padding: 60rpx 0;
			font-size: 28rpx;
		}

		&__list {
			max-height: 600rpx;
		}

		&__footer {
			display: flex;
			gap: 20rpx;
			margin-top: 20rpx;
		}

		&__btn {
			flex: 1;
			text-align: center;
			padding: 20rpx 0;
			border-radius: 999rpx;
			font-size: 28rpx;
			font-weight: bold;

			&--cancel {
				background: #f5f5f5;
				color: #666;
			}

			&--confirm {
				background: #ff7043;
				color: #fff;
			}
		}
	}

	.campaign-pick-item {
		display: flex;
		align-items: center;
		padding: 20rpx;
		margin-bottom: 16rpx;
		border-radius: 14rpx;
		border: 2rpx solid #eee;
		position: relative;

		&--selected {
			border-color: #ff7043;
			background: #fff8f0;
		}

		&__left {
			width: 80rpx;
			display: flex;
			align-items: center;
			justify-content: center;
		}

		&__icon { font-size: 40rpx; }

		&__right {
			flex: 1;
			padding-left: 12rpx;
		}

		&__title {
			font-size: 26rpx;
			font-weight: bold;
			margin-bottom: 4rpx;
		}

		&__desc { font-size: 22rpx; color: #ff7043; }

		&__quota { font-size: 20rpx; color: #999; margin-top: 4rpx; }

		&__check {
			position: absolute;
			right: 20rpx;
			top: 50%;
			transform: translateY(-50%);
			width: 40rpx;
			height: 40rpx;
			border-radius: 999rpx;
			background: #ff7043;
			color: #fff;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 24rpx;
			font-weight: bold;
		}
	}

	.coupon-pick-item {
		display: flex;
		align-items: center;
		padding: 20rpx;
		margin-bottom: 16rpx;
		border-radius: 14rpx;
		border: 2rpx solid #eee;
		position: relative;

		&--selected {
			border-color: #ff7043;
			background: #fff8f0;
		}

		&--disabled {
			opacity: 0.45;
		}

		&__left {
			width: 160rpx;
			text-align: center;
			padding-right: 20rpx;
			border-right: 2rpx dashed #eee;
		}

		&__value {
			font-size: 36rpx;
			font-weight: bold;
			color: #ff7043;
		}

		&__cond {
			font-size: 20rpx;
			color: #999;
			margin-top: 4rpx;
		}

		&__right {
			flex: 1;
			padding-left: 20rpx;
		}

		&__name {
			font-size: 26rpx;
			font-weight: bold;
			margin-bottom: 6rpx;
		}

		&__discount {
			font-size: 22rpx;
			color: #ff7043;
		}

		&__tip {
			font-size: 22rpx;
			color: #999;
		}

		&__check {
			position: absolute;
			right: 20rpx;
			top: 50%;
			transform: translateY(-50%);
			width: 40rpx;
			height: 40rpx;
			border-radius: 999rpx;
			background: #ff7043;
			color: #fff;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 24rpx;
			font-weight: bold;
		}
	}
</style>