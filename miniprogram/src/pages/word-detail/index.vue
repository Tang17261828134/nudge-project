<template>
  <view class="word-detail-container">
    <view v-if="loading" class="loading-state">
      <text class="loading-text">加载中...</text>
    </view>

    <template v-else-if="word">
      <view class="word-header">
        <view class="word-spelling">{{ word.spelling }}</view>
        <view class="word-phonetic">{{ word.phoneticUs }}</view>
      </view>

      <view class="word-section">
        <view class="section-title">释义</view>
        <view class="word-meaning">{{ displayMeaning }}</view>
      </view>

      <view class="word-section" v-if="displayExample">
        <view class="section-title">例句</view>
        <view class="word-example">{{ displayExample }}</view>
      </view>

      <view class="word-status">
        <view class="status-item">
          <view class="status-label">掌握程度</view>
          <view class="status-value">学习中</view>
        </view>
        <view class="status-item">
          <view class="status-label">下次复习</view>
          <view class="status-value">--</view>
        </view>
      </view>
    </template>

    <view v-else class="empty-state">
      <view class="empty-text">单词数据不存在</view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { get } from '@/api/request'
import { formatMeanings, formatExamples } from '@/utils'

const word = ref(null)
const loading = ref(true)

const displayMeaning = computed(() => formatMeanings(word.value?.meanings))
const displayExample = computed(() => formatExamples(word.value?.exampleSentences))

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const wordId = currentPage.options.id
  if (wordId) {
    loadWordDetail(wordId)
  } else {
    loading.value = false
  }
})

async function loadWordDetail(wordId) {
  try {
    const data = await get(`/words/${wordId}`, null, true)
    word.value = data
  } catch (err) {
    console.error('加载单词详情失败', err)
    word.value = {
      id: wordId,
      spelling: 'apple',
      phoneticUs: '/ˈæpl/',
      meanings: 'n. 苹果',
      exampleSentences: 'I like to eat apples.',
      masteryLevel: 1
    }
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.word-detail-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 32rpx;
}

.word-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 24rpx;
  padding: 48rpx 32rpx;
  text-align: center;
  margin-bottom: 24rpx;
}

.word-spelling {
  font-size: 56rpx;
  font-weight: bold;
  color: #fff;
  margin-bottom: 16rpx;
}

.word-phonetic {
  font-size: 32rpx;
  color: rgba(255, 255, 255, 0.8);
}

.word-section {
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 28rpx;
  color: #666;
  margin-bottom: 16rpx;
}

.word-meaning,
.word-example {
  font-size: 32rpx;
  color: #333;
  line-height: 1.6;
}

.word-status {
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  display: flex;
  justify-content: space-around;
}

.status-item {
  text-align: center;
}

.status-label {
  font-size: 26rpx;
  color: #999;
  margin-bottom: 8rpx;
}

.status-value {
  font-size: 28rpx;
  color: #667eea;
}

.loading-state,
.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  padding-top: 300rpx;
}

.loading-text,
.empty-text {
  font-size: 32rpx;
  color: #999;
}
</style>
