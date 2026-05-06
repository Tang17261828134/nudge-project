import { get, put } from './request'

export function getUserProfile() {
  return get('/user/profile')
}

export function getProfile() {
  return get('/user/profile')
}

export function updateProfile(data) {
  return put('/user/profile', data)
}

export function updateUsername(username) {
  return put('/user/profile/username', { username })
}

export function updatePassword(oldPassword, newPassword) {
  return put('/user/profile/password', { oldPassword, newPassword })
}

export function updateAvatar(avatarUrl) {
  return put('/user/profile/avatar', { avatarUrl })
}

export function updatePhone(phone) {
  return put('/user/profile/phone', { phone })
}
