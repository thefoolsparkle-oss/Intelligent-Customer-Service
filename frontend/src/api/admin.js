import request from '../utils/request'

// Auth
export function login(username, password) {
  return request.post('/admin/login', { username, password })
}

// Admin profile
export function getAdmin() {
  return request.get('/admin/profile')
}

export function changePassword(password) {
  return request.put('/admin/profile/password', { password })
}

export function changeAvatar(avatar) {
  return request.put('/admin/profile/avatar', { avatar })
}

// Category
export function getCategoryList() {
  return request.get('/admin/category')
}

export function getCategory(id) {
  return request.get('/admin/category/' + id)
}

export function addCategory(data) {
  return request.post('/admin/category', data)
}

export function saveCategory(id, data) {
  return request.put('/admin/category/' + id, data)
}

export function deleteCategory(id) {
  return request.delete('/admin/category/' + id)
}

// Goods
export function getGoodsList(page = 1, pagesize = 10) {
  return request.get('/admin/goods', { params: { page, pagesize } })
}

export function getGoods(id) {
  return request.get('/admin/goods/' + id)
}

export function addGoods(data) {
  return request.post('/admin/goods', data)
}

export function saveGoods(id, data) {
  return request.put('/admin/goods/' + id, data)
}

export function deleteGoods(id) {
  return request.delete('/admin/goods/' + id)
}

// Upload
export function uploadPicture(type, file) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('type', type)
  return request.post('/admin/upload/picture', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// Event tracking
export const getEventList = (params) => request.get('/admin/event/list', { params })
export const getEventStats = (params) => request.get('/admin/event/stats', { params })

// User profile / tags / RFM
export function refreshProfiles() {
  return request.post('/admin/profile/refresh')
}

export function getUserTags(params) {
  return request.get('/admin/profile/tags', { params })
}

export function getRfmResults() {
  return request.get('/admin/profile/rfm')
}

// Dashboard
export function getSalesTrend(days = 30) {
  return request.get('/admin/dashboard/sales-trend', { params: { days } })
}

export function getCategoryDist() {
  return request.get('/admin/dashboard/category-dist')
}

export function getUserSegments() {
  return request.get('/admin/dashboard/user-segments')
}

export function getEventHeatmap() {
  return request.get('/admin/dashboard/event-heatmap')
}

export function getTopGoods(limit = 10) {
  return request.get('/admin/dashboard/top-goods', { params: { limit } })
}

export function getPvUvTrend(days = 7) {
  return request.get('/admin/dashboard/pv-uv-trend', { params: { days } })
}

export function getDauTrend(days = 7) {
  return request.get('/admin/dashboard/dau-trend', { params: { days } })
}

export function getGmvTotal() {
  return request.get('/admin/dashboard/gmv-total')
}

// Recommend
export function generateRecommend(userId) {
  return request.get('/admin/recommend/generate', { params: { userId } })
}

export function getRecommendStrategies(userId) {
  return request.get('/admin/recommend/strategies', { params: { userId } })
}

// Chat management
export function getChatSessions(params) {
  return request.get('/admin/chat/sessions', { params })
}

export function getChatMessages(params) {
  return request.get('/admin/chat/messages', { params })
}

export function getChatStats() {
  return request.get('/admin/chat/stats')
}

// Knowledge management
export function getKnowledgeList(params) {
  return request.get('/admin/knowledge/list', { params })
}

export function getKnowledge(id) {
  return request.get('/admin/knowledge/' + id)
}

export function addKnowledge(data) {
  return request.post('/admin/knowledge', data)
}

export function saveKnowledge(id, data) {
  return request.put('/admin/knowledge/' + id, data)
}

export function deleteKnowledge(id) {
  return request.delete('/admin/knowledge/' + id)
}

export function rebuildEmbeddings() {
  return request.post('/admin/knowledge/rebuild-embeddings')
}

// AI config
export function getAiConfig() {
  return request.get('/admin/ai/config')
}

export function saveAiConfig(data) {
  return request.put('/admin/ai/config', data)
}

export function testAiConnection() {
  return request.post('/admin/ai/test')
}
