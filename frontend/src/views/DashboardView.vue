<script setup lang="ts">
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { init, type EChartsType } from '../lib/echarts'
import { fetchDashboardWorkspace } from '../api/workspace'
import { useAuthStore } from '../stores/auth'
import type { DashboardWorkspace } from '../types/api'

const authStore = useAuthStore()

const bodyFatRef = ref<HTMLDivElement | null>(null)
const weightRef = ref<HTMLDivElement | null>(null)
const completionRef = ref<HTMLDivElement | null>(null)
const bodyFatChart = ref<EChartsType | null>(null)
const weightChart = ref<EChartsType | null>(null)
const completionChart = ref<EChartsType | null>(null)
const loading = ref(false)

const workspace = ref<DashboardWorkspace>(createFallbackWorkspace(authStore.user?.role || 'COACH'))

const roleLabel = computed(() => {
  if (workspace.value.role === 'ADMIN') return '管理员'
  if (workspace.value.role === 'MEMBER') return '会员'
  return '私教'
})

const syncCharts = async () => {
  await nextTick()

  if (bodyFatRef.value) {
    bodyFatChart.value ??= init(bodyFatRef.value)
    bodyFatChart.value.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 16, right: 16, top: 24, bottom: 20, containLabel: true },
      xAxis: { type: 'category', data: workspace.value.bodyFatTrend.labels, boundaryGap: false },
      yAxis: { type: 'value' },
      series: [
        {
          type: 'line',
          smooth: true,
          data: workspace.value.bodyFatTrend.series,
          symbolSize: 8,
          lineStyle: { color: '#f97316', width: 3 },
          areaStyle: { color: 'rgba(249, 115, 22, 0.15)' }
        }
      ]
    })
  }

  if (weightRef.value) {
    weightChart.value ??= init(weightRef.value)
    weightChart.value.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 16, right: 16, top: 24, bottom: 20, containLabel: true },
      xAxis: { type: 'category', data: workspace.value.weightTrend.labels, boundaryGap: false },
      yAxis: { type: 'value' },
      series: [
        {
          type: 'line',
          smooth: true,
          data: workspace.value.weightTrend.series,
          symbolSize: 8,
          lineStyle: { color: '#22c55e', width: 3 },
          areaStyle: { color: 'rgba(34, 197, 94, 0.14)' }
        }
      ]
    })
  }

  if (completionRef.value) {
    completionChart.value ??= init(completionRef.value)
    completionChart.value.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 16, right: 16, top: 24, bottom: 20, containLabel: true },
      xAxis: { type: 'category', data: workspace.value.planCompletionTrend.labels },
      yAxis: { type: 'value', max: 100 },
      series: [
        {
          type: 'bar',
          barWidth: '42%',
          data: workspace.value.planCompletionTrend.series,
          itemStyle: {
            borderRadius: [12, 12, 0, 0],
            color: '#1f2937'
          }
        }
      ]
    })
  }
}

const loadWorkspace = async () => {
  loading.value = true
  try {
    const response = await fetchDashboardWorkspace()
    workspace.value = response.data
  } catch {
    workspace.value = createFallbackWorkspace(authStore.user?.role || 'COACH')
  } finally {
    loading.value = false
    syncCharts()
  }
}

watch(
  () => workspace.value,
  () => {
    syncCharts()
  },
  { deep: true }
)

onMounted(loadWorkspace)

function createFallbackWorkspace(role: DashboardWorkspace['role']): DashboardWorkspace {
  if (role === 'ADMIN') {
    return {
      role,
      headline: '把会员增长、私教执行和体测更新放到一个运营视角里。',
      subheadline: '今天建议先处理高风险会员预警，再检查新增注册和计划归档。',
      metrics: [
        { key: 'revenue-members', label: '活跃会员池', value: '128', hint: '本周净新增 14 人', delta: '+12%', tone: 'primary' },
        { key: 'coach-load', label: '教练负载', value: '87%', hint: '2 位教练接近满排班', delta: '+6%', tone: 'warning' },
        { key: 'alerts', label: '风险预警', value: '9', hint: '超过 21 天未复测', delta: '待处理', tone: 'danger' },
        { key: 'completion', label: '计划完成率', value: '82%', hint: '本周执行稳定', delta: '+4%', tone: 'success' }
      ],
      quickActions: [
        { title: '处理预警会员', description: '查看逾期复测与执行掉队名单', to: '/members', tone: 'warning' },
        { title: '检查训练计划', description: '清理已归档和暂停过久计划', to: '/plans', tone: 'primary' },
        { title: '查看经营分析', description: '对比近 30 天会员增长与留存', to: '/reports', tone: 'success' }
      ],
      todos: [
        { id: 'a-1', title: '处理 3 位高风险会员', description: '连续两次体脂回升，需要安排复测与回访。', dueLabel: '今天 18:00 前', status: 'urgent', to: '/members' },
        { id: 'a-2', title: '检查导入异常', description: '本周 CSV 导入失败 2 条，需要修正字段。', dueLabel: '今天', status: 'today', to: '/measurements' },
        { id: 'a-3', title: '回顾停滞计划', description: '暂停超过两周的计划建议重新评估。', dueLabel: '本周', status: 'upcoming', to: '/plans' }
      ],
      insights: [
        { title: '会员新增来源', value: '线下到店 46%', description: '目前最稳定的来源仍是门店咨询和老带新。', delta: '+8%', tone: 'primary' },
        { title: '复测及时率', value: '74%', description: '低于目标值 80%，建议加强自动提醒。', delta: '-6%', tone: 'warning' },
        { title: '私教续课倾向', value: '68%', description: '近两周执行率高的会员续课意愿明显更强。', delta: '+5%', tone: 'success' }
      ],
      memberSpotlights: [
        { memberId: 1, memberName: '王敏', stage: '减脂冲刺期', tag: '需复测', trendSummary: '过去 30 天体脂下降 1.7%', nextAction: '安排周六复测并更新计划', lastMeasurementDate: '2026-03-18', planStatus: 'ACTIVE' },
        { memberId: 2, memberName: '陈浩', stage: '增肌暂停期', tag: '计划暂停', trendSummary: '出差导致训练中断，肌肉量仍有基础。', nextAction: '恢复训练后重新设定负荷', lastMeasurementDate: '2026-03-12', planStatus: 'PAUSED' }
      ],
      feed: [
        { title: '新增会员来源校验', detail: '今天新注册 4 人，其中 2 人已分配私教。', time: '09:20', type: 'member' },
        { title: '体测导入完成', detail: '批量导入 18 条记录，2 条需修正字段。', time: '10:45', type: 'measurement' },
        { title: '计划归档提醒', detail: '3 条计划超过目标周期，建议关闭或重启。', time: '13:10', type: 'alert' }
      ],
      bodyFatTrend: { labels: ['第1周', '第2周', '第3周', '第4周'], series: [22.8, 22.1, 21.7, 21.3] },
      weightTrend: { labels: ['第1周', '第2周', '第3周', '第4周'], series: [58.2, 57.5, 56.8, 56.1] },
      planCompletionTrend: { labels: ['周一', '周二', '周三', '周四', '周五'], series: [78, 82, 75, 86, 88] }
    }
  }

  if (role === 'MEMBER') {
    return {
      role,
      headline: '把你的体测趋势、训练安排和恢复提醒整合在一个自助面板里。',
      subheadline: '今天最重要的是完成本周计划第 4 周训练，并预约下一次体测。',
      metrics: [
        { key: 'goal-progress', label: '目标进度', value: '76%', hint: '距离目标体脂还差 1.9%', delta: '+5%', tone: 'success' },
        { key: 'sessions', label: '本周训练次数', value: '3 / 4', hint: '还有 1 次力量训练待完成', delta: '差 1 次', tone: 'warning' },
        { key: 'streak', label: '连续打卡', value: '11 天', hint: '保持恢复与睡眠记录', delta: '+2 天', tone: 'primary' },
        { key: 'next-check', label: '下次体测', value: '3 天后', hint: '建议空腹晨测', delta: '已预约', tone: 'primary' }
      ],
      quickActions: [
        { title: '查看我的档案', description: '确认目标、近期体测和里程碑', to: '/members', tone: 'primary' },
        { title: '记录训练执行', description: '回顾本周计划和执行节奏', to: '/plans', tone: 'success' },
        { title: '查看趋势报告', description: '比较近 30 天身体变化', to: '/reports', tone: 'neutral' }
      ],
      todos: [
        { id: 'm-1', title: '预约下一次体测', description: '建议在周日完成复测，便于下周调整计划。', dueLabel: '3 天后', status: 'today', to: '/measurements' },
        { id: 'm-2', title: '完成下肢训练', description: '当前计划第 4 周第 2 课表尚未完成。', dueLabel: '今晚', status: 'urgent', to: '/plans' },
        { id: 'm-3', title: '更新本周反馈', description: '补充训练疲劳感与饮食执行情况。', dueLabel: '本周', status: 'upcoming', to: '/members' }
      ],
      insights: [
        { title: '体脂趋势', value: '-1.7%', description: '近 30 天维持稳定下降，节奏良好。', delta: '持续下降', tone: 'success' },
        { title: '体重波动', value: '0.6 kg', description: '近期波动处于健康区间，注意水分摄入。', delta: '可控', tone: 'primary' },
        { title: '执行风险', value: '周末易中断', description: '周末训练缺勤是当前最主要的断点。', delta: '需注意', tone: 'warning' }
      ],
      memberSpotlights: [
        { memberId: 1, memberName: '我的目标周期', stage: '减脂塑形第 4 周', tag: '本周重点', trendSummary: '力量课表现稳定，体脂仍在下降。', nextAction: '完成本周最后 1 次训练', lastMeasurementDate: '2026-03-18', planStatus: 'ACTIVE' }
      ],
      feed: [
        { title: '私教反馈已更新', detail: '建议周末补一节低强度有氧。', time: '昨天', type: 'plan' },
        { title: '体测完成', detail: '最新体脂 20.9%，肌肉量 38.7kg。', time: '03-18', type: 'measurement' },
        { title: '计划已刷新', detail: '第 4 周训练负荷已根据最新体测调整。', time: '03-18', type: 'alert' }
      ],
      bodyFatTrend: { labels: ['2/25', '3/03', '3/10', '3/18'], series: [22.5, 21.9, 21.4, 20.9] },
      weightTrend: { labels: ['2/25', '3/03', '3/10', '3/18'], series: [57.2, 56.8, 56.1, 55.8] },
      planCompletionTrend: { labels: ['第1周', '第2周', '第3周', '第4周'], series: [74, 82, 88, 76] }
    }
  }

  return {
    role,
    headline: '把你今天要跟进的会员、异常体测和执行掉队计划，集中到一个动作面板里。',
    subheadline: '先处理逾期复测会员，再更新高优先级计划参考值，最后回看近 30 天转化走势。',
    metrics: [
      { key: 'portfolio', label: '服务会员', value: '26', hint: '本周新增分配 3 人', delta: '+3', tone: 'primary' },
      { key: 'stale-check', label: '待复测会员', value: '7', hint: '超过 14 天未更新体测', delta: '优先处理', tone: 'warning' },
      { key: 'active-plan', label: '进行中计划', value: '18', hint: '其中 4 份处于关键周', delta: '+2', tone: 'success' },
      { key: 'risk-alert', label: '异常提醒', value: '4', hint: '体脂回升或训练执行不足', delta: '需干预', tone: 'danger' }
    ],
    quickActions: [
      { title: '安排复测', description: '筛选逾期会员并快速预约体测', to: '/measurements', tone: 'warning' },
      { title: '查看会员分层', description: '按目标、状态和风险查看会员池', to: '/members', tone: 'primary' },
      { title: '更新计划参考值', description: '体测变化后同步训练计划', to: '/plans', tone: 'success' }
    ],
    todos: [
      { id: 'c-1', title: '回访 4 位掉队会员', description: '近 7 天训练执行率低于 60%。', dueLabel: '今天下午', status: 'urgent', to: '/members' },
      { id: 'c-2', title: '补录体测记录', description: '门店纸质记录还有 6 条未入系统。', dueLabel: '今天', status: 'today', to: '/measurements' },
      { id: 'c-3', title: '调整王敏计划', description: '最新体脂下降明显，可提升动作强度。', dueLabel: '本周', status: 'upcoming', to: '/plans' }
    ],
    insights: [
      { title: '优先续课人群', value: '5 人', description: '近两周执行率高且目标反馈积极的会员。', delta: '高潜', tone: 'success' },
      { title: '复测缺口', value: '7 人', description: '需要把体测频率拉回到周节奏。', delta: '待补齐', tone: 'warning' },
      { title: '计划跟踪效率', value: '83%', description: '高于上周，说明跟进动作有效。', delta: '+7%', tone: 'primary' }
    ],
    memberSpotlights: [
      { memberId: 1, memberName: '王敏', stage: '减脂塑形第 4 周', tag: '重点推进', trendSummary: '体脂连续下降，适合加快训练节奏。', nextAction: '周六复测后更新参考值', lastMeasurementDate: '2026-03-18', planStatus: 'ACTIVE' },
      { memberId: 2, memberName: '陈浩', stage: '增肌恢复期', tag: '掉队风险', trendSummary: '近期因出差暂停训练，需重新激活计划。', nextAction: '先做轻量恢复周', lastMeasurementDate: '2026-03-12', planStatus: 'PAUSED' },
      { memberId: 3, memberName: '刘璇', stage: '产后恢复第 5 周', tag: '观察中', trendSummary: '恢复平稳，但节奏需要继续保守。', nextAction: '加强核心稳定动作反馈', lastMeasurementDate: '2026-03-14', planStatus: 'ACTIVE' }
    ],
    feed: [
      { title: '王敏完成复测', detail: '体脂继续下降，计划可加压。', time: '11:20', type: 'measurement' },
      { title: '陈浩计划已暂停', detail: '等待恢复训练时间确认。', time: '13:00', type: 'plan' },
      { title: '新会员已分配', detail: '新增 2 位会员进入你的服务池。', time: '15:10', type: 'member' }
    ],
    bodyFatTrend: { labels: ['2/25', '3/03', '3/10', '3/18'], series: [22.3, 21.8, 21.2, 20.8] },
    weightTrend: { labels: ['2/25', '3/03', '3/10', '3/18'], series: [58.1, 57.3, 56.6, 55.9] },
    planCompletionTrend: { labels: ['周一', '周二', '周三', '周四', '周五'], series: [68, 81, 76, 88, 84] }
  }
}
</script>

<template>
  <div class="page-shell dashboard-page">
    <section class="page-hero">
      <h2>{{ roleLabel }}角色工作台</h2>
      <p>{{ workspace.headline }}</p>
      <div class="page-hero-meta">
        <span class="hero-chip">{{ workspace.subheadline }}</span>
        <span class="hero-chip">{{ loading ? '正在同步后端数据…' : '已同步最新工作台数据' }}</span>
      </div>
    </section>

    <section class="metrics-grid">
      <article
        v-for="metric in workspace.metrics"
        :key="metric.key"
        class="metric-card"
        :data-tone="metric.tone"
      >
        <span class="metric-label">{{ metric.label }}</span>
        <strong>{{ metric.value }}</strong>
        <span class="metric-hint">{{ metric.hint }}</span>
        <span v-if="metric.delta" class="metric-delta">{{ metric.delta }}</span>
      </article>
    </section>

    <section class="cluster-grid">
      <div class="soft-grid">
        <article class="panel-card section-card">
          <div class="section-header">
            <div>
              <h3>今天要推进的动作</h3>
              <p>所有角色都围绕待办、提醒和下一步行动组织工作流。</p>
            </div>
            <RouterLink class="subtle-button" to="/members">进入会员中心</RouterLink>
          </div>
          <div class="action-grid">
            <RouterLink
              v-for="action in workspace.quickActions"
              :key="action.title"
              :to="action.to"
              class="action-card"
              :data-tone="action.tone"
            >
              <strong>{{ action.title }}</strong>
              <p>{{ action.description }}</p>
            </RouterLink>
          </div>
        </article>

        <article class="panel-card section-card">
          <div class="section-header">
            <div>
              <h3>重点成员 / 关键对象</h3>
              <p>把需要干预、推进或重点观察的人优先抬出来。</p>
            </div>
          </div>
          <div class="soft-grid">
            <RouterLink
              v-for="item in workspace.memberSpotlights"
              :key="`${item.memberId}-${item.memberName}`"
              class="spotlight-card"
              :to="`/members/${item.memberId}`"
            >
              <div class="spotlight-top">
                <div>
                  <strong>{{ item.memberName }}</strong>
                  <p>{{ item.stage }}</p>
                </div>
                <span class="pill pill-warning">{{ item.tag }}</span>
              </div>
              <p class="spotlight-summary">{{ item.trendSummary }}</p>
              <div class="spotlight-meta">
                <span>最近体测 {{ item.lastMeasurementDate || '-' }}</span>
                <span>计划状态 {{ item.planStatus || '-' }}</span>
              </div>
              <div class="spotlight-footer">{{ item.nextAction }}</div>
            </RouterLink>
          </div>
        </article>
      </div>

      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>待办与提醒</h3>
            <p>按优先级把今天必须处理的事情排好。</p>
          </div>
        </div>
        <div class="todo-list">
          <RouterLink
            v-for="todo in workspace.todos"
            :key="todo.id"
            :to="todo.to"
            class="todo-card"
            :data-status="todo.status"
          >
            <div class="todo-top">
              <strong>{{ todo.title }}</strong>
              <span class="pill" :class="todo.status === 'urgent' ? 'pill-danger' : todo.status === 'today' ? 'pill-warning' : 'pill-primary'">
                {{ todo.dueLabel }}
              </span>
            </div>
            <p>{{ todo.description }}</p>
          </RouterLink>
        </div>

        <div class="section-divider"></div>

        <div class="section-header inline">
          <div>
            <h4>实时动态</h4>
          </div>
        </div>
        <div class="feed-list">
          <div v-for="item in workspace.feed" :key="`${item.time}-${item.title}`" class="feed-item">
            <span class="feed-dot" :data-type="item.type"></span>
            <div>
              <strong>{{ item.title }}</strong>
              <p>{{ item.detail }}</p>
            </div>
            <span class="feed-time">{{ item.time }}</span>
          </div>
        </div>
      </article>
    </section>

    <section class="sub-grid">
      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>体脂趋势</h3>
            <p>最近一个观察周期内的体脂变化。</p>
          </div>
        </div>
        <div ref="bodyFatRef" class="chart-surface"></div>
      </article>

      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>体重趋势</h3>
            <p>配合体脂变化一起看，更容易判断计划效果。</p>
          </div>
        </div>
        <div ref="weightRef" class="chart-surface"></div>
      </article>

      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>计划完成热度</h3>
            <p>帮助判断执行波峰波谷，决定提醒节奏。</p>
          </div>
        </div>
        <div ref="completionRef" class="chart-surface"></div>
      </article>
    </section>

    <section class="sub-grid">
      <article
        v-for="insight in workspace.insights"
        :key="insight.title"
        class="panel-card section-card insight-card"
        :data-tone="insight.tone"
      >
        <span class="metric-label">{{ insight.title }}</span>
        <strong>{{ insight.value }}</strong>
        <p>{{ insight.description }}</p>
        <span v-if="insight.delta" class="metric-delta">{{ insight.delta }}</span>
      </article>
    </section>
  </div>
</template>

<style scoped>
.action-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
  gap: 14px;
}

.action-card {
  padding: 18px;
  border-radius: 20px;
  border: 1px solid rgba(148, 163, 184, 0.22);
  background: rgba(255, 255, 255, 0.72);
  transition: transform 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.action-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.action-card[data-tone='primary'] {
  border-color: rgba(249, 115, 22, 0.28);
}

.action-card[data-tone='success'] {
  border-color: rgba(22, 163, 74, 0.22);
}

.action-card[data-tone='warning'] {
  border-color: rgba(217, 119, 6, 0.22);
}

.action-card strong,
.spotlight-card strong,
.todo-card strong,
.feed-item strong {
  display: block;
}

.action-card p,
.spotlight-card p,
.todo-card p,
.feed-item p,
.insight-card p {
  margin: 8px 0 0;
  color: var(--text-secondary);
}

.spotlight-card {
  padding: 18px;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(148, 163, 184, 0.18);
  transition: transform 0.18s ease, border-color 0.18s ease;
}

.spotlight-card:hover {
  transform: translateY(-2px);
  border-color: rgba(249, 115, 22, 0.24);
}

.spotlight-top,
.todo-top,
.feed-item {
  display: flex;
  gap: 12px;
  justify-content: space-between;
}

.spotlight-summary {
  margin-top: 14px;
}

.spotlight-meta {
  margin-top: 12px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px 12px;
  color: var(--text-muted);
  font-size: 13px;
}

.spotlight-footer {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid rgba(148, 163, 184, 0.18);
  color: var(--primary-strong);
  font-weight: 600;
}

.todo-list,
.feed-list {
  display: grid;
  gap: 12px;
}

.todo-card {
  padding: 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.76);
  border: 1px solid rgba(148, 163, 184, 0.18);
}

.todo-card[data-status='urgent'] {
  border-color: rgba(220, 38, 38, 0.24);
}

.todo-card[data-status='today'] {
  border-color: rgba(217, 119, 6, 0.24);
}

.section-divider {
  height: 1px;
  margin: 20px 0;
  background: rgba(148, 163, 184, 0.18);
}

.feed-item {
  align-items: flex-start;
}

.feed-dot {
  width: 12px;
  height: 12px;
  margin-top: 6px;
  border-radius: 999px;
  flex: none;
  background: #f97316;
}

.feed-dot[data-type='plan'] {
  background: #22c55e;
}

.feed-dot[data-type='member'] {
  background: #1f2937;
}

.feed-dot[data-type='alert'] {
  background: #dc2626;
}

.feed-time {
  color: var(--text-muted);
  font-size: 13px;
  white-space: nowrap;
}

.insight-card strong {
  display: block;
  margin-top: 16px;
  font-size: 2rem;
  font-family: 'Fira Code', monospace;
}

.insight-card[data-tone='success'] {
  border-color: rgba(22, 163, 74, 0.2);
}

.insight-card[data-tone='warning'] {
  border-color: rgba(217, 119, 6, 0.2);
}

@media (max-width: 768px) {
  .spotlight-top,
  .todo-top,
  .feed-item {
    flex-direction: column;
  }

  .feed-time {
    white-space: normal;
  }
}
</style>
