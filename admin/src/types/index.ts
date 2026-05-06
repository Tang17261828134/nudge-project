export interface AdminInfo {
  id: number
  username: string
  avatarUrl: string
}

export interface LoginResponse {
  accessToken: string
  refreshToken: string
  userId: number
  username: string
  avatarUrl: string
  userType: number
}

export interface AppUser {
  id: number
  username: string
  phone: string | null
  type: number
  lastLoginAt: string | null
  createdAt: string
}

export interface Word {
  id: number
  spelling: string
  phoneticUk: string
  phoneticUs: string
  meanings: string
  stage: number
  easinessFactor: number | null
  nextReviewAt: string | null
}

export interface WordBook {
  id: number
  name: string
  totalWords: number
  description: string
  status: number
}

export interface PageResult<T> {
  list: T[]
  total: number
}

export interface DashboardStats {
  userCount: number
  wordCount: number
  wordBookCount: number
  pendingFeedbackCount: number
}

export interface ApiResponse<T = unknown> {
  code: number
  message: string
  data: T
}

export const USER_TYPE = { NORMAL: 0, ADMIN: 1, SUPER_ADMIN: 2 } as const
export const WORD_STAGE = { NEW: 0, LEARNING: 1, REVIEWING: 2, MASTERED: 3 } as const
export const BOOK_STATUS = { HIDDEN: 0, PUBLISHED: 1 } as const

export interface ListQuery {
  page?: number
  pageSize?: number
  keyword?: string
  sortField?: string
  sortOrder?: string
}
