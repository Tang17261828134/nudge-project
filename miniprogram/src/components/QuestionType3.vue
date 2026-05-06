<template>
  <view class="question-container">
    <view class="question">
      <view class="word">{{ word.spelling }}</view>
      <view class="phonetic" v-if="word.phoneticUs">
        {{ word.phoneticUs }}
      </view>
      <view class="hint">请选择正确的释义</view>
    </view>
    <view class="options">
      <view
        v-for="(option, index) in options"
        :key="index"
        class="option"
        :class="{
          selected: selectedIndex === index,
          correct: showResult && index === correctIndex,
          wrong: showResult && selectedIndex === index && selectedIndex !== correctIndex
        }"
        @click="handleSelect(index)"
      >
        {{ option }}
      </view>
    </view>
    <view class="action-btn" v-if="showResult" @click="handleNext">
      继续
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { shuffle, formatMeanings } from '@/utils'

const props = defineProps({
  word: {
    type: Object,
    required: true
  },
  allWords: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['complete'])

const selectedIndex = ref(-1)
const showResult = ref(false)
const correctIndex = ref(0)
const startTime = ref(Date.now())

const options = computed(() => {
  const otherMeanings = props.allWords
    .filter(w => w.id !== props.word.id)
    .slice(0, 3)
    .map(w => formatMeanings(w.meanings))

  const correctMeaning = formatMeanings(props.word.meanings)
  const opts = [correctMeaning, ...otherMeanings]
  const shuffled = shuffle(opts)
  correctIndex.value = shuffled.indexOf(correctMeaning)
  return shuffled
})

onMounted(() => {
  startTime.value = Date.now()
})

function handleSelect(index) {
  if (showResult.value) return
  selectedIndex.value = index
  showResult.value = true
}

function handleNext() {
  const isCorrect = selectedIndex.value === correctIndex.value
  const timeSpent = Date.now() - startTime.value
  emit('complete', { isCorrect, timeSpent })
}
</script>

<style lang="scss" scoped>
.question-container {
  display: flex;
  flex-direction: column;
  padding: 48rpx 32rpx;
  min-height: 600rpx;
}

.question {
  margin-bottom: 48rpx;
  text-align: center;
}

.word {
  font-size: 56rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 24rpx;
}

.phonetic {
  font-size: 32rpx;
  color: #666;
  margin-bottom: 16rpx;
}

.hint {
  font-size: 28rpx;
  color: #999;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.option {
  padding: 32rpx;
  background: #fff;
  border: 2rpx solid #e8e8e8;
  border-radius: 16rpx;
  font-size: 32rpx;
  color: #333;
  text-align: center;

  &.selected {
    border-color: #667eea;
    background: rgba(102, 126, 234, 0.1);
  }

  &.correct {
    border-color: #52c41a;
    background: rgba(82, 196, 26, 0.1);
    color: #52c41a;
  }

  &.wrong {
    border-color: #f5222d;
    background: rgba(245, 34, 45, 0.1);
    color: #f5222d;
  }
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
