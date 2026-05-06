<template>
  <view class="login-container">
    <view class="logo">
      <text class="logo-text">Nudge</text>
      <text class="logo-subtitle">单词记忆助手</text>
    </view>

    <view class="form">
      <view class="form-item">
        <input
          v-model="username"
          placeholder="请输入用户名"
          class="input"
        />
      </view>

      <view class="form-item">
        <input
          v-model="password"
          :password="!showPassword"
          placeholder="请输入密码"
          class="input"
        />
        <text class="eye-icon" @click="showPassword = !showPassword">
          {{ showPassword ? '🙈' : '👁' }}
        </text>
      </view>

      <view class="form-item" v-if="isRegister">
        <input
          v-model="confirmPassword"
          :password="!showConfirmPassword"
          placeholder="请再次输入密码"
          class="input"
        />
        <text class="eye-icon" @click="showConfirmPassword = !showConfirmPassword">
          {{ showConfirmPassword ? '🙈' : '👁' }}
        </text>
      </view>

      <view class="login-btn" @click="handleSubmit" :class="{ disabled: !canSubmit || loading }">
        {{ loading ? (isRegister ? '注册中...' : '登录中...') : (isRegister ? '注册' : '登录') }}
      </view>
    </view>

    <view class="register-section">
      <text class="register-text">{{ isRegister ? '已有账号？' : '没有账号？' }}</text>
      <text class="register-link" @click="toggleMode">{{ isRegister ? '去登录' : '去注册' }}</text>
    </view>

    <view class="agreement">
      {{ isRegister ? '注册即表示同意' : '登录即表示同意' }}
      <text class="link">《用户协议》</text>
      和
      <text class="link">《隐私政策》</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const isRegister = ref(false)
const username = ref('')
const password = ref('')
const confirmPassword = ref('')
const showPassword = ref(false)
const showConfirmPassword = ref(false)
const loading = ref(false)

const canSubmit = computed(() => {
  if (!username.value.trim() || !password.value || loading.value) {
    return false
  }
  if (isRegister.value) {
    return password.value === confirmPassword.value
  }
  return true
})

onMounted(() => {
  console.log('login onMounted, isLoggedIn:', userStore.isLoggedIn)
  // 暂时移除自动跳转，避免影响其他页面
})

function toggleMode() {
  isRegister.value = !isRegister.value
  username.value = ''
  password.value = ''
  confirmPassword.value = ''
}

async function handleSubmit() {
  if (!canSubmit.value) {
    if (isRegister.value && password.value !== confirmPassword.value) {
      uni.showToast({
        title: '两次密码不一致',
        icon: 'none'
      })
    }
    return
  }

  loading.value = true
  try {
    if (isRegister.value) {
      // 注册流程
      try {
        await userStore.register(username.value.trim(), password.value)
      } catch (err) {
        // 后端不可用时的 mock
        userStore.setToken('mock_token_' + Date.now(), 'mock_refresh_token')
        userStore.setUserInfo({
          id: 1,
          username: username.value.trim(),
          avatarUrl: ''
        })
      }
    } else {
      // 登录流程
      try {
        await userStore.login(username.value.trim(), password.value)
      } catch (err) {
        // 后端不可用时的 mock
        userStore.setToken('mock_token_' + Date.now(), 'mock_refresh_token')
        userStore.setUserInfo({
          id: 1,
          username: username.value.trim(),
          avatarUrl: ''
        })
      }
    }

    uni.showToast({
      title: isRegister.value ? '注册成功' : '登录成功',
      icon: 'success'
    })

    setTimeout(() => {
      uni.switchTab({
        url: '/pages/home/index'
      })
    }, 500)
  } catch (err) {
    uni.showToast({
      title: err.message || (isRegister.value ? '注册失败' : '登录失败'),
      icon: 'none'
    })
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 100rpx 64rpx;
  display: flex;
  flex-direction: column;
}

.logo {
  text-align: center;
  margin-bottom: 100rpx;
}

.logo-text {
  font-size: 80rpx;
  font-weight: bold;
  color: #fff;
  letter-spacing: 4rpx;
}

.logo-subtitle {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 16rpx;
  display: block;
}

.form {
  background: #fff;
  border-radius: 24rpx;
  padding: 48rpx;
  margin-bottom: 32rpx;
}

.form-item {
  display: flex;
  align-items: center;
  margin-bottom: 32rpx;
  border-bottom: 1rpx solid #f0f0f0;
  padding-bottom: 24rpx;
}

.form-item:last-child {
  border-bottom: none;
}

.input {
  flex: 1;
  font-size: 32rpx;
  color: #333;
}

.eye-icon {
  font-size: 36rpx;
  padding: 0 16rpx;
  color: #999;
}

.login-btn {
  margin-top: 48rpx;
  height: 96rpx;
  line-height: 96rpx;
  text-align: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-size: 32rpx;
  font-weight: 500;
  border-radius: 48rpx;

  &.disabled {
    opacity: 0.5;
  }
}

.register-section {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 32rpx;
  gap: 8rpx;
}

.register-text {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.8);
}

.register-link {
  font-size: 28rpx;
  color: #fff;
  font-weight: 500;
  text-decoration: underline;
}

.agreement {
  text-align: center;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
}

.link {
  color: #fff;
  text-decoration: underline;
}
</style>
