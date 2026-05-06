<template>
  <div class="login-page">
    <!-- 背景装饰元素 -->
    <div class="bg-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
      <div class="decoration-circle circle-4"></div>
    </div>

    <!-- 登录卡片 -->
    <div class="login-card">
      <!-- Logo区域 -->
      <div class="login-logo">
        <div class="logo-icon">
          <el-icon><i class="el-icon-book-open" /></el-icon>
        </div>
        <h1 class="login-title">Nudge</h1>
        <p class="login-subtitle">智能单词记忆管理系统</p>
      </div>

      <!-- 登录表单 -->
      <el-form :model="form" :rules="rules" ref="formRef" class="login-form" @submit.prevent="handleLogin">
        <el-form-item prop="username" class="form-item">
          <div class="input-wrapper">
            <el-icon class="input-icon"><i class="el-icon-user" /></el-icon>
            <el-input 
              v-model="form.username" 
              placeholder="用户名" 
              size="large"
              class="login-input"
            />
          </div>
        </el-form-item>
        
        <el-form-item prop="password" class="form-item">
          <div class="input-wrapper">
            <el-icon class="input-icon"><i class="el-icon-lock"></i></el-icon>
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="密码" 
              size="large"
              class="login-input"
              show-password 
              @keyup.enter="handleLogin" 
            />
          </div>
        </el-form-item>
        
        <el-form-item class="form-item">
          <el-button 
            type="primary" 
            size="large" 
            :loading="loading" 
            @click="handleLogin" 
            class="login-btn"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 底部提示 -->
      <div class="login-footer">
        <span class="footer-text">只有管理员以上权限的用户才能登录</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await authStore.login(form.username, form.password)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e: any) {
    ElMessage.error(e.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #4facfe 100%);
  position: relative;
  overflow: hidden;
  padding: 20px;
}

/* 背景装饰元素 */
.bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  opacity: 0.15;
  animation: float 15s ease-in-out infinite;
}

.circle-1 {
  width: 400px;
  height: 400px;
  background: #fff;
  top: -200px;
  left: -100px;
  animation-delay: 0s;
}

.circle-2 {
  width: 300px;
  height: 300px;
  background: #4facfe;
  top: 50%;
  right: -150px;
  animation-delay: -5s;
}

.circle-3 {
  width: 200px;
  height: 200px;
  background: #764ba2;
  bottom: -100px;
  left: 20%;
  animation-delay: -10s;
}

.circle-4 {
  width: 150px;
  height: 150px;
  background: #fff;
  top: 30%;
  left: 60%;
  animation-delay: -7s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  25% { transform: translate(30px, -20px) scale(1.05); }
  50% { transform: translate(-20px, 30px) scale(0.95); }
  75% { transform: translate(20px, 20px) scale(1.02); }
}

/* 登录卡片 */
.login-card {
  width: 100%;
  max-width: 420px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 48px 40px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  animation: cardFadeIn 0.6s ease-out;
  position: relative;
  z-index: 10;
}

@keyframes cardFadeIn {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* Logo区域 */
.login-logo {
  text-align: center;
  margin-bottom: 40px;
}

.logo-icon {
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #4F46E5 0%, #7C3AED 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(79, 70, 229, 0.3);
  transition: transform 0.3s ease;

  .el-icon {
    font-size: 32px;
    color: #fff;
  }
}

.login-logo:hover .logo-icon {
  transform: scale(1.05);
}

.login-title {
  font-size: 32px;
  font-weight: 700;
  color: #1F2937;
  margin: 0 0 8px;
  letter-spacing: -0.5px;
}

.login-subtitle {
  font-size: 14px;
  color: #6B7280;
  margin: 0;
}

/* 登录表单 */
.login-form {
  margin-bottom: 24px;
}

.form-item {
  margin-bottom: 20px;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 16px;
  color: #9CA3AF;
  font-size: 18px;
  z-index: 1;
}

.login-input {
  padding-left: 48px !important;
  border-radius: 12px !important;
  border: 2px solid #E5E7EB !important;
  transition: all 0.25s ease !important;
  font-size: 15px !important;

  &:focus {
    border-color: #4F46E5 !important;
    box-shadow: 0 0 0 4px rgba(79, 70, 229, 0.1) !important;
  }
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px !important;
  font-size: 16px !important;
  font-weight: 600 !important;
  background: linear-gradient(135deg, #4F46E5 0%, #7C3AED 100%) !important;
  border: none !important;
  transition: all 0.25s ease !important;
  box-shadow: 0 4px 14px rgba(79, 70, 229, 0.4);

  &:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(79, 70, 229, 0.5);
  }

  &:active:not(:disabled) {
    transform: translateY(0);
  }
}

/* 底部提示 */
.login-footer {
  text-align: center;
}

.footer-text {
  font-size: 13px;
  color: #9CA3AF;
}

/* 响应式调整 */
@media (max-width: 480px) {
  .login-card {
    padding: 32px 24px;
  }

  .login-title {
    font-size: 28px;
  }
}
</style>
