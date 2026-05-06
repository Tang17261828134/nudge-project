<template>
  <view class="achievement-container">
    <view v-if="!isLoggedIn" class="not-logged-in">
      <view class="not-logged-icon">🔐</view>
      <view class="not-logged-text">请先登录</view>
      <view class="login-btn" @click="goToLogin">去登录</view>
    </view>
    
    <view v-else>
      <view class="section-title">我的徽章</view>
      
      <view class="badge-list">
        <view
          v-for="badge in badges"
          :key="badge.id"
          class="badge-item"
        >
          <view class="badge-icon">
            {{ badge.iconUrl || '🏅' }}
          </view>
          <view class="badge-info">
            <view class="badge-name">{{ badge.badgeName }}</view>
            <view class="badge-desc">{{ badge.badgeDesc }}</view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getBadges } from '@/api/stats'

const userStore = useUserStore()
const isLoggedIn = computed(() => userStore.isLoggedIn)
const badges = ref([])

onMounted(() => {
  if (isLoggedIn.value) {
    loadBadges()
  }
})

async function loadBadges() {
  try {
    const data = await getBadges()
    badges.value = data || []
  } catch (err) {
    console.error(err)
    // 添加模拟数据
    badges.value = [
      { id: 1, badgeName: '首次登录', badgeDesc: '完成第一次登录', iconUrl: '🎉' },
      { id: 2, badgeName: '连续打卡', badgeDesc: '连续打卡7天', iconUrl: '🔥' }
    ]
  }
}

function goToLogin() {
  uni.reLaunch({
    url: '/pages/login/index'
  })
}
</script>

<style lang="scss" scoped>
.achievement-container {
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

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 24rpx;
}

.badge-list {
  display: grid;
  grid-template-columns: 1fr;
  gap: 24rpx;
}

.badge-item {
  display: flex;
  align-items: center;
  gap: 24rpx;
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.06);
}

.badge-icon {
  font-size: 64rpx;
}

.badge-info {
  flex: 1;
}

.badge-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 8rpx;
}

.badge-desc {
  font-size: 26rpx;
  color: #999;
}
</style>
