<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { init, type EChartsType } from '../../lib/echarts'
import AppModal from '../../components/AppModal.vue'
import { phoneRule, required, useFormValidation } from '../../composables/useFormValidation'
import { fetchPlans } from '../../api/plans'
import { useMemberStore } from '../../stores/members'
import { useMeasurementStore } from '../../stores/measurements'
import type { MeasurementItem, PlanItem } from '../../types/api'

const route = useRoute()
const memberStore = useMemberStore()
const measurementStore = useMeasurementStore()

const chartRef = ref<HTMLDivElement | null>(null)
const chart = ref<EChartsType | null>(null)
const plans = ref<PlanItem[]>([])
const showEditModal = ref(false)
const showMeasurementModal = ref(false)

const editForm = reactive({
  name: '',
  phone: '',
  level: '',
  goal: '',
  targetBodyFat: ''
})

const measurementForm = reactive({
  date: '',
  weight: '',
  bodyFat: '',
  muscleMass: '',
  bmi: '',
  waistline: ''
})

const { errors: editErrors, validate: validateEdit, clearErrors: clearEditErrors } = useFormValidation(editForm, {
  name: [required('姓名')],
  phone: [required('手机号'), phoneRule()],
  level: [required('会员等级')]
})

const {
  errors: measurementErrors,
  validate: validateMeasurement,
  clearErrors: clearMeasurementErrors
} = useFormValidation(measurementForm, {
  date: [required('体测日期')],
  weight: [required('体重')],
  bodyFat: [required('体脂率')],
  muscleMass: [required('肌肉量')]
})

const member = computed(() => memberStore.detail)
const measurements = computed(() => measurementStore.memberList)
const latestMeasurement = computed<MeasurementItem | null>(() => measurements.value[0] || null)
const activePlans = computed(() => plans.value.filter((item) => item.memberId === Number(route.params.id)))
const targetGap = computed(() => {
  if (!member.value?.targetBodyFat || !latestMeasurement.value?.bodyFat) return null
  return Number((latestMeasurement.value.bodyFat - member.value.targetBodyFat).toFixed(1))
})
const achievementSummary = computed(() => {
  if (!latestMeasurement.value) return '当前还没有体测数据，建议先建立基础档案。'
  return `最近一次体测体重 ${latestMeasurement.value.weight}kg，体脂 ${latestMeasurement.value.bodyFat}%，肌肉量 ${latestMeasurement.value.muscleMass}kg。`
})

const syncChart = async () => {
  await nextTick()
  if (!chartRef.value) return
  chart.value ??= init(chartRef.value)
  chart.value.setOption({
    tooltip: { trigger: 'axis' },
    legend: { top: 0, textStyle: { color: '#4b5563' } },
    grid: { left: 16, right: 16, top: 40, bottom: 20, containLabel: true },
    xAxis: {
      type: 'category',
      data: measurements.value.map((item) => item.date).reverse()
    },
    yAxis: [
      { type: 'value', name: '体重 / 肌肉量' },
      { type: 'value', name: '体脂率', max: 40 }
    ],
    series: [
      {
        name: '体重',
        type: 'line',
        smooth: true,
        data: measurements.value.map((item) => item.weight).reverse(),
        lineStyle: { color: '#22c55e', width: 3 }
      },
      {
        name: '体脂率',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        data: measurements.value.map((item) => item.bodyFat).reverse(),
        lineStyle: { color: '#f97316', width: 3 }
      },
      {
        name: '肌肉量',
        type: 'bar',
        data: measurements.value.map((item) => item.muscleMass).reverse(),
        itemStyle: { color: 'rgba(31, 41, 55, 0.8)', borderRadius: [10, 10, 0, 0] }
      }
    ]
  })
}

const loadMemberDetail = async () => {
  const memberId = Number(route.params.id)
  await memberStore.loadMemberDetail(memberId)
  await measurementStore.loadMemberMeasurements(memberId)
  const planResponse = await fetchPlans({ page: 1, size: 20 })
  plans.value = planResponse.data.items.filter((item) => item.memberId === memberId)
  if (memberStore.detail) {
    editForm.name = memberStore.detail.name
    editForm.phone = memberStore.detail.phone
    editForm.level = memberStore.detail.level
    editForm.goal = memberStore.detail.goal || ''
    editForm.targetBodyFat = memberStore.detail.targetBodyFat ? String(memberStore.detail.targetBodyFat) : ''
  }
  syncChart()
}

const openEditModal = () => {
  clearEditErrors()
  showEditModal.value = true
}

const openMeasurementModal = () => {
  clearMeasurementErrors()
  showMeasurementModal.value = true
}

const handleUpdateMember = async () => {
  clearEditErrors()
  if (!validateEdit()) return
  await memberStore.updateMemberDetail(Number(route.params.id), {
    name: editForm.name,
    phone: editForm.phone,
    level: editForm.level,
    goal: editForm.goal,
    targetBodyFat: editForm.targetBodyFat ? Number(editForm.targetBodyFat) : undefined
  })
  showEditModal.value = false
  await loadMemberDetail()
}

const handleCreateMeasurement = async () => {
  clearMeasurementErrors()
  if (!validateMeasurement()) return
  await measurementStore.addMeasurement({
    memberId: Number(route.params.id),
    date: measurementForm.date,
    weight: Number(measurementForm.weight),
    bodyFat: Number(measurementForm.bodyFat),
    muscleMass: Number(measurementForm.muscleMass),
    bmi: measurementForm.bmi ? Number(measurementForm.bmi) : undefined,
    waistline: measurementForm.waistline ? Number(measurementForm.waistline) : undefined
  })
  showMeasurementModal.value = false
  measurementForm.date = ''
  measurementForm.weight = ''
  measurementForm.bodyFat = ''
  measurementForm.muscleMass = ''
  measurementForm.bmi = ''
  measurementForm.waistline = ''
  await loadMemberDetail()
}

watch(
  () => measurements.value,
  () => {
    syncChart()
  },
  { deep: true }
)

onMounted(loadMemberDetail)
</script>

<template>
  <div class="page-shell">
    <section class="page-hero">
      <h2>{{ member?.name || '会员档案' }}</h2>
      <p>{{ achievementSummary }}</p>
      <div class="page-hero-meta">
        <span class="hero-chip">手机号 {{ member?.phone || '-' }}</span>
        <span class="hero-chip">会员等级 {{ member?.level || '-' }}</span>
        <span class="hero-chip">最近体测 {{ latestMeasurement?.date || '待补录' }}</span>
      </div>
    </section>

    <section class="metrics-grid">
      <article class="metric-card" data-tone="primary">
        <span class="metric-label">当前目标</span>
        <strong>{{ member?.goal || '待设定' }}</strong>
        <span class="metric-hint">档案目标会直接影响计划沟通口径</span>
      </article>
      <article class="metric-card" data-tone="success">
        <span class="metric-label">最新体重</span>
        <strong>{{ latestMeasurement?.weight ?? '-' }}</strong>
        <span class="metric-hint">kg</span>
      </article>
      <article class="metric-card" data-tone="warning">
        <span class="metric-label">目标体脂差值</span>
        <strong>{{ targetGap === null ? '-' : `${targetGap}%` }}</strong>
        <span class="metric-hint">越接近 0 越接近目标</span>
      </article>
      <article class="metric-card" data-tone="danger">
        <span class="metric-label">活跃计划</span>
        <strong>{{ activePlans.length }}</strong>
        <span class="metric-hint">当前关联训练计划数量</span>
      </article>
    </section>

    <section class="cluster-grid">
      <div class="soft-grid">
        <article class="panel-card section-card">
          <div class="section-header">
            <div>
              <h3>档案摘要</h3>
              <p>基础信息、目标和体测关键指标汇总在一个卡片里。</p>
            </div>
            <div class="toolbar-actions">
              <button class="ghost-button" type="button" @click="openEditModal">编辑档案</button>
              <button class="app-button" type="button" @click="openMeasurementModal">新增体测</button>
            </div>
          </div>
          <div class="detail-grid">
            <div class="detail-block">
              <span>性别</span>
              <strong>{{ member?.gender === 'FEMALE' ? '女' : '男' }}</strong>
            </div>
            <div class="detail-block">
              <span>生日</span>
              <strong>{{ member?.birthday || '-' }}</strong>
            </div>
            <div class="detail-block">
              <span>来源</span>
              <strong>{{ member?.source || '-' }}</strong>
            </div>
            <div class="detail-block">
              <span>身高</span>
              <strong>{{ member?.height || '-' }} cm</strong>
            </div>
            <div class="detail-block">
              <span>最新体脂</span>
              <strong>{{ latestMeasurement?.bodyFat ?? '-' }}%</strong>
            </div>
            <div class="detail-block">
              <span>最新肌肉量</span>
              <strong>{{ latestMeasurement?.muscleMass ?? '-' }} kg</strong>
            </div>
          </div>
        </article>

        <article class="panel-card section-card">
          <div class="section-header">
            <div>
              <h3>身体组成走势</h3>
              <p>把体重、体脂率和肌肉量放在同一个趋势图里，更适合判断计划效果。</p>
            </div>
          </div>
          <div ref="chartRef" class="chart-surface detail-chart"></div>
        </article>
      </div>

      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>当前计划视图</h3>
            <p>体测变化之后，私教最需要确认的就是计划是否同步更新。</p>
          </div>
        </div>
        <div v-if="activePlans.length" class="plan-stack">
          <div v-for="plan in activePlans" :key="plan.id" class="plan-card">
            <div class="plan-card-top">
              <div>
                <strong>{{ plan.title }}</strong>
                <p>{{ plan.coachName }} · 第 {{ plan.progressWeek }}/{{ plan.totalWeeks }} 周</p>
              </div>
              <span class="pill" :class="plan.status === 'ACTIVE' ? 'pill-success' : plan.status === 'PAUSED' ? 'pill-warning' : 'pill-primary'">
                {{ plan.status }}
              </span>
            </div>
            <div class="plan-reference">
              参考体测 {{ plan.referenceMeasurementDate || '待同步' }} · 体重 {{ plan.referenceWeight ?? '-' }}kg · 体脂 {{ plan.referenceBodyFat ?? '-' }}%
            </div>
            <div v-if="plan.items?.length" class="action-list">
              <div v-for="item in plan.items.slice(0, 3)" :key="item.id" class="action-item">
                <strong>{{ item.exercise }}</strong>
                <span>{{ item.sets }} 组 × {{ item.reps }} 次 {{ item.intensity ? `· ${item.intensity}` : '' }}</span>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="list-empty">该会员当前还没有可展示的训练计划。</div>
      </article>
    </section>

    <section class="panel-card section-card">
      <div class="section-header">
        <div>
          <h3>体测时间线</h3>
          <p>把每次体测当作一次阶段复盘，便于追踪目标推进和计划调整点。</p>
        </div>
      </div>
      <div v-if="measurements.length" class="timeline-list">
        <div v-for="record in measurements" :key="record.id" class="timeline-item">
          <div class="timeline-dot"></div>
          <div class="timeline-content">
            <div class="timeline-head">
              <strong>{{ record.date }}</strong>
              <span>录入人 {{ record.createdById || '-' }}</span>
            </div>
            <p>体重 {{ record.weight }}kg · 体脂 {{ record.bodyFat }}% · 肌肉量 {{ record.muscleMass }}kg</p>
            <div class="timeline-meta">
              <span>BMI {{ record.bmi ?? '-' }}</span>
              <span>腰围 {{ record.waistline ?? '-' }}</span>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="list-empty">暂无体测记录，先录入一次基础体测作为基线。</div>
    </section>

    <AppModal title="编辑会员档案" :open="showEditModal" @close="showEditModal = false">
      <div class="modal-grid">
        <label class="field">
          <span>姓名</span>
          <input v-model="editForm.name" type="text" />
          <span v-if="editErrors.name" class="error-text">{{ editErrors.name }}</span>
        </label>
        <label class="field">
          <span>手机号</span>
          <input v-model="editForm.phone" type="text" />
          <span v-if="editErrors.phone" class="error-text">{{ editErrors.phone }}</span>
        </label>
        <label class="field">
          <span>会员等级</span>
          <input v-model="editForm.level" type="text" />
          <span v-if="editErrors.level" class="error-text">{{ editErrors.level }}</span>
        </label>
        <label class="field">
          <span>训练目标</span>
          <input v-model="editForm.goal" type="text" placeholder="例如：减脂塑形 / 增肌提升" />
        </label>
        <label class="field">
          <span>目标体脂</span>
          <input v-model="editForm.targetBodyFat" type="number" step="0.1" placeholder="例如：19" />
        </label>
      </div>
      <template #footer>
        <button class="ghost-button" type="button" @click="showEditModal = false">取消</button>
        <button class="app-button" type="button" @click="handleUpdateMember">保存调整</button>
      </template>
    </AppModal>

    <AppModal title="新增体测记录" :open="showMeasurementModal" @close="showMeasurementModal = false">
      <div class="modal-grid">
        <label class="field">
          <span>体测日期</span>
          <input v-model="measurementForm.date" type="date" />
          <span v-if="measurementErrors.date" class="error-text">{{ measurementErrors.date }}</span>
        </label>
        <label class="field">
          <span>体重</span>
          <input v-model="measurementForm.weight" type="number" step="0.1" />
          <span v-if="measurementErrors.weight" class="error-text">{{ measurementErrors.weight }}</span>
        </label>
        <label class="field">
          <span>体脂率</span>
          <input v-model="measurementForm.bodyFat" type="number" step="0.1" />
          <span v-if="measurementErrors.bodyFat" class="error-text">{{ measurementErrors.bodyFat }}</span>
        </label>
        <label class="field">
          <span>肌肉量</span>
          <input v-model="measurementForm.muscleMass" type="number" step="0.1" />
          <span v-if="measurementErrors.muscleMass" class="error-text">{{ measurementErrors.muscleMass }}</span>
        </label>
        <label class="field">
          <span>BMI</span>
          <input v-model="measurementForm.bmi" type="number" step="0.1" />
        </label>
        <label class="field">
          <span>腰围</span>
          <input v-model="measurementForm.waistline" type="number" step="0.1" />
        </label>
      </div>
      <template #footer>
        <button class="ghost-button" type="button" @click="showMeasurementModal = false">取消</button>
        <button class="app-button" type="button" @click="handleCreateMeasurement">保存体测</button>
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

.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 14px;
}

.detail-block {
  padding: 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.76);
  border: 1px solid rgba(148, 163, 184, 0.18);
}

.detail-block span {
  color: var(--text-muted);
  font-size: 13px;
}

.detail-block strong {
  display: block;
  margin-top: 10px;
  font-size: 1rem;
}

.detail-chart {
  min-height: 320px;
}

.plan-stack,
.timeline-list {
  display: grid;
  gap: 14px;
}

.plan-card {
  padding: 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.78);
  border: 1px solid rgba(148, 163, 184, 0.18);
}

.plan-card-top,
.timeline-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.plan-card-top p,
.timeline-content p {
  margin: 6px 0 0;
  color: var(--text-secondary);
}

.plan-reference,
.timeline-meta {
  margin-top: 12px;
  color: var(--text-muted);
  font-size: 13px;
}

.action-list {
  margin-top: 14px;
  display: grid;
  gap: 8px;
}

.action-item {
  padding: 12px;
  border-radius: 14px;
  background: rgba(31, 41, 55, 0.04);
}

.action-item span {
  display: block;
  margin-top: 6px;
  color: var(--text-secondary);
}

.timeline-item {
  display: grid;
  grid-template-columns: 18px minmax(0, 1fr);
  gap: 14px;
}

.timeline-dot {
  width: 14px;
  height: 14px;
  border-radius: 999px;
  margin-top: 6px;
  background: linear-gradient(135deg, #f97316, #22c55e);
  box-shadow: 0 0 0 8px rgba(249, 115, 22, 0.12);
}

.timeline-content {
  padding: 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(148, 163, 184, 0.18);
}

.modal-grid {
  display: grid;
  gap: 14px;
}

@media (max-width: 768px) {
  .plan-card-top,
  .timeline-head {
    flex-direction: column;
  }
}
</style>
