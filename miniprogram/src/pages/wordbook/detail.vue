<template>
  <view class="detail-container">
    <view class="book-header">
      <view class="book-cover">📚</view>
      <view class="book-info">
        <view class="book-name">{{ book?.name }}</view>
        <view class="book-desc">{{ book?.description }}</view>
      </view>
    </view>

    <view class="progress-section">
      <view class="progress-label">学习进度</view>
      <view class="progress-bar">
        <view class="progress" :style="{ width: '50%' }" />
      </view>
      <view class="progress-text">50/100 词</view>
    </view>

    <view class="word-list">
      <view class="section-title">单词列表</view>
      <view v-for="word in words" :key="word.id" class="word-item">
        <view class="word-left">
          <view class="word-spelling">{{ word.spelling }}</view>
          <view class="word-phonetic">{{ word.phoneticUs }}</view>
        </view>
        <view class="word-status">
          未学习
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getWordBookDetail, getWordBookWords } from '@/api/wordbook'

const book = ref(null)
const words = ref([])

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const bookId = currentPage.options.id

  if (bookId) {
    loadData(bookId)
  }
})

async function loadData(bookId) {
  try {
    const [bookData, wordsData] = await Promise.all([
      getWordBookDetail(bookId),
      getWordBookWords(bookId)
    ])
    book.value = bookData
    words.value = wordsData || []
  } catch (err) {
    console.error(err)
  }
}
</script>

<style lang="scss" scoped>
.detail-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 32rpx;
}

.book-header {
  display: flex;
  gap: 24rpx;
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
}

.book-cover {
  font-size: 80rpx;
}

.book-info {
  flex: 1;
}

.book-name {
  font-size: 36rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 8rpx;
}

.book-desc {
  font-size: 26rpx;
  color: #999;
}

.progress-section {
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
}

.progress-label {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 16rpx;
}

.progress-bar {
  height: 12rpx;
  background: #f0f0f0;
  border-radius: 6rpx;
  overflow: hidden;
  margin-bottom: 16rpx;
}

.progress {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 6rpx;
}

.progress-text {
  font-size: 26rpx;
  color: #667eea;
  text-align: right;
}

.word-list {
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 24rpx;
}

.word-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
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
  margin-bottom: 8rpx;
}

.word-phonetic {
  font-size: 24rpx;
  color: #999;
}

.word-status {
  font-size: 24rpx;
  color: #999;
}
</style>
