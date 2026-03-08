import request from './index'
import type { PageQuery, PageResult } from './types'
import { MOCK_MODE, mockRequest, mockPageResult, mockBanners, mockFeedbacks } from './mock'
import { toBool } from './normalizers'

// ========== Banner管理 ==========
export interface Banner {
  id: string
  title: string
  image: string
  position: 'home' | 'member' | 'activity'
  jumpUrl: string
  sort: number
  isActive: boolean
  createdAt: string
}

export function getBanners(params?: { position?: string }) {
  if (MOCK_MODE) {
    let filtered = [...mockBanners]
    if (params?.position) {
      filtered = filtered.filter(b => b.position === params.position)
    }
    return mockRequest<Banner[]>(filtered)
  }
  return request.get<any, Banner[]>('/content/banners', { params }).then((list) =>
    (list || []).map((item: any) => ({ ...item, isActive: toBool(item?.isActive) })),
  )
}

export function createBanner(data: Partial<Banner>) {
  if (MOCK_MODE) {
    return mockRequest({ id: 'b' + Date.now(), ...data })
  }
  return request.post('/content/banners', data)
}

export function updateBanner(id: string, data: Partial<Banner>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/content/banners/${id}`, data)
}

export function deleteBanner(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.delete(`/content/banners/${id}`)
}

// ========== 意见反馈 ==========
export interface Feedback {
  id: string
  userId: string
  userName: string
  userPhone: string
  type: 'food' | 'delivery' | 'bug' | 'feature' | 'other'
  content: string
  images: string[]
  contact?: string
  reply?: string
  rewardPoints?: number
  status: 'pending' | 'replied' | 'resolved'
  createdAt: string
}

function parseStringArray(value: unknown): string[] {
  if (Array.isArray(value)) return value.filter(Boolean).map((v) => String(v))
  if (typeof value !== 'string') return []
  const s = value.trim()
  if (!s) return []
  if (s.startsWith('[') && s.endsWith(']')) {
    try {
      const parsed = JSON.parse(s)
      return Array.isArray(parsed) ? parsed.filter(Boolean).map((v) => String(v)) : []
    } catch {
      return s
        .slice(1, -1)
        .split(',')
        .map((x) => x.trim().replace(/^['"]|['"]$/g, ''))
        .filter(Boolean)
    }
  }
  return s.split(',').map((x) => x.trim()).filter(Boolean)
}

function mapFeedbackType(value: unknown): Feedback['type'] {
  const s = String(value ?? '').trim().toLowerCase()
  if (s === '1' || s === 'food') return 'food'
  if (s === '2' || s === 'delivery') return 'delivery'
  if (s === '3' || s === 'bug') return 'bug'
  if (s === '4' || s === 'feature') return 'feature'
  return 'other'
}

function mapFeedbackStatus(value: unknown): Feedback['status'] {
  const s = String(value ?? '').trim().toLowerCase()
  if (s === '1' || s === 'pending') return 'pending'
  if (s === '2' || s === 'replied') return 'replied'
  if (s === '3' || s === 'resolved') return 'resolved'
  return 'pending'
}

export function getFeedbacks(params: PageQuery & { status?: string; type?: string }) {
  if (MOCK_MODE) {
    let filtered = [...mockFeedbacks]
    if (params.status) {
      filtered = filtered.filter(f => f.status === params.status)
    }
    if (params.type) {
      filtered = filtered.filter(f => f.type === params.type)
    }
    return mockRequest(mockPageResult(filtered, filtered.length, params.page, params.pageSize))
  }
  const backendParams = { ...params, status: params.status || undefined, type: params.type || undefined }
  return request.get<any, PageResult<Feedback>>('/content/feedbacks', { params: backendParams }).then((res) => ({
    ...res,
    list: (res?.list || []).map((item: any) => ({
      ...item,
      userName: item?.userName || `用户#${item?.userId ?? '-'}`,
      userPhone: item?.userPhone || '',
      type: mapFeedbackType(item?.type),
      status: mapFeedbackStatus(item?.status),
      images: parseStringArray(item?.images),
    })),
  }))
}

export function replyFeedback(id: string, reply: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/content/feedbacks/${id}/reply`, { reply })
}

export function rewardFeedback(id: string, points: number) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/content/feedbacks/${id}/reward`, { points })
}

// ========== 协议管理 ==========
export interface Agreement {
  id: string
  key: 'user_agreement' | 'privacy_policy' | 'member_agreement'
  title: string
  content: string
  updatedAt: string
}

export function getAgreements() {
  if (MOCK_MODE) {
    return mockRequest<Agreement[]>([
      {
        id: 'ag1',
        key: 'user_agreement',
        title: '用户协议',
        content: '<p>用户协议内容...</p>',
        updatedAt: '2025-02-18 00:00:00',
      },
      {
        id: 'ag2',
        key: 'privacy_policy',
        title: '隐私政策',
        content: '<p>隐私政策内容...</p>',
        updatedAt: '2025-02-18 00:00:00',
      },
      {
        id: 'ag3',
        key: 'member_agreement',
        title: '会员服务协议',
        content: '<p>会员服务协议内容...</p>',
        updatedAt: '2025-02-18 00:00:00',
      },
    ])
  }
  return request.get<any, Agreement[]>('/content/agreements')
}

export function updateAgreement(id: string, data: { title: string; content: string }) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/content/agreements/${id}`, data)
}
