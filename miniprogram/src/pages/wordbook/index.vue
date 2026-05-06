<template>
  <view class="wordbook-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="not-logged-icon">🔐</view>
      <view class="not-logged-text">请先登录</view>
      <view class="login-btn" @click="goToLogin">去登录</view>
    </view>

    <view v-else-if="loading" class="loading-state">
      <text class="loading-text">加载中...</text>
    </view>

    <view v-else>
      <!-- 当前词书卡片 -->
      <view class="current-book-card">
        <view class="book-cover">{{ currentBook.coverUrl || '📚' }}</view>
        <view class="book-info">
          <view class="book-name">{{ currentBook.name }}</view>
          <view class="book-word-count">共 {{ currentBook.totalWords || words.length }} 词</view>
        </view>
        <view class="switch-btn" @click="showPicker = true">更换</view>
      </view>

      <!-- 掌握进度 -->
      <view class="progress-section">
        <view class="section-title">掌握情况</view>
        <view class="progress-stats">
          <view class="stat-item">
            <view class="stat-num mastered">{{ progress.mastered || 0 }}</view>
            <view class="stat-label">已掌握</view>
          </view>
          <view class="stat-item">
            <view class="stat-num learning">{{ progress.learning || 0 }}</view>
            <view class="stat-label">学习中</view>
          </view>
          <view class="stat-item">
            <view class="stat-num new">{{ (currentBook.totalWords || words.length) - (progress.mastered || 0) - (progress.learning || 0) }}</view>
            <view class="stat-label">未学习</view>
          </view>
        </view>
        <view class="progress-bar-wrap">
          <view class="progress-bar">
            <view class="progress-fill" :style="{ width: progressPercent + '%' }"></view>
          </view>
          <text class="progress-percent">{{ progressPercent }}%</text>
        </view>
      </view>

      <!-- 单词列表 -->
      <view class="word-list-section">
        <view class="section-header">
          <view class="section-title">单词列表</view>
          <view class="filter-tabs">
            <text
              v-for="tab in filterTabs"
              :key="tab.key"
              class="tab"
              :class="{ active: activeFilter === tab.key }"
              @click="activeFilter = tab.key"
            >{{ tab.label }}</text>
          </view>
        </view>

        <view class="word-list">
          <view
            v-for="word in filteredWords"
            :key="word.id"
            class="word-item"
            @click="goToWordDetail(word.id)"
          >
            <view class="word-left">
              <view class="word-spelling">{{ word.spelling }}</view>
              <view class="word-phonetic" v-if="word.phoneticUs">{{ word.phoneticUs }}</view>
            </view>
            <view class="word-right">
              <view class="word-meaning">{{ formatMeanings(word.meanings) }}</view>
              <view class="word-meta">
                <view class="word-status-tag" :class="getStatusClass(word)">
                  {{ getStatusText(word) }}
                </view>
                <text v-if="word.nextReviewAt" class="review-time">{{ formatReviewTime(word.nextReviewAt) }}</text>
              </view>
            </view>
          </view>

          <view v-if="filteredWords.length === 0" class="empty-words">
            暂无单词
          </view>
        </view>
      </view>
    </view>

    <!-- 词书选择弹窗 -->
    <view class="picker-mask" v-if="showPicker" @click="showPicker = false">
      <view class="picker-popup" @click.stop>
        <view class="picker-title">选择词书</view>
        <view
          v-for="book in allBooks"
          :key="book.id"
          class="picker-item"
          :class="{ active: currentBook.id === book.id }"
          @click="handleSwitchBook(book)"
        >
          <text class="picker-book-name">{{ book.name }}</text>
          <text class="picker-book-count">{{ book.totalWords }} 词</text>
          <text v-if="currentBook.id === book.id" class="picker-check">✓</text>
        </view>
        <view class="picker-close" @click="showPicker = false">取消</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow, onPullDownRefresh } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'
import { useLearningStore } from '@/stores/learning'
import { getWordBooks, getWordBookWords, getWordBookProgress } from '@/api/wordbook'
import { formatMeanings, formatDate } from '@/utils'

const userStore = useUserStore()
const learningStore = useLearningStore()

const isLoggedIn = computed(() => userStore.isLoggedIn)
const currentBook = computed(() => learningStore.currentWordBook || { id: 0, name: '未选择词书', totalWords: 0 })

const allBooks = ref([])
const words = ref([])
const progress = ref({ mastered: 0, learning: 0 })
const loading = ref(true)
const showPicker = ref(false)
const activeFilter = ref('all')

const filterTabs = [
  { key: 'all', label: '全部' },
  { key: 'unlearned', label: '未学' },
  { key: 'learning', label: '学习中' },
  { key: 'mastered', label: '已掌握' }
]

const progressPercent = computed(() => {
  const total = currentBook.value.totalWords || words.value.length
  if (!total) return 0
  return Math.round((progress.value.mastered || 0) / total * 100)
})

const filteredWords = computed(() => {
  if (activeFilter.value === 'all') return words.value
  return words.value.filter(w => w.status === activeFilter.value)
})

onMounted(() => {
  if (isLoggedIn.value) {
    loadAllData()
  } else {
    loading.value = false
  }
})

onShow(() => {
  if (isLoggedIn.value && allBooks.value.length === 0) {
    loadAllData()
  }
})

onPullDownRefresh(() => {
  if (isLoggedIn.value) {
    loadAllData().finally(() => uni.stopPullDownRefresh())
  } else {
    uni.stopPullDownRefresh()
  }
})

async function loadAllData() {
  loading.value = true
  try {
    await Promise.all([
      loadWordBooks(),
      currentBook.value.id ? Promise.all([loadWords(), loadProgress()]) : Promise.resolve()
    ])
  } catch (err) {
    console.error('加载词书数据失败', err)
  } finally {
    loading.value = false
  }
}

async function loadWordBooks() {
  try {
    const data = await getWordBooks()
    allBooks.value = data || []
    if (!learningStore.currentWordBook && data && data.length > 0) {
      learningStore.setCurrentWordBook(data[0])
    }
  } catch (err) {
    console.error('加载词书列表失败', err)
    allBooks.value = [
      { id: 1, name: '四级核心词汇', totalWords: 3500 },
      { id: 2, name: '六级核心词汇', totalWords: 4500 },
      { id: 3, name: '考研英语词汇', totalWords: 5500 }
    ]
    if (!learningStore.currentWordBook) {
      learningStore.setCurrentWordBook(allBooks.value[0])
    }
  }
}

async function loadWords() {
  try {
    const bookId = currentBook.value.id
    if (!bookId) return
    const data = await getWordBookWords(bookId)
    words.value = (data || []).map(w => ({ ...w, status: w.status || 'unlearned' }))
  } catch (err) {
    console.error('加载单词列表失败', err)
    words.value = [
      { id: 1, spelling: 'apple', phoneticUs: '/ˈæpl/', meanings: 'n. 苹果', status: 'learning', nextReviewAt: new Date(Date.now() + 4 * 3600000).toISOString() },
      { id: 2, spelling: 'study', phoneticUs: '/ˈstʌdi/', meanings: 'v. 学习', status: 'mastered', nextReviewAt: new Date(Date.now() + 7 * 86400000).toISOString() },
      { id: 3, spelling: 'book', phoneticUs: '/bʊk/', meanings: 'n. 书', status: 'unlearned' },
      { id: 4, spelling: 'computer', phoneticUs: '/kəmˈpjuːtər/', meanings: 'n. 电脑', status: 'learning', nextReviewAt: new Date(Date.now() + 1 * 3600000).toISOString() },
      { id: 5, spelling: 'language', phoneticUs: '/ˈlæŋɡwɪdʒ/', meanings: 'n. 语言', status: 'unlearned' }
    ]
  }
}

async function loadProgress() {
  try {
    const bookId = currentBook.value.id
    if (!bookId) return
    const data = await getWordBookProgress(bookId)
    progress.value = { mastered: data.mastered || 0, learning: data.learning || 0 }
  } catch (err) {
    console.error('加载进度失败', err)
    const learned = words.value.filter(w => w.status === 'mastered').length
    const learning = words.value.filter(w => w.status === 'learning').length
    progress.value = { mastered: learned, learning }
  }
}

async function handleSwitchBook(book) {
  learningStore.setCurrentWordBook(book)
  showPicker.value = false
  words.value = []
  progress.value = { mastered: 0, learning: 0 }
  await Promise.all([loadWords(), loadProgress()])
  uni.showToast({ title: '已切换词书', icon: 'success' })
}

function getStatusClass(word) {
  if (word.status === 'mastered') return 'mastered'
  if (word.status === 'learning') return 'learning'
  return 'unlearned'
}

function getStatusText(word) {
  if (word.status === 'mastered') return '已掌握'
  if (word.status === 'learning') return '学习中'
  return '未学习'
}

function formatReviewTime(dateStr) {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const now = new Date()
  const diffMs = d.getTime() - now.getTime()
  const diffH = Math.round(diffMs / 3600000)
  if (diffH <= 0) return '现在'
  if (diffH < 24) return `${diffH}小时后`
  const diffD = Math.round(diffH / 24)
  if (diffD < 30) return `${diffD}天后`
  return formatDate(d, 'MM月DD日')
}

function goToWordDetail(wordId) {
  uni.navigateTo({ url: `/pages/word-detail/index?id=${wordId}` })
}

function goToLogin() {
  uni.reLaunch({ url: '/pages/login/index' })
}
</script>

<style lang="scss" scoped>
.wordbook-container {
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

.loading-state {
  display: flex;
  align-items: center;
  justify-content: center;
  padding-top: 300rpx;
}

.loading-text {
  font-size: 32rpx;
  color: #999;
}

/* 当前词书卡片 */
.current-book-card {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 24rpx;
  padding: 40rpx 32rpx;
  margin-bottom: 24rpx;
}

.book-cover {
  font-size: 72rpx;
  margin-right: 24rpx;
}

.book-info {
  flex: 1;
}

.book-name {
  font-size: 36rpx;
  font-weight: 700;
  color: #fff;
  margin-bottom: 8rpx;
}

.book-word-count {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.75);
}

.switch-btn {
  font-size: 26rpx;
  color: #fff;
  background: rgba(255, 255, 255, 0.2);
  padding: 12rpx 28rpx;
  border-radius: 32rpx;
}

/* 掌握进度 */
.progress-section {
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

.progress-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 24rpx;
}

.stat-item {
  text-align: center;
}

.stat-num {
  font-size: 44rpx;
  font-weight: 700;
  margin-bottom: 8rpx;
}

.stat-num.mastered {
  color: #52c41a;
}

.stat-num.learning {
  color: #667eea;
}

.stat-num.new {
  color: #bbb;
}

.stat-label {
  font-size: 24rpx;
  color: #999;
}

.progress-bar-wrap {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.progress-bar {
  flex: 1;
  height: 14rpx;
  background: #f0f0f0;
  border-radius: 7rpx;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #52c41a 100%);
  border-radius: 7rpx;
  transition: width 0.4s ease;
}

.progress-percent {
  font-size: 26rpx;
  color: #667eea;
  font-weight: 600;
  min-width: 60rpx;
  text-align: right;
}

/* 单词列表 */
.word-list-section {
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.filter-tabs {
  display: flex;
  gap: 8rpx;
}

.tab {
  font-size: 24rpx;
  color: #999;
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
  background: #f5f7fa;
}

.tab.active {
  background: #667eea;
  color: #fff;
}

.word-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.word-item:last-child {
  border-bottom: none;
}

.word-left {
  flex: 1;
}

.word-spelling {
  font-size: 32rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 4rpx;
}

.word-phonetic {
  font-size: 22rpx;
  color: #bbb;
}

.word-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8rpx;
  flex-shrink: 0;
}

.word-meaning {
  font-size: 26rpx;
  color: #666;
  max-width: 220rpx;
  text-align: right;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.word-meta {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.word-status-tag {
  font-size: 22rpx;
  padding: 4rpx 16rpx;
  border-radius: 16rpx;
}

.word-status-tag.mastered {
  background: #e8f5e9;
  color: #388e3c;
}

.word-status-tag.learning {
  background: #e3f2fd;
  color: #1976d2;
}

.word-status-tag.unlearned {
  background: #f5f5f5;
  color: #999;
}

.review-time {
  font-size: 22rpx;
  color: #667eea;
  white-space: nowrap;
}

.empty-words {
  text-align: center;
  padding: 64rpx 0;
  font-size: 28rpx;
  color: #ccc;
}

/* 词书选择弹窗 */
.picker-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 999;
}

.picker-popup {
  width: 100%;
  background: #fff;
  border-radius: 32rpx 32rpx 0 0;
  padding: 48rpx 32rpx 64rpx;
  max-height: 60vh;
  overflow-y: auto;
}

.picker-title {
  font-size: 34rpx;
  font-weight: 600;
  color: #333;
  text-align: center;
  margin-bottom: 32rpx;
}

.picker-item {
  display: flex;
  align-items: center;
  padding: 28rpx 16rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.picker-item.active {
  background: rgba(102, 126, 234, 0.05);
  border-radius: 12rpx;
}

.picker-book-name {
  flex: 1;
  font-size: 30rpx;
  color: #333;
}

.picker-book-count {
  font-size: 26rpx;
  color: #999;
  margin-right: 16rpx;
}

.picker-check {
  font-size: 32rpx;
  color: #667eea;
  font-weight: 600;
}

.picker-close {
  margin-top: 32rpx;
  text-align: center;
  font-size: 30rpx;
  color: #999;
  padding: 24rpx;
}
</style>
