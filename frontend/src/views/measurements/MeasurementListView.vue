<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import AppModal from '../../components/AppModal.vue'
import { required, useFormValidation } from '../../composables/useFormValidation'
import { useAuthStore } from '../../stores/auth'
import { useMeasurementStore } from '../../stores/measurements'
import type { MeasurementItem } from '../../types/api'

const authStore = useAuthStore()
const store = useMeasurementStore()

const filters = reactive({
  keyword: '',
  from: '',
  to: ''
})

const showCreateModal = ref(false)
const showEditModal = ref(false)

const createForm = reactive({
  memberId: '',
  date: '',
  weight: '',
  bodyFat: '',
  muscleMass: '',
  bmi: '',
  waistline: ''
})

const editForm = reactive({
  id: '',
  date: '',
  weight: '',
  bodyFat: '',
  muscleMass: '',
  bmi: '',
  waistline: ''
})

const { errors, validate, clearErrors } = useFormValidation(createForm, {
  memberId: [required('会员 ID')],
  date: [required('体测日期')],
  weight: [required('体重')],
  bodyFat: [required('体脂率')],
  muscleMass: [required('肌肉量')]
})

const {
  errors: editErrors,
  validate: validateEdit,
  clearErrors: clearEditErrors
} = useFormValidation(editForm, {
  id: [required('记录 ID')],
  date: [required('体测日期')],
  weight: [required('体重')],
  bodyFat: [required('体脂率')],
  muscleMass: [required('肌肉量')]
})

const measurements = computed(() => store.list)
const totalRecords = computed(() => store.page?.total || measurements.value.length)
const overdueRecords = computed(() => measurements.value.filter((item) => !item.date || item.date < '2026-03-01').length)
const bodyFatAlerts = computed(() => measurements.value.filter((item) => item.bodyFat >= 25).length)
const latestUpdatedAt = computed(() => measurements.value[0]?.date || '暂无')
const roleLabel = computed(() => {
  const role = authStore.user?.role
  if (role === 'ADMIN') return '运营体测总台'
  if (role === 'MEMBER') return '我的体测记录'
  return '私教体测工作台'
})

const loadMeasurements = async () => {
  await store.loadMeasurements({
    page: 1,
    size: 24,
    keyword: filters.keyword || undefined,
    from: filters.from || undefined,
    to: filters.to || undefined
  })
}

const openCreateModal = () => {
  clearErrors()
  showCreateModal.value = true
}

const openEditModal = (item: MeasurementItem) => {
  editForm.id = String(item.id)
  editForm.date = item.date
  editForm.weight = String(item.weight)
  editForm.bodyFat = String(item.bodyFat)
  editForm.muscleMass = String(item.muscleMass)
  editForm.bmi = item.bmi ? String(item.bmi) : ''
  editForm.waistline = item.waistline ? String(item.waistline) : ''
  clearEditErrors()
  showEditModal.value = true
}

const handleCreate = async () => {
  clearErrors()
  if (!validate()) return
  await store.addMeasurement({
    memberId: Number(createForm.memberId),
    date: createForm.date,
    weight: Number(createForm.weight),
    bodyFat: Number(createForm.bodyFat),
    muscleMass: Number(createForm.muscleMass),
    bmi: createForm.bmi ? Number(createForm.bmi) : undefined,
    waistline: createForm.waistline ? Number(createForm.waistline) : undefined
  })
  showCreateModal.value = false
  createForm.memberId = ''
  createForm.date = ''
  createForm.weight = ''
  createForm.bodyFat = ''
  createForm.muscleMass = ''
  createForm.bmi = ''
  createForm.waistline = ''
  await loadMeasurements()
}

const handleUpdate = async () => {
  clearEditErrors()
  if (!validateEdit()) return
  await store.updateMeasurement(Number(editForm.id), {
    date: editForm.date,
    weight: Number(editForm.weight),
    bodyFat: Number(editForm.bodyFat),
    muscleMass: Number(editForm.muscleMass),
    bmi: editForm.bmi ? Number(editForm.bmi) : undefined,
    waistline: editForm.waistline ? Number(editForm.waistline) : undefined
  })
  showEditModal.value = false
  await loadMeasurements()
}

const handleDelete = async (id: number) => {
  await store.deleteMeasurement(id)
  await loadMeasurements()
}

const handleCsvUpload = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  await store.importCsv(file)
  target.value = ''
  await loadMeasurements()
}

const handleExcelUpload = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  await store.importExcel(file)
  target.value = ''
  await loadMeasurements()
}

const handleExport = async () => {
  const { blob, filename } = await store.exportCsv({
    from: filters.from || undefined,
    to: filters.to || undefined
  })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
}

onMounted(loadMeasurements)
</script>

<template>
  <div class="page-shell">
    <section class="page-hero">
      <h2>{{ roleLabel }}</h2>
      <p>这里不仅是体测录入入口，还承担导入导出、质量校验、异常识别和计划参考值同步的职责。</p>
      <div class="page-hero-meta">
        <span class="hero-chip">总记录 {{ totalRecords }} 条</span>
        <span class="hero-chip">高体脂预警 {{ bodyFatAlerts }} 条</span>
        <span class="hero-chip">最新更新时间 {{ latestUpdatedAt }}</span>
      </div>
    </section>

    <section class="metrics-grid">
      <article class="metric-card" data-tone="primary">
        <span class="metric-label">总记录数</span>
        <strong>{{ totalRecords }}</strong>
        <span class="metric-hint">当前权限范围内可见的体测记录</span>
      </article>
      <article class="metric-card" data-tone="warning">
        <span class="metric-label">历史记录偏旧</span>
        <strong>{{ overdueRecords }}</strong>
        <span class="metric-hint">可视为待复测或待补录名单</span>
      </article>
      <article class="metric-card" data-tone="danger">
        <span class="metric-label">高体脂提醒</span>
        <strong>{{ bodyFatAlerts }}</strong>
        <span class="metric-hint">适合优先安排回访和计划调整</span>
      </article>
      <article class="metric-card" data-tone="success">
        <span class="metric-label">导出就绪</span>
        <strong>CSV / Excel</strong>
        <span class="metric-hint">保留批量导入和导出能力</span>
      </article>
    </section>

    <section class="panel-card section-card">
      <div class="section-header">
        <div>
          <h3>体测操作台</h3>
          <p>先筛选，再批量导入导出，最后逐条复查异常记录。</p>
        </div>
        <div class="toolbar-actions">
          <button class="ghost-button" type="button" @click="handleExport">导出 CSV</button>
          <button class="app-button" type="button" @click="openCreateModal">新增体测</button>
        </div>
      </div>

      <div class="filter-grid">
        <label class="field">
          <span>关键词</span>
          <input v-model="filters.keyword" type="text" placeholder="搜索会员姓名或手机号" />
        </label>
        <label class="field">
          <span>开始日期</span>
          <input v-model="filters.from" type="date" />
        </label>
        <label class="field">
          <span>结束日期</span>
          <input v-model="filters.to" type="date" />
        </label>
        <div class="filter-actions">
          <button class="app-button" type="button" @click="loadMeasurements">应用筛选</button>
        </div>
      </div>

      <div class="import-actions">
        <label class="upload-button">
          <input type="file" accept=".csv" @change="handleCsvUpload" />
          导入 CSV
        </label>
        <label class="upload-button">
          <input type="file" accept=".xlsx,.xls" @change="handleExcelUpload" />
          导入 Excel
        </label>
        <span class="import-tip">导入后会自动刷新列表，并保留后端校验提示。</span>
      </div>
    </section>

    <section class="sub-grid">
      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>异常追踪列表</h3>
            <p>先从明显需要动作的体测记录开始处理。</p>
          </div>
        </div>
        <div v-if="measurements.length" class="record-stack">
          <div v-for="item in measurements.slice(0, 6)" :key="item.id" class="record-card">
            <div class="record-top">
              <div>
                <strong>{{ item.memberName }}</strong>
                <p>{{ item.date }}</p>
              </div>
              <span class="pill" :class="item.bodyFat >= 25 ? 'pill-danger' : item.bodyFat >= 20 ? 'pill-warning' : 'pill-success'">
                {{ item.bodyFat >= 25 ? '需干预' : item.bodyFat >= 20 ? '待观察' : '状态稳定' }}
              </span>
            </div>
            <div class="record-metrics">
              <span>体重 {{ item.weight }}kg</span>
              <span>体脂 {{ item.bodyFat }}%</span>
              <span>肌肉量 {{ item.muscleMass }}kg</span>
            </div>
            <div class="record-actions">
              <button class="subtle-button" type="button" @click="openEditModal(item)">编辑</button>
              <button class="ghost-button" type="button" @click="handleDelete(item.id)">删除</button>
            </div>
          </div>
        </div>
        <div v-else class="list-empty">当前没有匹配的体测记录。</div>
      </article>

      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>数据质量提示</h3>
            <p>让导入、录入和后续计划同步更顺畅。</p>
          </div>
        </div>
        <div class="quality-list">
          <div class="quality-item">
            <strong>优先补录 BMI 与腰围</strong>
            <p>这些字段能让体测对比和计划建议更完整。</p>
          </div>
          <div class="quality-item">
            <strong>固定复测频率</strong>
            <p>建议至少每 14 天完成一次复测，避免计划参考值过旧。</p>
          </div>
          <div class="quality-item">
            <strong>导入前校验列名</strong>
            <p>CSV 与 Excel 都会走后端校验，列名不规范会直接提示。</p>
          </div>
        </div>
      </article>
    </section>

    <section class="panel-card section-card">
      <div class="section-header">
        <div>
          <h3>完整体测记录</h3>
          <p>保留结构化数据表，方便精确筛查和批量导出。</p>
        </div>
      </div>

      <div v-if="measurements.length" class="table-shell">
        <table class="data-table">
          <thead>
            <tr>
              <th>会员</th>
              <th>日期</th>
              <th>体重</th>
              <th>体脂</th>
              <th>肌肉量</th>
              <th>BMI / 腰围</th>
              <th>录入人</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in measurements" :key="item.id">
              <td>
                <strong>{{ item.memberName }}</strong>
                <p>ID {{ item.memberId }}</p>
              </td>
              <td>{{ item.date }}</td>
              <td>{{ item.weight }}kg</td>
              <td>{{ item.bodyFat }}%</td>
              <td>{{ item.muscleMass }}kg</td>
              <td>{{ item.bmi ?? '-' }} / {{ item.waistline ?? '-' }}</td>
              <td>{{ item.createdById || '-' }}</td>
              <td>
                <div class="row-actions">
                  <button class="subtle-button" type="button" @click="openEditModal(item)">编辑</button>
                  <button class="ghost-button" type="button" @click="handleDelete(item.id)">删除</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="list-empty">暂无记录，请先新增或导入体测数据。</div>
    </section>

    <AppModal title="新增体测记录" :open="showCreateModal" @close="showCreateModal = false">
      <div class="modal-grid">
        <label class="field">
          <span>会员 ID</span>
          <input v-model="createForm.memberId" type="number" />
          <span v-if="errors.memberId" class="error-text">{{ errors.memberId }}</span>
        </label>
        <label class="field">
          <span>体测日期</span>
          <input v-model="createForm.date" type="date" />
          <span v-if="errors.date" class="error-text">{{ errors.date }}</span>
        </label>
        <label class="field">
          <span>体重</span>
          <input v-model="createForm.weight" type="number" step="0.1" />
          <span v-if="errors.weight" class="error-text">{{ errors.weight }}</span>
        </label>
        <label class="field">
          <span>体脂率</span>
          <input v-model="createForm.bodyFat" type="number" step="0.1" />
          <span v-if="errors.bodyFat" class="error-text">{{ errors.bodyFat }}</span>
        </label>
        <label class="field">
          <span>肌肉量</span>
          <input v-model="createForm.muscleMass" type="number" step="0.1" />
          <span v-if="errors.muscleMass" class="error-text">{{ errors.muscleMass }}</span>
        </label>
        <label class="field">
          <span>BMI</span>
          <input v-model="createForm.bmi" type="number" step="0.1" />
        </label>
        <label class="field">
          <span>腰围</span>
          <input v-model="createForm.waistline" type="number" step="0.1" />
        </label>
      </div>
      <template #footer>
        <button class="ghost-button" type="button" @click="showCreateModal = false">取消</button>
        <button class="app-button" type="button" @click="handleCreate">保存记录</button>
      </template>
    </AppModal>

    <AppModal title="编辑体测记录" :open="showEditModal" @close="showEditModal = false">
      <div class="modal-grid">
        <label class="field">
          <span>体测日期</span>
          <input v-model="editForm.date" type="date" />
          <span v-if="editErrors.date" class="error-text">{{ editErrors.date }}</span>
        </label>
        <label class="field">
          <span>体重</span>
          <input v-model="editForm.weight" type="number" step="0.1" />
          <span v-if="editErrors.weight" class="error-text">{{ editErrors.weight }}</span>
        </label>
        <label class="field">
          <span>体脂率</span>
          <input v-model="editForm.bodyFat" type="number" step="0.1" />
          <span v-if="editErrors.bodyFat" class="error-text">{{ editErrors.bodyFat }}</span>
        </label>
        <label class="field">
          <span>肌肉量</span>
          <input v-model="editForm.muscleMass" type="number" step="0.1" />
          <span v-if="editErrors.muscleMass" class="error-text">{{ editErrors.muscleMass }}</span>
        </label>
        <label class="field">
          <span>BMI</span>
          <input v-model="editForm.bmi" type="number" step="0.1" />
        </label>
        <label class="field">
          <span>腰围</span>
          <input v-model="editForm.waistline" type="number" step="0.1" />
        </label>
      </div>
      <template #footer>
        <button class="ghost-button" type="button" @click="showEditModal = false">取消</button>
        <button class="app-button" type="button" @click="handleUpdate">保存修改</button>
      </template>
    </AppModal>
  </div>
</template>

<style scoped>
.toolbar-actions,
.filter-actions,
.row-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.filter-grid {
  display: grid;
  grid-template-columns: 1.4fr repeat(2, 1fr) auto;
  gap: 14px;
  align-items: end;
}

.import-actions {
  margin-top: 18px;
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.upload-button {
  position: relative;
  overflow: hidden;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 11px 16px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.78);
  border: 1px dashed rgba(148, 163, 184, 0.32);
  color: var(--text-primary);
  font-weight: 600;
  cursor: pointer;
}

.upload-button input {
  position: absolute;
  inset: 0;
  opacity: 0;
  cursor: pointer;
}

.import-tip {
  color: var(--text-muted);
  font-size: 14px;
}

.record-stack,
.quality-list {
  display: grid;
  gap: 14px;
}

.record-card,
.quality-item {
  padding: 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(148, 163, 184, 0.18);
}

.record-top {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.record-top p,
.quality-item p,
.data-table p {
  margin: 6px 0 0;
  color: var(--text-muted);
}

.record-metrics {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px 12px;
  color: var(--text-secondary);
}

.record-actions {
  margin-top: 14px;
  display: flex;
  gap: 10px;
}

.data-table {
  width: 100%;
  min-width: 840px;
  border-collapse: collapse;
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

@media (max-width: 960px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }
}
</style>
