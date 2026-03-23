<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { required, phoneRule, useFormValidation } from '../../composables/useFormValidation'

const router = useRouter()
const authStore = useAuthStore()
const form = reactive({
  phone: '',
  password: ''
})
const remember = ref(false)
const loading = ref(false)
const submitError = ref('')

const { errors, validate, clearErrors } = useFormValidation(form, {
  phone: [required('手机号'), phoneRule()],
  password: [required('密码')]
})

const handleLogin = async () => {
  submitError.value = ''
  clearErrors()
  if (!validate()) return
  loading.value = true
  try {
    await authStore.login(form.phone, form.password, remember.value)
    window.dispatchEvent(
      new CustomEvent('app:success', {
        detail: '登录成功'
      })
    )
    await router.push({ name: 'dashboard' })
  } catch (error) {
    submitError.value = error instanceof Error ? error.message : '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-view">
    <h2>登录账户</h2>
    <p class="subtitle">继续管理会员体测数据与训练计划。</p>

    <form class="form" @submit.prevent="handleLogin">
      <label>
        手机号
        <input v-model="form.phone" type="text" placeholder="请输入手机号" />
        <span v-if="errors.phone" class="error">{{ errors.phone }}</span>
      </label>
      <label>
        密码
        <input v-model="form.password" type="password" placeholder="请输入密码" />
        <span v-if="errors.password" class="error">{{ errors.password }}</span>
      </label>
      <div class="row">
        <label class="checkbox">
          <input v-model="remember" type="checkbox" />
          记住我
        </label>
        <RouterLink to="/auth/forgot">忘记密码？</RouterLink>
      </div>
      <p v-if="submitError" class="submit-error">{{ submitError }}</p>
      <button type="submit" class="primary" :disabled="loading">{{ loading ? '登录中...' : '登录' }}</button>
    </form>

    <div class="footer">
      还没有账号？<RouterLink to="/auth/register">立即注册</RouterLink>
    </div>
  </div>
</template>

<style scoped>
.auth-view {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

h2 {
  margin: 0;
  font-size: 28px;
  color: #0f172a;
}

.subtitle {
  margin: 0;
  color: #64748b;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

label {
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 14px;
  color: #475569;
}

input {
  border: 1px solid #e2e8f0;
  padding: 10px 12px;
  border-radius: 10px;
  font-size: 14px;
}

.row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: #64748b;
}

.checkbox {
  display: flex;
  align-items: center;
  gap: 8px;
}

.primary {
  background: #2563eb;
  color: #ffffff;
  border: none;
  border-radius: 12px;
  padding: 12px;
  font-weight: 600;
  cursor: pointer;
}

.primary:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.error {
  color: #ef4444;
  font-size: 12px;
}

.submit-error {
  margin: 0;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid #fecaca;
  background: #fff1f2;
  color: #b91c1c;
  font-size: 13px;
}

.footer {
  text-align: center;
  font-size: 14px;
  color: #64748b;
}
</style>
