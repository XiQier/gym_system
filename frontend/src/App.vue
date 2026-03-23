<script setup lang="ts">
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth'

type NotificationType = 'error' | 'warning' | 'success' | 'info'

const router = useRouter()
const authStore = useAuthStore()
const notifications = ref<{ id: number; type: NotificationType; message: string }[]>([])

const pushNotification = (message: string, type: NotificationType = 'warning') => {
  const id = Date.now() + Math.floor(Math.random() * 1000)
  notifications.value.push({ id, type, message })
  setTimeout(() => {
    notifications.value = notifications.value.filter((item) => item.id !== id)
  }, 4000)
}

const handleUnauthorized = (event: Event) => {
  const detail = (event as CustomEvent<string>).detail
  authStore.logout()
  pushNotification(detail || '登录已过期，请重新登录', 'error')
  router.push('/auth/login')
}

const handleForbidden = (event: Event) => {
  const detail = (event as CustomEvent<string>).detail
  pushNotification(detail || '无权限访问该资源', 'warning')
}

const handleSuccess = (event: Event) => {
  const detail = (event as CustomEvent<string>).detail
  if (detail) pushNotification(detail, 'success')
}

const handleError = (event: Event) => {
  const detail = (event as CustomEvent<string>).detail
  pushNotification(detail || '请求失败，请稍后重试', 'error')
}

onMounted(() => {
  window.addEventListener('app:unauthorized', handleUnauthorized)
  window.addEventListener('app:forbidden', handleForbidden)
  window.addEventListener('app:success', handleSuccess)
  window.addEventListener('app:error', handleError)
})

onBeforeUnmount(() => {
  window.removeEventListener('app:unauthorized', handleUnauthorized)
  window.removeEventListener('app:forbidden', handleForbidden)
  window.removeEventListener('app:success', handleSuccess)
  window.removeEventListener('app:error', handleError)
})
</script>

<template>
  <div class="app-shell">
    <div class="toast-container">
      <div v-for="item in notifications" :key="item.id" class="toast" :class="item.type">
        {{ item.message }}
      </div>
    </div>
    <RouterView />
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
}

.toast-container {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  gap: 8px;
  z-index: 1000;
}

.toast {
  background: #ffffff;
  padding: 10px 16px;
  border-radius: 999px;
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.12);
  font-weight: 600;
  color: #1e293b;
  min-width: 220px;
  text-align: center;
}

.toast.error {
  border: 1px solid #fecaca;
  color: #b91c1c;
  background: #fff1f2;
}

.toast.warning {
  border: 1px solid #fde68a;
  color: #92400e;
  background: #fffbeb;
}

.toast.success {
  border: 1px solid #bbf7d0;
  color: #15803d;
  background: #f0fdf4;
}

.toast.info {
  border: 1px solid #bae6fd;
  color: #0369a1;
  background: #f0f9ff;
}
</style>
