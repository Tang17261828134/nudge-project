<template>
  <view class="statistics-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="not-logged-icon">🔐</view>
      <view class="not-logged-text">请先登录</view>
      <view class="login-btn" @click="goToLogin">去登录</view>
    </view>
    
    <view v-else>
      <view class="mastery-cards">
        <view class="mastery-item new-words">
          <view class="mastery-num">{{ mastery.newWords }}</view>
          <view class="mastery-label">新词</view>
        </view>
        <view class="mastery-item reviewing">
          <view class="mastery-num">{{ mastery.reviewing }}</view>
          <view class="mastery-label">复习中</view>
        </view>
        <view class="mastery-item mastered">
          <view class="mastery-num">{{ mastery.mastered }}</view>
          <view class="mastery-label">已掌握</view>
        </view>
      </view>

      <view class="section">
        <view class="section-title">学习日历</view>
        <view class="calendar">
          <view class="calendar-header">
            <view class="month-nav" @click="prevMonth">‹</view>
            <view class="month-label">{{ currentYear }}年 {{ currentMonth }}月</view>
            <view class="month-nav" :class="{ disabled: isCurrentMonth }" @click="!isCurrentMonth && nextMonth()">›</view>
          </view>
          <view class="weekdays">
            <view class="weekday" v-for="d in weekDays" :key="d">{{ d }}</view>
          </view>
          <view class="days-grid">
            <view
              v-for="(day, idx) in calendarDays"
              :key="idx"
              class="day-cell"
              :class="{
                'is-today': day.isToday,
                'is-checked': day.isChecked,
                'is-other-month': !day.isCurrentMonth
              }"
            >
              <view class="day-number">{{ day.day }}</view>
              <view v-if="day.isChecked && day.isCurrentMonth" class="day-dot"></view>
            </view>
          </view>
          <view class="calendar-summary">
            累计打卡 <text class="sum-num">{{ dashboard?.totalStudyDays || 0 }}</text> 天
          </view>
        </view>
      </view>

      <view class="section">
        <view class="section-title">记忆保持率曲线</view>
        <view class="chart-subtitle">对比艾宾浩斯遗忘曲线</view>
        <view v-if="retentionData && retentionData.userCurve.length > 0" class="chart-wrap">
          <canvas
            type="2d"
            id="retentionCanvas"
            class="retention-canvas"
          ></canvas>
          <view class="chart-legend">
            <view class="legend-item">
              <view class="legend-dot standard"></view>
              <text>艾宾浩斯标准曲线</text>
            </view>
            <view class="legend-item">
              <view class="legend-dot user"></view>
              <text>我的记忆曲线</text>
            </view>
          </view>
        </view>
        <view v-else class="chart-empty">暂无学习数据，开始学习后生成曲线</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'
import { getDashboard, getCalendar, getRetention, getMastery } from '@/api/stats'

const userStore = useUserStore()
const isLoggedIn = computed(() => userStore.isLoggedIn)
const dashboard = ref(null)
const calendarData = ref([])
const retentionData = ref(null)
const mastery = ref({ mastered: 0, reviewing: 0, newWords: 0 })

const currentYear = ref(new Date().getFullYear())
const currentMonth = ref(new Date().getMonth() + 1)
const weekDays = ['日', '一', '二', '三', '四', '五', '六']

const isCurrentMonth = computed(() => {
  const now = new Date()
  return currentYear.value === now.getFullYear() && currentMonth.value === now.getMonth() + 1
})

const checkedDates = computed(() => {
  const set = new Set()
  for (const item of calendarData.value) {
    const dateStr = item.checkInDate || ''
    if (dateStr) set.add(dateStr)
  }
  return set
})

const calendarDays = computed(() => {
  const days = []
  const today = new Date()
  const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`

  const firstDay = new Date(currentYear.value, currentMonth.value - 1, 1)
  const lastDay = new Date(currentYear.value, currentMonth.value, 0)
  const startDayOfWeek = firstDay.getDay()
  const daysInMonth = lastDay.getDate()
  const prevMonthLastDay = new Date(currentYear.value, currentMonth.value - 1, 0).getDate()

  // 上月末尾填充
  for (let i = startDayOfWeek - 1; i >= 0; i--) {
    const d = prevMonthLastDay - i
    days.push({ day: d, isCurrentMonth: false, isToday: false, isChecked: false })
  }

  // 本月
  for (let d = 1; d <= daysInMonth; d++) {
    const dateStr = `${currentYear.value}-${String(currentMonth.value).padStart(2, '0')}-${String(d).padStart(2, '0')}`
    days.push({
      day: d,
      isCurrentMonth: true,
      isToday: dateStr === todayStr,
      isChecked: checkedDates.value.has(dateStr)
    })
  }

  // 下月填充
  const remaining = 7 - (days.length % 7)
  if (remaining < 7) {
    for (let d = 1; d <= remaining; d++) {
      days.push({ day: d, isCurrentMonth: false, isToday: false, isChecked: false })
    }
  }

  return days
})

onMounted(() => {
  if (isLoggedIn.value) {
    loadData()
  }
})

onPullDownRefresh(() => {
  if (isLoggedIn.value) {
    loadData().then(() => {
      uni.stopPullDownRefresh()
    })
  } else {
    uni.stopPullDownRefresh()
  }
})

async function loadData() {
  try {
    const [dashboardData, calendarDataRes, retentionRes, masteryRes] = await Promise.all([
      getDashboard(),
      getCalendar(currentYear.value, currentMonth.value),
      getRetention(),
      getMastery()
    ])
    dashboard.value = dashboardData
    calendarData.value = calendarDataRes || []
    retentionData.value = retentionRes
    if (masteryRes) mastery.value = masteryRes
    await nextTick()
    drawCurve()
  } catch (err) {
    console.error(err)
    dashboard.value = {
      totalWordsLearned: 0,
      totalWordsMastered: 0,
      currentStreak: 0,
      totalStudyDays: 0
    }
  }
}

async function drawCurve() {
  const data = retentionData.value
  if (!data || !data.userCurve || data.userCurve.length === 0) return

  const query = uni.createSelectorQuery()
  query.select('#retentionCanvas').fields({ node: true, size: true }).exec((res) => {
    if (!res[0] || !res[0].node) return
    const canvas = res[0].node
    const dpr = uni.getSystemInfoSync().pixelRatio || 2
    const w = res[0].width
    const h = res[0].height
    canvas.width = w * dpr
    canvas.height = h * dpr
    const ctx = canvas.getContext('2d')
    ctx.scale(dpr, dpr)

    const pad = { top: 16, right: 20, bottom: 28, left: 38 }
    const pw = w - pad.left - pad.right
    const ph = h - pad.top - pad.bottom
    const periods = data.periods
    const std = data.standardCurve
    const usr = data.userCurve
    const stepX = pw / (periods.length - 1)

    // 背景网格线
    ctx.strokeStyle = '#f0f0f0'
    ctx.lineWidth = 0.5
    ctx.font = '10px sans-serif'
    ctx.fillStyle = '#bbb'
    ctx.textAlign = 'right'
    ctx.textBaseline = 'middle'
    for (let v = 0; v <= 100; v += 25) {
      const y = pad.top + ph - (v / 100) * ph
      ctx.beginPath()
      ctx.setLineDash([3, 3])
      ctx.moveTo(pad.left, y)
      ctx.lineTo(w - pad.right, y)
      ctx.stroke()
      ctx.setLineDash([])
      ctx.fillText(v + '%', pad.left - 6, y)
    }

    // X轴标签
    ctx.textAlign = 'center'
    ctx.textBaseline = 'top'
    ctx.fillStyle = '#999'
    for (let i = 0; i < periods.length; i++) {
      ctx.fillText(periods[i], pad.left + i * stepX, h - pad.bottom + 4)
    }

    // 标准遗忘曲线（灰色虚线）
    drawPath(ctx, periods, std, pad, stepX, ph, '#bbb', [5, 3], false)

    // 用户曲线（紫色实线 + 渐变填充）
    drawPath(ctx, periods, usr, pad, stepX, ph, '#667eea', null, true)
  })
}

function drawPath(ctx, periods, data, pad, stepX, ph, color, dash, fill) {
  ctx.save()
  ctx.beginPath()
  ctx.strokeStyle = color
  ctx.lineWidth = 2
  ctx.lineCap = 'round'
  ctx.lineJoin = 'round'
  if (dash) ctx.setLineDash(dash)
  for (let i = 0; i < data.length; i++) {
    const x = pad.left + i * stepX
    const y = pad.top + ph - (data[i] / 100) * ph
    if (i === 0) ctx.moveTo(x, y)
    else ctx.lineTo(x, y)
  }

  if (fill) {
    // 保存路径用于填充
    const lastX = pad.left + (data.length - 1) * stepX
    ctx.lineTo(lastX, pad.top + ph)
    ctx.lineTo(pad.left, pad.top + ph)
    ctx.closePath()
    const g = ctx.createLinearGradient(0, pad.top, 0, pad.top + ph)
    g.addColorStop(0, 'rgba(102,126,234,0.2)')
    g.addColorStop(1, 'rgba(102,126,234,0.0)')
    ctx.fillStyle = g
    ctx.fill()

    // 重绘线条避免被填充覆盖
    ctx.beginPath()
    ctx.strokeStyle = color
    ctx.lineWidth = 2
    ctx.setLineDash(dash || [])
    for (let i = 0; i < data.length; i++) {
      const x = pad.left + i * stepX
      const y = pad.top + ph - (data[i] / 100) * ph
      if (i === 0) ctx.moveTo(x, y)
      else ctx.lineTo(x, y)
    }
  }
  ctx.stroke()
  ctx.setLineDash([])

  // 数据点
  for (let i = 0; i < data.length; i++) {
    const x = pad.left + i * stepX
    const y = pad.top + ph - (data[i] / 100) * ph
    ctx.beginPath()
    ctx.fillStyle = '#fff'
    ctx.arc(x, y, 4, 0, Math.PI * 2)
    ctx.fill()
    ctx.beginPath()
    ctx.fillStyle = color
    ctx.arc(x, y, 2.5, 0, Math.PI * 2)
    ctx.fill()
  }
  ctx.restore()
}

function prevMonth() {
  if (currentMonth.value === 1) {
    currentYear.value--
    currentMonth.value = 12
  } else {
    currentMonth.value--
  }
  loadData()
}

function nextMonth() {
  if (currentMonth.value === 12) {
    currentYear.value++
    currentMonth.value = 1
  } else {
    currentMonth.value++
  }
  loadData()
}

function goToLogin() {
  uni.reLaunch({
    url: '/pages/login/index'
  })
}
</script>

<style lang="scss" scoped>
.statistics-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 32rpx;
}

.not-logged-in {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 200rpx;
}

.not-logged-icon {
  font-size: 120rpx;
  margin-bottom: 32rpx;
}

.not-logged-text {
  font-size: 32rpx;
  color: #666;
  margin-bottom: 48rpx;
}

.login-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 30rpx;
  padding: 20rpx 60rpx;
  border-radius: 40rpx;
}

.mastery-cards {
  display: flex;
  gap: 20rpx;
  margin-bottom: 32rpx;
}

.mastery-item {
  flex: 1;
  text-align: center;
  border-radius: 20rpx;
  padding: 32rpx 16rpx;
}

.mastery-item.mastered {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.mastery-item.reviewing {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.mastery-item.new-words {
  background: linear-gradient(135deg, #fc4a1a 0%, #f7b733 100%);
}

.mastery-num {
  font-size: 48rpx;
  font-weight: bold;
  color: #fff;
  margin-bottom: 8rpx;
}

.mastery-label {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.85);
}

.section {
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 24rpx;
}

.calendar {
  .calendar-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 24rpx;
  }

  .month-nav {
    width: 56rpx;
    height: 56rpx;
    border-radius: 50%;
    background: #f0f2f5;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 36rpx;
    color: #667eea;
    font-weight: 600;

    &.disabled {
      color: #ddd;
      pointer-events: none;
    }
  }

  .month-label {
    font-size: 30rpx;
    font-weight: 600;
    color: #333;
  }

  .weekdays {
    display: flex;
    margin-bottom: 16rpx;
  }

  .weekday {
    flex: 1;
    text-align: center;
    font-size: 24rpx;
    color: #999;
    padding: 8rpx 0;
  }

  .days-grid {
    display: flex;
    flex-wrap: wrap;
  }

  .day-cell {
    width: calc(100% / 7);
    padding: 12rpx 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    border-radius: 12rpx;
    position: relative;
  }

  .day-cell.is-today {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);

    .day-number {
      color: #fff;
    }
  }

  .day-cell.is-other-month .day-number {
    color: #ddd;
  }

  .day-cell:not(.is-other-month):not(.is-today) .day-number {
    color: #333;
  }

  .day-number {
    font-size: 26rpx;
    font-weight: 500;
    line-height: 1;
  }

  .day-dot {
    width: 10rpx;
    height: 10rpx;
    border-radius: 50%;
    background: #667eea;
    margin-top: 6rpx;
  }

  .is-today .day-dot {
    background: #fff;
  }

  .calendar-summary {
    text-align: center;
    margin-top: 20rpx;
    font-size: 26rpx;
    color: #999;

    .sum-num {
      color: #667eea;
      font-size: 36rpx;
      font-weight: 600;
    }
  }
}

.chart-subtitle {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 20rpx;
  margin-top: -12rpx;
}

.chart-wrap {
  position: relative;
}

.retention-canvas {
  width: 100%;
  height: 400rpx;
  border-radius: 8rpx;
  background: #fafbfc;
}

.chart-legend {
  display: flex;
  justify-content: center;
  gap: 40rpx;
  margin-top: 20rpx;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 22rpx;
  color: #666;
}

.legend-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
}

.legend-dot.standard {
  background: #bbb;
}

.legend-dot.user {
  background: #667eea;
}

.chart-empty {
  padding: 80rpx 0;
  text-align: center;
  font-size: 26rpx;
  color: #999;
}
</style>
