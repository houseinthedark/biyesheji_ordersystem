<template>
	<view class="page">
		<view class="card">
			<view class="title">基础信息</view>
			<view class="row"><text class="k">后端地址</text><text class="v">{{ baseUrl }}</text></view>
			<view class="row"><text class="k">资源地址</text><text class="v">{{ assetBaseUrl }}</text></view>
			<view class="row"><text class="k">登录状态</text><text class="v">{{ isLoggedIn ? '已登录' : '未登录' }}</text></view>
		</view>

		<view class="actions">
			<u-button type="primary" shape="circle" :loading="running" @click="runChecks">一键检测</u-button>
			<u-button shape="circle" @click="clearResults">清空结果</u-button>
		</view>

		<view class="card">
			<view class="title">检测结果</view>
			<view v-if="results.length === 0" class="empty">暂无结果，点击「一键检测」开始。</view>
			<view v-for="item in results" :key="item.key" class="result-item">
				<view class="result-header">
					<text class="name">{{ item.name }}</text>
					<text :class="item.ok ? 'ok' : 'bad'">{{ item.ok ? '通过' : '失败' }}</text>
				</view>
				<view class="meta">耗时：{{ item.cost }}ms</view>
				<view class="meta" v-if="item.message">{{ item.message }}</view>
			</view>
		</view>
	</view>
</template>

<script>
import config from '@/common/config.js';
import {
	getBanners,
	getCategories,
	getProducts,
	getStore,
	getProfile,
	getMyOrders,
	getWalletBalance
} from '@/common/api.js';

export default {
	data() {
		return {
			baseUrl: config.BASE_URL || '',
			assetBaseUrl: config.ASSET_BASE_URL || '',
			isLoggedIn: false,
			running: false,
			results: []
		};
	},
	onShow() {
		this.isLoggedIn = !!uni.getStorageSync('token');
	},
	methods: {
		clearResults() {
			this.results = [];
		},
		async runChecks() {
			if (this.running) return;
			this.running = true;
			this.results = [];
			this.isLoggedIn = !!uni.getStorageSync('token');

			const checks = [
				{ key: 'banners', name: 'GET /api/user/banners', fn: () => getBanners() },
				{ key: 'store', name: 'GET /api/user/store', fn: () => getStore() },
				{ key: 'categories', name: 'GET /api/user/categories', fn: () => getCategories() },
				{ key: 'products', name: 'GET /api/user/products', fn: () => getProducts() }
			];

			if (this.isLoggedIn) {
				checks.push(
					{ key: 'profile', name: 'GET /api/user/auth/profile', fn: () => getProfile() },
					{ key: 'orders', name: 'GET /api/user/orders', fn: () => getMyOrders({ page: 1, pageSize: 5 }) },
					{ key: 'wallet', name: 'GET /api/user/wallet/balance', fn: () => getWalletBalance() }
				);
			}

			for (const c of checks) {
				const start = Date.now();
				try {
					const data = await c.fn();
					const cost = Date.now() - start;
					this.results.push({
						key: c.key,
						name: c.name,
						ok: true,
						cost,
						message: this.getSummary(data)
					});
				} catch (e) {
					const cost = Date.now() - start;
					this.results.push({
						key: c.key,
						name: c.name,
						ok: false,
						cost,
						message: (e && e.message) ? e.message : '请求失败'
					});
				}
			}

			this.running = false;
		},
		getSummary(data) {
			if (Array.isArray(data)) return `返回数组，长度 ${data.length}`;
			if (data && typeof data === 'object') {
				if (Array.isArray(data.list)) return `返回分页 list，长度 ${data.list.length}`;
				return `返回对象，字段 ${Object.keys(data).length} 个`;
			}
			return `返回类型：${typeof data}`;
		}
	}
};
</script>

<style lang="scss" scoped>
.page { padding: 24rpx; background: #f5f7fa; min-height: 100vh; }
.card { background: #fff; border-radius: 16rpx; padding: 24rpx; margin-bottom: 20rpx; }
.title { font-size: 30rpx; font-weight: 600; margin-bottom: 16rpx; color: #333; }
.row { display: flex; justify-content: space-between; margin-bottom: 12rpx; }
.k { color: #666; font-size: 24rpx; }
.v { color: #333; font-size: 24rpx; max-width: 65%; text-align: right; word-break: break-all; }
.actions { display: flex; gap: 16rpx; margin-bottom: 20rpx; }
.empty { color: #999; font-size: 24rpx; }
.result-item { border: 1rpx solid #f0f0f0; border-radius: 12rpx; padding: 16rpx; margin-bottom: 12rpx; }
.result-header { display: flex; justify-content: space-between; margin-bottom: 8rpx; }
.name { color: #333; font-size: 26rpx; font-weight: 500; }
.ok { color: #19be6b; font-size: 24rpx; }
.bad { color: #fa3534; font-size: 24rpx; }
.meta { color: #666; font-size: 22rpx; margin-top: 4rpx; word-break: break-all; }
</style>
