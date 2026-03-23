<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../../api/auth'
import { required, phoneRule, minLength, useFormValidation } from '../../composables/useFormValidation'

const router = useRouter()
const form = reactive({
  name: '',
  phone: '',
  role: 'COACH',
  password: '',
  confirmPassword: ''
})
const loading = ref(false)

const { errors, validate, clearErrors } = useFormValidation(form, {
  name: [required('真实姓名')],
  phone: [required('手机号'), phoneRule()],
  role: [required('身份')],
  password: [required('密码'), minLength('密码', 6)],
  confirmPassword: [required('确认密码')]
})

const handleRegister = async () => {
  clearErrors()
  if (!validate()) return
  if (form.password !== form.confirmPassword) {
    errors.confirmPassword = '两次密码不一致'
    return
  }
  loading.value = true
  try {
    await register({
      name: form.name,
      phone: form.phone,
      role: form.role as 'COACH' | 'ADMIN' | 'MEMBER',
      password: form.password,
      confirmPassword: form.confirmPassword
    })
    router.push('/auth/login')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-view">
    <h2>创建账号</h2>
    <p class="subtitle">完善信息后即可开始管理会员数据。</p>

    <form class="form" @submit.prevent="handleRegister">
      <label>
        真实姓名
        <input v-model="form.name" type="text" placeholder="请输入姓名" />
        <span v-if="errors.name" class="error">{{ errors.name }}</span>
      </label>
      <label>
        手机号
        <input v-model="form.phone" type="text" placeholder="请输入手机号" />
        <span v-if="errors.phone" class="error">{{ errors.phone }}</span>
      </label>
      <label>
        身份选择
        <select v-model="form.role">
          <option value="COACH">私教</option>
          <option value="ADMIN">管理员</option>
          <option value="MEMBER">会员</option>
        </select>
        <span v-if="errors.role" class="error">{{ errors.role }}</span>
      </label>
      <label>
        密码
        <input v-model="form.password" type="password" placeholder="设置登录密码" />
        <span v-if="errors.password" class="error">{{ errors.password }}</span>
      </label>
      <label>
        确认密码
        <input v-model="form.confirmPassword" type="password" placeholder="再次输入密码" />
        <span v-if="errors.confirmPassword" class="error">{{ errors.confirmPassword }}</span>
      </label>
      <button type="submit" class="primary" :disabled="loading">
        {{ loading ? '提交中' : '注册并进入' }}
      </button>
    </form>

    <div class="footer">
      已有账号？<RouterLink to="/auth/login">返回登录</RouterLink>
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

input,
select {
  border: 1px solid #e2e8f0;
  padding: 10px 12px;
  border-radius: 10px;
  font-size: 14px;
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

.error {
  color: #ef4444;
  font-size: 12px;
}
</style>
