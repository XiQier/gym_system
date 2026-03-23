import { request } from './client'
import type { ApiResponse, LoginResponse } from '../types/api'

export interface LoginPayload {
  phone: string
  password: string
}

export interface RegisterPayload {
  name: string
  phone: string
  role: 'COACH' | 'ADMIN' | 'MEMBER'
  password: string
  confirmPassword: string
}

export interface ResetPasswordPayload {
  phone: string
  code: string
  newPassword: string
  confirmPassword: string
}

export const login = (payload: LoginPayload) =>
  request<ApiResponse<LoginResponse>>({
    url: '/auth/login',
    method: 'POST',
    data: payload
  })

export const register = (payload: RegisterPayload) =>
  request<ApiResponse<{ id: number; name: string; role: string }>>({
    url: '/auth/register',
    method: 'POST',
    data: payload
  })

export const sendResetCode = (phone: string) =>
  request<ApiResponse<{ cooldown: number }>>({
    url: '/auth/password/code',
    method: 'POST',
    data: { phone }
  })

export const resetPassword = (payload: ResetPasswordPayload) =>
  request<ApiResponse<boolean>>({
    url: '/auth/password/reset',
    method: 'PUT',
    data: payload
  })
