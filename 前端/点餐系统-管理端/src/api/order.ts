import request from './index'
import type { PageQuery, PageResult } from './types'
import { MOCK_MODE, mockRequest, mockPageResult, mockOrders, mockReviews } from './mock'
import { toBool } from './normalizers'

export interface OrderItem {
  productId: string
  productName: string
  productImage: string
  spec: string
  quantity: number
  price: number
}

export interface Order {
  id: string
  orderNo: string
  userId: string
  userName: string
  userPhone: string
  type: 'dine_in' | 'takeaway' | 'delivery'
  status: 'pending' | 'paid' | 'preparing' | 'delivering' | 'completed' | 'cancelled' | 'refunded'
  items: OrderItem[]
  totalAmount: number
  discountAmount: number
  payAmount: number
  couponId?: string
  couponName?: string
  address?: string
  tableNo?: string
  remark: string
  createdAt: string
  paidAt?: string
  completedAt?: string
}

export interface OrderQuery extends PageQuery {
  orderNo?: string
  status?: string
  type?: string
  startDate?: string
  endDate?: string
}

export interface Review {
  id: string
  orderId: string
  orderNo: string
  userId: string
  userName: string
  userAvatar: string
  rating: number
  tags: string[]
  content: string
  images: string[]
  reply?: string
  isFeatured: boolean
  createdAt: string
}

function toStringArray(value: unknown): string[] {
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

export function getOrders(params: OrderQuery) {
  if (MOCK_MODE) {
    let filtered = [...mockOrders]
    if (params.orderNo) {
      filtered = filtered.filter(o => o.orderNo.includes(params.orderNo!))
    }
    if (params.status) {
      filtered = filtered.filter(o => o.status === params.status)
    }
    if (params.type) {
      filtered = filtered.filter(o => o.type === params.type)
    }
    return mockRequest(mockPageResult(filtered, filtered.length, params.page, params.pageSize))
  }
  return request.get<any, PageResult<Order>>('/orders', { params })
}

export function getOrderDetail(id: string) {
  if (MOCK_MODE) {
    return mockRequest<Order>(mockOrders.find(o => o.id === id) || mockOrders[0])
  }
  return request.get<any, Order>(`/orders/${id}`)
}

export function acceptOrder(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/orders/${id}/accept`)
}

export function rejectOrder(id: string, reason: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/orders/${id}/reject`, { reason })
}

export function completeOrder(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/orders/${id}/complete`)
}

export function approveRefund(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/orders/${id}/refund/approve`)
}

export function rejectRefund(id: string, reason: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/orders/${id}/refund/reject`, { reason })
}

export function getReviews(params: PageQuery & { rating?: number; isFeatured?: boolean }) {
  if (MOCK_MODE) {
    let filtered = [...mockReviews]
    if (params.rating) {
      filtered = filtered.filter(r => r.rating === params.rating)
    }
    if (params.isFeatured !== undefined) {
      filtered = filtered.filter(r => r.isFeatured === params.isFeatured)
    }
    return mockRequest(mockPageResult(filtered, filtered.length, params.page, params.pageSize))
  }
  return request.get<any, PageResult<Review>>('/reviews', { params }).then((res) => ({
    ...res,
    list: (res?.list || []).map((item: any) => ({
      ...item,
      userName: item?.userName || `用户#${item?.userId ?? '-'}`,
      userAvatar: item?.userAvatar || '',
      tags: toStringArray(item?.tags),
      images: toStringArray(item?.images),
      isFeatured: toBool(item?.isFeatured),
    })),
  }))
}

export function replyReview(id: string, reply: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/reviews/${id}/reply`, { reply })
}

export function toggleFeatured(id: string, isFeatured: boolean) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/reviews/${id}/featured`, { isFeatured })
}
