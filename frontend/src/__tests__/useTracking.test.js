import { describe, it, expect, vi, beforeEach } from 'vitest'

vi.mock('@/utils/request', () => ({
  default: {
    post: vi.fn(() => Promise.resolve({ ok: true }))
  }
}))

vi.mock('@/stores/token', () => ({
  useTokenStore: vi.fn()
}))

describe('useTracking', () => {
  beforeEach(() => {
    vi.resetAllMocks()
    // Spy on all console methods used by useTracking
    vi.spyOn(console, 'log').mockImplementation(() => {})
    vi.spyOn(console, 'warn').mockImplementation(() => {})
    vi.spyOn(console, 'error').mockImplementation(() => {})
    vi.spyOn(console, 'groupCollapsed').mockImplementation(() => {})
    vi.spyOn(console, 'groupEnd').mockImplementation(() => {})
  })

  it('should log warning and skip request when no token', async () => {
    const { useTokenStore } = await import('@/stores/token')
    useTokenStore.mockReturnValue({ token: null })

    const { useTracking } = await import('@/composables/useTracking')
    useTracking().trackEvent('page_view')

    const request = (await import('@/utils/request')).default
    expect(request.post).not.toHaveBeenCalled()
    expect(console.warn).toHaveBeenCalledWith('[Track] 未登录，跳过发送:', 'page_view')
  })

  it('should POST with correct event data when token exists', async () => {
    const { useTokenStore } = await import('@/stores/token')
    useTokenStore.mockReturnValue({ token: 'test-token' })
    const request = (await import('@/utils/request')).default

    const { useTracking } = await import('@/composables/useTracking')
    useTracking().trackEvent('add_cart', { goodsId: 1, price: 10 })

    expect(request.post).toHaveBeenCalledTimes(1)
    const [url, body] = request.post.mock.calls[0]
    expect(url).toBe('/home/event/track')
    expect(body.event_type).toBe('add_cart')
    expect(body.event_data).toBe(JSON.stringify({ goodsId: 1, price: 10 }))
    expect(body.source).toBe('frontend')
  })

  it('should log console.groupCollapsed output on every event', async () => {
    const { useTokenStore } = await import('@/stores/token')
    useTokenStore.mockReturnValue({ token: 'test-token' })

    const { useTracking } = await import('@/composables/useTracking')
    useTracking().trackEvent('add_cart')

    expect(console.groupCollapsed).toHaveBeenCalledWith('[Track] add_cart')
    expect(console.groupEnd).toHaveBeenCalled()
    expect(console.log).toHaveBeenCalled()
  })

  it('should log error on request failure', async () => {
    const { useTokenStore } = await import('@/stores/token')
    useTokenStore.mockReturnValue({ token: 'test-token' })
    const request = (await import('@/utils/request')).default
    request.post.mockRejectedValue(new Error('Network error'))

    const { useTracking } = await import('@/composables/useTracking')
    expect(() => useTracking().trackEvent('page_view')).not.toThrow()
    // allow async catch to settle
    await new Promise(resolve => process.nextTick(resolve))
    expect(console.error).toHaveBeenCalledWith('[Track] 发送失败:', 'page_view', expect.any(Error))
  })
})
