import request from './request'

export const authApi = {
  login: (username: string, password: string) =>
    request.post('/auth/login', { username, password }),
  refreshToken: (refreshToken: string) =>
    request.post('/auth/token/refresh', { refreshToken })
}

export const appUserApi = {
  list: (params?: any) => request.get('/app-users', { params }),
  detail: (id: number) => request.get(`/app-users/${id}/detail`),
  calendar: (id: number, year: number, month: number) =>
    request.get(`/app-users/${id}/calendar`, { params: { year, month } }),
  create: (data: any) => request.post('/app-users', data),
  delete: (id: number) => request.delete(`/app-users/${id}`),
  updateType: (id: number, type: number) => request.put(`/app-users/${id}/type`, { type }),
  updateAvatar: (id: number, avatarUrl: string) => request.put(`/app-users/${id}/avatar`, { avatarUrl }),
}

export const profileApi = {
  getProfile: () => request.get('/profile'),
  updateProfile: (data: { username: string }) =>
    request.put('/profile', data),
  updateAvatar: (data: { avatarUrl: string }) =>
    request.put('/profile/avatar', data),
  updatePassword: (data: { oldPassword: string; newPassword: string }) =>
    request.put('/profile/password', data),
  updatePhone: (phone: string) => request.put('/profile/phone', { phone }),
  getWordBook: () => request.get('/profile/word-book'),
  updateWordBook: (wordBookId: number) => request.put('/profile/word-book', { wordBookId }),
}

export const dashboardApi = {
  stats: () => request.get('/dashboard/stats'),
}

export const wordApi = {
  list: (params?: any) => request.get('/words', { params }),
  detail: (id: number) => request.get(`/words/${id}`),
  create: (data: any) => request.post('/words', data),
  update: (id: number, data: any) => request.put(`/words/${id}`, data),
  delete: (id: number) => request.delete(`/words/${id}`)
}

export const wordBookApi = {
  list: () => request.get('/word-books'),
  detail: (id: number) => request.get(`/word-books/${id}`),
  create: (data: any) => request.post('/word-books', data),
  update: (id: number, data: any) => request.put(`/word-books/${id}`, data),
  delete: (id: number) => request.delete(`/word-books/${id}`),
  getWords: (id: number, params?: any) =>
    request.get(`/word-books/${id}/words`, { params }),
  addWords: (id: number, wordIds: number[]) => request.post(`/word-books/${id}/words`, { wordIds }),
  removeWord: (bookId: number, wordId: number) => request.delete(`/word-books/${bookId}/words/${wordId}`),
  clearAllWords: (id: number) => request.delete(`/word-books/${id}/words`)
}

export const feedbackApi = {
  list: (params?: any) => request.get('/feedback', { params }),
  updateStatus: (id: number, status: number) => request.put(`/feedback/${id}/status`, { status })
}
