import { get } from './request'

export function getWordBooks() {
  return get('/word-books')
}

export function getWordBookDetail(id) {
  return get(`/word-books/${id}`)
}

export function getWordBookWords(id) {
  return get(`/word-books/${id}/words`)
}

export function getWordBookProgress(id) {
  return get(`/word-books/${id}/progress`)
}
