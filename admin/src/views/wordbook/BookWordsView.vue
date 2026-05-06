<template>
  <div class="book-words">
    <!-- 页面头部：返回按钮和标题 -->
    <div class="page-header">
      <el-button @click="$router.push('/wordbooks')" text class="back-btn">
        <el-icon><i class="el-icon-arrow-left" /></el-icon>
        返回词书列表
      </el-button>
    </div>

    <el-card shadow="hover" class="list-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span class="card-title">词书内容管理</span>
            <el-tag type="primary" effect="plain">{{ bookName }}</el-tag>
          </div>
          <div class="header-buttons">
            <el-button type="danger" plain @click="handleClearAll">清空词书</el-button>
            <el-button type="primary" @click="showAddDialog = true">
              <el-icon><i class="el-icon-plus" /></el-icon>
              添加单词
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索单词..."
          clearable
          @clear="loadBookWords"
          @keyup.enter="loadBookWords"
          class="search-input"
        >
          <template #prefix>
            <el-icon><i class="el-icon-search" /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="loadBookWords" class="search-btn">搜索</el-button>
      </div>

      <el-table :data="bookWords" v-loading="loading" stripe @sort-change="handleSortChange" class="word-table">
        <el-table-column label="ID" width="80" align="center">
          <template #default="{ $index }">{{ ($index + 1) + (page - 1) * pageSize }}</template>
        </el-table-column>
        <el-table-column prop="spelling" label="单词" width="150" sortable="custom" />
        <el-table-column prop="phoneticUs" label="音标" width="150" />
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
            <span v-else class="no-review">未学习</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button size="small" type="danger" text @click="removeWord(row.id)" class="action-btn">
              移除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadBookWords"
          background
        />
      </div>
    </el-card>

    <!-- 添加单词对话框 -->
    <el-dialog v-model="showAddDialog" title="添加单词到词书" width="640px" destroy-on-close>
      <div class="add-dialog-content">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索要添加的单词..."
          @input="searchWords"
          clearable
          class="dialog-search-input"
        >
          <template #prefix>
            <el-icon><i class="el-icon-search" /></el-icon>
          </template>
        </el-input>
        <el-table
          :data="searchResults"
          @selection-change="handleSelectionChange"
          max-height="350"
          stripe
          class="dialog-table"
        >
          <el-table-column type="selection" width="50" :selectable="isWordSelectable" />
          <el-table-column prop="spelling" label="单词" width="150" />
          <el-table-column label="释义">
            <template #default="{ row }">{{ getFirstMeaning(row.meanings) }}</template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="addSelectedWords" :disabled="selectedWords.length === 0">
          添加选中 ({{ selectedWords.length }})
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { wordBookApi, wordApi } from '../../api'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const bookId = Number(route.params.id)
const bookName = ref('')
const bookWords = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)
const showAddDialog = ref(false)
const searchKeyword = ref('')
const searchResults = ref<any[]>([])
const selectedWords = ref<any[]>([])
const existingWordIds = ref(new Set<number>())
const sortField = ref('')
const sortOrder = ref('')

onMounted(async () => {
  const book: any = await wordBookApi.detail(bookId)
  bookName.value = book.name
  loadBookWords()
  loadExistingWordIds()
})

async function loadExistingWordIds() {
  try {
    const res: any = await wordBookApi.getWords(bookId, { page: 1, pageSize: 9999 })
    existingWordIds.value = new Set((res.list || []).map((w: any) => w.id))
  } catch {}
}

function isWordSelectable(row: any) {
  return !existingWordIds.value.has(row.id)
}

async function loadBookWords() {
  loading.value = true
  try {
    const params: any = { page: page.value, pageSize: pageSize.value }
    if (sortField.value) {
      params.sortField = sortField.value
      params.sortOrder = sortOrder.value
    }
    const res: any = await wordBookApi.getWords(bookId, params)
    bookWords.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function handleSortChange({ prop, order }: any) {
  sortField.value = prop || ''
  sortOrder.value = order || ''
  page.value = 1
  loadBookWords()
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

async function searchWords() {
  if (!searchKeyword.value) {
    searchResults.value = []
    return
  }
  const res: any = await wordApi.list({ keyword: searchKeyword.value, page: 1, pageSize: 100 })
  searchResults.value = res.list || []
}

function handleSelectionChange(selection: any[]) {
  selectedWords.value = selection
}

async function addSelectedWords() {
  if (selectedWords.value.length === 0) return
  const wordIds = selectedWords.value.map(w => w.id)
  await wordBookApi.addWords(bookId, wordIds)
  ElMessage.success(`已添加 ${wordIds.length} 个单词`)
  showAddDialog.value = false
  selectedWords.value = []
  searchKeyword.value = ''
  loadBookWords()
}

async function removeWord(wordId: number) {
  await wordBookApi.removeWord(bookId, wordId)
  ElMessage.success('已移除')
  loadBookWords()
}

async function handleClearAll() {
  try {
    await ElMessageBox.confirm(
      '确定要清空该词书的所有单词吗？此操作不可恢复！',
      '确认清空',
      { confirmButtonText: '清空', cancelButtonText: '取消', type: 'warning' }
    )
    await wordBookApi.clearAllWords(bookId)
    ElMessage.success('已清空')
    page.value = 1
    loadBookWords()
  } catch {}
}
</script>

<style lang="scss" scoped>
.book-words {
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-header {
  margin-bottom: 16px;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 14px;
  color: #6B7280;
  transition: all 0.2s ease;

  &:hover {
    color: #4F46E5;
    background: #EEF2FF;
  }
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
  flex-wrap: wrap;
  gap: 12px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1F2937;
}

.header-buttons {
  display: flex;
  gap: 10px;
}

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  padding: 16px;
  background: #F9FAFB;
  border-radius: 12px;
}

.search-input {
  width: 300px;

  :deep(.el-input__wrapper) {
    border-radius: 10px;
  }
}

.search-btn {
  border-radius: 10px;
}

.word-table {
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
}

.review-time {
  font-size: 13px;
  color: #374151;
}

.no-review {
  font-size: 13px;
  color: #9CA3AF;
}

.action-btn {
  padding: 4px 8px;
  border-radius: 6px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #f3f4f6;
}

.add-dialog-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dialog-search-input {
  :deep(.el-input__wrapper) {
    border-radius: 10px;
  }
}

.dialog-table {
  border-radius: 10px;
  overflow: hidden;
}

@media (max-width: 768px) {
  .search-bar {
    flex-direction: column;
  }

  .search-input {
    width: 100%;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .header-buttons {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
