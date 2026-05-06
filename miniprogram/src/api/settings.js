import { get, put } from './request'

export function getSettings() {
  return get('/settings')
}

export function updateSettings(data) {
  return put('/settings', data)
}
