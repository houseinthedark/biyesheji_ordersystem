import App from './App'
import config from './common/config.js'

// #ifndef VUE3
import Vue from 'vue'

import uView from "uview-ui";
Vue.use(uView);

Vue.mixin({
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