import { get } from './request'

export function getReviewDue(wordBookId, limit = 50) {
  return get('/review/due', { wordBookId, limit })
}

export function getReviewCount(wordBookId) {
  return get('/review/due/count', { wordBookId })
}
