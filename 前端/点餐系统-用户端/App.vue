<script>
	export default {
		onLaunch: function() {
			console.log('App Launch')
		},
		onShow: function() {
			console.log('App Show')
			// 从后台恢复或重新编译后：让当前页面刷新数据，避免首页一直不更新
			try {
				const pages = uni.getCurrentPages()
				const cur = pages[pages.length - 1]
				if (cur && cur.$vm && typeof cur.$vm.loadData === 'function') {
					cur.$vm.loadData()
				}
			} catch (e) {}
		},
		onHide: function() {
			console.log('App Hide')
		},
		onUnload() {
			uni.removeStorageSync('subCurrent');
		}
	}
</script>

<style lang="scss">
	/* 每个页面公共 css；统一偏暖背景 */
	@import "uview-ui/index.scss";

	page {
		background-color: #f5f2ef !important;
	}
</style>