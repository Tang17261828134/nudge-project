import { get, post } from './request'

export function checkIn() {
  return post('/stats/check-in')
}

export function getDashboard() {
  return get('/stats/dashboard')
}

export function getCalendar(year, month) {
  return get('/stats/calendar', { year, month })
}

export function getBadges() {
  return get('/stats/badges')
}

export function getRetention() {
  return get('/stats/retention')
}

export function getMastery() {
  return get('/stats/mastery')
}
