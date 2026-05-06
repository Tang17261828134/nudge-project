<template>
  <div class="word-list page-fade-in">
    <el-card shadow="hover" class="nudge-list-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">单词管理</span>
          <el-button type="primary" @click="$router.push('/words/create')" class="add-btn">
            <el-icon><i class="el-icon-plus" /></el-icon>
            添加单词
          </el-button>
        </div>
      </template>

      <div class="nudge-search-bar">
        <el-input
          v-model="keyword"
          placeholder="搜索单词..."
          clearable
          @clear="loadData"
          @keyup.enter="loadData"
          class="search-input"
        >
          <template #prefix>
            <el-icon><i class="el-icon-search" /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="loadData" class="nudge-search-btn">搜索</el-button>
      </div>

      <el-table
        :data="words"
        v-loading="loading"
        stripe
        @sort-change="handleSortChange"
        class="nudge-data-table"
      >
        <el-table-column label="ID" width="80" align="center">
          <template #default="{ $index }">{{ ($index + 1) + (page - 1) * pageSize }}</template>
        </el-table-column>
        <el-table-column prop="spelling" label="单词" width="150" sortable="custom" />
        <el-table-column label="音标" width="170">
          <template #header>
            <div class="phonetic-header">
              <span>音标</span>
              <el-button-group class="phonetic-toggle">
                <el-button
                  size="small"
                  :type="phoneticType === 'uk' ? 'primary' : ''"
                  @click="phoneticType = 'uk'"
                >英式</el-button>
                <el-button
                  size="small"
                  :type="phoneticType === 'us' ? 'primary' : ''"
                  @click="phoneticType = 'us'"
                >美式</el-button>
              </el-button-group>
            </div>
          </template>
          <template #default="{ row }">
            {{ phoneticType === 'uk' ? row.phoneticUk : row.phoneticUs }}
          </template>
        </el-table-column>
        <el-table-column label="释义" min-width="200">
          <template #default="{ row }">{{ getFirstMeaning(row.meanings) }}</template>
        </el-table-column>
        <el-table-column prop="stage" label="阶段" width="80" sortable="custom" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="getStageType(row.stage)">{{ row.stage ?? 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="easinessFactor" label="EF" width="80" sortable="custom" align="center">
          <template #default="{ row }">{{ formatEF(row.easinessFactor) }}</template>
        </el-table-column>
        <el-table-column label="下次复习" width="170" sortable="custom">
          <template #default="{ row }">
            <span v-if="row.nextReviewAt" class="review-time">{{ formatDate(row.nextReviewAt) }}</span>
            <span v-else class="nudge-text-muted">未学习</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="{ row }">
            <el-button size="small" type="primary" text @click="$router.push(`/words/${row.id}/edit`)" class="nudge-action-btn">
              编辑
            </el-button>
            <el-button
              size="small"
              type="danger"
              text
              @click="handleDelete(row.id)"
              :loading="deletingId === row.id"
              class="nudge-action-btn"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="nudge-pagination-bar">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadData"
          background
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { wordApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { Word, PageResult, ListQuery } from '../../types'

const words = ref<Word[]>([])
const loading = ref(false)
const keyword = ref('')
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)
const sortField = ref('')
const sortOrder = ref('')
const deletingId = ref<number | null>(null)
const phoneticType = ref<'uk' | 'us'>('us')

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    const params: Record<string, unknown> = { page: page.value, pageSize: pageSize.value }
    if (keyword.value) params.keyword = keyword.value
    if (sortField.value) {
      params.sortField = sortField.value
      params.sortOrder = sortOrder.value
    }
    const res = await wordApi.list(params) as PageResult<Word>
    words.value = res.list
    total.value = res.total
  } catch {
    ElMessage.error('加载单词列表失败')
  } finally {
    loading.value = false
  }
}

function handleSortChange({ prop, order }: any) {
  sortField.value = prop || ''
  sortOrder.value = order || ''
  page.value = 1
  loadData()
}

function getFirstMeaning(json: string): string {
  try {
    const arr = JSON.parse(json)
    return arr[0] ? `${arr[0].pos} ${arr[0].def}` : ''
  } catch {
    return ''
  }
}

function formatEF(ef: any): string {
  if (ef == null || ef === '') return '2.50'
  const num = typeof ef === 'string' ? parseFloat(ef) : ef
  return isNaN(num) ? '2.50' : num.toFixed(2)
}

function getStageType(stage: number): string {
  if (stage === 0) return 'info'
  if (stage <= 3) return 'success'
  if (stage <= 6) return 'warning'
  return 'danger'
}

function formatDate(dateStr: string): string {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hours}:${minutes}`
}

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('确定删除该单词?', '确认删除')
    deletingId.value = id
    await wordApi.delete(id)
    ElMessage.success('已删除')
    loadData()
  } catch {
    ElMessage.error('删除失败')
  } finally {
    deletingId.value = null
  }
}
</script>

<style lang="scss" scoped>
.phonetic-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.phonetic-toggle {
  :deep(.el-button) {
    padding: 2px 8px;
    font-size: 11px;
  }
}

.search-input {
  width: 300px;
}

.review-time {
  font-size: 13px;
  color: var(--nudge-text-primary);
}

@media (max-width: 768px) {
  .search-input {
    width: 100%;
  }
}
</style>
