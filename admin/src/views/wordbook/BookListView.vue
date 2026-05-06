<template>
  <div class="book-list page-fade-in">
    <el-card shadow="hover" class="nudge-list-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">词书管理</span>
          <el-button type="primary" @click="$router.push('/wordbooks/create')" class="add-btn">
            <el-icon><i class="el-icon-plus" /></el-icon>
            创建词书
          </el-button>
        </div>
      </template>

      <el-table :data="books" v-loading="loading" stripe class="nudge-data-table">
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="名称" min-width="180" />
        <el-table-column prop="totalWords" label="单词数" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" type="info" effect="plain">{{ row.totalWords ?? 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small" effect="light" round>
              {{ row.status === 1 ? '已发布' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="{ row }">
            <el-button size="small" type="primary" text @click="$router.push(`/wordbooks/${row.id}/words`)" class="nudge-action-btn">
              管理内容
            </el-button>
            <el-button size="small" text @click="$router.push(`/wordbooks/${row.id}/edit`)" class="nudge-action-btn">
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
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { wordBookApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { WordBook } from '../../types'

const books = ref<WordBook[]>([])
const loading = ref(false)
const deletingId = ref<number | null>(null)

onMounted(() => loadData())

async function loadData() {
  loading.value = true
  try {
    books.value = await wordBookApi.list() as WordBook[]
  } catch {
    ElMessage.error('加载词书列表失败')
  } finally {
    loading.value = false
  }
}

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('删除词书会同时移除所有关联，确定删除?', '确认删除')
    deletingId.value = id
    await wordBookApi.delete(id)
    ElMessage.success('已删除')
    loadData()
  } catch {
    ElMessage.error('删除失败')
  } finally {
    deletingId.value = null
  }
}
</script>
