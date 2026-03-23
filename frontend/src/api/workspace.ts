import { request } from './client'
import type { ApiResponse, DashboardWorkspace } from '../types/api'

export const fetchDashboardWorkspace = () =>
  request<ApiResponse<DashboardWorkspace>>({
    url: '/workspace/dashboard',
    method: 'GET'
  })
