import request from './index'
import type { PageQuery, PageResult } from './types'
import { MOCK_MODE, mockRequest, mockPageResult, mockAdmins, mockRoles } from './mock'
import { toBool } from './normalizers'

// ========== 门店设置 ==========
export interface StoreSettings {
  id: string
  name: string
  logo: string
  phone: string
  address: string
  businessHours: string
  announcement: string
  onlineServiceEnabled: boolean
}

export function getStoreSettings() {
  if (MOCK_MODE) {
    return mockRequest<StoreSettings>({
      id: 's1',
      name: '私房菜（万达广场店）',
      logo: '',
      phone: '400-123-4567',
      address: '北京市朝阳区万达广场',
      businessHours: '09:00 - 22:00',
      announcement: '欢迎光临，本店支持堂食和外卖配送',
      onlineServiceEnabled: true,
    })
  }
  return request.get<any, StoreSettings>('/system/store').then((item: any) => ({
    ...item,
    onlineServiceEnabled: toBool(item?.onlineServiceEnabled),
  }))
}

export function updateStoreSettings(data: Partial<StoreSettings>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put('/system/store', data)
}

// ========== 管理员 ==========
export interface Admin {
  id: string
  username: string
  nickname: string
  avatar: string
  phone: string
  roleId: string
  roleName: string
  isActive: boolean
  lastLoginAt: string
  createdAt: string
}

export function getAdmins(params: PageQuery) {
  if (MOCK_MODE) {
    return mockRequest(mockPageResult(mockAdmins, mockAdmins.length, params.page, params.pageSize))
  }
  return request.get<any, PageResult<Admin>>('/system/admins', { params }).then((res) => ({
    ...res,
    list: (res?.list || []).map((item: any) => ({ ...item, isActive: toBool(item?.isActive) })),
  }))
}

export function createAdmin(data: Partial<Admin> & { password: string }) {
  if (MOCK_MODE) {
    return mockRequest({ id: 'a' + Date.now(), ...data })
  }
  return request.post('/system/admins', data)
}

export function updateAdmin(id: string, data: Partial<Admin>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/system/admins/${id}`, data)
}

export function deleteAdmin(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.delete(`/system/admins/${id}`)
}

export function resetAdminPassword(id: string, password: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/system/admins/${id}/password`, { password })
}

// ========== 角色 ==========
export interface Role {
  id: string
  name: string
  code: string
  description: string
  permissions: string[]
  createdAt: string
}

export function getRoles() {
  if (MOCK_MODE) {
    return mockRequest(mockRoles)
  }
  return request.get<any, Role[]>('/system/roles')
}

export function createRole(data: Partial<Role>) {
  if (MOCK_MODE) {
    return mockRequest({ id: 'r' + Date.now(), ...data })
  }
  return request.post('/system/roles', data)
}

export function updateRole(id: string, data: Partial<Role>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/system/roles/${id}`, data)
}

export function deleteRole(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.delete(`/system/roles/${id}`)
}

// ========== 权限(菜单) ==========
export interface Permission {
  id: string
  name: string
  code: string
  type: 'menu' | 'button'
  parentId: string | null
  path?: string
  icon?: string
  sort: number
  children?: Permission[]
}

function mapPermissionType(value: any): Permission['type'] {
  if (value === 1 || value === '1' || value === 'menu') return 'menu'
  if (value === 2 || value === '2' || value === 'button') return 'button'
  return 'menu'
}

function normalizePermissionTree(list: any[]): Permission[] {
  return (list || []).map((item: any) => ({
    ...item,
    id: item?.id != null ? String(item.id) : '',
    code: item?.code || '',
    type: mapPermissionType(item?.type),
    parentId: item?.parentId != null ? String(item.parentId) : null,
    children: Array.isArray(item?.children) ? normalizePermissionTree(item.children) : [],
  }))
}

export function getPermissions() {
  if (MOCK_MODE) {
    return mockRequest<Permission[]>([
      {
        id: 'p1',
        name: '订单管理',
        code: 'order:*',
        type: 'menu',
        parentId: null,
        path: '/order',
        icon: 'List',
        sort: 1,
      },
      {
        id: 'p2',
        name: '商品管理',
        code: 'product:*',
        type: 'menu',
        parentId: null,
        path: '/product',
        icon: 'Dish',
        sort: 2,
      },
    ])
  }
  return request.get<any, Permission[]>('/system/permissions').then((list: any) => normalizePermissionTree(list || []))
}

export function createPermission(data: Partial<Permission>) {
  if (MOCK_MODE) {
    return mockRequest({ id: 'p' + Date.now(), ...data })
  }
  return request.post('/system/permissions', data)
}

export function updatePermission(id: string, data: Partial<Permission>) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put(`/system/permissions/${id}`, data)
}

export function deletePermission(id: string) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.delete(`/system/permissions/${id}`)
}
