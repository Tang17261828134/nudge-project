<template>
  <div class="dashboard page-fade-in">
    <!-- 统计卡片区 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :xs="24" :sm="12" :lg="6" v-for="(stat, index) in statCards" :key="index">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" :style="{ background: stat.bgColor }">
            <el-icon :style="{ color: stat.iconColor }"><i :class="stat.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 系统概览 -->
    <el-card shadow="hover" class="overview-card">
      <template #header>
        <div class="card-header">
          <el-icon class="header-icon"><i class="el-icon-info" /></el-icon>
          <span>系统概览</span>
        </div>
      </template>
      <el-descriptions :column="2" border class="system-descriptions">
        <el-descriptions-item label="系统名称">Nudge 微学习词汇记忆系统</el-descriptions-item>
        <el-descriptions-item label="版本">1.0.0</el-descriptions-item>
        <el-descriptions-item label="管理员">
          <el-tag size="small" type="primary" effect="light">{{ authStore.adminInfo.username }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="权限角色">
          <el-tag v-if="authStore.isSuperAdmin()" type="danger" effect="dark" size="small">超级管理员</el-tag>
          <el-tag v-else type="warning" effect="dark" size="small">管理员</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useAuthStore } from '../../stores/auth'
import { dashboardApi } from '../../api'
import { ElMessage } from 'element-plus'
import type { DashboardStats } from '../../types'

const authStore = useAuthStore()

const statCards = ref([
  { label: '总用户数', value: '-', icon: 'el-icon-user', iconColor: '#4F46E5', bgColor: '#EEF2FF' },
  { label: '总单词数', value: '-', icon: 'el-icon-document', iconColor: '#10B981', bgColor: '#D1FAE5' },
  { label: '总词书数', value: '-', icon: 'el-icon-notebook-2', iconColor: '#F59E0B', bgColor: '#FEF3C7' },
  { label: '待处理反馈', value: '-', icon: 'el-icon-chat-dot-round', iconColor: '#EF4444', bgColor: '#FEE2E2' }
])

onMounted(async () => {
  try {
    const data = await dashboardApi.stats() as DashboardStats
    statCards.value[0].value = data.userCount ?? 0
    statCards.value[1].value = data.wordCount ?? 0
    statCards.value[2].value = data.wordBookCount ?? 0
    statCards.value[3].value = data.pendingFeedbackCount ?? 0
  } catch {
    ElMessage.warning('加载统计数据失败')
  }
})
</script>

<style lang="scss" scoped>
.stat-cards {
  margin-bottom: 24px;
}

.stat-card {
  border-radius: 16px;
  border: none;
  margin-bottom: 16px;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
  }

  :deep(.el-card__body) {
    display: flex;
    align-items: center;
    padding: 20px;
    gap: 16px;
  }
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  .el-icon {
    font-size: 26px;
  }
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 30px;
  font-weight: 700;
  color: #1F2937;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #6B7280;
  margin-top: 6px;
}

.overview-card {
  border-radius: 16px;
  border: none;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  font-size: 16px;
  color: #374151;
}

.header-icon {
  font-size: 18px;
  color: #4F46E5;
}

.system-descriptions {
  :deep(.el-descriptions__label) {
    font-weight: 500;
    color: #6B7280;
    background: #F9FAFB;
  }

  :deep(.el-descriptions__content) {
    color: #374151;
  }
}

@media (max-width: 768px) {
  .stat-card {
    :deep(.el-card__body) {
      padding: 16px;
      gap: 12px;
    }

    .stat-icon {
      width: 50px;
      height: 50px;

      .el-icon {
        font-size: 22px;
      }
    }

    .stat-value {
      font-size: 24px;
    }

    .stat-label {
      font-size: 13px;
    }
  }
}
</style>
