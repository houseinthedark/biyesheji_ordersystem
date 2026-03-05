import { defineStore } from 'pinia'
import { login as loginApi, logout as logoutApi, getProfile } from '@/api/auth'
import type { LoginParams } from '@/api/auth'
import { setToken, getToken, clearAuth, setUserInfo, getUserInfo } from '@/utils/auth'

interface UserState {
  token: string
  id: string
  username: string
  nickname: string
  avatar: string
  roles: string[]
  permissions: string[]
}

export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    token: getToken() || '',
    id: '',
    username: '',
    nickname: '',
    avatar: '',
    roles: [],
    permissions: [],
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
  },

  actions: {
    async login(params: LoginParams) {
      const { token, userInfo } = await loginApi(params)
      this.token = token
      setToken(token)
      this.setInfo(userInfo)
      setUserInfo(userInfo)
    },

    setInfo(info: Omit<UserState, 'token'>) {
      this.id = info.id
      this.username = info.username
      this.nickname = info.nickname
      this.avatar = info.avatar
      this.roles = info.roles
      this.permissions = info.permissions
    },

    async fetchProfile() {
      const info = await getProfile()
      this.setInfo(info)
      setUserInfo(info)
    },

    async logout() {
      try {
        await logoutApi()
      } finally {
        this.resetState()
      }
    },

    resetState() {
      clearAuth()
      this.$reset()
    },

    restoreFromStorage() {
      const info = getUserInfo()
      if (info) {
        this.setInfo(info)
      }
    },
  },
})
