<template>
  <div class="profile-page" v-loading="loading">
    <div class="profile-container" v-if="profile">
      <!-- 左侧：个人信息卡片 -->
      <div class="profile-left">
        <el-card class="profile-card" shadow="hover">
          <div class="profile-header">
            <div class="avatar-wrapper">
              <el-avatar :size="100" :src="profile.avatarUrl || undefined" class="profile-avatar">
                {{ (profile.username || '管')[0] }}
              </el-avatar>
              <div class="avatar-edit-btn" @click="showAvatarDialog = true" title="点击修改头像">
                <el-icon><i class="el-icon-camera" /></el-icon>
              </div>
            </div>
            <div class="profile-title">
              <h2>{{ profile.username }}</h2>
              <div class="profile-tags">
                <el-tag v-if="profile.type === 2" type="danger" effect="dark" size="small" round>超级管理员</el-tag>
                <el-tag v-else-if="profile.type === 1" type="warning" effect="dark" size="small" round>管理员</el-tag>
                <el-tag v-else type="info" size="small" round>普通用户</el-tag>
              </div>
            </div>
          </div>
          <el-divider />
          <div class="profile-details">
            <div class="detail-item">
              <div class="detail-icon"><el-icon><i class="el-icon-phone" /></el-icon></div>
              <div class="detail-content">
                <span class="detail-label">手机号</span>
                <span class="detail-value">{{ profile.phone || '未绑定' }}</span>
              </div>
            </div>
            <div class="detail-item">
              <div class="detail-icon"><el-icon><i class="el-icon-time" /></el-icon></div>
              <div class="detail-content">
                <span class="detail-label">注册时间</span>
                <span class="detail-value">{{ profile.createdAt }}</span>
              </div>
            </div>
            <div class="detail-item">
              <div class="detail-icon"><el-icon><i class="el-icon-location-information" /></el-icon></div>
              <div class="detail-content">
                <span class="detail-label">最后登录</span>
                <span class="detail-value">{{ profile.lastLoginAt || '从未登录' }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 右侧：操作卡片 -->
      <div class="profile-right">
        <el-tabs v-model="activeTab" class="profile-tabs" stretch>
          <el-tab-pane label="修改资料" name="profile">
            <div class="tab-content">
              <el-card shadow="never" class="form-card">
                <template #header>
                  <div class="card-header">
                    <el-icon class="header-icon"><i class="el-icon-user" /></el-icon>
                    <span>修改资料</span>
                  </div>
                </template>
                <el-form :model="profileForm" :rules="profileRules" ref="profileFormRef" label-position="top">
                  <el-form-item label="用户名" prop="username">
                    <el-input v-model="profileForm.username" placeholder="3-20位，只允许字母和数字" size="large" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" size="large" @click="handleUpdateProfile" class="submit-btn">保存修改</el-button>
                  </el-form-item>
                </el-form>
              </el-card>
            </div>
          </el-tab-pane>

          <el-tab-pane label="修改密码" name="password">
            <div class="tab-content">
              <el-card shadow="never" class="form-card">
                <template #header>
                  <div class="card-header">
                    <el-icon class="header-icon"><i class="el-icon-lock" /></el-icon>
                    <span>修改密码</span>
                  </div>
                </template>
                <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-position="top">
                  <el-form-item label="旧密码" prop="oldPassword">
                    <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入当前密码" show-password size="large" />
                  </el-form-item>
                  <el-form-item label="新密码" prop="newPassword">
                    <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password size="large" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" size="large" @click="handleUpdatePassword" class="submit-btn">修改密码</el-button>
                  </el-form-item>
                </el-form>
              </el-card>
            </div>
          </el-tab-pane>

          <el-tab-pane :label="profile?.phone ? '换绑手机' : '绑定手机'" name="phone">
            <div class="tab-content">
              <el-card shadow="never" class="form-card">
                <template #header>
                  <div class="card-header">
                    <el-icon class="header-icon"><i class="el-icon-mobile-phone" /></el-icon>
                    <span>{{ profile?.phone ? '换绑手机号' : '绑定手机号' }}</span>
                  </div>
                </template>
                <el-form :model="phoneForm" :rules="phoneRules" ref="phoneFormRef" label-position="top">
                  <el-form-item label="手机号" prop="phone">
                    <el-input v-model="phoneForm.phone" placeholder="请输入手机号" size="large" />
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" size="large" @click="handleUpdatePhone" class="submit-btn">
                      {{ profile?.phone ? '换绑' : '绑定' }}
                    </el-button>
                  </el-form-item>
                </el-form>
              </el-card>
            </div>
          </el-tab-pane>

          <el-tab-pane label="学习词书" name="wordbook">
            <div class="tab-content">
              <el-card shadow="never" class="form-card">
                <template #header>
                  <div class="card-header">
                    <el-icon class="header-icon"><i class="el-icon-notebook-2" /></el-icon>
                    <span>学习词书</span>
                  </div>
                </template>
                <div v-if="wordBookLoading" v-loading="true" style="height: 100px;"></div>
                <div v-else class="wordbook-content">
                  <div class="current-book">
                    <div class="book-icon"><el-icon><i class="el-icon-document" /></el-icon></div>
                    <div class="book-info">
                      <span class="book-label">当前学习词书</span>
                      <span class="book-name">{{ currentBookName || '未选择' }}</span>
                    </div>
                  </div>
                  <el-select
                    v-model="selectedBookId"
                    placeholder="请选择词书"
                    size="large"
                    style="width: 100%; margin: 16px 0;"
                    :disabled="publishedBooks.length === 0"
                  >
                    <el-option
                      v-for="book in publishedBooks"
                      :key="book.id"
                      :label="book.name"
                      :value="book.id"
                    />
                  </el-select>
                  <el-button
                    type="primary"
                    size="large"
                    :disabled="!selectedBookId || selectedBookId === currentBookId"
                    @click="handleSwitchWordBook"
                    class="submit-btn"
                  >
                    切换词书
                  </el-button>
                </div>
              </el-card>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 修改头像对话框 -->
    <el-dialog v-model="showAvatarDialog" title="修改头像" width="520px" destroy-on-close>
      <div class="avatar-select-section">
        <h4>选择默认头像</h4>
        <div class="default-avatars">
          <div
            v-for="(avatar, index) in defaultAvatars"
            :key="index"
            :class="['avatar-option', { selected: selectedAvatar === avatar && !customFile }]"
            @click="selectDefaultAvatar(avatar)"
          >
            <el-avatar :size="56" :src="avatar">{{ index + 1 }}</el-avatar>
          </div>
        </div>
      </div>
      <el-divider />
      <div class="avatar-upload-section">
        <h4>或上传本地图片</h4>
        <el-upload
          class="avatar-uploader"
          :auto-upload="false"
          :show-file-list="false"
          :on-change="handleFileChange"
          accept="image/*"
        >
          <img v-if="customFileUrl" :src="customFileUrl" class="uploaded-avatar" />
          <div v-else class="upload-placeholder">
            <el-icon class="upload-icon"><i class="el-icon-plus" /></el-icon>
            <span>点击上传</span>
          </div>
        </el-upload>
        <p class="upload-tip">支持 JPG、PNG、GIF 格式，建议尺寸 100x100，最大 2MB</p>
      </div>
      <template #footer>
        <el-button @click="handleCancelAvatar">取消</el-button>
        <el-button type="primary" @click="handleUpdateAvatar" :disabled="!selectedAvatar && !customFile" :loading="updatingAvatar">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { profileApi } from '../../api'
import { useAuthStore } from '../../stores/auth'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import type { UploadFile } from 'element-plus'
import axios from 'axios'

const authStore = useAuthStore()
const loading = ref(false)
const activeTab = ref('profile')

const profile = ref<any>(null)

const profileFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()
const phoneFormRef = ref<FormInstance>()

const profileForm = reactive({ username: '' })
const profileRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9]{3,20}$/, message: '只允许字母和数字，3-20位', trigger: 'blur' }
  ]
}

const passwordForm = reactive({ oldPassword: '', newPassword: '' })
const passwordRules: FormRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }]
}

const phoneForm = reactive({ phone: '' })
const phoneRules: FormRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

const wordBookLoading = ref(false)
const currentBookId = ref<number | null>(null)
const currentBookName = ref('')
const selectedBookId = ref<number | null>(null)
const publishedBooks = ref<any[]>([])

const showAvatarDialog = ref(false)
const defaultAvatars = ref<string[]>([])

async function loadDefaultAvatars() {
  try {
    const res = await axios.get('/api/v1/avatar/defaults')
    if (res.data?.code === 0) {
      const list = res.data.data
      defaultAvatars.value = list.length > 0 && typeof list[0] === 'object' ? list.map((item: any) => item.dataUri) : list
    }
  } catch {
    defaultAvatars.value = []
  }
}
const selectedAvatar = ref('')
const customFile = ref<File | null>(null)
const customFileUrl = ref('')
const updatingAvatar = ref(false)

onMounted(() => {
  loadProfile()
  loadWordBook()
  loadDefaultAvatars()
})

async function loadProfile() {
  loading.value = true
  try {
    profile.value = await profileApi.getProfile() as any
    profileForm.username = profile.value.username || ''
    phoneForm.phone = profile.value.phone || ''
    selectedAvatar.value = profile.value.avatarUrl || ''
  } finally {
    loading.value = false
  }
}

async function handleUpdateProfile() {
  const valid = await profileFormRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await profileApi.updateProfile({
      username: profileForm.username
    })
    ElMessage.success('资料修改成功')
    authStore.adminInfo = { ...authStore.adminInfo, username: profileForm.username }
    localStorage.setItem('admin_info', JSON.stringify(authStore.adminInfo))
    loadProfile()
  } catch {}
}

function compressAndRead(file: File) {
  const reader = new FileReader()
  reader.onload = (e) => {
    const img = new Image()
    img.onload = () => {
      const maxSize = 200
      let w = img.width, h = img.height
      if (w > maxSize || h > maxSize) {
        const ratio = Math.min(maxSize / w, maxSize / h)
        w = Math.round(w * ratio)
        h = Math.round(h * ratio)
      }
      const canvas = document.createElement('canvas')
      canvas.width = w
      canvas.height = h
      canvas.getContext('2d')!.drawImage(img, 0, 0, w, h)
      customFileUrl.value = canvas.toDataURL('image/jpeg', 0.7)
    }
    img.src = e.target?.result as string
  }
  reader.readAsDataURL(file)
}

function selectDefaultAvatar(avatar: string) {
  selectedAvatar.value = avatar
  customFile.value = null
  customFileUrl.value = ''
}

function handleFileChange(file: UploadFile) {
  const rawFile = file.raw
  if (!rawFile) return

  if (!rawFile.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }

  if (rawFile.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 2MB')
    return
  }

  customFile.value = rawFile
  selectedAvatar.value = ''
  compressAndRead(rawFile)
}

async function handleUpdateAvatar() {
  let avatarUrl = ''

  if (customFile.value) {
    if (!customFileUrl.value) {
      ElMessage.warning('图片正在处理中，请稍候')
      return
    }
    avatarUrl = customFileUrl.value
  } else if (selectedAvatar.value) {
    avatarUrl = selectedAvatar.value
  } else {
    ElMessage.warning('请选择或上传头像')
    return
  }

  updatingAvatar.value = true
  try {
    await profileApi.updateAvatar({ avatarUrl })
    authStore.adminInfo = { ...authStore.adminInfo, avatarUrl }
    localStorage.setItem('admin_info', JSON.stringify(authStore.adminInfo))
    ElMessage.success('头像修改成功')
    handleCancelAvatar()
    loadProfile()
  } catch {
    ElMessage.error('头像修改失败，请检查后端服务')
  } finally {
    updatingAvatar.value = false
  }
}

function handleCancelAvatar() {
  showAvatarDialog.value = false
  customFile.value = null
  customFileUrl.value = ''
  selectedAvatar.value = profile.value?.avatarUrl || ''
}

async function handleUpdatePassword() {
  const valid = await passwordFormRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await profileApi.updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
  } catch {}
}

async function handleUpdatePhone() {
  const valid = await phoneFormRef.value?.validate().catch(() => false)
  if (!valid) return
  try {
    await profileApi.updatePhone(phoneForm.phone)
    ElMessage.success(profile.value?.phone ? '换绑成功' : '绑定成功')
    loadProfile()
  } catch {}
}

async function loadWordBook() {
  wordBookLoading.value = true
  try {
    const data = await profileApi.getWordBook() as any
    publishedBooks.value = data.books || []
    currentBookId.value = data.currentBookId || null
    selectedBookId.value = data.currentBookId || null
    const current = publishedBooks.value.find((b: any) => b.id === currentBookId.value)
    currentBookName.value = current ? current.name : ''
  } finally {
    wordBookLoading.value = false
  }
}

async function handleSwitchWordBook() {
  if (!selectedBookId.value) return
  try {
    await profileApi.updateWordBook(selectedBookId.value)
    ElMessage.success('词书切换成功')
    loadWordBook()
  } catch {}
}
</script>

<style lang="scss" scoped>
.profile-page {
  padding: 0;
  min-height: calc(100vh - 120px);
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.profile-container {
  display: flex;
  gap: 24px;
  max-width: 1100px;
  margin: 0 auto;
}

.profile-left {
  width: 300px;
  flex-shrink: 0;
}

.profile-right {
  flex: 1;
  min-width: 0;
}

.profile-card {
  border-radius: 16px;
  border: none;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
  }
}

.profile-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 16px;
}

.avatar-wrapper {
  position: relative;
  margin-bottom: 16px;
}

.profile-avatar {
  border: 4px solid #fff;
  box-shadow: 0 8px 24px rgba(79, 70, 229, 0.2);
  transition: transform 0.3s ease;

  &:hover {
    transform: scale(1.02);
  }
}

.avatar-edit-btn {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #4F46E5 0%, #7C3AED 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.4);

  &:hover {
    transform: scale(1.1);
    box-shadow: 0 6px 16px rgba(79, 70, 229, 0.5);
  }
}

.profile-title {
  text-align: center;

  h2 {
    margin: 0 0 12px 0;
    font-size: 22px;
    font-weight: 600;
    color: #1F2937;
  }
}

.profile-tags {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.profile-details {
  padding: 8px 0;
}

.detail-item {
  display: flex;
  align-items: flex-start;
  padding: 14px 0;
  border-bottom: 1px solid #f3f4f6;

  &:last-child {
    border-bottom: none;
  }
}

.detail-icon {
  width: 36px;
  height: 36px;
  background: #EEF2FF;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
  flex-shrink: 0;

  .el-icon {
    font-size: 16px;
    color: #4F46E5;
  }
}

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex: 1;
  min-width: 0;
}

.detail-label {
  font-size: 12px;
  color: #9CA3AF;
}

.detail-value {
  font-size: 14px;
  color: #374151;
  font-weight: 500;
}

.profile-tabs {
  background: transparent;
  border-radius: 16px;

  :deep(.el-tabs__header) {
    margin-bottom: 16px;
    padding: 0;
  }

  :deep(.el-tabs__nav-wrap::after) {
    display: none;
  }

  :deep(.el-tabs__item) {
    font-size: 15px;
    height: 48px;
    line-height: 48px;
    padding: 0 24px;
    color: #6B7280;

    &.is-active {
      color: #4F46E5;
      font-weight: 600;
    }
  }

  :deep(.el-tabs__content) {
    padding: 0;
  }
}

.tab-content {
  padding-top: 8px;
}

.form-card {
  border-radius: 12px;
  border: 1px solid #f3f4f6;

  :deep(.el-card__header) {
    padding: 16px 20px;
    border-bottom: 1px solid #f3f4f6;
  }

  :deep(.el-card__body) {
    padding: 24px 20px;
  }
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  font-size: 15px;
  color: #374151;
}

.header-icon {
  font-size: 18px;
  color: #4F46E5;
}

.submit-btn {
  width: 100%;
  height: 44px;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.2s ease;

  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(79, 70, 229, 0.3);
  }
}

.wordbook-content {
  padding: 8px 0;
}

.current-book {
  display: flex;
  align-items: center;
  padding: 16px;
  background: linear-gradient(135deg, #EEF2FF 0%, #E0E7FF 100%);
  border-radius: 12px;
  gap: 14px;
}

.book-icon {
  width: 44px;
  height: 44px;
  background: #fff;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(79, 70, 229, 0.1);

  .el-icon {
    font-size: 20px;
    color: #4F46E5;
  }
}

.book-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.book-label {
  font-size: 12px;
  color: #6B7280;
}

.book-name {
  font-size: 15px;
  color: #374151;
  font-weight: 600;
}

.avatar-select-section {
  h4 {
    margin: 0 0 12px 0;
    font-size: 14px;
    color: #374151;
    font-weight: 500;
  }
}

.default-avatars {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
}

.avatar-option {
  cursor: pointer;
  padding: 4px;
  border-radius: 10px;
  border: 2px solid transparent;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;

  &:hover {
    border-color: #A5B4FC;
    background: #EEF2FF;
  }

  &.selected {
    border-color: #4F46E5;
    background: #EEF2FF;
  }
}

.avatar-upload-section {
  margin-top: 16px;

  h4 {
    margin: 0 0 12px 0;
    font-size: 14px;
    color: #374151;
    font-weight: 500;
  }
}

.avatar-uploader {
  width: 120px;
  height: 120px;
  border: 2px dashed #D1D5DB;
  border-radius: 12px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.25s ease;
  display: flex;
  align-items: center;
  justify-content: center;

  &:hover {
    border-color: #4F46E5;
    background: #EEF2FF;
    transform: scale(1.02);
  }

  &:active {
    transform: scale(0.98);
  }
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #9CA3AF;
  padding: 12px;
  text-align: center;

  .upload-icon {
    font-size: 32px;
    margin-bottom: 8px;
    transition: transform 0.25s ease;
  }

  span {
    font-size: 13px;
    font-weight: 500;
    line-height: 1.4;
  }

  &:hover {
    .upload-icon {
      transform: scale(1.15);
    }
  }
}

.uploaded-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-tip {
  margin: 10px 0 0 0;
  font-size: 12px;
  color: #9CA3AF;
}

@media (max-width: 900px) {
  .profile-container {
    flex-direction: column;
  }

  .profile-left {
    width: 100%;
  }
}
</style>
