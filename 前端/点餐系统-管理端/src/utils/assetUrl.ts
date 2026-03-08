/**
 * 统一图片地址处理：
 * 1) data:image;base64 直接返回
 * 2) 原始 base64 自动补前缀
 * 3) http/https 直接返回
 * 4) 相对路径拼接 ASSET_BASE_URL
 */
const ASSET_BASE_URL = import.meta.env.VITE_APP_ASSET_BASE_URL || ''
const BASE_API = import.meta.env.VITE_APP_BASE_API || ''

function getDefaultAssetBase(): string {
  if (!BASE_API) return ''
  return BASE_API
    .replace(/\/api\/admin\/?$/, '')
    .replace(/\/api\/user\/?$/, '')
    .replace(/\/$/, '')
}

export function getAssetUrl(path: string | null | undefined): string {
  if (path == null || typeof path !== 'string') return ''
  if (path.startsWith('data:image')) return path
  if (path.startsWith('https://your-domain.com') || path.startsWith('http://your-domain.com')) {
    const baseApi = import.meta.env.VITE_APP_BASE_API || ''
    const backendBase = baseApi.replace(/\/api\/admin\/?$/, '').replace(/\/$/, '')
    const pathname = path.replace(/^https?:\/\/your-domain\.com/i, '')
    return backendBase + (pathname.startsWith('/') ? pathname : `/${pathname}`)
  }
  const base64Reg = /^[A-Za-z0-9+/=]+$/
  if (path.length > 80 && base64Reg.test(path)) return `data:image/png;base64,${path}`
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  const base = (ASSET_BASE_URL || getDefaultAssetBase()).replace(/\/$/, '')
  return base ? base + (path.startsWith('/') ? path : '/' + path) : path
}
