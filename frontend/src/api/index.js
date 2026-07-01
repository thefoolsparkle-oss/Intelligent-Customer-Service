import request from '../utils/request'

export function login(data) {
  return request({
    url: '/home/login',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/home/register',
    method: 'post',
    data
  })
}

export function getUser() {
  return request({
    url: '/home/user',
    method: 'get'
  })
}

export function getCategoryList() {
  return request({
    url: '/home/category',
    method: 'get'
  })
}

export function getGoodsList(params) {
  return request({
    url: '/home/goods',
    method: 'get',
    params
  })
}

export function getGoodsDetail(id) {
  return request({
    url: '/home/goods/' + id,
    method: 'get'
  })
}

export function getGoodsAlbum(params) {
  return request({
    url: '/home/goods/album',
    method: 'get',
    params
  })
}

export function createOrder(data) {
  return request({
    url: '/home/order/create',
    method: 'post',
    data
  })
}

export function getOrderList() {
  return request({
    url: '/home/order/list',
    method: 'get'
  })
}


export function payOrder(data) {
  return request({
    url: '/home/order/pay',
    method: 'post',
    data
  })
}

export function saveColdstartPreferences(data) {
  return request({ url: '/home/coldstart/preferences', method: 'post', data })
}

export function getColdstartRecommend(params) {
  return request({ url: '/home/coldstart/recommend', method: 'get', params })
}

export function getHomeRecommendHot(params) {
  return request({ url: '/home/recommend/hot', method: 'get', params })
}

export function getHomeRecommendNew(params) {
  return request({ url: '/home/recommend/new', method: 'get', params })
}

export function getHomeRecommendProduct(params) {
  return request({ url: '/home/recommend/product', method: 'get', params })
}

export function getSessions() {
  return request({
    url: '/home/chat/sessions',
    method: 'get'
  })
}

export function getMessages(sessionId) {
  return request({
    url: '/home/chat/messages',
    method: 'get',
    params: { sessionId }
  })
}

export function deleteSession(id) {
  return request({
    url: '/home/chat/session/' + id,
    method: 'delete'
  })
}

export function transcribeVoice(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/home/chat/voice',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function generateImage(prompt) {
  return request({
    url: '/home/chat/image-gen',
    method: 'post',
    data: { prompt }
  })
}
