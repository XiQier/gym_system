import client, { request } from './client'
import type { ApiResponse, MeasurementItem, PageResponse } from '../types/api'

export interface MeasurementQuery {
  page: number
  size: number
  keyword?: string
  from?: string
  to?: string
}

export interface MeasurementCreatePayload {
  memberId: number
  date: string
  weight: number
  bodyFat: number
  muscleMass: number
  bmi?: number
  waistline?: number
}

export const fetchMeasurements = (params: MeasurementQuery) =>
  request<ApiResponse<PageResponse<MeasurementItem>>>({
    url: '/measurements',
    method: 'GET',
    params
  })

export const createMeasurement = (payload: MeasurementCreatePayload) =>
  request<ApiResponse<{ id: number }>>({
    url: '/measurements',
    method: 'POST',
    data: payload
  })

export const fetchMemberMeasurements = (memberId: number) =>
  request<ApiResponse<MeasurementItem[]>>({
    url: `/members/${memberId}/measurements`,
    method: 'GET'
  })

export const importMeasurementsCsv = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request<ApiResponse<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/measurements/import',
    method: 'POST',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const importMeasurementsExcel = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request<ApiResponse<{ successCount: number; failCount: number; errors: string[] }>>({
    url: '/measurements/import/excel',
    method: 'POST',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

const resolveFilename = (contentDisposition?: string) => {
  if (!contentDisposition) return 'measurements.csv'

  const encodedMatch = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i)
  if (encodedMatch?.[1]) {
    return decodeURIComponent(encodedMatch[1])
  }

  const plainMatch = contentDisposition.match(/filename="?([^"]+)"?/i)
  return plainMatch?.[1] ?? 'measurements.csv'
}

export const exportMeasurementsCsv = async (params?: { from?: string; to?: string }) => {
  const response = await client.request<Blob>({
    url: '/measurements/export',
    method: 'GET',
    params,
    responseType: 'blob'
  })

  return {
    blob: response.data,
    filename: resolveFilename(response.headers['content-disposition'])
  }
}

export const updateMeasurement = (id: number, payload: Partial<MeasurementItem>) =>
  request<ApiResponse<boolean>>({
    url: `/measurements/${id}`,
    method: 'PUT',
    data: payload
  })

export const deleteMeasurement = (id: number) =>
  request<ApiResponse<boolean>>({
    url: `/measurements/${id}`,
    method: 'DELETE'
  })
