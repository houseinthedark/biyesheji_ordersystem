import request from './index'
import { MOCK_MODE, mockRequest } from './mock'

export interface LoginParams {
  username: string
  password: string
}

export interface LoginResult {
  token: string
  userInfo: {
    id: string
    username: string
    nickname: string
    avatar: string
    roles: string[]
    permissions: string[]
  }
}

export function login(data: LoginParams) {
  if (MOCK_MODE) {
    return mockRequest<LoginResult>({
      token: 'mock_token_' + Date.now(),
      userInfo: {
        id: 'a1',
        username: data.username,
        nickname: '管理员',
        avatar: '',
        roles: ['admin'],
        permissions: ['*'],
      },
    })
  }
  return request.post<any, LoginResult>('/auth/login', data)
}

export function logout() {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.post('/auth/logout')
}

export function getProfile() {
  if (MOCK_MODE) {
    return mockRequest<LoginResult['userInfo']>({
      id: 'a1',
      username: 'admin',
      nickname: '管理员',
      avatar: '',
      roles: ['admin'],
      permissions: ['*'],
    })
  }
  return request.get<any, LoginResult['userInfo']>('/auth/profile')
}

export function updatePassword(data: { oldPassword: string; newPassword: string }) {
  if (MOCK_MODE) {
    return mockRequest({ success: true })
  }
  return request.put('/auth/password', data)
}
