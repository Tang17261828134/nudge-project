<template>
  <view class="profile-container">
    <view class="section">
      <view class="section-title">头像</view>
      <view class="avatar-row" @click="showAvatarPicker = true">
        <image v-if="avatarUrl" class="avatar-img" :src="avatarUrl" mode="aspectFill" />
        <view v-else class="avatar-placeholder">{{ username?.[0] || '?' }}</view>
        <text class="avatar-hint">点击更换</text>
      </view>
    </view>

    <view class="section">
      <view class="section-title">用户名</view>
      <view class="edit-row" @click="editUsername">
        <text class="edit-value">{{ username }}</text>
        <text class="edit-arrow">›</text>
      </view>
    </view>

    <view class="section">
      <view class="section-title">手机号</view>
      <view class="edit-row" @click="editPhone">
        <text class="edit-value">{{ phone || '未绑定' }}</text>
        <text class="edit-arrow">›</text>
      </view>
    </view>

    <view class="section">
      <view class="section-title">修改密码</view>
      <view class="form-inner">
        <input v-model="oldPassword" type="password" placeholder="原密码" class="form-input" />
        <input v-model="newPassword" type="password" placeholder="新密码（6-20位）" class="form-input" />
        <input v-model="confirmPassword" type="password" placeholder="确认新密码" class="form-input" />
        <view class="form-btn" @click="submitPassword">修改密码</view>
      </view>
    </view>

    <view class="overlay" v-if="showAvatarPicker" @click="showAvatarPicker = false">
      <view class="avatar-picker" @click.stop>
        <view class="picker-title">选择头像</view>
        <view class="avatar-grid">
          <view
            v-for="av in defaultAvatars"
            :key="av"
            class="av-item"
            :class="{ selected: tempAvatar === av }"
            @click="selectPreset(av)"
          >
            <image :src="av" mode="aspectFill" />
          </view>
          <view
            class="av-item upload-item"
            :class="{ selected: isCustomSelected }"
            @click="chooseLocalImage"
          >
            <view class="upload-icon">+</view>
            <text class="upload-label">本地</text>
          </view>
          <view v-if="customAvatarUrl" class="av-item custom-preview" :class="{ selected: isCustomSelected }" @click="selectCustom">
            <image :src="customAvatarUrl" mode="aspectFill" />
          </view>
        </view>
        <view class="picker-btns">
          <view class="picker-btn cancel" @click="showAvatarPicker = false">取消</view>
          <view class="picker-btn confirm" @click="confirmAvatar">确认</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getProfile, updateUsername, updatePassword, updateAvatar, updatePhone } from '@/api/user'

const userStore = useUserStore()
const username = ref('')
const phone = ref('')
const avatarUrl = ref('')
const oldPassword = ref('')
const newPassword = ref('')
const confirmPassword = ref('')
const showAvatarPicker = ref(false)
const tempAvatar = ref('')
const customAvatarUrl = ref('')
const isCustomSelected = ref(false)
const API_BASE = uni.getStorageSync('apiBaseUrl') || 'http://localhost:8080/api/v1'
const defaultAvatars = ref([])

async function loadDefaultAvatars() {
  try {
    const res = await new Promise((resolve, reject) => {
      uni.request({
        url: `${API_BASE.replace(/\/$/, '')}/avatar/defaults`,
        method: 'GET',
        header: {
          'Content-Type': 'application/json',
          ...(uni.getStorageSync('token') ? { 'Authorization': `Bearer ${uni.getStorageSync('token')}` } : {})
        },
        success: (r) => {
          if (r.statusCode === 200 && r.data.code === 0) {
            resolve(r.data.data)
          } else {
            reject(r.data)
          }
        },
        fail: reject
      })
    })
    // res 是 [{id, dataUri, ...}] 对象数组，提取 dataUri
    if (res.length > 0 && typeof res[0] === 'object') {
      defaultAvatars.value = res.map(item => item.dataUri)
    } else {
      defaultAvatars.value = res
    }
  } catch (err) {
    console.error('加载默认头像失败:', err)
    uni.showToast({ title: '加载头像失败', icon: 'none' })
    defaultAvatars.value = []
  }
}

onMounted(async () => {
  loadDefaultAvatars()
  try {
    const profile = await getProfile()
    username.value = profile.username || ''
    phone.value = profile.phone || ''
    avatarUrl.value = profile.avatarUrl || ''
  } catch {}
})

function selectPreset(av) {
  tempAvatar.value = av
  customAvatarUrl.value = ''
  isCustomSelected.value = false
}

function selectCustom() {
  tempAvatar.value = customAvatarUrl.value
  isCustomSelected.value = true
}

function chooseLocalImage() {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const tempFilePath = res.tempFilePaths[0]
      uni.compressImage({
        src: tempFilePath,
        quality: 60,
        success: (compressRes) => {
          const filePath = compressRes.tempFilePath
          uni.getFileSystemManager().readFile({
            filePath: filePath,
            encoding: 'base64',
            success: (readRes) => {
              const base64 = `data:image/jpeg;base64,${readRes.data}`
              customAvatarUrl.value = base64
              tempAvatar.value = base64
              isCustomSelected.value = true
            },
            fail: () => {
              uni.showToast({ title: '读取图片失败', icon: 'none' })
            }
          })
        },
        fail: () => {
          uni.showToast({ title: '压缩图片失败', icon: 'none' })
        }
      })
    }
  })
}

async function confirmAvatar() {
  if (!tempAvatar.value) return
  try {
    await updateAvatar(tempAvatar.value)
    avatarUrl.value = tempAvatar.value
    userStore.setAvatar(tempAvatar.value)
    showAvatarPicker.value = false
    customAvatarUrl.value = ''
    isCustomSelected.value = false
    uni.showToast({ title: '头像已更新', icon: 'success' })
  } catch {
    uni.showToast({ title: '更新失败', icon: 'none' })
  }
}

async function editUsername() {
  const { value } = await showPrompt('修改用户名', '3-20位，只允许字母和数字', username.value)
  if (!value) return
  if (!/^[a-zA-Z0-9]{3,20}$/.test(value)) { uni.showToast({ title: '格式不正确', icon: 'none' }); return }
  try {
    await updateUsername(value)
    username.value = value
    userStore.setUsername(value)
    uni.showToast({ title: '用户名已更新', icon: 'success' })
  } catch { uni.showToast({ title: '更新失败', icon: 'none' }) }
}

async function editPhone() {
  const { value } = await showPrompt('绑定手机号', '请输入11位手机号', phone.value || '')
  if (!value) return
  if (!/^1[3-9]\d{9}$/.test(value)) { uni.showToast({ title: '手机号格式不正确', icon: 'none' }); return }
  try {
    await updatePhone(value)
    phone.value = value
    uni.showToast({ title: '手机号已更新', icon: 'success' })
  } catch { uni.showToast({ title: '更新失败', icon: 'none' }) }
}

function showPrompt(title, placeholder, defaultValue = '') {
  return new Promise((resolve) => {
    uni.showModal({
      title, editable: true, placeholderText: placeholder, content: defaultValue,
      success: (res) => res.confirm ? resolve({ value: res.content }) : resolve({ value: null }),
      fail: () => resolve({ value: null })
    })
  })
}

async function submitPassword() {
  if (!oldPassword.value) { uni.showToast({ title: '请输入原密码', icon: 'none' }); return }
  if (!newPassword.value || newPassword.value.length < 6) { uni.showToast({ title: '新密码至少6位', icon: 'none' }); return }
  if (newPassword.value !== confirmPassword.value) { uni.showToast({ title: '两次密码不一致', icon: 'none' }); return }
  try {
    await updatePassword(oldPassword.value, newPassword.value)
    uni.showToast({ title: '密码已修改', icon: 'success' })
    oldPassword.value = ''; newPassword.value = ''; confirmPassword.value = ''
  } catch { uni.showToast({ title: '密码修改失败', icon: 'none' }) }
}
</script>

<style lang="scss" scoped>
.profile-container { min-height: 100vh; background: #f5f7fa; padding: 32rpx; }
.section { background: #fff; border-radius: 20rpx; margin-bottom: 24rpx; overflow: hidden; }
.section-title { padding: 24rpx 32rpx; font-size: 28rpx; color: #999; background: #fafafa; }
.avatar-row { display: flex; align-items: center; gap: 24rpx; padding: 32rpx; }
.avatar-img { width: 100rpx; height: 100rpx; border-radius: 50%; background: #f0f0f0; }
.avatar-hint { font-size: 26rpx; color: #667eea; }
.edit-row { display: flex; align-items: center; justify-content: space-between; padding: 32rpx; }
.edit-value { font-size: 30rpx; color: #333; }
.edit-arrow { font-size: 36rpx; color: #ccc; }
.form-inner { padding: 24rpx 32rpx 32rpx; }
.form-input { height: 88rpx; font-size: 28rpx; padding: 0 20rpx; background: #f5f7fa; border-radius: 12rpx; margin-bottom: 20rpx; }
.form-btn { height: 80rpx; line-height: 80rpx; text-align: center; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; font-size: 28rpx; border-radius: 40rpx; margin-top: 12rpx; }
.avatar-placeholder { width: 100rpx; height: 100rpx; border-radius: 50%; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; font-size: 40rpx; font-weight: 600; display: flex; align-items: center; justify-content: center; }
.overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.5); z-index: 999; display: flex; align-items: flex-end; }
.avatar-picker { width: 100%; background: #fff; border-radius: 32rpx 32rpx 0 0; padding: 40rpx 32rpx 60rpx; }
.picker-title { font-size: 32rpx; font-weight: 600; color: #333; text-align: center; margin-bottom: 32rpx; }
.avatar-grid { display: flex; flex-wrap: wrap; gap: 20rpx; justify-content: center; }
.av-item { width: 120rpx; height: 120rpx; border-radius: 50%; overflow: hidden; border: 4rpx solid transparent; }
.av-item image { width: 100%; height: 100%; }
.av-item.selected { border-color: #667eea; }
.upload-item { background: #f5f7fa; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.upload-icon { font-size: 48rpx; font-weight: 300; color: #667eea; line-height: 1; }
.upload-label { font-size: 20rpx; color: #667eea; margin-top: 4rpx; }
.custom-preview { border: 4rpx dashed #ddd; }
.picker-btns { display: flex; gap: 20rpx; margin-top: 40rpx; }
.picker-btn { flex: 1; height: 80rpx; line-height: 80rpx; text-align: center; border-radius: 40rpx; font-size: 28rpx; }
.picker-btn.cancel { background: #f5f5f5; color: #666; }
.picker-btn.confirm { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
</style>
