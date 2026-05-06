import { post } from './request'

export function login(username, password) {
  return post('/auth/login', { username, password })
}

export function register(username, password) {
  return post('/auth/register', { username, password })
}

export function sendSms(phone) {
  return post('/auth/sms/send', { phone })
}

export function smsLogin(phone, code) {
  return post('/auth/sms/login', { phone, code })
}

export function refreshToken(refreshToken) {
  return post('/auth/token/refresh', { refreshToken })
}
