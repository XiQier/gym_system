import { request } from './client'
import type { ApiResponse, PageResponse, PlanItem, PlanActionItem } from '../types/api'

export interface PlanItemQuery {
  planId: number
}

export interface PlanItemCreatePayload {
  planId: number
  exercise: string
  sets: number
  reps: number
  intensity?: string
  note?: string
}

export interface PlanItemUpdatePayload {
  exercise?: string
  sets?: number
  reps?: number
  intensity?: string
  note?: string
}

export interface PlanQuery {
  page: number
  size: number
  status?: string
}

export interface PlanCreatePayload {
  memberId: number
  coachId: number
  title: string
  startDate: string
  totalWeeks: number
  goal?: string
}

export interface PlanUpdatePayload {
  status?: 'ACTIVE' | 'PAUSED' | 'COMPLETED' | 'ARCHIVED'
  note?: string
  progressWeek?: number
  goal?: string
  endDate?: string
}

export const fetchPlans = (params: PlanQuery) =>
  request<ApiResponse<PageResponse<PlanItem>>>({
    url: '/plans',
    method: 'GET',
    params
  })

export const createPlan = (payload: PlanCreatePayload) =>
  request<ApiResponse<{ id: number }>>({
    url: '/plans',
    method: 'POST',
    data: payload
  })

export const updatePlan = (id: number, payload: PlanUpdatePayload) =>
  request<ApiResponse<boolean>>({
    url: `/plans/${id}`,
    method: 'PUT',
    data: payload
  })

export const fetchPlanItems = (params: PlanItemQuery) =>
  request<ApiResponse<PlanActionItem[]>>({
    url: '/plan-items',
    method: 'GET',
    params
  })

export const createPlanItem = (payload: PlanItemCreatePayload) =>
  request<ApiResponse<{ id: number }>>({
    url: '/plan-items',
    method: 'POST',
    data: payload
  })

export const updatePlanItem = (id: number, payload: PlanItemUpdatePayload) =>
  request<ApiResponse<boolean>>({
    url: `/plan-items/${id}`,
    method: 'PUT',
    data: payload
  })

export const deletePlanItem = (id: number) =>
  request<ApiResponse<boolean>>({
    url: `/plan-items/${id}`,
    method: 'DELETE'
  })
