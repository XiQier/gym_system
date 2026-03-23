import { request } from './client'
import type { ApiResponse, MemberDetail, MemberItem, PageResponse } from '../types/api'

export interface MemberQuery {
  page: number
  size: number
  keyword?: string
  status?: string
}

export interface MemberCreatePayload {
  name: string
  phone: string
  gender: 'MALE' | 'FEMALE'
  birthday: string
  level: string
  source: string
  userId?: number
}

export interface MemberUpdatePayload {
  name?: string
  phone?: string
  level?: string
  goal?: string
  targetBodyFat?: number
}

export const fetchMembers = (params: MemberQuery) =>
  request<ApiResponse<PageResponse<MemberItem>>>({
    url: '/members',
    method: 'GET',
    params
  })

export const createMember = (payload: MemberCreatePayload) =>
  request<ApiResponse<{ id: number }>>({
    url: '/members',
    method: 'POST',
    data: payload
  })

export const fetchMemberDetail = (id: number) =>
  request<ApiResponse<MemberDetail>>({
    url: `/members/${id}`,
    method: 'GET'
  })

export const updateMember = (id: number, payload: MemberUpdatePayload) =>
  request<ApiResponse<boolean>>({
    url: `/members/${id}`,
    method: 'PUT',
    data: payload
  })
