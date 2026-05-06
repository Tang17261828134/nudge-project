<template>
  <div class="word-form">
    <!-- 页面头部：返回按钮 -->
    <div class="page-header">
      <el-button @click="$router.push('/words')" text class="back-btn">
        <el-icon><i class="el-icon-arrow-left" /></el-icon>
        返回单词列表
      </el-button>
    </div>

    <el-card shadow="hover" class="form-card">
      <template #header>
        <div class="card-header">
          <el-icon class="header-icon"><i class="el-icon-edit" /></el-icon>
          <span>{{ isEdit ? '编辑单词' : '创建单词' }}</span>
        </div>
      </template>

      <el-form :model="form" :rules="rules" ref="formRef" label-position="top" class="word-form-inner">
        <el-form-item label="单词" prop="spelling">
          <el-input v-model="form.spelling" placeholder="请输入单词" size="large" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="英式音标">
              <el-input v-model="form.phoneticUk" placeholder="/.../" size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="美式音标">
              <el-input v-model="form.phoneticUs" placeholder="/.../" size="large" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="释义 (JSON)" prop="meanings">
          <el-input
            v-model="form.meanings"
            type="textarea"
            :rows="3"
            placeholder='[{"pos":"n.","def":"含义","def_en":"meaning"}]'
          />
        </el-form-item>

        <el-form-item label="例句 (JSON)">
          <el-input
            v-model="form.exampleSentences"
            type="textarea"
            :rows="3"
            placeholder='[{"en":"...","zh":"..."}]'
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="英式发音URL">
              <el-input v-model="form.audioUkUrl" placeholder="https://..." size="large" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="美式发音URL">
              <el-input v-model="form.audioUsUrl" placeholder="https://..." size="large" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="阶段">
              <el-slider v-model="form.stage" :min="0" :max="8" show-stops />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="易度因子 (EF)">
              <el-input-number v-model="form.easinessFactor" :min="1.3" :max="2.5" :step="0.05" :precision="2" size="large" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="标签">
          <el-input v-model="form.tags" placeholder="多个标签用逗号分隔" size="large" />
        </el-form-item>

        <el-form-item class="form-actions">
          <el-button type="primary" size="large" @click="handleSubmit" class="submit-btn">
            {{ isEdit ? '保存修改' : '创建单词' }}
          </el-button>
          <el-button size="large" @click="$router.push('/words')" class="cancel-btn">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { wordApi } from '../../api'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const isEdit = computed(() => !!route.params.id)

const form = reactive({
  spelling: '',
  phoneticUk: '',
  phoneticUs: '',
  meanings: '',
  exampleSentences: '',
  audioUkUrl: '',
  audioUsUrl: '',
  stage: 0,
  easinessFactor: 2.5,
  tags: ''
})

const rules: FormRules = {
  spelling: [{ required: true, message: '请输入单词', trigger: 'blur' }],
  meanings: [{ required: true, message: '请输入释义', trigger: 'blur' }]
}

onMounted(async () => {
  if (isEdit.value) {
    const res: any = await wordApi.detail(Number(route.params.id))
    Object.assign(form, res)
  }
})

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    if (isEdit.value) {
      await wordApi.update(Number(route.params.id), form)
      ElMessage.success('更新成功')
    } else {
      await wordApi.create(form)
      ElMessage.success('创建成功')
    }
    router.push('/words')
  } catch {}
}
</script>

<style lang="scss" scoped>
.word-form {
  animation: fadeIn 0.3s ease-out;
  max-width: 800px;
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

.word-form-inner {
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

  :deep(.el-slider__runway) {
    background: #E5E7EB;
  }

  :deep(.el-slider__bar) {
    background: linear-gradient(90deg, #4F46E5, #7C3AED);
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
  .word-form {
    padding: 0 8px;
  }

  :deep(.el-col) {
    width: 100% !important;
  }
}
</style>
