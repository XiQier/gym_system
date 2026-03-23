<script setup lang="ts">
import { reactive, ref } from 'vue'
import { resetPassword, sendResetCode } from '../../api/auth'

const form = reactive({
  phone: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})
const cooldown = ref(0)
const loading = ref(false)

const handleSendCode = async () => {
  if (!form.phone) return
  try {
    const response = await sendResetCode(form.phone)
    cooldown.value = response.data.cooldown
  } catch {
    cooldown.value = 60
  }
}

const handleReset = async () => {
  loading.value = true
  try {
    await resetPassword({
      phone: form.phone,
      code: form.code,
      newPassword: form.newPassword,
      confirmPassword: form.confirmPassword
    })
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-view">
    <h2>找回密码</h2>
    <p class="subtitle">通过短信验证重置登录密码。</p>

    <form class="form" @submit.prevent="handleReset">
      <label>
        手机号
        <input v-model="form.phone" type="text" placeholder="请输入注册手机号" />
      </label>
      <label>
        验证码
        <div class="code-row">
          <input v-model="form.code" type="text" placeholder="6 位验证码" />
          <button type="button" class="secondary" @click="handleSendCode">
            {{ cooldown > 0 ? `${cooldown}s` : '发送验证码' }}
          </button>
        </div>
      </label>
      <label>
        新密码
        <input v-model="form.newPassword" type="password" placeholder="设置新密码" />
      </label>
      <label>
        确认新密码
        <input v-model="form.confirmPassword" type="password" placeholder="再次输入新密码" />
      </label>
      <button type="submit" class="primary" :disabled="loading">
        {{ loading ? '处理中' : '确认重置' }}
      </button>
    </form>

    <div class="footer">
      已想起密码？<RouterLink to="/auth/login">返回登录</RouterLink>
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

.code-row {
  display: flex;
  gap: 10px;
}

.secondary {
  border: 1px solid #cbd5f5;
  background: #f8fafc;
  border-radius: 10px;
  padding: 8px 12px;
  cursor: pointer;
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

.footer {
  text-align: center;
  font-size: 14px;
  color: #64748b;
}
</style>
