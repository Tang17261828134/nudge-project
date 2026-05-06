<template>
  <view class="question-container">
    <view class="word-info">
      <view class="word">{{ word.spelling }}</view>
      <view class="phonetic" v-if="word.phoneticUs">
        {{ word.phoneticUs }}
      </view>
      <view class="meaning">{{ displayMeaning }}</view>
      <view class="example" v-if="displayExample">
        {{ displayExample }}
      </view>
      <view class="mnemonic" v-if="word.mnemonic">
        🎯 {{ word.mnemonic }}
      </view>
    </view>
    <view class="action-btn" @click="handleNext">
      下一词
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { formatMeanings, formatExamples } from '@/utils'

const props = defineProps({
  word: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['complete'])

const displayMeaning = computed(() => formatMeanings(props.word.meanings))
const displayExample = computed(() => formatExamples(props.word.exampleSentences))

function handleNext() {
  emit('complete', { isCorrect: true, timeSpent: 0 })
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
  margin-bottom: 24rpx;
  padding: 24rpx;
  background: #f5f7fa;
  border-radius: 12rpx;
}

.mnemonic {
  font-size: 28rpx;
  color: #667eea;
  line-height: 1.6;
  text-align: center;
  padding: 24rpx;
  background: rgba(102, 126, 234, 0.1);
  border-radius: 12rpx;
}

.action-btn {
  margin-top: 48rpx;
  height: 96rpx;
  line-height: 96rpx;
  text-align: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 36rpx;
  font-weight: 500;
  border-radius: 48rpx;
}
</style>
