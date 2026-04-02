import { defineStore } from 'pinia'
import http from '../api/http'

export const useAnnouncementStore = defineStore('announcement', {
  state: () => ({
    unreadCount: 0,
    latest: []
  }),
  actions: {
    async refreshUnreadCount() {
      const res = await http.get('/api/student/announcements/unread-count')
      this.unreadCount = res.data.count
    },
    async fetchLatest(onlyUnread = false) {
      const res = await http.get('/api/student/announcements', {
        params: { onlyUnread: onlyUnread ? 1 : 0 }
      })
      this.latest = res.data
      return this.latest
    },
    async markRead(id) {
      await http.post(`/api/student/announcements/${id}/read`)
      await this.refreshUnreadCount()
    }
  }
})
