<template>
  <view class="user-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="not-logged-icon">🔐</view>
      <view class="not-logged-text">请先登录</view>
      <view class="login-btn" @click="goToLogin">去登录</view>
    </view>
    
    <view v-else>
      <view class="header">
        <view class="avatar">
          <image v-if="userStore.userInfo?.avatarUrl" :src="userStore.userInfo.avatarUrl" mode="aspectFill" />
          <text v-else class="avatar-text">{{ userStore.username?.[0] || '?' }}</text>
        </view>
        <view class="user-info">
          <view class="nickname">{{ userStore.username }}</view>
        </view>
      </view>

      <view class="menu-list">
        <view class="menu-item" @click="goToPage('profile')">
          <view class="menu-icon">👤</view>
          <view class="menu-name">个人资料</view>
          <view class="menu-arrow">›</view>
        </view>

        <view class="menu-item" @click="goToPage('statistics')">
          <view class="menu-icon">📊</view>
          <view class="menu-name">学习统计</view>
          <view class="menu-arrow">›</view>
        </view>

        <view class="menu-item" @click="goToPage('settings')">
          <view class="menu-icon">⚙️</view>
          <view class="menu-name">学习设置</view>
          <view class="menu-arrow">›</view>
        </view>

        <view class="menu-item" @click="goToPage('achievement')">
          <view class="menu-icon">🏆</view>
          <view class="menu-name">成就系统</view>
          <view class="menu-arrow">›</view>
        </view>

        <view class="menu-item" @click="goToPage('feedback')">
          <view class="menu-icon">📝</view>
          <view class="menu-name">意见反馈</view>
          <view class="menu-arrow">›</view>
        </view>
      </view>

      <view class="logout-btn" @click="handleLogout">
        退出登录
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const isLoggedIn = computed(() => userStore.isLoggedIn)

onShow(() => {
  userStore.refreshProfile()
})

function goToPage(page) {
  uni.navigateTo({
    url: `/pages/user/${page}`
  })
}

function handleLogout() {
  uni.showModal({
    title: '提示',
    content: '确定退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
      }
    }
  })
}

function goToLogin() {
  uni.reLaunch({
    url: '/pages/login/index'
  })
}
</script>

<style lang="scss" scoped>
.user-container {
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

.header {
  display: flex;
  align-items: center;
  gap: 24rpx;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 24rpx;
  padding: 48rpx 32rpx;
  margin-bottom: 32rpx;
}

.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: #fff;
  overflow: hidden;
}

.avatar image {
  width: 100%;
  height: 100%;
}

.avatar-text {
  font-size: 48rpx;
  font-weight: 600;
  color: #667eea;
}

.user-info {
  flex: 1;
}

.nickname {
  font-size: 36rpx;
  font-weight: 600;
  color: #fff;
}

.menu-list {
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-icon {
  font-size: 40rpx;
}

.menu-name {
  flex: 1;
  font-size: 30rpx;
  color: #333;
}

.menu-arrow {
  font-size: 36rpx;
  color: #ccc;
}

.logout-btn {
  margin-top: 48rpx;
  height: 96rpx;
  line-height: 96rpx;
  text-align: center;
  background: #fff;
  color: #f5222d;
  font-size: 32rpx;
  border-radius: 20rpx;
}
</style>
