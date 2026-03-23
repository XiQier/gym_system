import { computed, reactive } from 'vue'

export type FormRule = (value: string) => string | null

export const required = (label: string): FormRule => (value) =>
  value?.trim() ? null : `${label}不能为空`

export const minLength = (label: string, length: number): FormRule => (value) =>
  value?.length >= length ? null : `${label}至少 ${length} 位`

export const phoneRule = (): FormRule => (value) =>
  /^1\d{10}$/.test(value) ? null : '手机号格式不正确'

export const useFormValidation = <T extends Record<string, string>>(
  form: T,
  rules: Partial<Record<keyof T, FormRule[]>>
) => {
  const errors = reactive({} as Record<keyof T, string | null>)

  const validate = () => {
    let valid = true
    ;(Object.keys(rules) as (keyof T)[]).forEach((key) => {
      const value = String(form[key] ?? '')
      const ruleList = rules[key] ?? []
      const error = ruleList.map((rule) => rule(value)).find((message) => message)
      ;(errors as Record<keyof T, string | null>)[key] = error || null
      if (error) valid = false
    })
    return valid
  }

  const clearErrors = () => {
    ;(Object.keys(form) as (keyof T)[]).forEach((key) => {
      ;(errors as Record<keyof T, string | null>)[key] = null
    })
  }

  const isValid = computed(() => Object.values(errors).every((error) => !error))

  return { errors, validate, clearErrors, isValid }
}
