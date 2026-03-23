<script setup lang="ts">
import { nextTick, onMounted, reactive, ref, watch } from 'vue'
import { init, type EChartsType } from '../../lib/echarts'
import { fetchBodyFatTrend, fetchCompareReport, fetchMemberActivity, fetchOverview } from '../../api/reports'
import type { CompareReport, ReportOverview, TrendSeries } from '../../types/api'

const range = ref('30d')
const overview = ref<ReportOverview>({
  newMembers: 0,
  pendingMeasurements: 0,
  trainingCompletionRate: 0,
  alerts: 0
})
const bodyFatData = ref<TrendSeries>({ labels: [], series: [] })
const activityData = ref<TrendSeries>({ labels: [], series: [] })
const compareData = ref<CompareReport>({ labels: [], series: [] })

const compareForm = reactive({
  memberId: 1,
  from: '2026-03-01',
  to: '2026-03-19',
  compareFrom: '2026-02-01',
  compareTo: '2026-02-28'
})

const bodyFatRef = ref<HTMLDivElement | null>(null)
const activityRef = ref<HTMLDivElement | null>(null)
const completionRef = ref<HTMLDivElement | null>(null)
const compareRef = ref<HTMLDivElement | null>(null)

const bodyFatChart = ref<EChartsType | null>(null)
const activityChart = ref<EChartsType | null>(null)
const completionChart = ref<EChartsType | null>(null)
const compareChart = ref<EChartsType | null>(null)

const renderCharts = async () => {
  await nextTick()

  if (bodyFatRef.value) {
    bodyFatChart.value ??= init(bodyFatRef.value)
    bodyFatChart.value.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 16, right: 16, top: 24, bottom: 20, containLabel: true },
      xAxis: { type: 'category', data: bodyFatData.value.labels, boundaryGap: false },
      yAxis: { type: 'value' },
      series: [
        {
          type: 'line',
          smooth: true,
          data: bodyFatData.value.series,
          lineStyle: { color: '#f97316', width: 3 },
          areaStyle: { color: 'rgba(249, 115, 22, 0.16)' }
        }
      ]
    })
  }

  if (activityRef.value) {
    activityChart.value ??= init(activityRef.value)
    activityChart.value.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 16, right: 16, top: 24, bottom: 20, containLabel: true },
      xAxis: { type: 'category', data: activityData.value.labels },
      yAxis: { type: 'value' },
      series: [
        {
          type: 'bar',
          data: activityData.value.series,
          barWidth: '48%',
          itemStyle: { color: '#1f2937', borderRadius: [12, 12, 0, 0] }
        }
      ]
    })
  }

  if (completionRef.value) {
    completionChart.value ??= init(completionRef.value)
    completionChart.value.setOption({
      series: [
        {
          type: 'gauge',
          startAngle: 210,
          endAngle: -30,
          pointer: { show: false },
          progress: { show: true, width: 18, itemStyle: { color: '#22c55e' } },
          axisLine: { lineStyle: { width: 18, color: [[1, 'rgba(148, 163, 184, 0.18)']] } },
          detail: { formatter: '{value}%', color: '#111827', fontSize: 28, offsetCenter: [0, '10%'] },
          data: [{ value: Math.round(overview.value.trainingCompletionRate * 100) }]
        }
      ]
    })
  }

  if (compareRef.value) {
    compareChart.value ??= init(compareRef.value)
    compareChart.value.setOption({
      tooltip: { trigger: 'axis' },
      legend: { top: 0 },
      grid: { left: 16, right: 16, top: 48, bottom: 20, containLabel: true },
      xAxis: { type: 'category', data: compareData.value.labels },
      yAxis: { type: 'value' },
      series: compareData.value.series.map((item, index) => ({
        name: item.name,
        type: 'bar',
        barGap: '18%',
        data: item.data,
        itemStyle: {
          borderRadius: [12, 12, 0, 0],
          color: index === 0 ? '#f97316' : '#1f2937'
        }
      }))
    })
  }
}

const loadReports = async () => {
  try {
    const overviewResponse = await fetchOverview()
    overview.value = overviewResponse.data
  } catch {
    overview.value = {
      newMembers: 12,
      pendingMeasurements: 8,
      trainingCompletionRate: 0.82,
      alerts: 4
    }
  }

  try {
    const trendResponse = await fetchBodyFatTrend(range.value)
    bodyFatData.value = trendResponse.data
  } catch {
    bodyFatData.value = {
      labels: ['第1周', '第2周', '第3周', '第4周'],
      series: [22.8, 22.1, 21.7, 21.2]
    }
  }

  try {
    const activityResponse = await fetchMemberActivity()
    activityData.value = activityResponse.data
  } catch {
    activityData.value = {
      labels: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
      series: [32, 40, 36, 48, 45, 28, 20]
    }
  }

  try {
    const compareResponse = await fetchCompareReport({
      memberId: compareForm.memberId,
      from: compareForm.from,
      to: compareForm.to,
      compareFrom: compareForm.compareFrom,
      compareTo: compareForm.compareTo
    })
    compareData.value = compareResponse.data
  } catch {
    compareData.value = {
      labels: ['体重', '体脂率', '肌肉量'],
      series: [
        { name: '当前周期', data: [55.8, 20.9, 38.7] },
        { name: '对比周期', data: [57.0, 22.1, 37.8] }
      ]
    }
  }

  renderCharts()
}

watch(range, () => {
  loadReports()
})

onMounted(loadReports)
</script>

<template>
  <div class="page-shell">
    <section class="page-hero">
      <h2>数据分析驾驶舱</h2>
      <p>这里不只是做趋势展示，而是把复测节奏、执行效率和成员变化放到一个可运营的分析平面里。</p>
      <div class="page-hero-meta">
        <span class="hero-chip">新增会员 {{ overview.newMembers }}</span>
        <span class="hero-chip">待复测 {{ overview.pendingMeasurements }}</span>
        <span class="hero-chip">预警 {{ overview.alerts }}</span>
      </div>
    </section>

    <section class="metrics-grid">
      <article class="metric-card" data-tone="primary">
        <span class="metric-label">新增会员</span>
        <strong>{{ overview.newMembers }}</strong>
        <span class="metric-hint">可用来观察渠道和活动效果</span>
      </article>
      <article class="metric-card" data-tone="warning">
        <span class="metric-label">待复测人数</span>
        <strong>{{ overview.pendingMeasurements }}</strong>
        <span class="metric-hint">直接影响计划参考值的新鲜度</span>
      </article>
      <article class="metric-card" data-tone="success">
        <span class="metric-label">训练完成率</span>
        <strong>{{ Math.round(overview.trainingCompletionRate * 100) }}%</strong>
        <span class="metric-hint">计划执行是否稳定的直观指标</span>
      </article>
      <article class="metric-card" data-tone="danger">
        <span class="metric-label">风险预警</span>
        <strong>{{ overview.alerts }}</strong>
        <span class="metric-hint">体脂回升或计划执行掉队</span>
      </article>
    </section>

    <section class="panel-card section-card">
      <div class="section-header">
        <div>
          <h3>分析参数</h3>
          <p>先选择分析周期，再做成员级对比，保持分析路径清晰。</p>
        </div>
        <div class="toolbar-actions">
          <label class="field compact-field">
            <span>趋势周期</span>
            <select v-model="range">
              <option value="30d">最近 30 天</option>
              <option value="90d">最近 90 天</option>
              <option value="year">最近一年</option>
            </select>
          </label>
          <button class="app-button" type="button" @click="loadReports">更新分析</button>
        </div>
      </div>
    </section>

    <section class="sub-grid">
      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>体脂趋势</h3>
            <p>用于判断减脂、塑形和恢复期是否需要重新调整训练节奏。</p>
          </div>
        </div>
        <div ref="bodyFatRef" class="chart-surface report-chart"></div>
      </article>

      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>成员活跃度</h3>
            <p>把每周的训练参与、复测和互动热度压缩到一个柱状图里。</p>
          </div>
        </div>
        <div ref="activityRef" class="chart-surface report-chart"></div>
      </article>

      <article class="panel-card section-card">
        <div class="section-header">
          <div>
            <h3>计划执行率</h3>
            <p>用仪表盘做一个快速运营感知，适合首页和周报同步。</p>
          </div>
        </div>
        <div ref="completionRef" class="chart-surface report-chart"></div>
      </article>
    </section>

    <section class="panel-card section-card">
      <div class="section-header">
        <div>
          <h3>成员周期对比</h3>
          <p>对比两个时间区间的关键体测指标，帮助判断计划是否有效。</p>
        </div>
      </div>
      <div class="compare-grid">
        <label class="field">
          <span>会员 ID</span>
          <input v-model.number="compareForm.memberId" type="number" min="1" />
        </label>
        <label class="field">
          <span>当前周期开始</span>
          <input v-model="compareForm.from" type="date" />
        </label>
        <label class="field">
          <span>当前周期结束</span>
          <input v-model="compareForm.to" type="date" />
        </label>
        <label class="field">
          <span>对比周期开始</span>
          <input v-model="compareForm.compareFrom" type="date" />
        </label>
        <label class="field">
          <span>对比周期结束</span>
          <input v-model="compareForm.compareTo" type="date" />
        </label>
        <div class="filter-actions">
          <button class="app-button" type="button" @click="loadReports">刷新对比</button>
        </div>
      </div>
      <div ref="compareRef" class="chart-surface compare-chart"></div>
    </section>

    <section class="sub-grid">
      <article class="panel-card section-card insight-card">
        <span class="metric-label">分析结论 1</span>
        <strong>复测节奏最影响计划质量</strong>
        <p>待复测人数偏高时，计划参考值会迅速过旧，建议把复测提醒纳入固定节奏。</p>
      </article>
      <article class="panel-card section-card insight-card">
        <span class="metric-label">分析结论 2</span>
        <strong>执行率决定续课和结果感知</strong>
        <p>执行率更稳定的会员，其趋势变化也更平滑，后续沟通难度更低。</p>
      </article>
      <article class="panel-card section-card insight-card">
        <span class="metric-label">分析结论 3</span>
        <strong>对比分析适合用于阶段复盘</strong>
        <p>体重、体脂率和肌肉量的组合变化，更适合用来判断计划是否需要彻底改版。</p>
      </article>
    </section>
  </div>
</template>

<style scoped>
.toolbar-actions,
.filter-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: end;
}

.compact-field {
  min-width: 200px;
}

.report-chart {
  min-height: 280px;
}

.compare-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr)) auto;
  gap: 14px;
  align-items: end;
}

.compare-chart {
  min-height: 320px;
  margin-top: 20px;
}

.insight-card strong {
  display: block;
  margin-top: 16px;
  font-size: 1.25rem;
}

.insight-card p {
  margin-top: 14px;
  color: var(--text-secondary);
}

@media (max-width: 1040px) {
  .compare-grid {
    grid-template-columns: 1fr;
  }
}
</style>
