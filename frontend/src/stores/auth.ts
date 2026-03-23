import { defineStore } from 'pinia'
import { login as loginApi } from '../api/auth'
import { TOKEN_KEY, USER_KEY, getStoredToken, getStoredUser } from '../lib/authStorage'
import type { AuthUser } from '../types/api'

interface AuthState {
  token: string | null
  user: AuthUser | null
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: getStoredToken(),
    user: (() => {
      const raw = getStoredUser()
      return raw ? (JSON.parse(raw) as AuthUser) : null
    })()
  }),
  actions: {
    async login(phone: string, password: string, remember = true) {
      const response = await loginApi({ phone, password })
      this.token = response.data.token
      this.user = response.data.user
      const storage = remember ? localStorage : sessionStorage
      const otherStorage = remember ? sessionStorage : localStorage
      storage.setItem(TOKEN_KEY, response.data.token)
      storage.setItem(USER_KEY, JSON.stringify(response.data.user))
      otherStorage.removeItem(TOKEN_KEY)
      otherStorage.removeItem(USER_KEY)
    },
    logout() {
      this.token = null
      this.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
      sessionStorage.removeItem(TOKEN_KEY)
      sessionStorage.removeItem(USER_KEY)
    }
  }
})
