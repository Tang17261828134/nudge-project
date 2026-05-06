<template>
  <div class="book-form">
    <!-- 页面头部：返回按钮 -->
    <div class="page-header">
      <el-button @click="$router.push('/wordbooks')" text class="back-btn">
        <el-icon><i class="el-icon-arrow-left" /></el-icon>
        返回词书列表
      </el-button>
    </div>

    <el-card shadow="hover" class="form-card">
      <template #header>
        <div class="card-header">
          <el-icon class="header-icon"><i class="el-icon-notebook-2" /></el-icon>
          <span>{{ isEdit ? '编辑词书' : '创建词书' }}</span>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-position="top" class="book-form-inner">
        <el-form-item label="词书名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入词书名称" size="large" />
        </el-form-item>

        <el-form-item label="描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入词书描述"
          />
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="form.status" class="status-group">
            <el-radio :label="1">发布</el-radio>
            <el-radio :label="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item class="form-actions">
          <el-button type="primary" size="large" @click="handleSubmit" class="submit-btn">
            {{ isEdit ? '保存修改' : '创建词书' }}
          </el-button>
          <el-button size="large" @click="$router.push('/wordbooks')" class="cancel-btn">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { wordBookApi } from '../../api'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const isEdit = computed(() => !!route.params.id)

const form = reactive({
  name: '',
  description: '',
  status: 1
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入词书名称', trigger: 'blur' }]
}

onMounted(async () => {
  if (isEdit.value) {
    const res: any = await wordBookApi.detail(Number(route.params.id))
    Object.assign(form, res)
  }
})

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    if (isEdit.value) {
      await wordBookApi.update(Number(route.params.id), form)
      ElMessage.success('更新成功')
    } else {
      await wordBookApi.create(form)
      ElMessage.success('创建成功')
    }
    router.push('/wordbooks')
  } catch {}
}
</script>

<style lang="scss" scoped>
.book-form {
  animation: fadeIn 0.3s ease-out;
  max-width: 600px;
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

.form-card {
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

.book-form-inner {
  padding: 8px 0;

  :deep(.el-form-item__label) {
    font-weight: 500;
    color: #374151;
  }

  :deep(.el-input__wrapper),
  :deep(.el-textarea__inner) {
    border-radius: 10px;
    transition: all 0.2s ease;

    &:hover {
      box-shadow: 0 0 0 1px #D1D5DB inset;
    }

    &:focus {
      box-shadow: 0 0 0 2px #A5B4FC inset !important;
    }
  }
}

.status-group {
  :deep(.el-radio__input.is-checked .el-radio__inner) {
    background: #4F46E5;
    border-color: #4F46E5;
  }

  :deep(.el-radio__input.is-checked + .el-radio__label) {
    color: #4F46E5;
  }

  :deep(.el-radio__inner:hover) {
    border-color: #4F46E5;
  }
}

.form-actions {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #f3f4f6;
}

.submit-btn {
  border-radius: 10px;
  padding: 12px 32px;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.2s ease;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(79, 70, 229, 0.3);
  }
}

.cancel-btn {
  border-radius: 10px;
  padding: 12px 24px;
  font-size: 15px;
  margin-left: 12px;
}

@media (max-width: 768px) {
  .book-form {
    padding: 0 8px;
  }
}
</style>
