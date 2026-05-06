<template>
  <div class="user-detail" v-loading="loading">
    <div class="page-back">
      <el-button @click="$router.push('/users')" text>
        <el-icon><i class="el-icon-arrow-left" /></el-icon> 返回用户列表
      </el-button>
    </div>

    <template v-if="detail">
      <!-- 用户基本信息 -->
      <el-card class="info-card">
        <div class="user-info-header">
          <el-avatar :size="64" :src="detail.user.avatarUrl || undefined">
            {{ (detail.user.username || '用户')[0] }}
          </el-avatar>
          <div class="user-info-body">
            <h2>{{ detail.user.username }}</h2>
            <div class="info-tags">
              <!-- 用户类型标签 -->
              <el-tag v-if="detail.user.type === 2" type="danger" size="small">超级管理员</el-tag>
              <el-tag v-else-if="detail.user.type === 1" type="warning" size="small">管理员</el-tag>
              <el-tag v-else type="info" size="small">普通用户</el-tag>
            </div>
          </div>
        </div>
        <el-descriptions :column="4" border style="margin-top: 20px;">
          <el-descriptions-item label="手机号">{{ detail.user.phone || '未绑定' }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatDateTime(detail.user.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="最后登录">{{ detail.user.lastLoginAt ? formatDateTime(detail.user.lastLoginAt) : '从未登录' }}</el-descriptions-item>
          <el-descriptions-item label="在学词书">{{ detail.currentWordBookName || '未选择' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 学习数据看板 -->
      <div class="section-header">
        <h3 class="section-title">学习数据看板</h3>
        <el-divider direction="vertical" style="height: 24px;" />
        <span class="section-subtitle">{{ detail.statistics.currentStreak }} 天连续打卡</span>
      </div>
      <div class="stats-grid">
        <el-card class="stat-card primary">
          <div class="stat-icon-wrapper">
            <el-icon><i class="el-icon-book-open" /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">今日学习&amp;复习</div>
            <div class="stat-value">{{ detail.todayCheckIn.wordsLearned + detail.todayCheckIn.wordsReviewed }}<span class="stat-unit">词</span></div>
          </div>
        </el-card>
        <el-card class="stat-card success">
          <div class="stat-icon-wrapper">
            <el-icon><i class="el-icon-trophy" /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">累计学习</div>
            <div class="stat-value">{{ detail.statistics.totalWordsLearned }}<span class="stat-unit">词</span></div>
          </div>
        </el-card>
        <el-card class="stat-card warning">
          <div class="stat-icon-wrapper">
            <el-icon><i class="el-icon-clock" /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">今日总时长</div>
            <div class="stat-value">{{ formatMinutes(detail.todayCheckIn.durationSeconds) }}<span class="stat-unit">分钟</span></div>
          </div>
        </el-card>
        <el-card class="stat-card info">
          <div class="stat-icon-wrapper">
            <el-icon><i class="el-icon-calendar-check" /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-label">累计时长</div>
            <div class="stat-value">{{ formatMinutes(detail.statistics.totalStudySeconds) }}<span class="stat-unit">分钟</span></div>
          </div>
        </el-card>
      </div>

      <!-- 图表行: 记忆保持率曲线 + 词汇掌握状态 -->
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="15">
          <el-card>
            <div class="chart-title">记忆保持率曲线 (对比艾宾浩斯曲线)</div>
            <div ref="retentionChartRef" style="width: 100%; height: 350px;"></div>
            <div v-if="!hasRetentionData" class="chart-empty">暂无学习数据</div>
          </el-card>
        </el-col>
        <el-col :span="9">
          <el-card>
            <div class="chart-title">词汇掌握状态</div>
            <div ref="masteryChartRef" style="width: 100%; height: 350px;"></div>
            <div v-if="!hasMasteryData" class="chart-empty">暂无学习数据</div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 学习日历 + 成就徽章 -->
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="15">
          <el-card>
            <div class="chart-title">学习日历</div>
            <div class="calendar">
              <div class="calendar-header">
                <div class="month-nav" @click="changeMonth(-1)">‹</div>
                <div class="month-label">{{ calendarYear }}年 {{ calendarMonth }}月</div>
                <div class="month-nav" :class="{ disabled: isCurrentMonth }" @click="!isCurrentMonth && changeMonth(1)">›</div>
              </div>
              <div class="calendar-weekdays">
                <div v-for="d in ['日','一','二','三','四','五','六']" :key="d" class="weekday">{{ d }}</div>
              </div>
              <div class="calendar-grid">
                <div v-for="(cell, idx) in calendarCells" :key="idx"
                     :class="['day-cell', { 'is-today': cell.isToday, 'is-checked': cell.checkedIn && cell.currentMonth, 'is-other-month': !cell.currentMonth }]"
                     @click="cell.checkedIn && cell.currentMonth && showDayDetail(cell)">
                  <span class="day-number">{{ cell.day }}</span>
                  <span v-if="cell.checkedIn && cell.currentMonth" class="day-dot"></span>
                </div>
              </div>
            </div>
            <div class="calendar-summary">
              累计打卡 <strong>{{ detail.statistics.totalStudyDays }}</strong> 天
            </div>
            <!-- 日期详情弹窗 -->
            <el-dialog v-model="showDayDialog" :title="dayDialogTitle" width="400px">
              <el-descriptions :column="1" border v-if="selectedDay">
                <el-descriptions-item label="学习词数">{{ selectedDay.wordsLearned }} 个</el-descriptions-item>
                <el-descriptions-item label="复习词数">{{ selectedDay.wordsReviewed }} 个</el-descriptions-item>
                <el-descriptions-item label="学习时长">{{ formatDuration(selectedDay.durationSeconds) }}</el-descriptions-item>
              </el-descriptions>
            </el-dialog>
          </el-card>
        </el-col>
        <el-col :span="9">
          <el-card>
            <div class="chart-title">成就徽章</div>
            <div v-if="detail.badges.length > 0" class="badge-grid">
              <div v-for="badge in detail.badges" :key="badge.id" class="badge-item" @click="showBadgeDetail(badge)">
                <div class="badge-icon">{{ badgeEmoji(badge.conditionType) }}</div>
                <div class="badge-name">{{ badge.badgeName }}</div>
              </div>
            </div>
            <el-empty v-else description="暂无徽章" :image-size="80" />
            <!-- 徽章详情弹窗 -->
            <el-dialog v-model="showBadgeDialog" :title="selectedBadge?.badgeName" width="400px">
              <div class="badge-detail" v-if="selectedBadge">
                <div class="badge-detail-icon">{{ badgeEmoji(selectedBadge.conditionType) }}</div>
                <p class="badge-detail-desc">{{ selectedBadge.badgeDesc }}</p>
                <el-descriptions :column="1" border>
                  <el-descriptions-item label="徽章编码">{{ selectedBadge.badgeCode }}</el-descriptions-item>
                  <el-descriptions-item label="达成条件">{{ conditionText(selectedBadge) }}</el-descriptions-item>
                </el-descriptions>
              </div>
            </el-dialog>
          </el-card>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRoute } from 'vue-router'
import { appUserApi } from '../../api'
import * as echarts from 'echarts'

const route = useRoute()
const userId = Number(route.params.id)

const loading = ref(false)
const detail = ref<any>(null)

// 图表 refs
const retentionChartRef = ref<HTMLElement>()
const masteryChartRef = ref<HTMLElement>()
let retentionChart: echarts.ECharts | null = null
let masteryChart: echarts.ECharts | null = null

// 日历
const calendarYear = ref(new Date().getFullYear())
const calendarMonth = ref(new Date().getMonth() + 1)
const calendarData = ref<any[]>([])

// 弹窗
const showDayDialog = ref(false)
const selectedDay = ref<any>(null)
const dayDialogTitle = ref('')
const showBadgeDialog = ref(false)
const selectedBadge = ref<any>(null)

const hasMasteryData = computed(() => {
  return detail.value?.masteryDistribution?.length > 0
})

const hasRetentionData = computed(() => {
  return detail.value?.retentionCurve?.userCurve?.length > 0
})

onMounted(async () => {
  await loadDetail()
  await loadCalendar()
})

onUnmounted(() => {
  retentionChart?.dispose()
  masteryChart?.dispose()
})

async function loadDetail() {
  loading.value = true
  try {
    detail.value = await appUserApi.detail(userId) as any
    await nextTick()
    initCharts()
  } finally {
    loading.value = false
  }
}

async function loadCalendar() {
  try {
    calendarData.value = await appUserApi.calendar(userId, calendarYear.value, calendarMonth.value) as any || []
  } catch { calendarData.value = [] }
}

const isCurrentMonth = computed(() => {
  const now = new Date()
  return calendarYear.value === now.getFullYear() && calendarMonth.value === now.getMonth() + 1
})

function changeMonth(delta: number) {
  calendarMonth.value += delta
  if (calendarMonth.value > 12) { calendarMonth.value = 1; calendarYear.value++ }
  if (calendarMonth.value < 1) { calendarMonth.value = 12; calendarYear.value-- }
  loadCalendar()
}

// 日历格子
const calendarCells = computed(() => {
  const y = calendarYear.value, m = calendarMonth.value
  const firstDay = new Date(y, m - 1, 1).getDay()
  const daysInMonth = new Date(y, m, 0).getDate()
  const prevDays = new Date(y, m - 1, 0).getDate()
  const today = new Date()
  const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`

  const checkinMap: Record<string, any> = {}
  for (const c of calendarData.value) {
    checkinMap[c.checkInDate] = c
  }

  const cells: any[] = []
  // Previous month padding
  for (let i = firstDay - 1; i >= 0; i--) {
    cells.push({ day: prevDays - i, currentMonth: false, checkedIn: false })
  }
  // Current month
  for (let d = 1; d <= daysInMonth; d++) {
    const dateStr = `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    const ci = checkinMap[dateStr]
    cells.push({
      day: d, currentMonth: true, checkedIn: !!ci, isToday: dateStr === todayStr,
      wordsLearned: ci?.wordsLearned || 0, wordsReviewed: ci?.wordsReviewed || 0,
      durationSeconds: ci?.durationSeconds || 0, dateStr
    })
  }
  // Next month padding
  const remaining = 42 - cells.length
  for (let d = 1; d <= remaining; d++) {
    cells.push({ day: d, currentMonth: false, checkedIn: false })
  }
  return cells
})

function showDayDetail(cell: any) {
  selectedDay.value = cell
  dayDialogTitle.value = `${cell.dateStr} 学习详情`
  showDayDialog.value = true
}

function showBadgeDetail(badge: any) {
  selectedBadge.value = badge
  showBadgeDialog.value = true
}

function badgeEmoji(type: string) {
  switch (type) {
    case 'STREAK_DAYS': return '\uD83D\uDD25'
    case 'WORDS_MASTERED': return '\uD83C\uDFC6'
    case 'TOTAL_DAYS': return '\u2B50'
    default: return '\uD83C\uDF1F'
  }
}

function conditionText(badge: any) {
  switch (badge.conditionType) {
    case 'STREAK_DAYS': return `连续打卡 ${badge.conditionValue} 天`
    case 'WORDS_MASTERED': return `掌握 ${badge.conditionValue} 个单词`
    case 'TOTAL_DAYS': return `累计学习 ${badge.conditionValue} 天`
    default: return `${badge.conditionType}: ${badge.conditionValue}`
  }
}

function formatDateTime(dateStr: string): string {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  const s = String(d.getSeconds()).padStart(2, '0')
  return `${y}-${m}-${day}  ${h}:${min}:${s}`
}

function formatDuration(seconds: number) {
  if (!seconds) return '0分钟'
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  if (h > 0) return `${h}小时${m}分钟`
  return `${m}分钟`
}

function formatMinutes(seconds: number) {
  if (!seconds) return '0'
  return Math.floor(seconds / 60).toString()
}

// ECharts
function initCharts() {
  if (!detail.value) return

  // 记忆保持率曲线
  if (retentionChartRef.value) {
    retentionChart = echarts.init(retentionChartRef.value)
    const rc = detail.value.retentionCurve
    const series: any[] = [
      {
        name: '标准遗忘曲线', type: 'line', smooth: true,
        data: rc.standardCurve,
        lineStyle: { type: 'dashed', color: '#999' },
        itemStyle: { color: '#999' }
      }
    ]
    if (rc.userCurve && rc.userCurve.length > 0) {
      series.push({
        name: '用户记忆曲线', type: 'line', smooth: true,
        data: rc.userCurve,
        areaStyle: { opacity: 0.1, color: '#4a90e2' },
        lineStyle: { color: '#4a90e2' },
        itemStyle: { color: '#4a90e2' }
      })
    }
    retentionChart.setOption({
      tooltip: { trigger: 'axis', formatter: (params: any) => {
        let s = params[0].axisValue + '<br/>'
        for (const p of params) s += `${p.marker} ${p.seriesName}: ${p.value}%<br/>`
        return s
      }},
      legend: { data: ['标准遗忘曲线', '用户记忆曲线'], bottom: 0 },
      grid: { top: 20, right: 20, bottom: 40, left: 50 },
      xAxis: { type: 'category', data: rc.periods, axisTick: { alignWithLabel: true } },
      yAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value}%' } },
      series
    })
  }

  // 词汇掌握饼图
  if (masteryChartRef.value) {
    masteryChart = echarts.init(masteryChartRef.value)
    const dist = detail.value.masteryDistribution || []
    const levelNames: Record<number, string> = { 1: '新词', 2: '复习中', 3: '已掌握' }
    const levelColors: Record<number, string> = { 1: '#FFA726', 2: '#42A5F5', 3: '#66BB6A' }

    const pieData = dist
      .filter((item: any) => Number(item.mastery_level) >= 1)
      .map((item: any) => ({
        value: Number(item.cnt),
        name: levelNames[item.mastery_level],
        itemStyle: { color: levelColors[item.mastery_level] }
      }))

    masteryChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c}个 ({d}%)' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie', radius: ['45%', '70%'], center: ['50%', '45%'],
        label: { show: true, formatter: '{b}\n{c}个' },
        data: pieData.length > 0 ? pieData : [{ value: 0, name: '暂无数据', itemStyle: { color: '#eee' } }]
      }]
    })
  }
}

// 窗口 resize
function handleResize() {
  retentionChart?.resize()
  masteryChart?.resize()
}
onMounted(() => window.addEventListener('resize', handleResize))
onUnmounted(() => window.removeEventListener('resize', handleResize))
</script>

<style lang="scss" scoped>
.user-detail {
  animation: fadeIn 0.3s ease-out;
  max-width: 1400px;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-header {
  margin-bottom: 16px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 14px;
  color: #6B7280;
  transition: all 0.2s ease;

  &:hover {
    color: #4F46E5;
    background: #EEF2FF;
  }
}

.info-card {
  border-radius: 16px;
  border: none;
  margin-bottom: 20px;
}

.user-info-header {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-avatar {
  background: linear-gradient(135deg, #4F46E5 0%, #7C3AED 100%);
  color: white;
  font-weight: 600;
  font-size: 28px;
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.3);
}

.user-info-body h2 {
  margin: 0 0 10px 0;
  font-size: 22px;
  font-weight: 600;
  color: #1F2937;
}

.info-tags {
  display: flex;
  gap: 8px;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin: 28px 0 20px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

.section-subtitle {
  font-size: 14px;
  color: #4F46E5;
  font-weight: 500;
  padding: 4px 12px;
  background: rgba(79, 70, 229, 0.1);
  border-radius: 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  border-radius: 16px;
  border: none;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 30px rgba(0, 0, 0, 0.1);
  }

  :deep(.el-card__body) {
    display: flex;
    align-items: center;
    padding: 20px;
    gap: 16px;
  }

  &.primary {
    :deep(.el-card__body) {
      background: linear-gradient(135deg, #667EEA 0%, #764BA2 100%);
    }
    .stat-icon-wrapper { background: rgba(255, 255, 255, 0.2); }
    .stat-label, .stat-unit { color: rgba(255, 255, 255, 0.85); }
    .stat-value { color: #fff; }
    .el-icon { color: #fff; }
  }

  &.success {
    :deep(.el-card__body) {
      background: linear-gradient(135deg, #11998E 0%, #38EF7D 100%);
    }
    .stat-icon-wrapper { background: rgba(255, 255, 255, 0.2); }
    .stat-label, .stat-unit { color: rgba(255, 255, 255, 0.85); }
    .stat-value { color: #fff; }
    .el-icon { color: #fff; }
  }

  &.warning {
    :deep(.el-card__body) {
      background: linear-gradient(135deg, #FC4A1A 0%, #F7B733 100%);
    }
    .stat-icon-wrapper { background: rgba(255, 255, 255, 0.2); }
    .stat-label, .stat-unit { color: rgba(255, 255, 255, 0.85); }
    .stat-value { color: #fff; }
    .el-icon { color: #fff; }
  }

  &.info {
    :deep(.el-card__body) {
      background: linear-gradient(135deg, #4FACFE 0%, #00F2FE 100%);
    }
    .stat-icon-wrapper { background: rgba(255, 255, 255, 0.2); }
    .stat-label, .stat-unit { color: rgba(255, 255, 255, 0.85); }
    .stat-value { color: #fff; }
    .el-icon { color: #fff; }
  }
}

.stat-icon-wrapper {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  .el-icon {
    font-size: 24px;
  }
}

.stat-content {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1F2937;
  line-height: 1.3;
}

.stat-unit {
  font-size: 14px;
  font-weight: 500;
  margin-left: 4px;
}

.stat-label {
  font-size: 13px;
  color: #6B7280;
  margin-top: 4px;
}

.charts-row {
  margin-bottom: 20px;
}

.chart-card,
.calendar-card,
.badge-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  }

  :deep(.el-card__body) {
    padding: 20px;
  }
}

.chart-header,
.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 15px;
  color: #374151;
  margin-bottom: 16px;

  .el-icon {
    color: #4F46E5;
  }
}

.chart-empty {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: #9CA3AF;
  font-size: 14px;
}

.calendar {
  .calendar-header {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 24px;
    margin-bottom: 20px;
  }

  .month-nav {
    width: 36px;
    height: 36px;
    border-radius: 10px;
    background: #F3F4F6;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
    color: #6B7280;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.2s ease;
    user-select: none;

    &:hover {
      background: #E5E7EB;
      color: #374151;
    }

    &.disabled {
      color: #D1D5DB;
      cursor: not-allowed;

      &:hover {
        background: #F3F4F6;
        color: #D1D5DB;
      }
    }
  }

  .month-label {
    font-size: 15px;
    font-weight: 600;
    color: #374151;
    min-width: 100px;
    text-align: center;
  }

  .calendar-weekdays {
    display: flex;
    margin-bottom: 8px;
  }

  .weekday {
    flex: 1;
    text-align: center;
    font-size: 12px;
    color: #9CA3AF;
    font-weight: 500;
    padding: 6px 0;
  }

  .calendar-grid {
    display: flex;
    flex-wrap: wrap;
  }

  .day-cell {
    width: calc(100% / 7);
    padding: 10px 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    border-radius: 8px;
    cursor: default;
    transition: all 0.15s ease;

    &.is-today {
      background: rgba(79, 70, 229, 0.08);
      box-shadow: inset 0 0 0 2px #4F46E5;

      .day-number {
        color: #4F46E5;
        font-weight: 600;
      }
    }

    &.is-checked {
      background: rgba(16, 185, 129, 0.08);
      cursor: pointer;

      .day-number {
        color: #059669;
        font-weight: 600;
      }

      &:hover {
        background: rgba(16, 185, 129, 0.18);
      }

      &.is-today {
        background: rgba(79, 70, 229, 0.08);
        box-shadow: inset 0 0 0 2px #4F46E5;

        .day-number {
          color: #4F46E5;
        }

        &:hover {
          background: rgba(79, 70, 229, 0.14);
        }
      }
    }

    &.is-other-month .day-number {
      color: #D1D5DB;
    }

    &:not(.is-other-month):not(.is-today):not(.is-checked) .day-number {
      color: #374151;
    }

    .day-number {
      font-size: 13px;
      line-height: 1;
    }

    .day-dot {
      width: 5px;
      height: 5px;
      border-radius: 50%;
      background: #10B981;
      margin-top: 3px;
    }

    &.is-today .day-dot {
      background: #4F46E5;
    }
  }

  .calendar-summary {
    text-align: center;
    margin-top: 16px;
    font-size: 13px;
    color: #6B7280;

    strong {
      color: #4F46E5;
      font-size: 18px;
    }
  }
}

.badge-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
}

.badge-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 12px;
  border-radius: 16px;
  background: linear-gradient(145deg, #FAFBFC 0%, #F3F4F6 100%);
  border: 1px solid #E5E7EB;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 3px;
    background: linear-gradient(90deg, #4F46E5 0%, #7C3AED 100%);
    opacity: 0;
    transition: opacity 0.3s ease;
  }

  &:hover {
    background: linear-gradient(145deg, #EEF2FF 0%, #E0E7FF 100%);
    border-color: #C7D2FE;
    transform: translateY(-3px);
    box-shadow: 0 8px 20px rgba(79, 70, 229, 0.15);

    &::before {
      opacity: 1;
    }
  }
}

.badge-icon {
  font-size: 40px;
  margin-bottom: 10px;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
  transition: transform 0.3s ease;
}

.badge-item:hover .badge-icon {
  transform: scale(1.15);
}

.badge-name {
  font-size: 12px;
  color: #6B7280;
  text-align: center;
  font-weight: 500;
  line-height: 1.4;
}

.badge-detail {
  text-align: center;
}

.badge-detail-icon {
  font-size: 60px;
  margin-bottom: 12px;
}

.badge-detail-desc {
  font-size: 14px;
  color: #6B7280;
  margin-bottom: 16px;
}
</style>
