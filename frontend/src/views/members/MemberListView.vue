<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useAuthStore } from '../../stores/auth'
import { useMemberStore } from '../../stores/members'
import AppModal from '../../components/AppModal.vue'
import { phoneRule, required, useFormValidation } from '../../composables/useFormValidation'
import type { MemberItem } from '../../types/api'

const authStore = useAuthStore()
const store = useMemberStore()

const filters = reactive({
  keyword: '',
  status: 'ALL'
})

const showCreateModal = ref(false)
const form = reactive({
  name: '',
  phone: '',
  gender: 'FEMALE',
  birthday: '',
  level: '',
  source: '',
  userId: ''
})

const { errors, validate, clearErrors } = useFormValidation(form, {
  name: [required('姓名')],
  phone: [required('手机号'), phoneRule()],
  gender: [required('性别')],
  birthday: [required('生日')],
  level: [required('会员等级')],
  source: [required('来源')]
})

const members = computed(() => store.list)
const role = computed(() => authStore.user?.role || 'COACH')
const roleLabel = computed(() => {
  if (role.value === 'ADMIN') return '管理员视角'
  if (role.value === 'MEMBER') return '我的档案中心'
  return '私教会员池'
})
const totalMembers = computed(() => store.page?.total || members.value.length)
const pendingMembers = computed(() => members.value.filter((item) => item.status === 'PENDING').length)
const alertMembers = computed(() => members.value.filter((item) => item.status === 'ALERT').length)
const normalMembers = computed(() => members.value.filter((item) => item.status === 'NORMAL').length)

const heroSummary = computed(() => {
  if (role.value === 'MEMBER') {
    return '把你的个人目标、最新体测和计划执行放在同一个入口，便于自助查看和与私教对齐。'
  }
  if (role.value === 'ADMIN') {
    return '这里不仅管理会员档案，还承担分层、来源、风险状态和服务分配的经营视角。'
  }
  return '这里不是简单名单，而是你跟进会员、识别风险和推进续课的核心工作区。'
})

const statusLabel = (status: MemberItem['status']) => {
  if (status === 'NORMAL') return '状态稳定'
  if (status === 'PENDING') return '待复测'
  return '重点跟进'
}

const statusClass = (status: MemberItem['status']) => {
  if (status === 'NORMAL') return 'pill-success'
  if (status === 'PENDING') return 'pill-warning'
  return 'pill-danger'
}

const memberStage = (member: MemberItem) => {
  if (member.status === 'ALERT') return '干预窗口期'
  if (member.status === 'PENDING') return '复测待安排'
  return '可持续推进'
}

const loadMembers = async () => {
  await store.loadMembers({
    page: 1,
    size: 20,
    keyword: filters.keyword || undefined,
    status: filters.status
  })
}

const openCreateModal = () => {
  clearErrors()
  showCreateModal.value = true
}

const resetForm = () => {
  form.name = ''
  form.phone = ''
  form.gender = 'FEMALE'
  form.birthday = ''
  form.level = ''
  form.source = ''
  form.userId = ''
}

const handleCreate = async () => {
  clearErrors()
  if (!validate()) return
  await store.addMember({
    name: form.name,
    phone: form.phone,
    gender: form.gender as 'MALE' | 'FEMALE',
    birthday: form.birthday,
    level: form.level,
    source: form.source,
    userId: form.userId ? Number(form.userId) : undefined
  })
  showCreateModal.value = false
  resetForm()
  await loadMembers()
}

onMounted(loadMembers)
</script>

<template>
  <div class="page-shell">
    <section class="page-hero">
      <h2>{{ roleLabel }}</h2>
      <p>{{ heroSummary }}</p>
      <div class="page-hero-meta">
        <span class="hero-chip">当前名单 {{ totalMembers }} 人</span>
        <span class="hero-chip">待复测 {{ pendingMembers }} 人</span>
        <span class="hero-chip">重点跟进 {{ alertMembers }} 人</span>
      </div>
    </section>

    <section class="metrics-grid">
      <article class="metric-card" data-tone="primary">
        <span class="metric-label">当前名单规模</span>
        <strong>{{ totalMembers }}</strong>
        <span class="metric-hint">已按三端权限筛过可见范围</span>
      </article>
      <article class="metric-card" data-tone="success">
        <span class="metric-label">状态稳定</span>
        <strong>{{ normalMembers }}</strong>
        <span class="metric-hint">训练和体测节奏相对稳定</span>
      </article>
      <article class="metric-card" data-tone="warning">
        <span class="metric-label">待复测</span>
        <strong>{{ pendingMembers }}</strong>
        <span class="metric-hint">适合安排下一次体测和计划更新</span>
      </article>
      <article class="metric-card" data-tone="danger">
        <span class="metric-label">重点跟进</span>
        <strong>{{ alertMembers }}</strong>
        <span class="metric-hint">需要主动联系、复盘和调整</span>
      </article>
    </section>

    <section class="panel-card section-card">
      <div class="section-header">
        <div>
          <h3>会员运营筛选台</h3>
          <p>把搜索、状态筛选和档案新增放在一个操作区，减少页面跳转。</p>
        </div>
        <div class="toolbar-actions">
          <button class="ghost-button" type="button" @click="loadMembers">刷新名单</button>
          <button v-if="role !== 'MEMBER'" class="app-button" type="button" @click="openCreateModal">新增会员档案</button>
        </div>
      </div>
      <div class="filter-grid">
        <label class="field">
          <span>关键词</span>
          <input v-model="filters.keyword" type="text" placeholder="搜索姓名或手机号" />
        </label>
        <label class="field">
          <span>状态</span>
          <select v-model="filters.status">
            <option value="ALL">全部状态</option>
            <option value="NORMAL">状态稳定</option>
            <option value="PENDING">待复测</option>
            <option value="ALERT">重点跟进</option>
          </select>
        </label>
        <div class="filter-action">
          <button class="app-button" type="button" @click="loadMembers">应用筛选</button>
        </div>
      </div>
    </section>

    <section class="sub-grid">
      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>重点会员推进看板</h3>
            <p>优先把需要动作的会员提到前面，避免名单视图淹没关键信号。</p>
          </div>
        </div>
        <div v-if="members.length" class="member-card-grid">
          <RouterLink
            v-for="member in members.slice(0, 6)"
            :key="member.id"
            class="member-card"
            :to="`/members/${member.id}`"
          >
            <div class="member-card-top">
              <div>
                <strong>{{ member.name }}</strong>
                <p>{{ memberStage(member) }}</p>
              </div>
              <span class="pill" :class="statusClass(member.status)">{{ statusLabel(member.status) }}</span>
            </div>
            <div class="member-meta">
              <span>手机号 {{ member.phone }}</span>
              <span>等级 {{ member.level }}</span>
              <span>最近体测 {{ member.latestMeasurementDate || '待补录' }}</span>
            </div>
            <div class="member-card-footer">进入档案，继续查看体测和计划</div>
          </RouterLink>
        </div>
        <div v-else class="list-empty">当前没有可展示的会员数据。</div>
      </article>

      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>会员池分布</h3>
            <p>用轻量摘要替代冷表格，快速判断当前服务重心。</p>
          </div>
        </div>
        <div class="distribution-list">
          <div class="distribution-item">
            <div>
              <strong>稳定推进</strong>
              <p>训练节奏和体测频率都较平稳，可继续推进目标。</p>
            </div>
            <span class="pill pill-success">{{ normalMembers }}</span>
          </div>
          <div class="distribution-item">
            <div>
              <strong>待复测</strong>
              <p>档案基础稳定，但下一次计划更新依赖新体测数据。</p>
            </div>
            <span class="pill pill-warning">{{ pendingMembers }}</span>
          </div>
          <div class="distribution-item">
            <div>
              <strong>重点跟进</strong>
              <p>需要结合训练反馈、复测和沟通记录做进一步干预。</p>
            </div>
            <span class="pill pill-danger">{{ alertMembers }}</span>
          </div>
        </div>
      </article>
    </section>

    <section class="panel-card section-card">
      <div class="section-header">
        <div>
          <h3>{{ role === 'MEMBER' ? '我的档案列表' : '完整会员名单' }}</h3>
          <p>保留结构化数据表，方便做精确查找和二次操作。</p>
        </div>
      </div>

      <div v-if="members.length" class="table-shell">
        <table class="data-table">
          <thead>
            <tr>
              <th>会员</th>
              <th>手机号</th>
              <th>等级</th>
              <th>最近体测</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="member in members" :key="member.id">
              <td>
                <strong>{{ member.name }}</strong>
                <p>ID {{ member.id }}</p>
              </td>
              <td>{{ member.phone }}</td>
              <td>{{ member.level }}</td>
              <td>{{ member.latestMeasurementDate || '待补录' }}</td>
              <td>
                <span class="pill" :class="statusClass(member.status)">{{ statusLabel(member.status) }}</span>
              </td>
              <td>
                <RouterLink class="subtle-button" :to="`/members/${member.id}`">查看档案</RouterLink>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="list-empty">暂无匹配会员，请调整筛选条件后重试。</div>
    </section>

    <AppModal title="新增会员档案" :open="showCreateModal" @close="showCreateModal = false">
      <div class="modal-grid">
        <label class="field">
          <span>姓名</span>
          <input v-model="form.name" type="text" placeholder="输入会员姓名" />
          <span v-if="errors.name" class="error-text">{{ errors.name }}</span>
        </label>
        <label class="field">
          <span>手机号</span>
          <input v-model="form.phone" type="text" placeholder="输入手机号" />
          <span v-if="errors.phone" class="error-text">{{ errors.phone }}</span>
        </label>
        <label class="field">
          <span>性别</span>
          <select v-model="form.gender">
            <option value="FEMALE">女</option>
            <option value="MALE">男</option>
          </select>
          <span v-if="errors.gender" class="error-text">{{ errors.gender }}</span>
        </label>
        <label class="field">
          <span>生日</span>
          <input v-model="form.birthday" type="date" />
          <span v-if="errors.birthday" class="error-text">{{ errors.birthday }}</span>
        </label>
        <label class="field">
          <span>会员等级</span>
          <input v-model="form.level" type="text" placeholder="例如：黄金会员" />
          <span v-if="errors.level" class="error-text">{{ errors.level }}</span>
        </label>
        <label class="field">
          <span>来源</span>
          <input v-model="form.source" type="text" placeholder="例如：门店咨询 / 老带新" />
          <span v-if="errors.source" class="error-text">{{ errors.source }}</span>
        </label>
        <label class="field">
          <span>绑定账号 ID</span>
          <input v-model="form.userId" type="number" placeholder="可选，绑定会员用户账号" />
        </label>
      </div>
      <template #footer>
        <button class="ghost-button" type="button" @click="showCreateModal = false">取消</button>
        <button class="app-button" type="button" @click="handleCreate">保存档案</button>
      </template>
    </AppModal>
  </div>
</template>

<style scoped>
.toolbar-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-grid {
  display: grid;
  grid-template-columns: 1.6fr 1fr auto;
  gap: 14px;
  align-items: end;
}

.filter-action {
  display: flex;
  justify-content: flex-end;
}

.member-card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 14px;
}

.member-card {
  padding: 18px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.86);
  border: 1px solid rgba(148, 163, 184, 0.18);
  transition: transform 0.2s ease, border-color 0.2s ease;
}

.member-card:hover {
  transform: translateY(-2px);
  border-color: rgba(249, 115, 22, 0.26);
}

.member-card-top,
.distribution-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.member-card-top p,
.distribution-item p,
.data-table p {
  margin: 6px 0 0;
  color: var(--text-muted);
}

.member-meta {
  margin-top: 14px;
  display: grid;
  gap: 8px;
  color: var(--text-secondary);
  font-size: 14px;
}

.member-card-footer {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid rgba(148, 163, 184, 0.16);
  color: var(--primary-strong);
  font-weight: 600;
}

.distribution-list {
  display: grid;
  gap: 14px;
}

.distribution-item {
  padding: 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.76);
  border: 1px solid rgba(148, 163, 184, 0.18);
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  min-width: 720px;
}

.data-table th,
.data-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.14);
  text-align: left;
  vertical-align: top;
}

.data-table th {
  color: var(--text-muted);
  font-weight: 600;
}

.modal-grid {
  display: grid;
  gap: 14px;
}

@media (max-width: 860px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }

  .filter-action {
    justify-content: stretch;
  }

  .filter-action .app-button {
    width: 100%;
  }
}
</style>
