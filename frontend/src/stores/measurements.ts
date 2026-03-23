import { defineStore } from 'pinia'
import {
  createMeasurement,
  deleteMeasurement,
  exportMeasurementsCsv,
  fetchMeasurements,
  fetchMemberMeasurements,
  importMeasurementsCsv,
  importMeasurementsExcel,
  updateMeasurement
} from '../api/measurements'
import type { MeasurementItem, PageResponse } from '../types/api'

interface MeasurementState {
  list: MeasurementItem[]
  memberList: MeasurementItem[]
  page: PageResponse<MeasurementItem> | null
  loading: boolean
}

export const useMeasurementStore = defineStore('measurements', {
  state: (): MeasurementState => ({
    list: [],
    memberList: [],
    page: null,
    loading: false
  }),
  actions: {
    async loadMeasurements(params: { page: number; size: number; keyword?: string; from?: string; to?: string }) {
      this.loading = true
      try {
        const response = await fetchMeasurements(params)
        this.list = response.data.items
        this.page = response.data
      } finally {
        this.loading = false
      }
    },
    async loadMemberMeasurements(memberId: number) {
      this.loading = true
      try {
        const response = await fetchMemberMeasurements(memberId)
        this.memberList = response.data
      } finally {
        this.loading = false
      }
    },
    async addMeasurement(payload: Parameters<typeof createMeasurement>[0]) {
      const response = await createMeasurement(payload)
      return response.data
    },
    async importCsv(file: File) {
      const response = await importMeasurementsCsv(file)
      return response.data
    },
    async importExcel(file: File) {
      const response = await importMeasurementsExcel(file)
      return response.data
    },
    async exportCsv(params?: { from?: string; to?: string }) {
      return exportMeasurementsCsv(params)
    },
    async updateMeasurement(id: number, payload: Partial<MeasurementItem>) {
      const response = await updateMeasurement(id, payload)
      return response.data
    },
    async deleteMeasurement(id: number) {
      const response = await deleteMeasurement(id)
      return response.data
    }
  }
})
