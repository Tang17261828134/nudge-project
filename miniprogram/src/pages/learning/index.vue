<template>
  <view class="learning-container">
    <view v-if="loading" class="loading-state">
      <text class="loading-text">加载中...</text>
    </view>

    <template v-else-if="words.length > 0 && currentWord">
      <view class="progress-bar">
        <view class="progress" :style="{ width: `${progress}%` }"></view>
        <view class="progress-text">{{ Math.min(currentIndex + 1, words.length) }}/{{ words.length }}</view>
      </view>

      <view class="type-indicator">
        第 {{ currentTypeIndex + 1 }} 关 / 共 {{ learningTypes.length }} 关
      </view>

      <QuestionType1
        v-if="currentType === 1"
        :word="currentWord"
        :all-words="words"
        @complete="handleComplete"
      />
      <QuestionType2
        v-else-if="currentType === 2"
        :word="currentWord"
        :all-words="words"
        @complete="handleComplete"
      />
      <QuestionType3
        v-else-if="currentType === 3"
        :word="currentWord"
        :all-words="words"
        @complete="handleComplete"
      />
      <QuestionType4
        v-else-if="currentType === 4"
        :word="currentWord"
        :all-words="words"
        @complete="handleComplete"
      />
    </template>

    <view v-else class="empty-state">
      <view class="empty-icon">📭</view>
      <view class="empty-text">暂无学习数据</view>
      <view class="empty-btn" @click="goBack">返回</view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useLearningStore } from '@/stores/learning'
import { startLearning, submitAnswer, completeSession } from '@/api/learning'
import QuestionType1 from '@/components/QuestionType1.vue'
import QuestionType2 from '@/components/QuestionType2.vue'
import QuestionType3 from '@/components/QuestionType3.vue'
import QuestionType4 from '@/components/QuestionType4.vue'

const learningStore = useLearningStore()

const sessionId = ref(null)
const words = ref([])
const currentIndex = ref(0)
const currentTypeIndex = ref(0)
const loading = ref(true)
const isMock = ref(false)

const learningTypes = computed(() => learningStore.learningSettings.learningTypes)
const currentWord = computed(() => words.value[currentIndex.value])
const progress = computed(() => {
  if (!words.value.length) return 0
  return Math.min(100, Math.round((currentIndex.value / words.value.length) * 100))
})

const currentType = computed(() => {
  return learningTypes.value[currentTypeIndex.value] || 1
})

onLoad(async (options) => {
  const { type, wordBookId } = options
  await initSession(wordBookId, type)
})

async function initSession(wordBookId, sessionType) {
  loading.value = true
  try {
    const data = await startLearning(wordBookId, sessionType, true)
    sessionId.value = data.sessionId
    words.value = data.words || []
    isMock.value = false
  } catch (err) {
    console.error('加载学习数据失败，使用本地模拟数据', err)
    words.value = [
      { id: 1, spelling: 'apple', phoneticUs: '/ˈæpl/', meanings: 'n. 苹果', exampleSentences: 'I like to eat apples.', mnemonic: '一个(ap)苹果(ple)' },
      { id: 2, spelling: 'study', phoneticUs: '/ˈstʌdi/', meanings: 'v. 学习；研究', exampleSentences: 'I study English every day.' },
      { id: 3, spelling: 'book', phoneticUs: '/bʊk/', meanings: 'n. 书；v. 预订', exampleSentences: 'I read a book.', mnemonic: '不(boo)要只看封面' },
      { id: 4, spelling: 'computer', phoneticUs: '/kəmˈpjuːtər/', meanings: 'n. 计算机', exampleSentences: 'I use a computer for work.' },
      { id: 5, spelling: 'language', phoneticUs: '/ˈlæŋɡwɪdʒ/', meanings: 'n. 语言', exampleSentences: 'Learning a new language is fun.' }
    ]
    sessionId.value = 'mock_session_' + Date.now()
    isMock.value = true
  } finally {
    loading.value = false
  }
}

function goBack() {
  uni.navigateBack({
    fail: () => {
      uni.switchTab({ url: '/pages/home/index' })
    }
  })
}

async function handleComplete(result) {
  if (!currentWord.value) return

  // 后端可用时才提交答题结果
  if (sessionId.value && !isMock.value) {
    try {
      await submitAnswer(sessionId.value, {
        wordId: currentWord.value.id,
        questionType: currentType.value,
        isCorrect: result.isCorrect,
        timeSpent: result.timeSpent
      }, true)
    } catch (err) {
      console.error('提交答案失败', err)
    }
  }

  currentTypeIndex.value++

  if (currentTypeIndex.value >= learningTypes.value.length) {
    currentTypeIndex.value = 0
    currentIndex.value++
  }

  if (currentIndex.value >= words.value.length) {
    await finishSession()
  }
}

async function finishSession() {
  if (!isMock.value) {
    try {
      const result = await completeSession(sessionId.value, true)
      uni.showModal({
        title: '学习完成！',
        content: `正确: ${result.correctCount}/${result.totalWords}，用时${Math.round(result.durationSeconds/60)}分钟`,
        confirmText: '返回首页',
        success: (res) => {
          if (res.confirm) {
            goBack()
          }
        }
      })
      return
    } catch (err) {
      console.error('完成学习失败', err)
    }
  }

  // mock 模式或 API 失败时显示简单完成提示
  uni.showModal({
    title: '学习完成！',
    content: '本次学习已结束，继续加油！',
    confirmText: '返回首页',
    success: (res) => {
      if (res.confirm) {
        goBack()
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.learning-container {
  min-height: 100vh;
  background: #fff;
  padding: 32rpx;
}

.progress-bar {
  position: relative;
  height: 12rpx;
  background: #f0f0f0;
  border-radius: 6rpx;
  margin-bottom: 32rpx;
  overflow: hidden;
}

.progress {
  height: 100%;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border-radius: 6rpx;
  transition: width 0.3s ease;
}

.progress-text {
  position: absolute;
  top: -32rpx;
  right: 0;
  text-align: right;
  font-size: 28rpx;
  color: #999;
}

.type-indicator {
  text-align: center;
  font-size: 28rpx;
  color: #667eea;
  margin-bottom: 24rpx;
}

.loading-state,
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding-top: 300rpx;
}

.loading-text {
  font-size: 32rpx;
  color: #999;
}

.empty-icon {
  font-size: 120rpx;
  margin-bottom: 32rpx;
}

.empty-text {
  font-size: 32rpx;
  color: #666;
  margin-bottom: 48rpx;
}

.empty-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 30rpx;
  padding: 20rpx 60rpx;
  border-radius: 40rpx;
}
</style>
