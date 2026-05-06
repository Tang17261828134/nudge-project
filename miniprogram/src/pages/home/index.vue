<template>
  <view class="home-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="not-logged-icon">🔐</view>
      <view class="not-logged-text">请先登录</view>
      <view class="login-btn" @click="goToLogin">去登录</view>
    </view>
    
    <view v-else>
      <view class="header">
        <view class="greeting">
          <text class="text">你好，{{ userStore.username }}</text>
          <text class="emoji">👋</text>
        </view>
        <view class="date">{{ currentDate }}</view>
        <view class="checkin-btn" @click="handleCheckin" :class="{ checked: hasCheckedIn }">
          <text class="checkin-icon">{{ hasCheckedIn ? '✅' : '📅' }}</text>
          <text class="checkin-text">{{ hasCheckedIn ? '已打卡' : '去打卡' }}</text>
        </view>
      </view>

      <view class="stats-card">
        <view class="stats-header">
          <text class="stats-title">学习数据看板</text>
          <view class="streak-badge">
            <text class="streak-icon">🔥</text>
            <text class="streak-text">{{ dashboard.currentStreak }}天连续打卡</text>
          </view>
        </view>
        <view class="stats-grid">
          <view class="stat-item">
            <view class="stat-value today">{{ dashboard.todayWords }}</view>
            <view class="stat-label">今日已学习</view>
            <view class="stat-unit">词</view>
          </view>
          <view class="stat-item">
            <view class="stat-value total">{{ dashboard.totalWordsLearned }}</view>
            <view class="stat-label">累计学习</view>
            <view class="stat-unit">词</view>
          </view>
          <view class="stat-item">
            <view class="stat-value time">{{ Math.floor(dashboard.todaySeconds / 60) }}</view>
            <view class="stat-label">今日用时</view>
            <view class="stat-unit">分钟</view>
          </view>
          <view class="stat-item">
            <view class="stat-value review">{{ Math.floor(dashboard.totalStudySeconds / 60) }}</view>
            <view class="stat-label">累计时长</view>
            <view class="stat-unit">分钟</view>
          </view>
        </view>
      </view>

      <view class="task-section">
        <view class="task-card" @click="startLearning('new')">
          <view class="task-icon new-word">📚</view>
          <view class="task-info">
            <view class="task-title">新单词学习</view>
            <view class="task-progress">
              <text class="task-count">0/{{ newWordCount }}</text>
              <text class="task-desc">今日新词</text>
            </view>
          </view>
          <view class="task-arrow">›</view>
        </view>

        <view class="task-card" @click="startLearning('review')">
          <view class="task-icon review">🔄</view>
          <view class="task-info">
            <view class="task-title">复习巩固</view>
            <view class="task-progress">
              <text class="task-count">{{ reviewCount }}个待复习</text>
              <text class="task-desc">及时复习效果更好</text>
            </view>
          </view>
          <view class="task-arrow">›</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'
import { useLearningStore } from '@/stores/learning'
import { formatDate } from '@/utils'
import { checkIn, getDashboard } from '@/api/stats'
import { getReviewCount } from '@/api/review'

const userStore = useUserStore()
const learningStore = useLearningStore()
const isLoggedIn = computed(() => userStore.isLoggedIn)

const dashboard = ref({
  todayWords: 0,
  todaySeconds: 0,
  totalWordsLearned: 0,
  totalWordsMastered: 0,
  totalStudySeconds: 0,
  currentStreak: 0,
  totalStudyDays: 0
})
const newWordCount = computed(() => learningStore.learningSettings.dailyNewWords)
const reviewCount = ref(0)
const hasCheckedIn = ref(false)
const loading = ref(true)

const currentDate = computed(() => formatDate(new Date(), 'YYYY年MM月DD日'))

onMounted(() => {
  if (isLoggedIn.value) {
    loadDashboard()
  }
})

onPullDownRefresh(() => {
  if (isLoggedIn.value) {
    Promise.all([loadDashboard(), loadReviewCount()]).finally(() => {
      uni.stopPullDownRefresh()
    })
  } else {
    uni.stopPullDownRefresh()
  }
})

async function loadDashboard() {
  try {
    const res = await getDashboard()
    const s = res.stats || {}
    dashboard.value = {
      todayWords: res.todayWords || 0,
      todaySeconds: res.todaySeconds || 0,
      totalWordsLearned: s.totalWordsLearned || 0,
      totalWordsMastered: s.totalWordsMastered || 0,
      totalStudySeconds: s.totalStudySeconds || 0,
      currentStreak: s.currentStreak || 0,
      totalStudyDays: s.totalStudyDays || 0
    }
    hasCheckedIn.value = res.checkedInToday || false
    uni.setStorageSync('currentStreak', s.currentStreak || 0)
  } catch (err) {
    console.error('加载看板数据失败', err)
    const savedStreak = uni.getStorageSync('currentStreak') || 0
    dashboard.value.currentStreak = savedStreak
  } finally {
    loading.value = false
  }
}

async function loadReviewCount() {
  try {
    const wordBook = learningStore.currentWordBook
    if (wordBook) {
      const data = await getReviewCount(wordBook.id)
      reviewCount.value = data.count || 0
    }
  } catch (err) {
    console.error('加载复习数量失败', err)
  }
}

async function handleCheckin() {
  if (hasCheckedIn.value) {
    uni.showToast({ title: '今日已打卡', icon: 'none' })
    return
  }

  try {
    await checkIn()
    hasCheckedIn.value = true
    const today = formatDate(new Date(), 'YYYY-MM-DD')
    uni.setStorageSync('lastCheckinDate', today)
    await loadDashboard()
    uni.showToast({
      title: '打卡成功',
      icon: 'success'
    })
  } catch (err) {
    console.error('打卡失败', err)
    uni.showToast({ title: '打卡失败，请重试', icon: 'none' })
  }
}

function startLearning(type) {
  const wordBook = learningStore.currentWordBook
  if (!wordBook) {
    uni.showToast({ title: '请先选择词书', icon: 'none' })
    return
  }
  uni.navigateTo({
    url: `/pages/learning/index?type=${type}&wordBookId=${wordBook.id}`,
    fail: () => {
      // 开发阶段无后端时也能进入
      uni.navigateTo({
        url: `/pages/learning/index?type=${type}&wordBookId=1`
      })
    }
  })
}

function goToLogin() {
  uni.reLaunch({ url: '/pages/login/index' })
}
</script>

<style lang="scss" scoped>
.home-container {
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

.header {
  margin-bottom: 32rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.greeting {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.text {
  font-size: 36rpx;
  font-weight: 600;
  color: #333;
}

.emoji {
  font-size: 32rpx;
}

.date {
  font-size: 28rpx;
  color: #999;
}

.checkin-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20rpx 40rpx;
  border-radius: 40rpx;
  margin-top: 8rpx;
}

.checkin-btn.checked {
  background: linear-gradient(135deg, #36b37e 0%, #00d4aa 100%);
}

.checkin-icon {
  font-size: 32rpx;
}

.checkin-text {
  font-size: 28rpx;
  color: #fff;
  font-weight: 500;
}

.stats-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 32rpx;
  margin-bottom: 32rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.04);
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
}

.stats-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}

.streak-badge {
  display: flex;
  align-items: center;
  gap: 8rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 8rpx 16rpx;
  border-radius: 20rpx;
}

.streak-icon {
  font-size: 24rpx;
}

.streak-text {
  font-size: 24rpx;
  color: #fff;
  font-weight: 500;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24rpx;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 40rpx;
  font-weight: 700;
  margin-bottom: 8rpx;
}

.stat-value.today {
  color: #667eea;
}

.stat-value.total {
  color: #36b37e;
}

.stat-value.time {
  color: #ff9800;
}

.stat-value.review {
  color: #00bcd4;
}

.stat-label {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 4rpx;
}

.stat-unit {
  font-size: 22rpx;
  color: #bbb;
}

.task-section {
  margin-bottom: 32rpx;
}

.task-card {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.04);
}

.task-icon {
  width: 80rpx;
  height: 80rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  margin-right: 24rpx;
}

.task-icon.new-word {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.task-icon.review {
  background: linear-gradient(135deg, #36b37e 0%, #00d4aa 100%);
}

.task-info {
  flex: 1;
}

.task-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 8rpx;
}

.task-progress {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.task-count {
  font-size: 28rpx;
  color: #667eea;
  font-weight: 500;
}

.task-desc {
  font-size: 24rpx;
  color: #999;
}

.task-arrow {
  font-size: 40rpx;
  color: #ccc;
}
</style>
