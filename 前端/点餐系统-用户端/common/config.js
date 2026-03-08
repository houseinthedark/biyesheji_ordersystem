/**
 * 接口基础地址
 * - H5 开发时使用相对路径 ''，由 vue.config.js 的 devServer.proxy 代理到后端
 * - 小程序/App 发布时改为实际后端地址，如 'https://your-domain.com'
 */
const BASE_URL = 'http://localhost:8081'

/**
 * 静态资源（图片等）根地址，用于生成绝对 URL
 * - 留空 '' 表示使用相对路径（与当前页同源）
 * - 部署 CDN/独立静态站时填写完整域名，如 'https://cdn.example.com'（末尾不要 /）
 */
const ASSET_BASE_URL = BASE_URL

const LOCAL_ASSET_PREFIXES = [
	'/static/tabbar/',
	'/static/index/',
	'/static/my/',
	'/static/menu/bags.png',
	'/static/menu/index-dining',
	'/static/menu/index-leave',
	'/static/menu/banner-1'
]

function isLocalAsset(path) {
	return LOCAL_ASSET_PREFIXES.some(p => path.startsWith(p))
}

/**
 * 将相对路径转为绝对 URL（若已为 http 开头则原样返回）
 * @param {string} path 如 '/static/index/banner.jpg' 或 接口返回的 URL
 * @returns {string}
 */
function getAssetUrl(path) {
	if (!path) return ''
	if (typeof path !== 'string') return ''
	// 已经是 data:image base64
	if (path.startsWith('data:image')) return path
	// 兼容历史脏数据：将 your-domain.com 的旧地址改写到当前后端地址
	if (path.startsWith('https://your-domain.com') || path.startsWith('http://your-domain.com')) {
		const pathname = path.replace(/^https?:\/\/your-domain\.com/i, '')
		return BASE_URL.replace(/\/$/, '') + (pathname.startsWith('/') ? pathname : '/' + pathname)
	}
	// 已经是网络地址
	if (path.startsWith('http://') || path.startsWith('https://')) return path
	// 系统级静态资源，本地加载
	if (isLocalAsset(path)) return path
	// 原始 base64（后端若只返回二进制的 base64 文本）
	const base64Reg = /^[A-Za-z0-9+/=]+$/
	if (path.length > 80 && base64Reg.test(path)) {
		return 'data:image/png;base64,' + path
	}
	const base = ASSET_BASE_URL || ''
	return base ? base.replace(/\/$/, '') + (path.startsWith('/') ? path : '/' + path) : path
}

export default { BASE_URL, ASSET_BASE_URL, getAssetUrl }
