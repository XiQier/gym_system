import { defineStore } from 'pinia'
import {
  createPlan,
  createPlanItem,
  deletePlanItem,
  fetchPlanItems,
  fetchPlans,
  updatePlan,
  updatePlanItem
} from '../api/plans'
import type { PageResponse, PlanActionItem, PlanItem } from '../types/api'

interface PlanState {
  list: PlanItem[]
  page: PageResponse<PlanItem> | null
  loading: boolean
  itemsByPlan: Record<number, PlanActionItem[]>
}

export const usePlanStore = defineStore('plans', {
  state: (): PlanState => ({
    list: [],
    page: null,
    loading: false,
    itemsByPlan: {}
  }),
  actions: {
    async loadPlans(params: { page: number; size: number; status?: string }) {
      this.loading = true
      try {
        const response = await fetchPlans(params)
        this.list = response.data.items
        this.page = response.data
      } finally {
        this.loading = false
      }
    },
    async addPlan(payload: Parameters<typeof createPlan>[0]) {
      const response = await createPlan(payload)
      return response.data
    },
    async updatePlan(id: number, payload: Parameters<typeof updatePlan>[1]) {
      const response = await updatePlan(id, payload)
      return response.data
    },
    async archivePlan(id: number, note?: string) {
      const response = await updatePlan(id, { status: 'ARCHIVED', note })
      return response.data
    },
    async loadPlanItems(planId: number) {
      const response = await fetchPlanItems({ planId })
      this.itemsByPlan[planId] = response.data
      return response.data
    },
    async addPlanItem(payload: Parameters<typeof createPlanItem>[0]) {
      const response = await createPlanItem(payload)
      return response.data
    },
    async updatePlanItem(id: number, payload: Parameters<typeof updatePlanItem>[1]) {
      const response = await updatePlanItem(id, payload)
      return response.data
    },
    async deletePlanItem(id: number) {
      const response = await deletePlanItem(id)
      return response.data
    }
  }
})
