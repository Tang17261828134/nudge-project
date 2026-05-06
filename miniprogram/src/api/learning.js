import { get, post } from './request'

export function startLearning(wordBookId, sessionType = 'NEW', silent = false) {
  return post('/learning/sessions/start', { wordBookId, sessionType }, silent)
}

export function submitAnswer(sessionId, data, silent = false) {
  return post(`/learning/sessions/${sessionId}/answer`, data, silent)
}

export function completeSession(sessionId, silent = false) {
  return post(`/learning/sessions/${sessionId}/complete`, {}, silent)
}
