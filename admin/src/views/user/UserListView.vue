<template>
  <div class="user-list page-fade-in">
    <el-card shadow="hover" class="nudge-list-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">用户管理</span>
          <el-button type="primary" @click="showCreateDialog = true" class="add-btn">
            <el-icon><i class="el-icon-plus" /></el-icon>
            创建用户
          </el-button>
        </div>
      </template>

      <div class="nudge-search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名或手机号"
          clearable
          style="width: 280px;"
          @keyup.enter="loadData"
          @clear="loadData"
        >
          <template #prefix>
            <el-icon><i class="el-icon-search" /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" @click="loadData" class="nudge-search-btn">查询</el-button>
        <el-button @click="resetFilter" class="nudge-search-btn">重置</el-button>
      </div>

      <el-table
        :data="users"
        v-loading="loading"
        stripe
        @sort-change="handleSortChange"
        class="nudge-data-table"
      >
        <el-table-column type="index" label="序号" width="80" align="center" />
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="phone" label="手机号" width="140">
          <template #default="{ row }">
            <span v-if="row.phone" class="phone">{{ row.phone }}</span>
            <span v-else class="nudge-text-muted">未绑定</span>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="180">
          <template #default="{ row }">
            <el-select
              v-if="authStore.isSuperAdmin() && row.username !== 'admin'"
              v-model="row.type"
              @change="handleTypeChange(row)"
              style="width: 130px;"
              size="small"
            >
              <el-option label="普通用户" :value="0" />
              <el-option label="管理员" :value="1" />
            </el-select>
            <el-tag v-else :type="getTypeTagType(row.type, row.username)" size="small" effect="light" round>
              {{ getTypeLabel(row.type, row.username) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最后登录" width="180" sortable="custom" prop="lastLoginAt">
          <template #default="{ row }">
            {{ formatDate(row.lastLoginAt) }}
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="180" sortable="custom" prop="createdAt">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button size="small" type="primary" text @click="goDetail(row.id)" class="nudge-action-btn">
              详情
            </el-button>
            <el-button
              size="small"
              type="danger"
              text
              @click="handleDelete(row)"
              :disabled="row.username === 'admin'"
              :loading="deletingId === row.id"
              class="nudge-action-btn"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showCreateDialog" title="创建用户" width="480px" destroy-on-close>
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="createForm.username" placeholder="3-20位，只允许字母和数字" size="large" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="createForm.password" type="password" placeholder="请输入密码" show-password size="large" />
        </el-form-item>
        <el-form-item label="用户类型" prop="type">
          <el-select v-model="createForm.type" style="width: 100%;" size="large">
            <el-option label="普通用户" :value="0" />
            <el-option label="管理员" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreate" :loading="creating">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { appUserApi } from '../../api'
import { useAuthStore } from '../../stores/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import type { AppUser, ListQuery } from '../../types'

const router = useRouter()
const authStore = useAuthStore()
const users = ref<AppUser[]>([])
const loading = ref(false)
const searchKeyword = ref('')
const sortField = ref('')
const sortOrder = ref('')
const deletingId = ref<number | null>(null)
const creating = ref(false)

const showCreateDialog = ref(false)
const createFormRef = ref<FormInstance>()
const createForm = reactive({ username: '', password: '', type: 0 })
const createRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9]{3,20}$/, message: '只允许字母和数字，3-20位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

onMounted(() => loadData())

function formatDate(dateStr: string | null): string {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  const s = String(d.getSeconds()).padStart(2, '0')
  return `${y}-${m}-${day}  ${h}:${min}:${s}`
}

function getTypeLabel(type: number, username: string): string {
  if (username === 'admin') return '超级管理员'
  return type === 1 ? '管理员' : '普通用户'
}

function getTypeTagType(type: number, username: string): string {
  if (username === 'admin') return 'danger'
  return type === 1 ? 'warning' : 'info'
}

async function loadData() {
  loading.value = true
  try {
    const params: ListQuery = {}
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (sortField.value) {
      params.sortField = sortField.value
      params.sortOrder = sortOrder.value
    }
    users.value = await appUserApi.list(params) as AppUser[]
  } catch {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

function resetFilter() {
  searchKeyword.value = ''
  sortField.value = ''
  sortOrder.value = ''
  loadData()
}

function handleSortChange({ prop, order }: any) {
  sortField.value = prop || ''
  sortOrder.value = order || ''
  loadData()
}

function goDetail(id: number) {
  router.push(`/users/${id}/detail`)
}

async function handleDelete(row: any) {
  if (row.username === 'admin') {
    ElMessage.warning('不能删除超级管理员')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定要删除用户「${row.username}」吗？此操作不可恢复！`,
      '确认删除',
      { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' }
    )
    deletingId.value = row.id
    await appUserApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    if (deletingId.value === row.id) {
      ElMessage.error('删除失败')
    }
  } finally {
    deletingId.value = null
  }
}

async function handleCreate() {
  const valid = await createFormRef.value?.validate().catch(() => false)
  if (!valid) return
  creating.value = true
  try {
    await appUserApi.create(createForm)
    ElMessage.success('创建成功')
    showCreateDialog.value = false
    createForm.username = ''
    createForm.password = ''
    createForm.type = 0
    loadData()
  } catch {
    ElMessage.error('创建失败')
  } finally {
    creating.value = false
  }
}

async function handleTypeChange(row: any) {
  try {
    await appUserApi.updateType(row.id, row.type)
    ElMessage.success('权限修改成功')
  } catch {
    ElMessage.error('权限修改失败')
    loadData()
  }
}
</script>

<style lang="scss" scoped>
.phone {
  font-size: 13px;
  color: var(--nudge-text-primary, #374151);
}
</style>
