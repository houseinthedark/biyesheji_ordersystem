<template>
	<view class="u-wrap">
		<!-- header start -->
		<view class="header">
			<view v-if="subCurrent">
				<view class="header__title">北京市朝阳区万豪公馆7号楼1单元1201</view>
				<view class="header__info">
					<text class="header__name">Kaiyuan_Q</text>
					<text>188****8888</text>
				</view>
			</view>
			<view v-else>
				<view class="header__title">北京市朝阳区万达广场4楼</view>
				<view class="header__info">距离您1.2km</view>
			</view>
			<view>
				<u-subsection :list="subList" :current="subCurrent" active-color="#EE2F37" mode="subsection" height="50"
					:bold="false" @change="subChange"></u-subsection>
			</view>
		</view>
		<!-- header end -->

		<!-- menu start -->
		<view class="u-menu-wrap">
			<scroll-view scroll-y scroll-with-animation class="u-tab-view menu-scroll-view" :scroll-top="scrollTop"
				:show-scrollbar="false" enhanced>
				<view v-for="(item,index) in tabbar" :key="index" class="u-tab-item"
					:class="[current==index ? 'u-tab-item-active' : '']" :data-current="index"
					@tap.stop="swichMenu(index)">
					<u-image :src="assetUrl(item.image)" width="60" height="60" class="menuimg"></u-image>
					<text class="tabMenu-name">{{item.name}}</text>
				</view>
				<u-gap height="300" bg-color="#FFFFFF"></u-gap>
			</scroll-view>
			<scroll-view scroll-y class="right-box" :show-scrollbar="false" enhanced>
				<view class="right-box__swiper">
					<u-swiper :list="bannerList" :height="180"></u-swiper>
				</view>
				<view class="page-view">
					<view class="item-title">
						<text>{{ currentTabName }}</text>
					</view>
					<view class="class-item">
						<view class="class-item-box" v-for="(item1, index1) in currentFoods" :key="item1.productKey">
							<image class="item-menu-image" :src="assetUrl(item1.icon)" mode="aspectFill"></image>
							<view class="item-menu-name">
								<text class="item-menu-name__name">{{item1.name}}</text>
								<view class="item-menu-name__desc u-line-2">
									{{item1.desc}}
								</view>
								<view class="item-menu-price">
									<view class="item-menu-price__color">
										<text class="item-menu-price__text">￥</text>
										{{item1.price}}
									</view>
									<view>
										<u-number-box :key="'menu-nb-' + item1.productKey" :min="0" :max="100" disabled-input
											:value="item1.value" :long-press="false" color="#fff"
											@plus="onMenuPlus(item1.productKey)" @minus="onMenuMinus(item1.productKey)"></u-number-box>
									</view>
								</view>
							</view>
						</view>
					</view>
				</view>
				<u-gap height="200" bg-color="#FAFAFA"></u-gap>
			</scroll-view>
		</view>
		<!-- menu end -->

		<!-- bottom start-->
		<view class="u-bottom">
			<view class="u-bottom__wrap" @click="MenuPopup">
				<view class="u-bottom__bags">
					<u-badge :count="menuNum" type="error" :offset="[-5,-10]"></u-badge>
					<u-image :src="assetUrl('/static/menu/bags.png')" :width="50" :height="50"></u-image>
				</view>
				<view class="u-bottom__price">
					<text>￥</text>
					{{(Math.abs(menuPrice) === 0 ? '0.00' : menuPrice.toFixed(2))}}
				</view>
				<view class="u-bottom__nums">共 {{menuNum}} 件商品</view>
			</view>
			<view class="u-bottom__place" @click="settlement">
				去结算
			</view>
		</view>
		<!-- bottom start -->

		<!-- popup start -->
		<u-popup v-model="PopupShow" mode="bottom" height="70%" border-radius="14">
			<view class="popup-wrap">
				<!-- clearshoppingCar -->
				<view class="emptyShop" @click="clickEmptyShop">
					<u-icon name="trash" class="emptyShop__icon"></u-icon>清空购物车
				</view>
				<u-gap height="80"></u-gap>
				<!-- menulist -->
				<view class="menulist" v-for="(item, index) in visibleSelectMenu" :key="item.productKey">
					<image class="item-menu-images" :src="assetUrl(item.icon)" mode="aspectFill"></image>
					<view class="item-menu-name">
						<text class="item-menu-name__name">{{item.name}}</text>
						<view class="item-menu-name__desc">
							{{item.desc}}
						</view>
						<view class="item-menu-price">
							<view class="item-menu-price__color">
								<text class="item-menu-price__text">￥</text>
								{{item.price}}
							</view>
							<view>
								<view class="popup-stepper">
									<view class="popup-stepper__btn popup-stepper__btn--minus"
										:class="{ 'popup-stepper__btn--disabled': getProductCount(item.productKey) <= 0 }"
										@click="onMenuMinus(item.productKey)">-</view>
									<text class="popup-stepper__count">{{ getProductCount(item.productKey) }}</text>
									<view class="popup-stepper__btn popup-stepper__btn--plus"
										@click="onMenuPlus(item.productKey)">+</view>
								</view>
							</view>
						</view>
					</view>
				</view>
			</view>
		</u-popup>
		<!-- popup end -->
	</view>
</template>

<script>
	import { getCategories, getProducts, getBanners } from '@/common/api.js';
	export default {
		data() {
			return {
				PopupShow: false,
				tabbar: [],
				scrollTop: 0,
				current: 0,
				menuHeight: 0,
				menuItemHeight: 0,
				menuNum: 0,
				menuPrice: 0,
				SelectMenu: [],
				subList: [{ name: '堂食' }, { name: '外卖' }],
				subCurrent: 0,
				bannerList: [],
				loading: true,
				hasLoaded: false,
				currentFoods: [],
				cartDebug: true
			}
		},
		onUnload() {
			this.clickEmptyShop();
		},
		onShow() {
			this.subCurrent = uni.getStorageSync('subCurrent') || 0;
			// 页面每次展示时刷新菜单，确保管理端上下架后用户端可见
			if (this.hasLoaded) this.loadMenuData();
		},
		async onLoad() {
			await this.loadMenuData();
			this.hasLoaded = true;
		},
		computed: {
			currentTabName() {
				const tab = this.tabbar[this.current];
				return tab ? tab.name : '';
			},
			visibleSelectMenu() {
				return this.SelectMenu;
			}
		},
		methods: {
			/** 下拉刷新：重新拉取分类、商品、轮播并渲染 */
			loadData() {
				return this.loadMenuData();
			},
			async loadMenuData() {
				this.loading = true;
				this.bannerList = [this.assetUrl('/static/menu/banner-1.jpg')];
				try {
					const [catRes, prodRes, bannerRes] = await Promise.allSettled([
						getCategories(),
						getProducts(),
						getBanners()
					]);
					const categories = catRes.status === 'fulfilled' ? (catRes.value || []) : [];
					const products = prodRes.status === 'fulfilled' ? (prodRes.value || []) : [];
					const banners = bannerRes.status === 'fulfilled' ? (bannerRes.value || []) : [];

					// 分类或商品任一失败时给出明确提示
					if (!categories.length || !products.length) {
						uni.showToast({ title: '菜单数据为空或接口异常', icon: 'none' });
					}

					const prodList = products.map((p, idx) => {
						const normalizedId = p.id != null ? p.id : p.productId;
						return {
						id: normalizedId,
						productId: normalizedId,
						productKey: normalizedId != null
							? `pid-${normalizedId}-${idx}`
							: `tmp-${idx}-${p.name || 'product'}`,
						name: p.name,
						desc: p.description || '',
						icon: this.assetUrl(p.image || ''),
						price: (p.currentPrice != null ? p.currentPrice : p.originalPrice) || 0,
						value: 0,
						categoryId: p.categoryId
					}});

					// 使用非响应式缓存存储完整商品映射，避免 setData 一次性传输过大
					const productsByCategory = {};
					for (const p of prodList) {
						const categoryId = p.categoryId;
						if (!productsByCategory[categoryId]) productsByCategory[categoryId] = [];
						const { categoryId: _ignore, ...rest } = p;
						productsByCategory[categoryId].push(rest);
					}
					this._productsByCategory = productsByCategory;

					this.tabbar = categories.map(c => ({
						id: c.id,
						name: c.name,
						image: this.assetUrl(c.icon || c.image || '')
					}));
					if (this.current >= this.tabbar.length) this.current = 0;
					this.applyCurrentFoods();

					// banner 单独容错，不阻断菜单加载
					if (banners.length) {
						const mapped = banners.map(b => this.assetUrl(b.image || b)).filter(Boolean);
						if (mapped.length) this.bannerList = mapped;
					}
				} catch (e) {
					uni.showToast({ title: '加载菜单失败', icon: 'none' });
				} finally {
					this.loading = false;
				}
			},
			applyCurrentFoods() {
				const tab = this.tabbar[this.current];
				const categoryId = tab ? tab.id : null;
				const source = (this._productsByCategory && categoryId != null)
					? (this._productsByCategory[categoryId] || [])
					: [];
				this.currentFoods = source;
			},
			subChange(param) {
				this.subCurrent = param;
				uni.setStorageSync('subCurrent', param);
			},
			getCartSnapshot() {
				const categoryMap = this._productsByCategory || {};
				const rows = [];
				Object.keys(categoryMap).forEach((key) => {
					const list = categoryMap[key] || [];
					list.forEach((product) => {
						rows.push({
							productKey: product.productKey,
							id: product.id,
							name: product.name,
							value: Number(product.value || 0),
							categoryId: product.categoryId
						});
					});
				});
				return rows;
			},
			logCartDebug(action, payload = {}) {
				if (!this.cartDebug) return;
				const logPayload = {
					menuNum: this.menuNum,
					menuPrice: this.menuPrice,
					selectMenuKeys: this.SelectMenu.map(item => item.productKey),
					...payload
				};
				console.log(`[menu-cart-debug] ${action} ${JSON.stringify(logPayload)}`);
			},
			onMenuPlus(productKey) {
				const beforeCount = this.getProductCount(productKey);
				const beforeSnapshot = this.getCartSnapshot();
				const current = this.getProductCount(productKey);
				this.updateProductCount(productKey, current + 1);
				this.syncCartState();
				this.logCartDebug('plus', {
					productKey,
					beforeCount,
					afterCount: this.getProductCount(productKey),
					beforeSnapshot,
					afterSnapshot: this.getCartSnapshot()
				});
			},
			onMenuMinus(productKey) {
				const current = this.getProductCount(productKey);
				if (current <= 0) return;
				const beforeCount = current;
				const beforeSnapshot = this.getCartSnapshot();
				this.updateProductCount(productKey, current - 1);
				this.syncCartState();
				this.logCartDebug('minus', {
					productKey,
					beforeCount,
					afterCount: this.getProductCount(productKey),
					beforeSnapshot,
					afterSnapshot: this.getCartSnapshot()
				});
			},
			getProductCount(productKey) {
				const categoryMap = this._productsByCategory || {};
				for (const key of Object.keys(categoryMap)) {
					const list = categoryMap[key] || [];
					const found = list.find(product => product.productKey === productKey);
					if (found) return Number(found.value) || 0;
				}
				return 0;
			},
			updateProductCount(productKey, nextValue) {
				const safeValue = Math.max(0, Number(nextValue) || 0);
				const categoryMap = this._productsByCategory || {};
				Object.keys(categoryMap).forEach((key) => {
					const list = categoryMap[key] || [];
					list.forEach((product) => {
						if (product.productKey === productKey) {
							product.value = safeValue;
						}
					});
				});
			},
			syncCartState() {
				const nextSelectMenu = [];
				const categoryMap = this._productsByCategory || {};
				Object.keys(categoryMap).forEach((key) => {
					const list = categoryMap[key] || [];
					list.forEach((product) => {
						if (Number(product.value) > 0) {
							nextSelectMenu.push(product);
						}
					});
				});
				this.SelectMenu = nextSelectMenu;

				this.menuNum = this.SelectMenu.reduce((sum, item) => sum + Number(item.value || 0), 0);
				this.menuPrice = this.SelectMenu.reduce(
					(sum, item) => sum + Number(item.value || 0) * Number(item.price || 0),
					0
				);
				if (this.PopupShow && this.SelectMenu.length === 0) {
					this.PopupShow = false;
				}
			},
			// goSettle
			settlement() {
				if (this.menuNum != 0 && this.menuPrice != 0) {
					// init
					this.SelectMenu = this.SelectMenu.filter(item => item.value !== 0);
					let key = {
						order: this.SelectMenu,
						menuPrice: this.menuPrice,
						menuNum: this.menuNum
					}
					uni.setStorage({
						key: 'dishData',
						data: key,
						success: () => {
							uni.navigateTo({
								url: "/subPack/index/indexSettlement?subCurrent=" + this.subCurrent
							})
						}
					});
				}
			},
			// clearshoppingCar
			clickEmptyShop() {
				const categoryMap = this._productsByCategory || {};
				Object.keys(categoryMap).forEach((key) => {
					const list = categoryMap[key] || [];
					list.forEach((food) => {
						food.value = 0;
					});
				});
				this.SelectMenu = [];
				this.PopupShow = false;
				this.menuNum = 0;
				this.menuPrice = 0;
			},
			// popup
			MenuPopup() {
				this.syncCartState();
				if (this.menuNum != 0 && this.menuPrice != 0) {
					this.PopupShow = true;
				}
			},
			// clickLstMenuTabs
			async swichMenu(index) {
				if (index == this.current) return;
				this.current = index;
				this.applyCurrentFoods();
				if (this.menuHeight == 0 || this.menuItemHeight == 0) {
					await this.getElRect('menu-scroll-view', 'menuHeight');
					await this.getElRect('u-tab-item', 'menuItemHeight');
				}
				this.scrollTop = index * this.menuItemHeight + this.menuItemHeight / 2 - this.menuHeight / 2;
			},
			getElRect(elClass, dataVal) {
				return new Promise((resolve) => {
					const query = uni.createSelectorQuery().in(this);
					query.select('.' + elClass).fields({
						size: true
					}, res => {
						if (!res) {
							setTimeout(() => {
								this.getElRect(elClass, dataVal).then(resolve);
							}, 10);
							return;
						}
						this[dataVal] = res.height;
						resolve(res);
					}).exec();
				})
			}
		}
	}
</script>

<style lang="scss" scoped>
	.u-wrap {
		height: calc(100vh);
		/* #ifdef H5 */
		height: calc(100vh - var(--window-top));
		/* #endif */
		display: flex;
		flex-direction: column;
	}

	.header {
		display: flex;
		justify-content: space-between;
		padding: 30rpx;

		&__title {
			font-weight: bold;
		}

		&__info {
			font-size: 24rpx;
			color: $u-type-info;
			margin-top: 15rpx;
		}

		&__name {
			margin-right: 15rpx;
		}
	}

	.menuimg {
		margin-bottom: 10rpx;
	}

	.logo {
		margin: -80rpx 0 15rpx 50rpx;

		image {
			width: 120rpx;
			height: 120rpx;
			border-radius: 50%;
			border: 20rpx solid #fff;
		}
	}

	.u-menu-wrap {
		flex: 1;
		display: flex;
		overflow: hidden;
	}

	.u-tab-view {
		width: 200rpx;
		height: 100%;
		background-color: #FFFFFF;
	}

	.tabMenu-name {
		text-align: center;
		padding: 0 10rpx;
	}

	.u-tab-item {
		height: 160rpx;
		background: #FFFFFF;
		box-sizing: border-box;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		font-size: 22rpx;
		font-weight: 600;
		color: #8D9699;
		font-weight: 400;
		line-height: 1;
	}

	.u-tab-item-active {
		position: relative;
		color: #EE2F37;
		font-size: 22rpx;
		font-weight: 600;
		background: #FAFAFA;
	}

	.u-tab-item-active::before {
		content: "";
		position: absolute;
		border-left: 2px solid #EE2F37;
		height: 160rpx;
		left: 0;
		top: 0;
	}

	.u-tab-view {
		height: 100%;
	}

	.right-box {
		background-color: #FAFAFA;

		&__swiper {
			margin: 0 30rpx;
		}
	}

	.item-title {
		font-size: 22rpx;
		color: $u-main-color;
		font-weight: bold;
		padding: 16rpx 16rpx 0 16rpx;
	}

	.page-view {
		padding: 16rpx;
	}

	.class-item {
		margin-bottom: 30rpx;
		padding: 16rpx;
		border-radius: 8rpx;
	}

	.class-item-box {
		display: flex;
		background-color: white;
		padding: 20rpx;
		margin-bottom: 20rpx;
		box-shadow: 2px 0px 8px 0px rgba(244, 244, 245, 0.75);
		border-radius: 14rpx;
	}

	.item-menu-name {
		display: flex;
		flex-direction: column;
		margin-left: 20rpx;
		width: 100%;

		&__name {
			font-weight: bold;
			font-size: 30rpx;
		}

		&__desc {
			margin: 20rpx 0;
			font-size: 20rpx;
			color: $u-type-info;
		}
	}

	.item-menu-price {
		display: flex;
		justify-content: space-between;

		&__color {
			font-weight: bold;
			font-size: 36rpx;
			color: #EE2F37;
		}

		&__text {
			font-size: 22rpx;
		}
	}

	.item-menu-image {
		width: 50%;
		height: 160rpx;
		border-radius: 20rpx;
	}

	.item-menu-images {
		width: 30%;
		height: 130rpx;
		border-radius: 20rpx;
	}

	.u-bottom {
		position: fixed;
		z-index: 7777;
		/* #ifdef MP-WEIXIN */
		bottom: 30rpx;
		/* #endif */
		/* #ifdef H5 */
		bottom: 130rpx;
		/* #endif */
		width: 92%;
		left: 0;
		right: 0;
		margin: 0 auto;
		display: flex;
		box-shadow: 2px 0px 8px 0px rgba(200, 201, 204, 0.75);
		border-radius: 14rpx;
		background-color: white;

		&__bags {
			position: relative;
			// display: flex;
			// flex-direction: column;
			// justify-content: space-around;
			// border: 1px solid #f00;
		}

		&__price {
			font-weight: bold;
			font-size: 40rpx;
			margin-left: 20rpx;

			text {
				font-size: 24rpx;
			}
		}

		&__nums {
			border-left: 1px solid #303133;
			font-size: 24rpx;
			margin-left: 20rpx;
			padding-left: 20rpx;
			font-weight: bold;
		}

		&__wrap,
		&__place {
			display: flex;
			color: #303133;
		}

		&__wrap {
			width: 70%;
			padding: 20rpx 0 20rpx 30rpx;
			align-items: center;
		}

		&__place {
			background-color: #EE2F37;
			width: 30%;
			text-align: center;
			flex-direction: column;
			justify-content: center;
			font-size: 32rpx;
			font-weight: bold;
			color: white;
			border-top-right-radius: 14rpx;
			border-bottom-right-radius: 14rpx;
		}
	}

	.popup-wrap {
		margin: 20rpx 30rpx 0 30rpx;
		padding-bottom: 30rpx;
	}

	.emptyShop {
		position: fixed;
		top: 0;
		left: 0;
		width: 100%;
		background-color: #fff;
		color: $u-type-info;
		font-size: 24rpx;
		border-bottom: 1px solid #f3f4f6;
		z-index: 2;
		padding: 20rpx;
		display: flex;
		justify-content: flex-end;

		&__icon {
			margin-right: 20rpx;
		}
	}

	.menulist {
		display: flex;
		margin-bottom: 30rpx;
	}

	.popup-stepper {
		display: flex;
		align-items: center;
	}

	.popup-stepper__btn {
		width: 40rpx;
		height: 40rpx;
		line-height: 40rpx;
		text-align: center;
		border-radius: 50%;
		font-size: 30rpx;
		font-weight: bold;
	}

	.popup-stepper__btn--minus {
		color: #fff;
		background: #ee2f37;
	}

	.popup-stepper__btn--minus.popup-stepper__btn--disabled {
		background: #f4f4f5;
		color: #d3d4d6;
	}

	.popup-stepper__btn--plus {
		color: #fff;
		background: #ee2f37;
	}

	.popup-stepper__count {
		min-width: 34rpx;
		text-align: center;
		margin: 0 12rpx;
		color: #303133;
		font-size: 28rpx;
	}
</style>