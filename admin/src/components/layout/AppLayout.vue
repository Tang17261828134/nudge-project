<template>
  <!-- 整个应用容器 -->
  <div class="app-layout" :class="{ dark: isDark, collapsed: isCollapsed }">
    <!-- 左侧边栏：Logo + 导航菜单 -->
    <el-aside :width="isCollapsed ? '72px' : '240px'" class="sidebar">
      <!-- Logo 区域 -->
      <div class="logo">
        <div class="logo-icon">
          <svg width="32" height="32" viewBox="0 0 32 32" fill="none">
            <rect width="32" height="32" rx="8" fill="#4F46E5"/>
            <path d="M8 16L14 22L24 10" stroke="white" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <span class="logo-text" v-if="!isCollapsed">Nudge</span>
      </div>

      <!-- 导航菜单 -->
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapsed"
        :collapse-transition="false"
        router
        class="sidebar-menu"
        background-color="transparent"
        text-color="rgba(255,255,255,0.7)"
        active-text-color="#fff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><i class="el-icon-data-line" /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>
        <el-menu-item index="/users">
          <el-icon><i class="el-icon-user" /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>
        <el-menu-item index="/words">
          <el-icon><i class="el-icon-edit" /></el-icon>
          <template #title>单词管理</template>
        </el-menu-item>
        <el-menu-item index="/wordbooks">
          <el-icon><i class="el-icon-notebook" /></el-icon>
          <template #title>词书管理</template>
        </el-menu-item>
        <el-menu-item index="/feedback">
          <el-icon><i class="el-icon-chat-dot-round" /></el-icon>
          <template #title>反馈管理</template>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><i class="el-icon-setting" /></el-icon>
          <template #title>个人中心</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 右侧主区域 -->
    <div class="main-wrapper">
      <!-- 顶部 Header -->
      <header class="header">
        <div class="header-left">
          <el-button
            :icon="isCollapsed ? 'Expand' : 'Fold'"
            @click="isCollapsed = !isCollapsed"
            text
            class="collapse-btn"
            aria-label="切换侧边栏"
          />
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-tooltip :content="isDark ? '切换亮色模式' : '切换暗色模式'" placement="bottom">
            <el-button
              :icon="isDark ? 'Sunny' : 'Moon'"
              @click="toggleDark"
              text
              class="theme-toggle"
              aria-label="切换暗色模式"
            />
          </el-tooltip>
          <div class="user-info">
            <el-avatar :size="32" class="user-avatar" :src="authStore.adminInfo?.avatarUrl || undefined">
              {{ authStore.adminInfo?.username?.[0] || '管' }}
            </el-avatar>
            <span class="user-name">{{ authStore.adminInfo?.username }}</span>
          </div>
          <el-button type="danger" text @click="handleLogout" class="logout-btn">退出</el-button>
        </div>
      </header>

      <!-- 主内容区域 -->
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const isCollapsed = ref(false)
const isDark = ref(false)

const activeMenu = computed(() => route.path)

function toggleDark() {
  isDark.value = !isDark.value
  localStorage.setItem('nudge_theme', isDark.value ? 'dark' : 'light')
  document.body.classList.toggle('dark', isDark.value)
}

onMounted(() => {
  const savedTheme = localStorage.getItem('nudge_theme')
  if (savedTheme === 'dark' || (!savedTheme && window.matchMedia('(prefers-color-scheme: dark)').matches)) {
    isDark.value = true
    document.body.classList.add('dark')
  }
})

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<style lang="scss" scoped>
.app-layout {
  display: flex;
  min-height: 100vh;
  background: var(--nudge-bg, #F5F7FA);
}

.dark {
  --nudge-bg: #0F172A;
  --nudge-surface: #1E293B;
  --nudge-border: #334155;
  --nudge-text-primary: #F9FAFB;
  --nudge-text-secondary: #9CA3AF;
}

/* ==================== 侧边栏 ==================== */
.sidebar {
  background: linear-gradient(180deg, #1E293B 0%, #0F172A 100%);
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: fixed;
  top: 0;
  left: 0;
  height: 100vh;
  z-index: 100;
}

.logo {
  height: 72px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-icon {
  flex-shrink: 0;
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  letter-spacing: -0.02em;
}

.sidebar-menu {
  border-right: none !important;
  flex: 1;
  padding: 12px 8px;

  :deep(.el-menu-item) {
    height: 48px;
    line-height: 48px;
    margin: 4px 0;
    border-radius: 10px;
    padding-left: 16px !important;

    &:hover {
      background: rgba(255, 255, 255, 0.08) !important;
    }

    &.is-active {
      background: rgba(79, 70, 229, 0.2) !important;

      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 3px;
        height: 24px;
        background: #4F46E5;
        border-radius: 0 2px 2px 0;
      }
    }

    .el-icon {
      font-size: 18px;
      margin-right: 12px;
    }
  }
}

/* ==================== 主容器 ==================== */
.main-wrapper {
  flex: 1;
  margin-left: 240px;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  transition: margin-left 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.collapsed .main-wrapper {
  margin-left: 72px;
}

/* ==================== Header ==================== */
.header {
  height: 72px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: var(--nudge-surface, #fff);
  border-bottom: 1px solid var(--nudge-border, #E5E7EB);
  position: sticky;
  top: 0;
  z-index: 50;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  font-size: 18px;

  &:hover {
    background: rgba(0, 0, 0, 0.05);
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.theme-toggle {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  font-size: 18px;
  color: var(--nudge-text-secondary, #6B7280);

  &:hover {
    background: rgba(0, 0, 0, 0.05);
    color: #4F46E5;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px 6px 6px;
  background: rgba(0, 0, 0, 0.03);
  border-radius: 24px;
}

.user-avatar {
  background: linear-gradient(135deg, #4F46E5 0%, #7C3AED 100%);
  color: white;
  font-weight: 600;
  font-size: 14px;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--nudge-text-primary, #111827);
}

.logout-btn {
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 14px;
}

/* ==================== 主内容 ==================== */
.main-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

/* ==================== 响应式布局 ==================== */
@media (max-width: 1024px) {
  .sidebar {
    width: 72px !important;
  }

  .logo-text,
  :deep(.el-menu-item .el-menu-item__title) {
    display: none !important;
  }

  .logo {
    justify-content: center;
    padding: 0;
  }

  .main-wrapper {
    margin-left: 72px;
  }

  .user-name {
    display: none;
  }
}

@media (max-width: 768px) {
  .sidebar {
    transform: translateX(-100%);
    width: 240px !important;
    transition: transform 0.3s ease;
  }

  .collapsed .sidebar {
    transform: translateX(0);
  }

  .collapsed .sidebar .logo-text {
    display: block !important;
  }

  .main-wrapper {
    margin-left: 0;
  }

  .header {
    padding: 0 16px;
  }

  .main-content {
    padding: 16px;
  }
}
</style>
