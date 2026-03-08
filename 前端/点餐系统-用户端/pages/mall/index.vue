<template>
	<view class="mall-page">
		<!-- 顶部积分看板 -->
		<view class="mall-header">
			<view class="mall-header__bg"></view>
			<view class="mall-header__card">
				<view class="mall-header__top">
					<view>
						<view class="mall-header__label">当前可用积分</view>
						<view class="mall-header__points">{{ wallet.totalPoints }}</view>
						<view class="mall-header__expire" v-if="wallet.expiringPoints > 0">
							有 {{ wallet.expiringPoints }} 积分即将过期，记得用掉哦
						</view>
					</view>
					<view class="mall-header__actions">
						<view class="mall-header__action" @click="goToRecords">
							兑换记录
						</view>
						<view class="mall-header__icon" @click="showRule">
							<u-icon name="question-circle" size="28" color="#FFD54F"></u-icon>
						</view>
					</view>
				</view>
				<view class="mall-header__bottom">
					<view class="mall-header__earn" @click="goToTasks">
						<u-icon name="gift" size="26" color="#FFECB3"></u-icon>
						<text class="mall-header__earn-text">去做任务赚积分</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 分类导航（自定义 Tab，避免依赖额外组件） -->
		<view class="mall-tabs">
			<view class="mall-tabs__inner">
				<view
					v-for="(item, index) in categoryList"
					:key="item.value"
					class="mall-tabs__item"
					:class="{ 'mall-tabs__item--active': currentCategory === index }"
					@click="onCategoryChange(index)"
				>
					{{ item.name }}
				</view>
			</view>
		</view>

		<!-- 商品双列列表 -->
		<view class="section">
			<view class="section__title">全部好礼</view>
			<view class="product-grid">
				<view class="product-column">
					<view
						v-for="item in leftProducts"
						:key="item.id"
						class="product-card"
						@click="openExchange(item)"
					>
						<image class="product-card__image" :src="assetUrl(item.image)" mode="aspectFill"></image>
						<view class="product-card__info">
							<view class="product-card__title u-line-2">{{ item.title }}</view>
							<view class="product-card__price-row">
								<view>
									<text class="product-card__points">{{ item.pointsPrice }}积分</text>
									<text
										v-if="item.originalPrice"
										class="product-card__origin"
									>¥{{ item.originalPrice }}</text>
								</view>
								<view class="product-card__sales">已兑 {{ item.sales }}</view>
							</view>
							<view
								class="product-card__btn"
								:class="item.stock <= 0 || wallet.totalPoints < item.pointsPrice ? 'product-card__btn--disabled' : 'product-card__btn--primary'"
							>
								{{
									item.stock <= 0
										? '已抢光'
										: wallet.totalPoints < item.pointsPrice
										? '积分不足'
										: '立即兑换'
								}}
							</view>
						</view>
					</view>
				</view>
				<view class="product-column">
					<view
						v-for="item in rightProducts"
						:key="item.id"
						class="product-card"
						@click="openExchange(item)"
					>
						<image class="product-card__image" :src="assetUrl(item.image)" mode="aspectFill"></image>
						<view class="product-card__info">
							<view class="product-card__title u-line-2">{{ item.title }}</view>
							<view class="product-card__price-row">
								<view>
									<text class="product-card__points">{{ item.pointsPrice }}积分</text>
									<text
										v-if="item.originalPrice"
										class="product-card__origin"
									>¥{{ item.originalPrice }}</text>
								</view>
								<view class="product-card__sales">已兑 {{ item.sales }}</view>
							</view>
							<view
								class="product-card__btn"
								:class="item.stock <= 0 || wallet.totalPoints < item.pointsPrice ? 'product-card__btn--disabled' : 'product-card__btn--primary'"
							>
								{{
									item.stock <= 0
										? '已抢光'
										: wallet.totalPoints < item.pointsPrice
										? '积分不足'
										: '立即兑换'
								}}
							</view>
						</view>
					</view>
				</view>
			</view>
		</view>

		<!-- 兑换确认弹窗 -->
		<u-popup
			v-model="exchangeVisible"
			mode="bottom"
			border-radius="20"
			closeable
			height="60%"
		>
			<view class="exchange">
				<view class="exchange__title">确认兑换</view>
				<view v-if="currentProduct" class="exchange__body">
					<view class="exchange__product">
						<image class="exchange__image" :src="assetUrl(currentProduct.image)" mode="aspectFill"></image>
						<view class="exchange__product-info">
							<view class="exchange__name u-line-2">{{ currentProduct.title }}</view>
							<view class="exchange__price-row">
								<text class="exchange__points">{{ currentProduct.pointsPrice }}积分</text>
								<text
									v-if="currentProduct.originalPrice"
									class="exchange__origin"
								>¥{{ currentProduct.originalPrice }}</text>
							</view>
							<view class="exchange__stock">
								库存 {{ currentProduct.stock }} ，已兑 {{ currentProduct.sales }}
							</view>
						</view>
					</view>

					<view class="exchange__wallet">
						<view>当前积分：<text class="exchange__wallet-points">{{ wallet.totalPoints }}</text></view>
						<view v-if="wallet.totalPoints < currentProduct.pointsPrice" class="exchange__wallet-warn">
							积分不足，可先去做任务或下单获取积分
						</view>
					</view>

					<view class="exchange__type">
						<view class="exchange__type-label">兑换方式</view>
						<view class="exchange__type-value">
							{{ currentProduct.type === 'coupon' ? '兑换成功后自动发放到「我的卡券」' : '兑换成功后请到门店出示兑换码领取' }}
						</view>
					</view>
				</view>

				<view class="exchange__footer">
					<view class="exchange__cancel" @click="exchangeVisible = false">取消</view>
					<view
						class="exchange__confirm"
						:class="{ 'exchange__confirm--disabled': !canExchangeCurrent }"
						@click="confirmExchange"
					>
						确认兑换
					</view>
				</view>
			</view>
		</u-popup>
	</view>
</template>

<script>
	import { getProfile, getPointsProducts, exchangePointsProduct } from '@/common/api.js';
	export default {
		data() {
			return {
				wallet: {
					totalPoints: 0,
					expiringPoints: 0
				},
				categoryList: [
					{ name: '全部', value: 'all' },
					{ name: '超值神券', value: 'coupon' },
					{ name: '人气菜品', value: 'physical' }
				],
				currentCategory: 0,
				products: [],
				exchangeVisible: false,
				currentProduct: null
			}
		},
		onLoad() {
			this.syncWalletPoints();
			this.loadPointsProducts();
		},
		onShow() {
			this.syncWalletPoints();
			this.loadPointsProducts();
		},
		computed: {
			filteredProducts() {
				const current = this.categoryList[this.currentCategory];
				if (!current || current.value === 'all') {
					return this.products;
				}
				return this.products.filter(p => p.category === current.value);
			},
			leftProducts() {
				return this.filteredProducts.filter((_, index) => index % 2 === 0);
			},
			rightProducts() {
				return this.filteredProducts.filter((_, index) => index % 2 === 1);
			},
			canExchangeCurrent() {
				if (!this.currentProduct) return false;
				if (this.currentProduct.stock <= 0) return false;
				if (this.wallet.totalPoints < this.currentProduct.pointsPrice) return false;
				return true;
			}
		},
		methods: {
			/** 下拉刷新：重新拉取积分与商品列表并渲染 */
			loadData() {
				return Promise.all([this.syncWalletPoints(), this.loadPointsProducts()]);
			},
			async loadPointsProducts() {
				try {
					const list = await getPointsProducts();
					this.products = (list || []).map(p => ({
						id: String(p.id),
						type: p.type || 'physical',
						title: p.name || '',
						image: p.image || '',
						pointsPrice: Number(p.pointsPrice || 0),
						originalPrice: Number(p.originalPrice || 0),
						stock: Number(p.stock || 0),
						sales: Number(p.sales || 0),
						tags: [],
						category: p.type || 'physical'
					}));
				} catch (e) {
					this.products = [];
				}
			},
			async syncWalletPoints() {
				const ui = uni.getStorageSync('userInfo') || {};
				this.wallet.totalPoints = ui.points != null ? ui.points : 0;
				this.wallet.expiringPoints = ui.expiringPoints != null ? ui.expiringPoints : 0;
				if (!uni.getStorageSync('token')) return;
				try {
					const p = await getProfile();
					if (p && (p.points != null)) {
						this.wallet.totalPoints = p.points;
						uni.setStorageSync('userInfo', { ...ui, points: p.points });
					}
				} catch (e) {}
			},
			onCategoryChange(index) {
				this.currentCategory = index;
			},
			getProductBtnText(item) {
				if (item.stock <= 0) return '已抢光';
				if (this.wallet.totalPoints < item.pointsPrice) return '积分不足';
				return '立即兑换';
			},
			getProductBtnClass(item) {
				if (item.stock <= 0) return 'product-card__btn--disabled';
				if (this.wallet.totalPoints < item.pointsPrice) return 'product-card__btn--disabled';
				return 'product-card__btn--primary';
			},
			openExchange(item) {
				this.currentProduct = item;
				this.exchangeVisible = true;
			},
			async confirmExchange() {
				if (!this.currentProduct) return;
				if (!this.canExchangeCurrent) {
					uni.showToast({ title: '暂不可兑换', icon: 'none' });
					return;
				}
				try {
					const res = await exchangePointsProduct(this.currentProduct.id);
					this.exchangeVisible = false;
					const typeText = res.type === 'coupon' ? '优惠券已发放至「我的优惠券」' : '兑换成功，等待发货';
					uni.showToast({ title: typeText, icon: 'success', duration: 2000 });
					this.syncWalletPoints();
					this.loadPointsProducts();
				} catch (e) {
					uni.showToast({ title: (e && e.message) || '兑换失败', icon: 'none' });
				}
			},
			goToRecords() {
				uni.navigateTo({ url: '/pages/mall/exchange-records' });
			},
			showRule() {
				uni.showModal({
					title: '积分规则',
					content: '下单可获得积分，支付金额越高获得积分越多；部分活动可额外赠送积分。积分可在积分商城兑换代金券和周边礼品。',
					showCancel: false
				});
			},
			goToTasks() {
				uni.showToast({
					title: '可在会员中心查看任务',
					icon: 'none'
				});
			}
		}
	}
</script>

<style lang="scss">
	.mall-page {
		background-color: #f5f2ef;
		min-height: 100vh;
		padding-bottom: 40rpx;
	}

	.mall-header {
		position: relative;

		&__bg {
			height: 320rpx;
			background: linear-gradient(135deg, #2c2c2c 0%, #4a4a4a 100%);
		}

		&__card {
			position: absolute;
			left: 0;
			right: 0;
			top: 80rpx;
			margin: 0 30rpx;
			padding: 26rpx 26rpx 20rpx;
			border-radius: 20rpx;
			background: linear-gradient(135deg, #e8e8e8 0%, #d0d0d0 50%, #4a4a4a 100%);
			box-shadow: 0 12rpx 30rpx rgba(184, 134, 11, 0.2);
		}

		&__top {
			display: flex;
			justify-content: space-between;
			align-items: flex-start;
		}

		&__label {
			font-size: 24rpx;
			color: #6b5b4f;
			margin-bottom: 8rpx;
		}

		&__points {
			font-size: 52rpx;
			font-weight: bold;
			color: #4a4036;
		}

		&__expire {
			margin-top: 6rpx;
			font-size: 22rpx;
			color: #6b5b4f;
		}

		&__actions {
			display: flex;
			align-items: center;
		}

		&__action {
			padding: 8rpx 18rpx;
			border-radius: 999rpx;
			background: rgba(255, 255, 255, 0.9);
			font-size: 22rpx;
			color: #4a4a4a;
			margin-right: 10rpx;
		}

		&__icon {
			width: 40rpx;
			height: 40rpx;
			border-radius: 999rpx;
			background: rgba(255, 255, 255, 0.9);
			display: flex;
			align-items: center;
			justify-content: center;
		}

		&__bottom {
			margin-top: 16rpx;
			display: flex;
			justify-content: flex-start;
		}

		&__earn {
			display: inline-flex;
			align-items: center;
			padding: 8rpx 16rpx;
			border-radius: 999rpx;
			background: rgba(184, 134, 11, 0.18);
		}

		&__earn-text {
			margin-left: 6rpx;
			font-size: 22rpx;
			color: #4a4a4a;
		}
	}

	.mall-tabs {
		margin-top: 180rpx;
		background-color: #ffffff;
		border-radius: 24rpx 24rpx 0 0;
		padding: 10rpx 20rpx 0;

		&__inner {
			display: flex;
		}

		&__item {
			flex: 1;
			text-align: center;
			font-size: 26rpx;
			color: #666666;
			padding-bottom: 16rpx;
			position: relative;
		}

		&__item--active {
			color: #4a4a4a;
			font-weight: bold;
		}

		&__item--active::after {
			content: "";
			position: absolute;
			left: 25%;
			right: 25%;
			bottom: 0;
			height: 4rpx;
			border-radius: 999rpx;
			background-color: #4a4a4a;
		}
	}

	.section {
		margin: 20rpx 20rpx 0;

		&__title {
			font-size: 28rpx;
			font-weight: bold;
			margin-bottom: 12rpx;
		}
	}

	.product-grid {
		display: flex;
		align-items: flex-start;
	}

	.product-column {
		flex: 1;
	}

	.product-card {
		margin-right: 8rpx;
		margin-bottom: 16rpx;
		border-radius: 16rpx;
		background-color: #ffffff;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.04);
		overflow: hidden;

		&__image {
			width: 100%;
			height: 220rpx;
		}

		&__info {
			padding: 12rpx 12rpx 14rpx;
		}

		&__title {
			font-size: 24rpx;
			margin-bottom: 8rpx;
		}

		&__price-row {
			display: flex;
			justify-content: space-between;
			align-items: baseline;
			margin-bottom: 8rpx;
		}

		&__points {
			font-size: 24rpx;
			font-weight: bold;
			color: #4a4a4a;
			margin-right: 6rpx;
		}

		&__origin {
			font-size: 20rpx;
			color: #999999;
			text-decoration: line-through;
		}

		&__sales {
			font-size: 20rpx;
			color: #b0b0b0;
		}

		&__btn {
			margin-top: 6rpx;
			height: 54rpx;
			border-radius: 999rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 24rpx;
		}

		&__btn--primary {
			background-color: #4a4a4a;
			color: #ffffff;
		}

		&__btn--disabled {
			background-color: #f5f5f5;
			color: #b0b0b0;
		}
	}

	.exchange {
		padding: 24rpx 30rpx 40rpx;

		&__title {
			font-size: 30rpx;
			font-weight: bold;
			margin-bottom: 20rpx;
		}

		&__body {
			flex: 1;
		}

		&__product {
			display: flex;
		}

		&__image {
			width: 180rpx;
			height: 180rpx;
			border-radius: 16rpx;
			margin-right: 18rpx;
		}

		&__product-info {
			flex: 1;
		}

		&__name {
			font-size: 26rpx;
			font-weight: bold;
			margin-bottom: 8rpx;
		}

		&__price-row {
			display: flex;
			align-items: baseline;
			margin-bottom: 6rpx;
		}

		&__points {
			font-size: 26rpx;
			font-weight: bold;
			color: #4a4a4a;
			margin-right: 6rpx;
		}

		&__origin {
			font-size: 22rpx;
			color: #999999;
			text-decoration: line-through;
		}

		&__stock {
			font-size: 22rpx;
			color: #999999;
		}

		&__wallet {
			margin-top: 20rpx;
			font-size: 24rpx;
		}

		&__wallet-points {
			color: #4a4a4a;
			font-weight: bold;
		}

		&__wallet-warn {
			margin-top: 6rpx;
			font-size: 22rpx;
			color: #f56c6c;
		}

		&__type {
			margin-top: 20rpx;
			font-size: 24rpx;
		}

		&__type-label {
			margin-bottom: 6rpx;
		}

		&__type-value {
			color: #666666;
			font-size: 22rpx;
		}

		&__footer {
			margin-top: 30rpx;
			display: flex;
		}

		&__cancel {
			flex: 1;
			height: 72rpx;
			border-radius: 999rpx;
			border: 1rpx solid #e0e0e0;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 26rpx;
			color: #666666;
			margin-right: 16rpx;
		}

		&__confirm {
			flex: 1;
			height: 72rpx;
			border-radius: 999rpx;
			display: flex;
			align-items: center;
			justify-content: center;
			font-size: 26rpx;
			color: #ffffff;
			background-color: #4a4a4a;
		}

		&__confirm--disabled {
			background-color: #f5f5f5;
			color: #b0b0b0;
		}
	}
</style>

