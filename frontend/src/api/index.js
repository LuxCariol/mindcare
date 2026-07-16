import request from './request'

export const authApi = {
  login: data => request.post('/auth/login', data),
  register: data => request.post('/auth/register', data)
}

export const userApi = {
  getProfile: () => request.get('/user/profile'),
  updateProfile: data => request.put('/user/profile', data),
  changePassword: data => request.put('/user/password', data)
}

export const chatApi = {
  getSessions: () => request.get('/chat/sessions'),
  createSession: data => request.post('/chat/sessions', data),
  getMessages: sessionId => request.get(`/chat/sessions/${sessionId}/messages`),
  getStreamUrl: (sessionId, message) => `/chat/sessions/${sessionId}/stream?message=${encodeURIComponent(message)}`,
  getEmotionAnalysis: () => request.get('/chat/emotion/analysis')
}

export const diaryApi = {
  getList: () => request.get('/diary/list'),
  create: data => request.post('/diary/create', data),
  update: (id, data) => request.put(`/diary/${id}`, data),
  delete: id => request.delete(`/diary/${id}`),
  getStats: () => request.get('/diary/stats'),
  getByRange: (start, end) => request.get(`/diary/range?start=${start}&end=${end}`)
}

export const assessmentApi = {
  getList: () => request.get('/assessment/list'),
  submit: data => request.post('/assessment/submit', data),
  getRecords: () => request.get('/assessment/records'),
  getRecordDetail: id => request.get(`/assessment/records/${id}`)
}

export const articleApi = {
  getList: (page = 1, size = 10, category) => request.get(`/article/list?page=${page}&size=${size}${category ? `&category=${category}` : ''}`),
  getDetail: id => request.get(`/article/${id}`)
}

export const counselorApi = {
  getList: () => request.get('/counselor/list'),
  createAppointment: data => request.post('/counselor/appointment', data),
  getAppointments: () => request.get('/counselor/appointments'),
  cancelAppointment: id => request.put(`/counselor/appointment/${id}/cancel`)
}

export const publicApi = {
  health: () => request.get('/public/health')
}

export const notificationApi = {
  getList: () => request.get('/notification/list'),
  getUnreadCount: () => request.get('/notification/unread-count'),
  markAllRead: () => request.put('/notification/mark-all-read')
}

export const relaxationApi = {
  getList: () => request.get('/relaxation/list'),
  getDetail: id => request.get(`/relaxation/${id}`),
  startExercise: data => request.post('/relaxation/start', data),
  completeExercise: data => request.put('/relaxation/complete', data),
  getRecords: () => request.get('/relaxation/records')
}

export const settingsApi = {
  get: () => request.get('/settings'),
  agreePrivacy: () => request.post('/settings/agree-privacy'),
  toggleNotification: data => request.put('/settings/notification', data)
}

export const adminApi = {
  getStats: () => request.get('/admin/stats'),
  getCrisisAlerts: (status) => request.get(`/admin/crisis-alerts${status ? `?status=${status}` : ''}`),
  handleCrisis: (id, data) => request.put(`/admin/crisis-alerts/${id}/handle`, data),
  getPendingCount: () => request.get('/admin/crisis-alerts/pending-count'),
  getUsers: () => request.get('/admin/users'),
  toggleUserStatus: (id, data) => request.put(`/admin/users/${id}/status`, data),
  getCounselors: (status) => request.get(`/admin/counselors${status ? `?status=${status}` : ''}`),
  reviewCounselor: (id, data) => request.put(`/admin/counselors/${id}/review`, data),
  getArticles: (status) => request.get(`/admin/articles${status ? `?status=${status}` : ''}`),
  createArticle: data => request.post('/admin/articles', data),
  updateArticle: (id, data) => request.put(`/admin/articles/${id}`, data),
  deleteArticle: id => request.delete(`/admin/articles/${id}`),
  broadcastNotification: data => request.post('/admin/notifications/broadcast', data)
}
