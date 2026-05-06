<template>
  <view class="feedback-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="not-logged-icon">🔐</view>
      <view class="not-logged-text">请先登录</view>
      <view class="login-btn" @click="goToLogin">去登录</view>
    </view>
    
    <view v-else>
      <view class="form-section">
        <view class="section-title">反馈内容</view>
        <textarea
          v-model="content"
          placeholder="请输入您的反馈内容..."
          class="textarea"
          maxlength="500"
        />
        <view class="char-count">{{ content.length }}/500</view>
      </view>

      <view class="submit-btn" @click="handleSubmit">
        {{ loading ? '提交中...' : '提交反馈' }}
      </view>

      <view class="history-section" v-if="myFeedback.length > 0">
        <view class="section-title">我的反馈</view>
        <view v-for="item in myFeedback" :key="item.id" class="feedback-item">
          <view class="feedback-content">{{ item.content }}</view>
          <view class="feedback-meta">
            <text class="feedback-time">{{ item.createdAt }}</text>
            <text class="feedback-status" :class="'status-' + item.status">{{ statusMap[item.status] }}</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { submitFeedback, getMyFeedback } from '@/api/feedback'

const userStore = useUserStore()
const isLoggedIn = computed(() => userStore.isLoggedIn)
const content = ref('')
const loading = ref(false)
const myFeedback = ref([])

const statusMap = {
  0: '待处理',
  1: '处理中',
  2: '已解决'
}

onMounted(() => {
  if (isLoggedIn.value) {
    loadMyFeedback()
  }
})

async function loadMyFeedback() {
  try {
    const data = await getMyFeedback()
    myFeedback.value = data || []
  } catch (err) {
    console.error(err)
    // 添加模拟数据
    myFeedback.value = [
      { id: 1, content: '希望增加更多词书', createdAt: '2024-01-01', status: 0 }
    ]
  }
}

async function handleSubmit() {
  if (!content.value.trim()) {
    uni.showToast({
      title: '请输入反馈内容',
      icon: 'none'
    })
    return
  }

  loading.value = true
  try {
    await submitFeedback({ content: content.value })
    uni.showToast({
      title: '提交成功',
      icon: 'success'
    })
    content.value = ''
    loadMyFeedback()
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

function goToLogin() {
  uni.reLaunch({
    url: '/pages/login/index'
  })
}
</script>

<style lang="scss" scoped>
.feedback-container {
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

.form-section {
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

.picker-value {
  font-size: 30rpx;
  color: #333;
  padding: 16rpx 0;
}

.textarea {
  width: 100%;
  min-height: 200rpx;
  font-size: 30rpx;
  line-height: 1.6;
  color: #333;
}

.char-count {
  text-align: right;
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
}

.submit-btn {
  margin-top: 48rpx;
  height: 96rpx;
  line-height: 96rpx;
  text-align: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 32rpx;
  font-weight: 500;
  border-radius: 48rpx;
}

.history-section {
  margin-top: 48rpx;
}

.feedback-item {
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
}

.feedback-content {
  font-size: 30rpx;
  color: #333;
  line-height: 1.6;
  margin-bottom: 16rpx;
}

.feedback-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.feedback-time {
  font-size: 24rpx;
  color: #999;
}

.feedback-status {
  font-size: 24rpx;
  padding: 4rpx 12rpx;
  border-radius: 8rpx;
}

.feedback-status.status-0 {
  background: #fff3e0;
  color: #f57c00;
}

.feedback-status.status-1 {
  background: #e3f2fd;
  color: #1976d2;
}

.feedback-status.status-2 {
  background: #e8f5e9;
  color: #388e3c;
}
</style>
