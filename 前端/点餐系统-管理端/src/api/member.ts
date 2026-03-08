import request from './index'
import type { PageQuery, PageResult } from './types'
import {
  MOCK_MODE,
  mockRequest,
  mockPageResult,
  mockMembers,
  mockLevelConfigs,
  mockPrivileges,
  mockRechargePackages,
  mockTasks,
} from './mock'
import { toBool } from './normalizers'

// ========== 会员管理 ==========
export interface Member {
  id: string | number
  avatar?: string
  avatarUrl?: string
  nickname: string
  phone: string
  level: number
  levelName?: string
  currentExp: number
  nextLevelExp: number
  points: number
  balance: number
  totalRecharge: number
  totalSpent: number
  isBanned: boolean
  gender?: number
  birthday?: string
  noPasswordPay?: number
  createdAt: string
}

export interface MemberQuery extends PageQuery {
  keyword?: string
  level?: number
  isBanned?: boolean
}

export function getMembers(params: MemberQuery) {
  if (MOCK_MODE) {
    let filtered = [...mockMembers]
    if (params.keyword) {
      filtered = filtered.filter(m => m.nickname.includes(params.keyword!) || m.phone.includes(params.keyword!))
    }
    if (params.level) {
      filtered = filtered.filter(m => m.level === params.level)
    }
    if (params.isBanned !== undefined) {
      filtered = filtered.filter(m => m.isBanned === params.isBanned)
    }
    return mockRequest(mockPageResult(filtered, filtered.length, params.page, params.pageSize))
  }
  const query: Record<string, any> = {
    page: params.page,
    pageSize: params.pageSize,
  }
  if (params.keyword != null && String(params.keyword).trim() !== '') query.keyword = params.keyword
  if (params.level != null) query.level = params.level
  if (params.isBanned != null) query.isBanned = params.isBanned ? 1 : 0
  return request.get<any, PageResult<Member>>('/members', { params: query }).then((res) => ({
    ...res,
    list: (res?.list || []).map((item: any) => ({
      ...item,
      isBanned: toBool(item?.isBanned),
    })),
  }))
}

export function getMember(id: string) {
  if (MOCK_MODE) {
    return mockRequest<Member>(mockMembers.find(m => m.id === id) || mockMembers[0])
  }
  return request.get<any, Member>(`/members/${id}`).then((item: any) => ({
    ...item,
    isBanned: toBool(item?.isBanned),
  }))
}

export function adjustPoints(id: string, data: { amount: number; reason: string }) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.post(`/members/${id}/points/adjust`, data)
}

export function adjustBalance(id: string, data: { amount: number; reason: string }) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.post(`/members/${id}/balance/adjust`, data)
}

export function toggleBan(id: string, isBanned: boolean) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/members/${id}/ban`, { isBanned })
}

/** 更新会员资料（昵称、头像、性别、生日、手机号、免密支付、等级） */
export function updateMember(id: string | number, data: Partial<Pick<Member, 'nickname' | 'avatar' | 'gender' | 'birthday' | 'phone' | 'level'> & { noPasswordPay?: number }>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/members/${id}`, data)
}

// ========== 等级体系 ==========
export interface LevelConfig {
  id: string
  level: number
  name: string
  requiredExp: number
  cardBgImage: string
  privileges: string[]
}

export function getLevelConfigs() {
  if (MOCK_MODE) {
    return mockRequest<LevelConfig[]>(mockLevelConfigs)
  }
  return request.get<any, LevelConfig[]>('/members/levels')
}

export function updateLevelConfig(id: string, data: Partial<LevelConfig>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/members/levels/${id}`, data)
}

// ========== 权益库 ==========
export interface Privilege {
  id: string
  name: string
  icon: string
  type: 'discount' | 'gift'
  description: string
  detailText: string
  relatedCouponId?: number | string
  relatedDiscount?: number
  minLevel: number
  claimPeriod: string
  claimLimit: number
  isActive: boolean
}

export function getPrivileges() {
  if (MOCK_MODE) {
    return mockRequest(mockPrivileges)
  }
  return request.get<any, Privilege[]>('/members/privileges').then((list) =>
    (list || []).map((item: any) => ({ ...item, isActive: toBool(item?.isActive) })),
  )
}

export function createPrivilege(data: Partial<Privilege>) {
  if (MOCK_MODE) {
    return mockRequest({ id: 'pr' + Date.now(), ...data })
  }
  return request.post('/members/privileges', data)
}

export function updatePrivilege(id: string, data: Partial<Privilege>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/members/privileges/${id}`, data)
}

export function deletePrivilege(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.delete(`/members/privileges/${id}`)
}

// ========== 储值规则 ==========
export interface RechargePackage {
  id: string
  payAmount: number
  actualAmount: number
  giftAmount: number
  tag: string
  isActive: boolean
  sort: number
}

export function getRechargePackages() {
  if (MOCK_MODE) {
    return mockRequest(mockRechargePackages)
  }
  return request.get<any, RechargePackage[]>('/members/recharge-packages').then((list) =>
    (list || []).map((item: any) => ({ ...item, isActive: toBool(item?.isActive) })),
  )
}

export function createRechargePackage(data: Partial<RechargePackage>) {
  if (MOCK_MODE) {
    return mockRequest({ id: 'rp' + Date.now(), ...data })
  }
  return request.post('/members/recharge-packages', data)
}

export function updateRechargePackage(id: string, data: Partial<RechargePackage>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/members/recharge-packages/${id}`, data)
}

export function deleteRechargePackage(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.delete(`/members/recharge-packages/${id}`)
}

// ========== 任务管理 ==========
export interface MemberTask {
  id: string
  name: string
  type: 'profile' | 'invite' | 'daily_order' | 'share' | 'review'
  rewardPoints: number
  jumpUrl: string
  description: string
  isActive: boolean
  dailyLimit: number
}

export function getTasks() {
  if (MOCK_MODE) {
    return mockRequest(mockTasks)
  }
  return request.get<any, MemberTask[]>('/members/tasks').then((list) =>
    (list || []).map((item: any) => ({ ...item, isActive: toBool(item?.isActive) })),
  )
}

export function createTask(data: Partial<MemberTask>) {
  if (MOCK_MODE) {
    return mockRequest({ id: 't' + Date.now(), ...data })
  }
  return request.post('/members/tasks', data)
}

export function updateTask(id: string, data: Partial<MemberTask>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/members/tasks/${id}`, data)
}

export function deleteTask(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.delete(`/members/tasks/${id}`)
}
