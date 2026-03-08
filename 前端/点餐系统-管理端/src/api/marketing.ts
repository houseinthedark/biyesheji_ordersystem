import request from './index'
import type { PageQuery, PageResult } from './types'
import {
  MOCK_MODE,
  mockRequest,
  mockPageResult,
  mockCoupons,
  mockPointsProducts,
  mockCampaigns,
} from './mock'
import { toBool } from './normalizers'

// ========== 活动管理 ==========
export interface CampaignRule {
  description: string
  minSpend?: number
  timeRange?: string
  applicableDays?: number[]
}

export interface CampaignReward {
  type: 'coupon' | 'points' | 'gift_product' | 'discount_rate'
  couponId?: string
  points?: number
  giftProductId?: string
  giftProductName?: string
  discountRate?: number
  rewardScope?: 'all' | 'category' | 'product'
  rewardTargetIds?: string[]
  description: string
}

export type CampaignType = 'discount' | 'gift' | 'package' | 'flash_sale' | 'new_product' | 'custom'
export type CampaignStatus = 'draft' | 'upcoming' | 'ongoing' | 'ended'

export interface Campaign {
  id: string
  title: string
  subtitle: string
  coverImage: string
  type: CampaignType
  startTime: string
  endTime: string
  status: CampaignStatus
  rules: CampaignRule[]
  reward: CampaignReward
  targetScope: 'all' | 'category' | 'product'
  targetIds: string[]
  perUserLimit: number
  maxParticipants: number
  minSpend: number | null
  fulfillMode: 'instant' | 'order_bind'
  ruleDescription: string
  tag: string
  sort: number
  isActive: boolean
  participantCount: number
  pageViews: number
  createdAt: string
  updatedAt: string
}

export const allowedRewardTypes: Record<CampaignType, { value: CampaignReward['type']; label: string }[]> = {
  discount: [{ value: 'coupon', label: '赠送优惠券' }, { value: 'discount_rate', label: '赠送折扣' }],
  gift: [{ value: 'gift_product', label: '赠送菜品' }, { value: 'coupon', label: '赠送优惠券' }],
  package: [{ value: 'coupon', label: '赠送优惠券' }, { value: 'gift_product', label: '赠送菜品' }],
  flash_sale: [{ value: 'coupon', label: '赠送优惠券' }, { value: 'points', label: '赠送积分' }],
  new_product: [{ value: 'coupon', label: '赠送优惠券' }, { value: 'points', label: '赠送积分' }],
  custom: [
    { value: 'coupon', label: '赠送优惠券' },
    { value: 'points', label: '赠送积分' },
    { value: 'gift_product', label: '赠送菜品' },
    { value: 'discount_rate', label: '赠送折扣' },
  ],
}

export const campaignTypeMap: Record<CampaignType, string> = {
  discount: '折扣活动',
  gift: '赠品活动',
  package: '套餐优惠',
  flash_sale: '限时秒杀',
  new_product: '新品推广',
  custom: '自定义活动',
}

export const campaignStatusMap: Record<CampaignStatus, string> = {
  draft: '草稿',
  upcoming: '未开始',
  ongoing: '进行中',
  ended: '已结束',
}

function parseJsonMaybe<T>(value: unknown, fallback: T): T {
  if (value == null) return fallback
  if (typeof value === 'string') {
    const s = value.trim()
    if (!s) return fallback
    try {
      return JSON.parse(s) as T
    } catch {
      return fallback
    }
  }
  return value as T
}

function computeStatus(c: Partial<Campaign>): CampaignStatus {
  if (!c.isActive && !c.startTime) return 'draft'
  const now = Date.now()
  const start = new Date(c.startTime!).getTime()
  const end = new Date(c.endTime!).getTime()
  if (now < start) return 'upcoming'
  if (now > end) return 'ended'
  return 'ongoing'
}

export function getCampaigns(params: PageQuery & { status?: string; type?: string; keyword?: string }) {
  if (MOCK_MODE) {
    let filtered = mockCampaigns.map(c => ({ ...c, status: computeStatus(c) }))
    if (params.status) filtered = filtered.filter(c => c.status === params.status)
    if (params.type) filtered = filtered.filter(c => c.type === params.type)
    if (params.keyword) {
      const kw = params.keyword.toLowerCase()
      filtered = filtered.filter(c => c.title.toLowerCase().includes(kw) || c.subtitle.toLowerCase().includes(kw))
    }
    return mockRequest(mockPageResult(filtered, filtered.length, params.page, params.pageSize))
  }
  return request.get<any, PageResult<Campaign>>('/marketing/campaigns', { params }).then((res) => ({
    ...res,
    list: (res?.list || []).map((item: any) => {
      const normalized = {
        ...item,
        rules: parseJsonMaybe<CampaignRule[]>(item?.rules, []),
        reward: parseJsonMaybe<CampaignReward>(item?.reward, {
          type: 'coupon',
          description: '',
        } as CampaignReward),
        targetIds: parseJsonMaybe<string[]>(item?.targetIds, []),
        isActive: toBool(item?.isActive),
      } as Campaign
      normalized.status = computeStatus(normalized)
      return normalized
    }),
  }))
}

export function getCampaignDetail(id: string) {
  if (MOCK_MODE) {
    const found = mockCampaigns.find(c => c.id === id)
    if (found) return mockRequest({ ...found, status: computeStatus(found) })
    return mockRequest(null)
  }
  return request.get<any, Campaign>(`/marketing/campaigns/${id}`).then((item: any) => {
    const normalized = {
      ...item,
      rules: parseJsonMaybe<CampaignRule[]>(item?.rules, []),
      reward: parseJsonMaybe<CampaignReward>(item?.reward, {
        type: 'coupon',
        description: '',
      } as CampaignReward),
      targetIds: parseJsonMaybe<string[]>(item?.targetIds, []),
      isActive: toBool(item?.isActive),
    } as Campaign
    normalized.status = computeStatus(normalized)
    return normalized
  })
}

export function createCampaign(data: Partial<Campaign>) {
  if (MOCK_MODE) {
    const newCampaign = {
      id: 'c' + Date.now(),
      ...data,
      status: computeStatus(data),
      participantCount: 0,
      pageViews: 0,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    }
    mockCampaigns.unshift(newCampaign as any)
    return mockRequest(newCampaign)
  }
  return request.post('/marketing/campaigns', data)
}

export function updateCampaign(id: string, data: Partial<Campaign>) {
  if (MOCK_MODE) {
    const idx = mockCampaigns.findIndex(c => c.id === id)
    if (idx >= 0) Object.assign(mockCampaigns[idx], data, { updatedAt: new Date().toISOString() })
    return mockRequest({ success: true })
  }
  return request.put(`/marketing/campaigns/${id}`, data)
}

export function deleteCampaign(id: string) {
  if (MOCK_MODE) {
    const idx = mockCampaigns.findIndex(c => c.id === id)
    if (idx >= 0) mockCampaigns.splice(idx, 1)
    return mockRequest({ success: true })
  }
  return request.delete(`/marketing/campaigns/${id}`)
}

export function toggleCampaignActive(id: string, isActive: boolean) {
  if (MOCK_MODE) {
    const found = mockCampaigns.find(c => c.id === id)
    if (found) found.isActive = isActive
    return mockRequest({ success: true })
  }
  return request.put(`/marketing/campaigns/${id}/toggle`, { isActive })
}

// ========== 积分商城 ==========
export interface PointsProduct {
  id: string
  name: string
  image: string
  type: 'coupon' | 'physical'
  relatedCouponId?: string
  relatedProductId?: string
  pointsPrice: number
  cashPrice: number
  originalPrice: number
  stock: number
  limitPerUser: number
  isActive: boolean
  createdAt: string
}

export interface ExchangeRecord {
  id: string
  userId: string
  userName: string
  userPhone: string
  productName: string
  pointsPrice: number
  cashPrice: number
  status: 'pending' | 'shipped' | 'completed'
  trackingNo?: string
  createdAt: string
}

export function getPointsProducts(params: PageQuery) {
  if (MOCK_MODE) {
    return mockRequest(mockPageResult(mockPointsProducts, mockPointsProducts.length, params.page, params.pageSize))
  }
  return request.get<any, PageResult<PointsProduct>>('/marketing/points-products', { params }).then((res) => ({
    ...res,
    list: (res?.list || []).map((item: any) => ({ ...item, isActive: toBool(item?.isActive) })),
  }))
}

export function createPointsProduct(data: Partial<PointsProduct>) {
  if (MOCK_MODE) {
    return mockRequest({ id: 'pp' + Date.now(), ...data })
  }
  return request.post('/marketing/points-products', data)
}

export function updatePointsProduct(id: string, data: Partial<PointsProduct>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/marketing/points-products/${id}`, data)
}

export function deletePointsProduct(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.delete(`/marketing/points-products/${id}`)
}

export function getExchangeRecords(params: PageQuery & { status?: string }) {
  if (MOCK_MODE) {
    return mockRequest(mockPageResult([], 0, params.page, params.pageSize))
  }
  return request.get<any, PageResult<ExchangeRecord>>('/marketing/exchange-records', { params })
}

export function shipExchangeRecord(id: string, trackingNo: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/marketing/exchange-records/${id}/ship`, { trackingNo })
}

// ========== 优惠券 ==========
export interface Coupon {
  id: string
  name: string
  type: 'cash' | 'discount' | 'free_delivery'
  value: number
  minSpend: number
  validType: 'days' | 'range'
  validDays?: number
  startDate?: string
  endDate?: string
  totalCount: number
  claimedCount: number
  usedCount: number
  channels?: ('coupon_center' | 'points_mall' | 'new_user' | 'birthday')[]
  isActive: boolean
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

function mapCouponType(value: unknown): Coupon['type'] {
  const s = String(value ?? '').trim().toLowerCase()
  if (s === '1' || s === 'cash') return 'cash'
  if (s === '2' || s === 'discount') return 'discount'
  if (s === '3' || s === 'free_delivery') return 'free_delivery'
  return 'cash'
}

function mapValidType(value: unknown): Coupon['validType'] {
  const s = String(value ?? '').trim().toLowerCase()
  if (s === '1' || s === 'days') return 'days'
  if (s === '2' || s === 'range') return 'range'
  return 'days'
}

export function getCoupons(params: PageQuery & { type?: string }) {
  if (MOCK_MODE) {
    let filtered = [...mockCoupons]
    if (params.type) {
      filtered = filtered.filter(c => c.type === params.type)
    }
    return mockRequest(mockPageResult(filtered, filtered.length, params.page, params.pageSize))
  }
  const backendParams = { ...params, type: params.type || undefined }
  return request.get<any, PageResult<Coupon>>('/marketing/coupons', { params: backendParams }).then((res) => ({
    ...res,
    list: (res?.list || []).map((item: any) => ({
      ...item,
      type: mapCouponType(item?.type),
      validType: mapValidType(item?.validType),
      channels: parseStringArray(item?.channels),
      isActive: toBool(item?.isActive),
    })),
  }))
}

export function createCoupon(data: Partial<Coupon>) {
  if (MOCK_MODE) {
    return mockRequest({ id: 'cp' + Date.now(), ...data })
  }
  return request.post('/marketing/coupons', data)
}

export function updateCoupon(id: string, data: Partial<Coupon>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/marketing/coupons/${id}`, data)
}

export function deleteCoupon(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.delete(`/marketing/coupons/${id}`)
}

// ========== 签到配置 ==========
export interface CheckinConfig {
  id: string
  cycleType: 'weekly' | 'monthly'
  rules: { day: number; rewardPoints: number; rewardCouponId?: string }[]
  allowMakeup: boolean
  makeupCost: number
}

export function getCheckinConfig() {
  if (MOCK_MODE) {
    return mockRequest<CheckinConfig>({
      id: 'cc1',
      cycleType: 'weekly',
      rules: [
        { day: 1, rewardPoints: 5 },
        { day: 2, rewardPoints: 5 },
        { day: 3, rewardPoints: 5 },
        { day: 4, rewardPoints: 5 },
        { day: 5, rewardPoints: 5 },
        { day: 6, rewardPoints: 5 },
        { day: 7, rewardPoints: 50 },
      ],
      allowMakeup: true,
      makeupCost: 20,
    })
  }
  return request.get<any, CheckinConfig>('/marketing/checkin-config').then((item: any) => ({
    ...item,
    rules: parseJsonMaybe<CheckinConfig['rules']>(item?.rules, []),
    allowMakeup: toBool(item?.allowMakeup),
  }))
}

export function updateCheckinConfig(data: CheckinConfig) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put('/marketing/checkin-config', data)
}

// ========== 大转盘 ==========
export interface WheelSector {
  name: string
  type: 'points' | 'coupon' | 'nothing'
  value: number
  couponId?: string
  probability: number
}

export interface WheelConfig {
  id: string
  sectors: WheelSector[]
  freeSpins: number
  costPerSpin: number
  showFakeWinners: boolean
}

export function getWheelConfig() {
  if (MOCK_MODE) {
    return mockRequest<WheelConfig>({
      id: 'wc1',
      sectors: [
        { name: '10积分', type: 'points', value: 10, probability: 50 },
        { name: '优惠券', type: 'coupon', value: 0, couponId: 'cp1', probability: 20 },
        { name: '谢谢惠顾', type: 'nothing', value: 0, probability: 30 },
      ],
      freeSpins: 1,
      costPerSpin: 50,
      showFakeWinners: true,
    })
  }
  return request.get<any, WheelConfig>('/marketing/wheel-config').then((item: any) => ({
    ...item,
    sectors: parseJsonMaybe<WheelSector[]>(item?.sectors, []),
    showFakeWinners: toBool(item?.showFakeWinners),
  }))
}

export function updateWheelConfig(data: WheelConfig) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put('/marketing/wheel-config', data)
}

// ========== 邀请裂变 ==========
export interface ReferralConfig {
  id: string
  inviterRewardType: 'points' | 'coupon'
  inviterRewardValue: number
  inviterRewardCouponId?: string
  inviteeRewardCouponIds: string[]
  isActive: boolean
}

export function getReferralConfig() {
  if (MOCK_MODE) {
    return mockRequest<ReferralConfig>({
      id: 'rc1',
      inviterRewardType: 'points',
      inviterRewardValue: 50,
      inviteeRewardCouponIds: ['cp1'],
      isActive: true,
    })
  }
  return request.get<any, ReferralConfig>('/marketing/referral-config').then((item: any) => ({
    ...item,
    inviteeRewardCouponIds: parseStringArray(item?.inviteeRewardCouponIds),
    isActive: toBool(item?.isActive),
  }))
}

export function updateReferralConfig(data: ReferralConfig) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put('/marketing/referral-config', data)
}
