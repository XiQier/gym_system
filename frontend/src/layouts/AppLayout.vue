<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

interface NavItem {
  to: string
  label: string
  hint: string
}

const router = useRouter()
const authStore = useAuthStore()
const isSidebarOpen = ref(false)

const displayName = computed(() => authStore.user?.name || '未命名用户')
const role = computed(() => authStore.user?.role || 'COACH')
const roleLabel = computed(() => {
  if (role.value === 'ADMIN') return '管理员'
  if (role.value === 'MEMBER') return '会员'
  return '私教'
})
const roleDescription = computed(() => {
  if (role.value === 'ADMIN') return '运营监控、账户治理与业务配置'
  if (role.value === 'MEMBER') return '查看体测走势、计划执行与个人提醒'
  return '会员跟进、训练排程与体测干预'
})
const avatarText = computed(() => displayName.value.slice(0, 2).toUpperCase())

const navItems = computed<NavItem[]>(() => {
  const common: NavItem[] = [
    { to: '/', label: '角色工作台', hint: '聚合待办、提醒与洞察' },
    { to: '/members', label: role.value === 'MEMBER' ? '我的档案' : '会员中心', hint: '档案、分层与跟进进度' },
    { to: '/measurements', label: '体测管理', hint: '记录、导入导出与异常追踪' },
    { to: '/plans', label: '训练计划', hint: '计划编排、动作库与执行状态' },
    { to: '/reports', label: '数据分析', hint: '趋势、对比与经营洞察' }
  ]
  return common
})

const closeSidebar = () => {
  isSidebarOpen.value = false
}

const toggleSidebar = () => {
  isSidebarOpen.value = !isSidebarOpen.value
}

const handleLogout = () => {
  authStore.logout()
  router.push('/auth/login')
}
</script>

<template>
  <div class="app-layout">
    <div v-if="isSidebarOpen" class="sidebar-overlay" @click="closeSidebar"></div>

    <aside class="sidebar" :class="{ open: isSidebarOpen }">
      <div class="brand-card panel-card">
        <div class="brand-mark">GN</div>
        <div>
          <strong>Gym Nexus</strong>
          <p>三端数据协同工作台</p>
        </div>
      </div>

      <div class="role-card">
        <span class="pill pill-primary">{{ roleLabel }}</span>
        <strong>{{ displayName }}</strong>
        <p>{{ roleDescription }}</p>
      </div>

      <nav class="nav-list">
        <RouterLink
          v-for="item in navItems"
          :key="item.to"
          :to="item.to"
          class="nav-item"
          @click="closeSidebar"
        >
          <div>
            <strong>{{ item.label }}</strong>
            <p>{{ item.hint }}</p>
          </div>
          <span class="nav-arrow">/</span>
        </RouterLink>
      </nav>

      <div class="sidebar-footer">
        <div class="identity-card">
          <div class="avatar">{{ avatarText }}</div>
          <div>
            <strong>{{ displayName }}</strong>
            <p>{{ authStore.user?.phone }}</p>
          </div>
        </div>
        <button class="ghost-button" type="button" @click="handleLogout">退出登录</button>
      </div>
    </aside>

    <main class="main-content">
      <header class="topbar">
        <div class="topbar-left">
          <button class="ghost-button menu-button" type="button" @click="toggleSidebar">菜单</button>
          <div>
            <span class="eyebrow">Role-aware workspace</span>
            <h1>{{ roleLabel }}工作台</h1>
          </div>
        </div>
        <div class="topbar-actions">
          <div class="signal-card">
            <span class="signal-dot"></span>
            数据接口已连通
          </div>
          <RouterLink class="app-button" to="/reports">查看分析驾驶舱</RouterLink>
        </div>
      </header>

      <section class="content-area">
        <RouterView />
      </section>
    </main>
  </div>
</template>

<style scoped>
.app-layout {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  min-height: 100vh;
}

.sidebar {
  position: sticky;
  top: 0;
  height: 100vh;
  padding: 24px 20px;
  display: flex;
  flex-direction: column;
  gap: 18px;
  overflow-y: auto;
  overscroll-behavior: contain;
  -webkit-overflow-scrolling: touch;
  background:
    linear-gradient(180deg, rgba(31, 41, 55, 0.98), rgba(17, 24, 39, 0.98)),
    radial-gradient(circle at top left, rgba(249, 115, 22, 0.28), transparent 30%);
  color: #f8fafc;
}

.sidebar-overlay {
  display: none;
}

.brand-card {
  padding: 18px;
  display: flex;
  align-items: center;
  gap: 14px;
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.1);
}

.brand-mark {
  width: 48px;
  height: 48px;
  border-radius: 16px;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #f97316, #22c55e);
  font-family: 'Fira Code', monospace;
  font-weight: 700;
  color: white;
}

.brand-card strong {
  display: block;
  font-size: 1rem;
}

.brand-card p,
.role-card p,
.identity-card p,
.nav-item p {
  margin: 4px 0 0;
  color: rgba(226, 232, 240, 0.7);
  font-size: 0.9rem;
}

.role-card {
  padding: 18px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.role-card strong {
  display: block;
  margin-top: 14px;
  font-size: 1.1rem;
}

.nav-list {
  display: grid;
  gap: 10px;
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding-right: 4px;
}

.nav-item {
  padding: 16px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  border: 1px solid transparent;
  background: rgba(255, 255, 255, 0.03);
  transition: background-color 0.2s ease, border-color 0.2s ease, transform 0.2s ease;
}

.nav-item strong {
  display: block;
  color: #f8fafc;
}

.nav-item:hover,
.nav-item.router-link-active {
  background: rgba(255, 255, 255, 0.09);
  border-color: rgba(249, 115, 22, 0.28);
  transform: translateX(2px);
}

.nav-arrow {
  color: rgba(248, 250, 252, 0.48);
  font-family: 'Fira Code', monospace;
}

.sidebar-footer {
  display: grid;
  gap: 14px;
  padding-top: 4px;
}

.identity-card {
  padding: 14px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  background: rgba(255, 255, 255, 0.06);
}

.identity-card strong {
  display: block;
  color: #f8fafc;
}

.avatar {
  width: 42px;
  height: 42px;
  border-radius: 14px;
  display: grid;
  place-items: center;
  background: rgba(249, 115, 22, 0.18);
  color: #fed7aa;
  font-family: 'Fira Code', monospace;
  font-weight: 700;
}

.main-content {
  min-width: 0;
  padding: 24px;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 18px 20px;
  border-radius: 26px;
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(148, 163, 184, 0.18);
  backdrop-filter: blur(16px);
  box-shadow: var(--shadow-md);
}

.topbar-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.eyebrow {
  display: inline-block;
  color: var(--primary-strong);
  font-size: 12px;
  font-family: 'Fira Code', monospace;
  text-transform: uppercase;
  letter-spacing: 0.08em;
}

.topbar h1 {
  margin: 6px 0 0;
  font-size: 1.5rem;
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.signal-card {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: 999px;
  background: rgba(22, 163, 74, 0.08);
  color: #166534;
  font-size: 0.9rem;
}

.signal-dot {
  width: 10px;
  height: 10px;
  border-radius: 999px;
  background: #22c55e;
  box-shadow: 0 0 0 6px rgba(34, 197, 94, 0.16);
}

.menu-button {
  display: none;
}

.content-area {
  padding-top: 24px;
}

@media (max-width: 1180px) {
  .app-layout {
    grid-template-columns: 1fr;
  }

  .sidebar {
    position: fixed;
    left: 0;
    top: 0;
    width: min(320px, 88vw);
    z-index: 40;
    transform: translateX(-100%);
    transition: transform 0.22s ease;
  }

  .sidebar.open {
    transform: translateX(0);
  }

  .sidebar-overlay {
    display: block;
    position: fixed;
    inset: 0;
    z-index: 30;
    background: rgba(15, 23, 42, 0.4);
  }

  .menu-button {
    display: inline-flex;
  }
}

@media (max-width: 768px) {
  .main-content {
    padding: 16px;
  }

  .topbar {
    padding: 16px;
    flex-direction: column;
    align-items: flex-start;
  }

  .topbar-actions {
    width: 100%;
  }
}
</style>