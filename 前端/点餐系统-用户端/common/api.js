/**
 * 用户端统一 API 封装，对接后端 /api/user 接口
 * 后端统一返回格式: { code: 200, message, data }
 */
import config from './config.js';

const BASE_URL = config.BASE_URL || '';

function getToken() {
	return uni.getStorageSync('token') || '';
}

/** token 过期时清除登录状态，使全局表现为未登录 */
function clearLoginState() {
	uni.removeStorageSync('token');
	uni.removeStorageSync('isLoggedIn');
	uni.removeStorageSync('userInfo');
}

function request(options) {
	const token = getToken();
	const header = { ...(options.header || {}) };
	if (token && (options.auth !== false)) {
		header['Authorization'] = 'Bearer ' + token;
	}
	if (!header['Content-Type'] && (options.method === 'POST' || options.method === 'PUT')) {
		header['Content-Type'] = 'application/json';
	}
	return new Promise((resolve, reject) => {
		uni.request({
			url: (BASE_URL + (options.url.startsWith('/') ? options.url : '/' + options.url)).trim(),
			method: options.method || 'GET',
			header,
			data: options.data,
			success: (res) => {
				if (res.statusCode === 401) {
					clearLoginState();
					uni.showToast({ title: '登录已过期，请重新登录', icon: 'none' });
					reject(new Error('登录已过期'));
					return;
				}
				const body = res.data || {};
				if (res.statusCode >= 200 && res.statusCode < 300) {
					if (body.code === 200 || body.code === 0) {
						resolve(body.data);
					} else {
						reject(new Error(body.message || '请求失败'));
					}
				} else {
					reject(new Error(body.message || '网络错误'));
				}
			},
			fail: (err) => reject(err || new Error('网络错误'))
		});
	});
}

// ========== 认证 ==========
export function login(phone, code) {
	return request({ url: '/api/user/auth/login', method: 'POST', data: { phone, code }, auth: false });
}
export function sendLoginCode(phone) {
	return request({ url: '/api/user/auth/send-code', method: 'POST', data: { phone }, auth: false });
}
export function getProfile() {
	return request({ url: '/api/user/auth/profile', method: 'GET' });
}
export function updateProfile(data) {
	return request({ url: '/api/user/auth/profile', method: 'PUT', data });
}

// ========== 公开（无需登录） ==========
export function getBanners(position) {
	return request({ url: '/api/user/banners', method: 'GET', data: position ? { position } : {}, auth: false });
}
export function getStore() {
	return request({ url: '/api/user/store', method: 'GET', auth: false });
}
export function getAgreements() {
	return request({ url: '/api/user/agreements', method: 'GET', auth: false });
}
export function getAgreementByKey(key) {
	return request({ url: '/api/user/agreements/' + encodeURIComponent(key), method: 'GET', auth: false });
}
export function getLevelConfigs() {
	return request({ url: '/api/user/level-configs', method: 'GET', auth: false });
}
export function getRechargePackages() {
	return request({ url: '/api/user/recharge-packages', method: 'GET', auth: false });
}
export function getWheelConfig() {
	return request({ url: '/api/user/wheel-config', method: 'GET', auth: false });
}
export function getPointsProducts() {
	return request({ url: '/api/user/points-products', method: 'GET', auth: false });
}
export function exchangePointsProduct(productId) {
	return request({ url: '/api/user/points-products/' + productId + '/exchange', method: 'POST' });
}
export function getMyExchangeRecords() {
	return request({ url: '/api/user/points-products/exchange-records', method: 'GET' });
}
export function getCampaigns() {
	return request({ url: '/api/user/campaigns', method: 'GET' });
}
export function getCampaignDetail(id) {
	return request({ url: '/api/user/campaigns/' + id, method: 'GET' });
}
export function participateCampaign(id) {
	return request({ url: '/api/user/campaigns/' + id + '/participate', method: 'POST' });
}
export function matchOrderCampaigns(productIds, totalAmount) {
	return request({
		url: '/api/user/campaigns/match-order',
		method: 'GET',
		data: { productIds: productIds.join(','), totalAmount }
	});
}
export function getMemberTasks() {
	return request({ url: '/api/user/tasks', method: 'GET', auth: false });
}
export function getMemberPrivileges() {
	return request({ url: '/api/user/privileges', method: 'GET', auth: false });
}

// ========== 商品/分类 ==========
export function getCategories() {
	return request({ url: '/api/user/categories', method: 'GET', auth: false });
}
export function getProducts(categoryId) {
	return request({ url: '/api/user/products', method: 'GET', data: categoryId ? { categoryId } : {}, auth: false });
}
export function getProduct(id) {
	return request({ url: '/api/user/products/' + id, method: 'GET', auth: false });
}

// ========== 地址 ==========
export function getAddresses() {
	return request({ url: '/api/user/addresses', method: 'GET' });
}
export function addAddress(data) {
	return request({ url: '/api/user/addresses', method: 'POST', data });
}
export function updateAddress(id, data) {
	return request({ url: '/api/user/addresses/' + id, method: 'PUT', data });
}
export function deleteAddress(id) {
	return request({ url: '/api/user/addresses/' + id, method: 'DELETE' });
}

// ========== 订单 ==========
export function getMyOrders(params) {
	return request({ url: '/api/user/orders', method: 'GET', data: params || {} });
}
export function getOrderDetail(id) {
	return request({ url: '/api/user/orders/' + id, method: 'GET' });
}
export function createOrder(data) {
	return request({ url: '/api/user/orders', method: 'POST', data });
}
export function payOrder(id, payMethod) {
	return request({ url: '/api/user/orders/' + id + '/pay', method: 'PUT', data: { payMethod } });
}
export function cancelOrder(id, reason) {
	return request({ url: '/api/user/orders/' + id + '/cancel', method: 'PUT', data: { reason } });
}

// ========== 钱包 ==========
export function getWalletBalance() {
	return request({ url: '/api/user/wallet/balance', method: 'GET' });
}
export function getWalletLogs(params) {
	return request({ url: '/api/user/wallet/logs', method: 'GET', data: params || {} });
}
export function recharge(amount, payMethod) {
	return request({
		url: '/api/user/wallet/recharge',
		method: 'POST',
		data: {
			amount,
			payMethod
		}
	});
}

// ========== 权益 ==========
export function getMyPrivileges() {
	return request({ url: '/api/user/my-privileges', method: 'GET' });
}
export function claimPrivilege(privilegeId) {
	return request({ url: '/api/user/privileges/' + privilegeId + '/claim', method: 'POST' });
}

// ========== 优惠券 ==========
export function getMyCoupons(status) {
	return request({ url: '/api/user/coupons/my', method: 'GET', data: status ? { status } : {} });
}
/** 领券中心可领取的优惠券模板列表（与管理端优惠券管理数据一致） */
export function getCouponTemplates() {
	return request({ url: '/api/user/coupons/templates', method: 'GET' });
}
/** 领取优惠券（领券中心点击领取） */
export function claimCoupon(couponId) {
	return request({ url: '/api/user/coupons/' + couponId + '/claim', method: 'POST' });
}
export function getAvailableCoupons(orderAmount) {
	return request({ url: '/api/user/coupons/available', method: 'GET', data: orderAmount ? { orderAmount } : {} });
}

// ========== 签到 ==========
export function getCheckinConfig() {
	return request({ url: '/api/user/checkin/config', method: 'GET' });
}
export function doCheckin() {
	return request({ url: '/api/user/checkin', method: 'POST' });
}

// ========== 反馈 ==========
export function submitFeedback(data) {
	return request({ url: '/api/user/feedback', method: 'POST', data });
}

// ========== 评价 ==========
export function submitReview(orderId, data) {
	return request({ url: '/api/user/orders/' + orderId + '/review', method: 'POST', data });
}

export default request;
