<template>
  <view class="settings-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="not-logged-icon">🔐</view>
      <view class="not-logged-text">请先登录</view>
      <view class="login-btn" @click="goToLogin">去登录</view>
    </view>
    
    <view v-else>
      <view class="section">
        <view class="section-title">学习设置</view>
        
        <view class="setting-item">
          <view class="setting-label">每日新词数量</view>
          <picker mode="selector" :range="[10, 15, 20, 30]" @change="onDailyNewChange">
            <view class="setting-value">{{ learningSettings.dailyNewWords }} 词</view>
          </picker>
        </view>

        <view class="setting-item">
          <view class="setting-label">每组学习词数</view>
          <picker mode="selector" :range="[5, 10, 15, 20]" @change="onGroupSizeChange">
            <view class="setting-value">{{ learningSettings.groupSize }} 词</view>
          </picker>
        </view>

        <view class="setting-item">
          <view class="setting-label">复习策略</view>
          <picker mode="selector" :range="['全部次日复习', '错词次日复习']" @change="onReviewStrategyChange">
            <view class="setting-value">{{ learningSettings.reviewStrategy === 'wrong' ? '错词次日复习' : '全部次日复习' }}</view>
          </picker>
        </view>
      </view>

      <view class="section">
        <view class="section-title">通知设置</view>
        
        <view class="setting-item">
          <view class="setting-label">学习提醒</view>
          <switch :checked="learningSettings.reminderEnabled" @change="onReminderChange" />
        </view>
      </view>

      <view class="save-btn" @click="saveSettings">
        保存设置
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { useLearningStore } from '@/stores/learning'
import { useUserStore } from '@/stores/user'
import { updateSettings } from '@/api/settings'

const learningStore = useLearningStore()
const userStore = useUserStore()
const isLoggedIn = computed(() => userStore.isLoggedIn)
const learningSettings = computed(() => learningStore.learningSettings)

function onDailyNewChange(e) {
  learningStore.updateSettings({ dailyNewWords: [10, 15, 20, 30][e.detail.value] })
}

function onGroupSizeChange(e) {
  learningStore.updateSettings({ groupSize: [5, 10, 15, 20][e.detail.value] })
}

function onReviewStrategyChange(e) {
  learningStore.updateSettings({ reviewStrategy: e.detail.value === 0 ? 'all' : 'wrong' })
}

function onReminderChange(e) {
  learningStore.updateSettings({ reminderEnabled: e.detail.value })
}

async function saveSettings() {
  try {
    await updateSettings(learningSettings.value)
    uni.showToast({
      title: '保存成功',
      icon: 'success'
    })
  } catch (err) {
    console.error(err)
  }
}

function goToLogin() {
  uni.reLaunch({
    url: '/pages/login/index'
  })
}
</script>

<style lang="scss" scoped>
.settings-container {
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

.section {
  background: #fff;
  border-radius: 20rpx;
  margin-bottom: 24rpx;
  overflow: hidden;
}

.section-title {
  padding: 24rpx 32rpx;
  font-size: 28rpx;
  color: #999;
  background: #fafafa;
}

.setting-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.setting-item:last-child {
  border-bottom: none;
}

.setting-label {
  font-size: 30rpx;
  color: #333;
}

.setting-value {
  font-size: 28rpx;
  color: #667eea;
}

.save-btn {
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
</style>
