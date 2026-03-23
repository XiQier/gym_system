import { defineStore } from 'pinia'
import { createMember, fetchMemberDetail, fetchMembers, updateMember } from '../api/members'
import type { MemberDetail, MemberItem, PageResponse } from '../types/api'

interface MemberState {
  list: MemberItem[]
  detail: MemberDetail | null
  page: PageResponse<MemberItem> | null
  loading: boolean
}

export const useMemberStore = defineStore('members', {
  state: (): MemberState => ({
    list: [],
    detail: null,
    page: null,
    loading: false
  }),
  actions: {
    async loadMembers(params: { page: number; size: number; keyword?: string; status?: string }) {
      this.loading = true
      try {
        const response = await fetchMembers(params)
        this.list = response.data.items
        this.page = response.data
      } finally {
        this.loading = false
      }
    },
    async loadMemberDetail(id: number) {
      this.loading = true
      try {
        const response = await fetchMemberDetail(id)
        this.detail = response.data
      } finally {
        this.loading = false
      }
    },
    async addMember(payload: Parameters<typeof createMember>[0]) {
      const response = await createMember(payload)
      return response.data
    },
    async updateMemberDetail(id: number, payload: Parameters<typeof updateMember>[1]) {
      const response = await updateMember(id, payload)
      return response.data
    }
  }
})
