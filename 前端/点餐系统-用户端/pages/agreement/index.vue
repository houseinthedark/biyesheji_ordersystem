<template>
	<view class="agreement-container">
		<view class="agreement-header">
			<view class="header-back" @click="goBack">
				<u-icon name="arrow-left" size="28" color="#333"></u-icon>
			</view>
			<view class="header-title">协议与说明</view>
			<view class="header-placeholder"></view>
		</view>
		<view class="agreement-body">
			<template v-if="sections.length">
				<view class="section" v-for="(sec, i) in sections" :key="i">
					<view class="section-title">{{ sec.title }}</view>
					<view class="section-text" v-for="(p, j) in sec.paragraphs" :key="j">{{ p }}</view>
				</view>
			</template>
			<template v-else>
				<view class="section">
					<view class="section-title">七云菜馆用户协议</view>
					<view class="section-text">欢迎使用七云菜馆智能点餐服务。使用本服务即表示您同意遵守以下条款。请您务必审慎阅读、充分理解各条款内容。</view>
					<view class="section-subtitle">一、服务说明</view>
					<view class="section-text">本服务由七云菜馆提供，包括但不限于在线点餐、订单查询、会员权益、优惠活动等相关功能。</view>
					<view class="section-subtitle">二、用户行为规范</view>
					<view class="section-text">您在使用本服务时，应遵守法律法规，不得利用本服务从事违法违规活动，不得恶意下单、虚假评价或干扰平台正常运营。</view>
					<view class="section-subtitle">三、隐私保护</view>
					<view class="section-text">我们重视您的隐私，会按照《七云菜馆隐私政策》收集、使用、存储您的个人信息，并采取合理措施保护您的信息安全。</view>
				</view>
				<view class="section">
					<view class="section-title">七云菜馆隐私政策</view>
					<view class="section-text">我们承诺保护您的个人隐私。本政策适用于您使用七云菜馆小程序及相关服务时我们收集、使用、存储、共享、保护您的个人信息的行为。</view>
					<view class="section-subtitle">信息收集</view>
					<view class="section-text">我们可能收集您的手机号、昵称、头像、收货地址、订单信息等，用于为您提供点餐、配送、会员及优惠服务。</view>
					<view class="section-subtitle">信息使用</view>
					<view class="section-text">我们仅会将收集的信息用于提供服务、改进体验、发送订单与活动通知等与您使用相关的用途，未经您同意不会向第三方出售您的个人信息。</view>
				</view>
			</template>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return { sections: [] }
		},
		onLoad() {
			this.loadAgreements();
		},
		methods: {
			goBack() { uni.navigateBack(); },
			async loadAgreements() {
				try {
					const getAgreements = (await import('@/common/api.js')).getAgreements;
					const list = await getAgreements();
					if (list && list.length) {
						this.sections = list.map(a => ({
							title: a.title || a.key || '协议',
							paragraphs: (a.content || '').split(/\n\n+/).filter(Boolean)
						}));
					}
				} catch (e) {}
			}
		}
	}
</script>

<style lang="scss" scoped>
	.agreement-container {
		background: #f5f5f5;
		min-height: 100vh;
		box-sizing: border-box;
	}
	.agreement-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 20rpx 30rpx;
		background: #fff;
		border-bottom: 1rpx solid #f0f0f0;
	}
	.agreement-header .header-back,
	.agreement-header .header-placeholder {
		width: 60rpx;
	}
	.agreement-header .header-title {
		flex: 1;
		text-align: center;
		font-size: 32rpx;
		font-weight: bold;
		color: #333;
	}
	.agreement-body {
		padding: 30rpx;
		padding-bottom: 60rpx;
	}
	.section {
		background: #fff;
		border-radius: 16rpx;
		padding: 30rpx;
		margin-bottom: 24rpx;
	}
	.section-title {
		font-size: 32rpx;
		font-weight: bold;
		color: #333;
		margin-bottom: 20rpx;
	}
	.section-subtitle {
		font-size: 28rpx;
		color: #333;
		margin: 24rpx 0 12rpx;
	}
	.section-text {
		font-size: 26rpx;
		color: #666;
		line-height: 1.8;
	}
</style>
