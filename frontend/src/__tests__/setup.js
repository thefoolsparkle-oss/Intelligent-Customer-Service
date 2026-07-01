import { vi } from 'vitest'

// Mock window.fetch for composable tests
global.fetch = vi.fn(() =>
  Promise.resolve({ ok: true })
)
