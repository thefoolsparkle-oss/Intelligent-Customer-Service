import { useTokenStore } from '@/stores/token'
import request from '@/utils/request'

export function useTracking() {
  const tokenStore = useTokenStore()

  function trackEvent(type, data = {}) {
    const payload = {
      event_type: type,
      event_data: typeof data === 'object' ? JSON.stringify(data) : String(data),
      source: 'frontend',
      event_time: new Date().toISOString()
    }

    // Console 日志输出
    console.groupCollapsed(`[Track] ${type}`)
    console.log('时间:', payload.event_time)
    console.log('数据:', data)
    console.groupEnd()

    if (!tokenStore.token) {
      console.warn('[Track] 未登录，跳过发送:', type)
      return
    }
    request.post('/home/event/track', payload).catch((err) => console.error('[Track] 发送失败:', type, err))
  }

  return { trackEvent }
}
