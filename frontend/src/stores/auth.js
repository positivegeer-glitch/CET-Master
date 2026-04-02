import { defineStore } from 'pinia'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userId: Number(localStorage.getItem('userId') || '0'),
    username: localStorage.getItem('username') || '',
    nickname: localStorage.getItem('nickname') || '',
    role: localStorage.getItem('role') || ''
  }),
  actions: {
    setLogin(payload) {
      this.token = payload.token
      this.userId = payload.userId
      this.username = payload.username
      this.nickname = payload.nickname || ''
      this.role = payload.role
      localStorage.setItem('token', this.token)
      localStorage.setItem('userId', String(this.userId))
      localStorage.setItem('username', this.username)
      localStorage.setItem('nickname', this.nickname)
      localStorage.setItem('role', this.role)
    },
    setNickname(nickname) {
      this.nickname = nickname
      localStorage.setItem('nickname', this.nickname)
    },
    logout() {
      this.token = ''
      this.userId = 0
      this.username = ''
      this.nickname = ''
      this.role = ''
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      localStorage.removeItem('username')
      localStorage.removeItem('nickname')
      localStorage.removeItem('role')
    }
  }
})
