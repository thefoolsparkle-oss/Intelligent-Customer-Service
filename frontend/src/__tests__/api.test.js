import { describe, it, expect, vi } from 'vitest'

vi.mock('@/utils/request', () => ({
  default: {
    get: vi.fn(() => Promise.resolve({ data: {} })),
    post: vi.fn(() => Promise.resolve({ data: {} }))
  }
}))

vi.mock('@/stores/token', () => ({
  useTokenStore: vi.fn(() => ({ token: 'test' }))
}))

describe('Event API', () => {
  it('should export trackEvent, getEventList, getEventStats', async () => {
    const api = await import('@/api/admin')
    expect(api.trackEvent).toBeDefined()
    expect(api.getEventList).toBeDefined()
    expect(api.getEventStats).toBeDefined()
  })
})

describe('Profile API', () => {
  it('should export profile-related functions', async () => {
    const api = await import('@/api/admin')
    expect(api.refreshProfiles).toBeDefined()
    expect(api.getUserTags).toBeDefined()
    expect(api.getRfmResults).toBeDefined()
  })
})

describe('Dashboard API', () => {
  it('should export dashboard API functions', async () => {
    const api = await import('@/api/admin')
    expect(api.getSalesTrend).toBeDefined()
    expect(api.getCategoryDist).toBeDefined()
    expect(api.getUserSegments).toBeDefined()
    expect(api.getEventHeatmap).toBeDefined()
  })
})

describe('Recommend API', () => {
  it('should export recommend API functions', async () => {
    const api = await import('@/api/admin')
    expect(api.generateRecommend).toBeDefined()
    expect(api.getRecommendStrategies).toBeDefined()
  })
})
