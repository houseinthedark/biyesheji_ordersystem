import App from './App'
import config from './common/config.js'

// #ifndef VUE3
import Vue from 'vue'

import uView from "uview-ui";
Vue.use(uView);

Vue.mixin({
	async onPullDownRefresh() {
		const stopRefresh = () => {
			setTimeout(() => {
				uni.stopPullDownRefresh()
			}, 150)
		}
		const isPromise = (v) => !!v && typeof v.then === 'function'
		const callIfFn = (name) => {
			if (name === 'onPullDownRefresh') return null
			const fn = this && this[name]
			if (typeof fn !== 'function') return null
			try {
				return fn.call(this)
			} catch (e) {
				console.warn('[pullDownRefresh] method error:', name, e)
				return null
			}
		}

		const candidates = [
			'refreshData',
			'loadData',
			'loadList',
			'getList',
			'fetchList',
			'fetchData',
			'getData',
			'queryData',
			'queryList',
			'loadOrders',
			'loadBalance',
			'loadPackages',
			'loadLogs',
			'loadMemberInfo',
			'loadTopUpPackages',
			'loadTasks',
			'loadPrivileges',
			'initData',
			'loadMenuData',
			'loadAddressList',
			'loadCampaigns',
			'loadCheckinConfig',
			'syncUserPoints',
			'loadBanners',
			'loadRecordList',
			'loadProducts',
			'loadWalletInfo'
		]

		try {
			const pending = []
			let triggered = false
			for (let i = 0; i < candidates.length; i++) {
				const result = callIfFn(candidates[i])
				if (result !== null) {
					triggered = true
					if (isPromise(result)) pending.push(result)
				}
			}

			// 兜底：有些页面把请求放在 onShow 里
			if (!triggered) {
				const result = callIfFn('onShow')
				if (isPromise(result)) pending.push(result)
			}

			// 真正等待数据拉取完成，再结束刷新动画
			if (pending.length > 0) {
				await Promise.allSettled(pending)
			}
		} finally {
			stopRefresh()
		}
	},
	methods: {
		assetUrl(path) {
			return config.getAssetUrl ? config.getAssetUrl(path) : (path || '')
		}
	}
});

import './uni.promisify.adaptor'
Vue.config.productionTip = false
App.mpType = 'app'
const app = new Vue({
	...App
})

app.$mount()
// #endif

// #ifdef VUE3
import {
	createSSRApp
} from 'vue'
export function createApp() {
	const app = createSSRApp(App)
	return {
		app
	}
}
// #endif