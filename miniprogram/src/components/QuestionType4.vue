<template>
  <view class="question-container">
    <view class="question">
      <view class="meaning">{{ displayMeaning }}</view>
      <view class="hint">请选择正确的单词</view>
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
        <view class="spelling">{{ option.spelling }}</view>
        <view class="phonetic" v-if="option.phoneticUs">{{ option.phoneticUs }}</view>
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

const displayMeaning = computed(() => formatMeanings(props.word.meanings))

const options = computed(() => {
  const otherWords = props.allWords
    .filter(w => w.id !== props.word.id)
    .slice(0, 3)
  
  const opts = [props.word, ...otherWords]
  const shuffled = shuffle(opts)
  correctIndex.value = shuffled.findIndex(w => w.id === props.word.id)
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

.meaning {
  font-size: 40rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 24rpx;
  line-height: 1.6;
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
  text-align: center;

  &.selected {
    border-color: #667eea;
    background: rgba(102, 126, 234, 0.1);
  }

  &.correct {
    border-color: #52c41a;
    background: rgba(82, 196, 26, 0.1);
  }

  &.wrong {
    border-color: #f5222d;
    background: rgba(245, 34, 45, 0.1);
  }
}

.spelling {
  font-size: 36rpx;
  color: #333;
  font-weight: 500;
  margin-bottom: 8rpx;
}

.option.correct .spelling {
  color: #52c41a;
}

.option.wrong .spelling {
  color: #f5222d;
}

.phonetic {
  font-size: 24rpx;
  color: #999;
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
