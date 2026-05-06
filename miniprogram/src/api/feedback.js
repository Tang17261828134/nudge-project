import { get, post } from './request'

export function submitFeedback(data) {
  return post('/feedback', data)
}

export function getMyFeedback() {
  return get('/feedback/mine')
}
