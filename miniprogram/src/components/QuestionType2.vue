<template>
  <view class="question-container">
    <view class="word-info">
      <view class="word">{{ word.spelling }}</view>
      <view class="phonetic" v-if="word.phoneticUs">
        {{ word.phoneticUs }}
      </view>
      <view class="detail" v-if="showDetail">
        <view class="meaning">{{ displayMeaning }}</view>
        <view class="example" v-if="displayExample">
          {{ displayExample }}
        </view>
      </view>
      <view class="show-detail-btn" v-if="!showDetail" @click="showDetail = true">
        显示释义
      </view>
    </view>
    <view class="action-btns" v-if="showDetail">
      <view class="btn forget" @click="handleForget">
        没记住
      </view>
      <view class="btn remember" @click="handleRemember">
        记住了
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { formatMeanings, formatExamples } from '@/utils'

const props = defineProps({
  word: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['complete'])

const showDetail = ref(false)
const startTime = ref(Date.now())
const displayMeaning = computed(() => formatMeanings(props.word.meanings))
const displayExample = computed(() => formatExamples(props.word.exampleSentences))

onMounted(() => {
  startTime.value = Date.now()
})

function handleRemember() {
  const timeSpent = Date.now() - startTime.value
  emit('complete', { isCorrect: true, timeSpent })
}

function handleForget() {
  const timeSpent = Date.now() - startTime.value
  emit('complete', { isCorrect: false, timeSpent })
}
</script>

<style lang="scss" scoped>
.question-container {
  display: flex;
  flex-direction: column;
  padding: 48rpx 32rpx;
  min-height: 600rpx;
}

.word-info {
  flex: 1;
}

.word {
  font-size: 56rpx;
  font-weight: bold;
  color: #333;
  text-align: center;
  margin-bottom: 24rpx;
}

.phonetic {
  font-size: 32rpx;
  color: #666;
  text-align: center;
  margin-bottom: 32rpx;
}

.show-detail-btn {
  margin-top: 64rpx;
  height: 80rpx;
  line-height: 80rpx;
  text-align: center;
  background: #f5f7fa;
  color: #667eea;
  font-size: 32rpx;
  border-radius: 40rpx;
}

.detail {
  margin-top: 32rpx;
}

.meaning {
  font-size: 36rpx;
  color: #333;
  line-height: 1.6;
  text-align: center;
  margin-bottom: 32rpx;
}

.example {
  font-size: 28rpx;
  color: #999;
  line-height: 1.6;
  text-align: center;
  padding: 24rpx;
  background: #f5f7fa;
  border-radius: 12rpx;
}

.action-btns {
  display: flex;
  gap: 24rpx;
  margin-top: 48rpx;
}

.btn {
  flex: 1;
  height: 96rpx;
  line-height: 96rpx;
  text-align: center;
  font-size: 36rpx;
  font-weight: 500;
  border-radius: 48rpx;
}

.remember {
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
  color: #fff;
}

.forget {
  background: #f5f5f5;
  color: #666;
}
</style>
