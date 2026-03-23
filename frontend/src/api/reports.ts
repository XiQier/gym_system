import { request } from './client'
import type { ApiResponse, CompareReport, ReportOverview, TrendSeries } from '../types/api'

export const fetchOverview = () =>
  request<ApiResponse<ReportOverview>>({
    url: '/reports/overview',
    method: 'GET'
  })

export const fetchBodyFatTrend = (range: string) =>
  request<ApiResponse<TrendSeries>>({
    url: '/reports/body-fat-trend',
    method: 'GET',
    params: { range }
  })

export const fetchMemberActivity = () =>
  request<ApiResponse<TrendSeries>>({
    url: '/reports/member-activity',
    method: 'GET'
  })

export const fetchCompareReport = (params: {
  memberId: number
  from: string
  to: string
  compareFrom: string
  compareTo: string
}) =>
  request<ApiResponse<CompareReport>>({
    url: '/reports/compare',
    method: 'GET',
    params
  })
