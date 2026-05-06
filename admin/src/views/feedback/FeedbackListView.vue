<template>
  <div class="feedback-list">
    <el-card shadow="hover" class="list-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">反馈管理</span>
        </div>
      </template>

      <!-- 状态筛选 -->
      <div class="filter-bar">
        <el-radio-group v-model="statusFilter" @change="loadData" class="status-filter">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button :label="0">待处理</el-radio-button>
          <el-radio-button :label="1">处理中</el-radio-button>
          <el-radio-button :label="2">已解决</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 反馈表格 -->
      <el-table :data="feedbacks" v-loading="loading" stripe class="feedback-table">
        <el-table-column type="index" label="序号" width="80" align="center" />
        <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
        <el-table-column prop="username" label="反馈用户" width="140" show-overflow-tooltip />
        <el-table-column label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type" size="small" effect="light" round>
              {{ statusMap[row.status]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" width="170" />
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <el-button
              size="small"
              type="primary"
              v-if="row.status === 0"
              @click="handleStartProcess(row)"
              class="action-btn"
            >
              去处理
            </el-button>
            <el-button
              size="small"
              type="success"
              v-if="row.status === 1"
              @click="handleComplete(row)"
              class="action-btn"
            >
              已完成
            </el-button>
            <span v-if="row.status === 2" class="resolved-text">已处理</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { feedbackApi } from '../../api'
import { ElMessage } from 'element-plus'

const feedbacks = ref<any[]>([])
const loading = ref(false)
const statusFilter = ref('')

const statusMap: Record<number, { label: string; type: string }> = {
  0: { label: '待处理', type: 'warning' },
  1: { label: '处理中', type: 'primary' },
  2: { label: '已解决', type: 'success' }
}

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const params = statusFilter.value !== '' ? { status: statusFilter.value } : {}
    feedbacks.value = await feedbackApi.list(params) as any
  } finally {
    loading.value = false
  }
}

async function handleStartProcess(row: any) {
  await feedbackApi.updateStatus(row.id, 1)
  ElMessage.success('已开始处理')
  loadData()
}

async function handleComplete(row: any) {
  await feedbackApi.updateStatus(row.id, 2)
  loadData()
}
</script>

<style lang="scss" scoped>
.feedback-list {
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.list-card {
  border-radius: 16px;
  border: none;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1F2937;
}

.filter-bar {
  margin-bottom: 20px;
  padding: 16px;
  background: #F9FAFB;
  border-radius: 12px;
}

.status-filter {
  :deep(.el-radio-button__inner) {
    border-radius: 8px;
  }
}

.feedback-table {
  border-radius: 12px;
  overflow: hidden;

  :deep(.el-table__header th) {
    background: #F9FAFB !important;
    font-weight: 600;
    font-size: 12px;
    text-transform: uppercase;
    letter-spacing: 0.05em;
    color: #6B7280;
  }

  :deep(.el-table__row) {
    transition: background-color 0.15s ease;
  }
}

.action-btn {
  border-radius: 8px;
}

.resolved-text {
  font-size: 13px;
  color: #10B981;
  font-weight: 500;
}
</style>
