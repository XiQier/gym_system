<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import AppModal from '../../components/AppModal.vue'
import { required, useFormValidation } from '../../composables/useFormValidation'
import { useAuthStore } from '../../stores/auth'
import { usePlanStore } from '../../stores/plans'
import type { PlanActionItem, PlanItem } from '../../types/api'

const authStore = useAuthStore()
const store = usePlanStore()

const filters = reactive({
  status: 'ALL'
})

const showPlanModal = ref(false)
const showItemModal = ref(false)
const showEditItemModal = ref(false)
const activePlan = ref<PlanItem | null>(null)

const planForm = reactive({
  memberId: '',
  coachId: '',
  title: '',
  startDate: '',
  totalWeeks: '',
  goal: ''
})

const itemForm = reactive({
  planId: '',
  exercise: '',
  sets: '',
  reps: '',
  intensity: '',
  note: ''
})

const itemEditForm = reactive({
  id: '',
  exercise: '',
  sets: '',
  reps: '',
  intensity: '',
  note: ''
})

const { errors, validate, clearErrors } = useFormValidation(planForm, {
  memberId: [required('会员 ID')],
  coachId: [required('教练 ID')],
  title: [required('计划名称')],
  startDate: [required('开始日期')],
  totalWeeks: [required('计划周期')]
})

const {
  errors: itemErrors,
  validate: validateItem,
  clearErrors: clearItemErrors
} = useFormValidation(itemForm, {
  planId: [required('计划 ID')],
  exercise: [required('动作名称')],
  sets: [required('组数')],
  reps: [required('次数')]
})

const {
  errors: itemEditErrors,
  validate: validateEditItem,
  clearErrors: clearEditItemErrors
} = useFormValidation(itemEditForm, {
  id: [required('动作 ID')],
  exercise: [required('动作名称')],
  sets: [required('组数')],
  reps: [required('次数')]
})

const plans = computed(() => store.list)
const itemsByPlan = computed(() => store.itemsByPlan)
const totalPlans = computed(() => store.page?.total || plans.value.length)
const activePlans = computed(() => plans.value.filter((item) => item.status === 'ACTIVE'))
const pausedPlans = computed(() => plans.value.filter((item) => item.status === 'PAUSED'))
const archivedPlans = computed(() => plans.value.filter((item) => item.status === 'ARCHIVED'))
const completedPlans = computed(() => plans.value.filter((item) => item.status === 'COMPLETED'))
const roleLabel = computed(() => {
  const role = authStore.user?.role
  if (role === 'ADMIN') return '训练计划治理台'
  if (role === 'MEMBER') return '我的训练计划'
  return '私教计划编排台'
})

const groupedPlans = computed(() => ({
  ACTIVE: activePlans.value,
  PAUSED: pausedPlans.value,
  COMPLETED: completedPlans.value,
  ARCHIVED: archivedPlans.value
}))

const statusLabel = (status: PlanItem['status']) => {
  if (status === 'ACTIVE') return '执行中'
  if (status === 'PAUSED') return '已暂停'
  if (status === 'COMPLETED') return '已完成'
  return '已归档'
}

const statusClass = (status: PlanItem['status']) => {
  if (status === 'ACTIVE') return 'pill-success'
  if (status === 'PAUSED') return 'pill-warning'
  if (status === 'COMPLETED') return 'pill-primary'
  return 'pill-danger'
}

const loadPlans = async () => {
  try {
    await store.loadPlans({
      page: 1,
      size: 24,
      status: filters.status === 'ALL' ? undefined : filters.status
    })
  } catch {
    // 通知由 API 层统一处理，这里避免 mounted hook 未捕获报错
  }
}

const openPlanModal = () => {
  clearErrors()
  showPlanModal.value = true
}

const openItemModal = (plan: PlanItem) => {
  activePlan.value = plan
  itemForm.planId = String(plan.id)
  itemForm.exercise = ''
  itemForm.sets = ''
  itemForm.reps = ''
  itemForm.intensity = ''
  itemForm.note = ''
  clearItemErrors()
  showItemModal.value = true
}

const openEditItemModal = (plan: PlanItem, item: PlanActionItem) => {
  activePlan.value = plan
  itemEditForm.id = String(item.id)
  itemEditForm.exercise = item.exercise
  itemEditForm.sets = String(item.sets)
  itemEditForm.reps = String(item.reps)
  itemEditForm.intensity = item.intensity || ''
  itemEditForm.note = item.note || ''
  clearEditItemErrors()
  showEditItemModal.value = true
}

const loadPlanItems = async (plan: PlanItem) => {
  activePlan.value = plan
  try {
    await store.loadPlanItems(plan.id)
  } catch {
    // API 层已经统一派发错误提示，这里只拦住未处理 Promise，避免页面事件报错。
  }
}

const handleCreatePlan = async () => {
  clearErrors()
  if (!validate()) return
  await store.addPlan({
    memberId: Number(planForm.memberId),
    coachId: Number(planForm.coachId),
    title: planForm.title,
    startDate: planForm.startDate,
    totalWeeks: Number(planForm.totalWeeks),
    goal: planForm.goal
  })
  showPlanModal.value = false
  planForm.memberId = ''
  planForm.coachId = ''
  planForm.title = ''
  planForm.startDate = ''
  planForm.totalWeeks = ''
  planForm.goal = ''
  await loadPlans()
}

const handleCreateItem = async () => {
  clearItemErrors()
  if (!validateItem()) return
  await store.addPlanItem({
    planId: Number(itemForm.planId),
    exercise: itemForm.exercise,
    sets: Number(itemForm.sets),
    reps: Number(itemForm.reps),
    intensity: itemForm.intensity || undefined,
    note: itemForm.note || undefined
  })
  showItemModal.value = false
  if (activePlan.value) {
    await store.loadPlanItems(activePlan.value.id)
  }
}

const handleEditItem = async () => {
  clearEditItemErrors()
  if (!validateEditItem()) return
  await store.updatePlanItem(Number(itemEditForm.id), {
    exercise: itemEditForm.exercise,
    sets: Number(itemEditForm.sets),
    reps: Number(itemEditForm.reps),
    intensity: itemEditForm.intensity || undefined,
    note: itemEditForm.note || undefined
  })
  showEditItemModal.value = false
  if (activePlan.value) {
    await store.loadPlanItems(activePlan.value.id)
  }
}

const handleArchive = async (planId: number) => {
  await store.archivePlan(planId, '从计划中心归档')
  await loadPlans()
}

const handleDeleteItem = async (planId: number, itemId: number) => {
  await store.deletePlanItem(itemId)
  await store.loadPlanItems(planId)
}

onMounted(loadPlans)
</script>

<template>
  <div class="page-shell">
    <section class="page-hero">
      <h2>{{ roleLabel }}</h2>
      <p>计划不只是标题和状态，而是由参考体测、执行进度、动作库和归档规则共同组成的训练运营面板。</p>
      <div class="page-hero-meta">
        <span class="hero-chip">总计划 {{ totalPlans }} 份</span>
        <span class="hero-chip">执行中 {{ activePlans.length }} 份</span>
        <span class="hero-chip">暂停 {{ pausedPlans.length }} 份</span>
      </div>
    </section>

    <section class="metrics-grid">
      <article class="metric-card" data-tone="success">
        <span class="metric-label">执行中计划</span>
        <strong>{{ activePlans.length }}</strong>
        <span class="metric-hint">当前最值得关注的推进主力</span>
      </article>
      <article class="metric-card" data-tone="warning">
        <span class="metric-label">暂停计划</span>
        <strong>{{ pausedPlans.length }}</strong>
        <span class="metric-hint">适合安排回访或恢复节奏</span>
      </article>
      <article class="metric-card" data-tone="primary">
        <span class="metric-label">已完成计划</span>
        <strong>{{ completedPlans.length }}</strong>
        <span class="metric-hint">可直接转入复盘或续课沟通</span>
      </article>
      <article class="metric-card" data-tone="danger">
        <span class="metric-label">已归档计划</span>
        <strong>{{ archivedPlans.length }}</strong>
        <span class="metric-hint">归档后禁止直接编辑，符合需求约束</span>
      </article>
    </section>

    <section class="panel-card section-card">
      <div class="section-header">
        <div>
          <h3>计划筛选与创建</h3>
          <p>先看状态，再决定是推进、暂停、完成还是归档。</p>
        </div>
        <div class="toolbar-actions">
          <button class="ghost-button" type="button" @click="loadPlans">刷新</button>
          <button v-if="authStore.user?.role !== 'MEMBER'" class="app-button" type="button" @click="openPlanModal">新建计划</button>
        </div>
      </div>
      <div class="filter-row">
        <label class="field">
          <span>计划状态</span>
          <select id="plan-status-filter" v-model="filters.status" name="planStatus">
            <option value="ALL">全部状态</option>
            <option value="ACTIVE">执行中</option>
            <option value="PAUSED">已暂停</option>
            <option value="COMPLETED">已完成</option>
            <option value="ARCHIVED">已归档</option>
          </select>
        </label>
        <div class="filter-actions">
          <button class="app-button" type="button" @click="loadPlans">应用筛选</button>
        </div>
      </div>
    </section>

    <section class="kanban-grid">
      <article
        v-for="(list, status) in groupedPlans"
        :key="status"
        class="panel-card section-card kanban-column"
      >
        <div class="section-header">
          <div>
            <h3>{{ statusLabel(status as PlanItem['status']) }}</h3>
            <p>{{ list.length }} 份计划</p>
          </div>
        </div>
        <div v-if="list.length" class="plan-stack">
          <div v-for="plan in list" :key="plan.id" class="plan-card">
            <div class="plan-top">
              <div>
                <strong>{{ plan.memberName }}</strong>
                <p>{{ plan.title }}</p>
              </div>
              <span class="pill" :class="statusClass(plan.status)">{{ statusLabel(plan.status) }}</span>
            </div>
            <div class="plan-meta">
              <span>教练 {{ plan.coachName }}</span>
              <span>进度 第 {{ plan.progressWeek }}/{{ plan.totalWeeks }} 周</span>
            </div>
            <div class="plan-reference">
              参考体测 {{ plan.referenceMeasurementDate || '待同步' }} · 体重 {{ plan.referenceWeight ?? '-' }}kg · 体脂 {{ plan.referenceBodyFat ?? '-' }}%
            </div>
            <div class="plan-actions">
              <button class="subtle-button" type="button" @click="loadPlanItems(plan)">查看动作</button>
              <button
                v-if="authStore.user?.role !== 'MEMBER' && plan.status !== 'ARCHIVED'"
                class="ghost-button"
                type="button"
                @click="openItemModal(plan)"
              >
                新增动作
              </button>
              <button
                v-if="authStore.user?.role !== 'MEMBER' && plan.status !== 'ARCHIVED'"
                class="ghost-button"
                type="button"
                @click="handleArchive(plan.id)"
              >
                归档
              </button>
            </div>

            <div v-if="itemsByPlan[plan.id]?.length" class="action-stack">
              <div v-for="item in itemsByPlan[plan.id]" :key="item.id" class="action-card">
                <div>
                  <strong>{{ item.exercise }}</strong>
                  <p>{{ item.sets }} 组 × {{ item.reps }} 次 {{ item.intensity ? `· ${item.intensity}` : '' }}</p>
                </div>
                <div v-if="authStore.user?.role !== 'MEMBER' && plan.status !== 'ARCHIVED'" class="row-actions">
                  <button class="subtle-button" type="button" @click="openEditItemModal(plan, item)">编辑</button>
                  <button class="ghost-button" type="button" @click="handleDeleteItem(plan.id, item.id)">删除</button>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="list-empty">当前列没有计划。</div>
      </article>
    </section>

    <AppModal title="新建训练计划" :open="showPlanModal" @close="showPlanModal = false">
      <div class="modal-grid">
        <label class="field">
          <span>会员 ID</span>
          <input v-model="planForm.memberId" type="number" />
          <span v-if="errors.memberId" class="error-text">{{ errors.memberId }}</span>
        </label>
        <label class="field">
          <span>教练 ID</span>
          <input v-model="planForm.coachId" type="number" />
          <span v-if="errors.coachId" class="error-text">{{ errors.coachId }}</span>
        </label>
        <label class="field">
          <span>计划名称</span>
          <input v-model="planForm.title" type="text" placeholder="例如：减脂塑形 12 周" />
          <span v-if="errors.title" class="error-text">{{ errors.title }}</span>
        </label>
        <label class="field">
          <span>开始日期</span>
          <input v-model="planForm.startDate" type="date" />
          <span v-if="errors.startDate" class="error-text">{{ errors.startDate }}</span>
        </label>
        <label class="field">
          <span>总周数</span>
          <input v-model="planForm.totalWeeks" type="number" />
          <span v-if="errors.totalWeeks" class="error-text">{{ errors.totalWeeks }}</span>
        </label>
        <label class="field">
          <span>计划目标</span>
          <input v-model="planForm.goal" type="text" placeholder="例如：目标体脂 19%" />
        </label>
      </div>
      <template #footer>
        <button class="ghost-button" type="button" @click="showPlanModal = false">取消</button>
        <button class="app-button" type="button" @click="handleCreatePlan">创建计划</button>
      </template>
    </AppModal>

    <AppModal title="新增计划动作" :open="showItemModal" @close="showItemModal = false">
      <div class="modal-grid">
        <label class="field">
          <span>计划 ID</span>
          <input v-model="itemForm.planId" type="number" />
          <span v-if="itemErrors.planId" class="error-text">{{ itemErrors.planId }}</span>
        </label>
        <label class="field">
          <span>动作名称</span>
          <input v-model="itemForm.exercise" type="text" placeholder="例如：深蹲 / 俯卧撑" />
          <span v-if="itemErrors.exercise" class="error-text">{{ itemErrors.exercise }}</span>
        </label>
        <label class="field">
          <span>组数</span>
          <input v-model="itemForm.sets" type="number" />
          <span v-if="itemErrors.sets" class="error-text">{{ itemErrors.sets }}</span>
        </label>
        <label class="field">
          <span>次数</span>
          <input v-model="itemForm.reps" type="number" />
          <span v-if="itemErrors.reps" class="error-text">{{ itemErrors.reps }}</span>
        </label>
        <label class="field">
          <span>强度</span>
          <input v-model="itemForm.intensity" type="text" placeholder="例如：70% 1RM" />
        </label>
        <label class="field">
          <span>备注</span>
          <textarea v-model="itemForm.note" rows="3" placeholder="补充动作节奏或注意事项"></textarea>
        </label>
      </div>
      <template #footer>
        <button class="ghost-button" type="button" @click="showItemModal = false">取消</button>
        <button class="app-button" type="button" @click="handleCreateItem">保存动作</button>
      </template>
    </AppModal>

    <AppModal title="编辑计划动作" :open="showEditItemModal" @close="showEditItemModal = false">
      <div class="modal-grid">
        <label class="field">
          <span>动作名称</span>
          <input v-model="itemEditForm.exercise" type="text" />
          <span v-if="itemEditErrors.exercise" class="error-text">{{ itemEditErrors.exercise }}</span>
        </label>
        <label class="field">
          <span>组数</span>
          <input v-model="itemEditForm.sets" type="number" />
          <span v-if="itemEditErrors.sets" class="error-text">{{ itemEditErrors.sets }}</span>
        </label>
        <label class="field">
          <span>次数</span>
          <input v-model="itemEditForm.reps" type="number" />
          <span v-if="itemEditErrors.reps" class="error-text">{{ itemEditErrors.reps }}</span>
        </label>
        <label class="field">
          <span>强度</span>
          <input v-model="itemEditForm.intensity" type="text" />
        </label>
        <label class="field">
          <span>备注</span>
          <textarea v-model="itemEditForm.note" rows="3"></textarea>
        </label>
      </div>
      <template #footer>
        <button class="ghost-button" type="button" @click="showEditItemModal = false">取消</button>
        <button class="app-button" type="button" @click="handleEditItem">保存修改</button>
      </template>
    </AppModal>
  </div>
</template>

<style scoped>
.toolbar-actions,
.filter-actions,
.plan-actions,
.row-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.filter-row {
  display: grid;
  grid-template-columns: 280px auto;
  gap: 14px;
  align-items: end;
}

.kanban-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.kanban-column {
  min-width: 0;
}

.plan-stack,
.action-stack {
  display: grid;
  gap: 12px;
}

.plan-card,
.action-card {
  padding: 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(148, 163, 184, 0.16);
}

.plan-top,
.action-card {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.plan-top p,
.action-card p {
  margin: 6px 0 0;
  color: var(--text-muted);
}

.plan-meta {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px 12px;
  color: var(--text-secondary);
  font-size: 14px;
}

.plan-reference {
  margin-top: 12px;
  color: var(--text-muted);
  font-size: 13px;
}

.plan-actions {
  margin-top: 14px;
}

.modal-grid {
  display: grid;
  gap: 14px;
}

@media (max-width: 1280px) {
  .kanban-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 860px) {
  .filter-row,
  .kanban-grid {
    grid-template-columns: 1fr;
  }
}
</style>
