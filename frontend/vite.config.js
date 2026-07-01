import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    proxy: {
      '/static': {
        target: 'http://127.0.0.1:8080',
        changeOrigin: true
      }
    }
  },
  optimizeDeps: {
    include: [
      'vue', 'vue-router', 'pinia', 'pinia-plugin-persist', 'axios',
      'dayjs', 'dayjs/plugin/customParseFormat',
      'element-plus', 'element-plus/dist/locale/zh-cn.mjs',
      '@element-plus/icons-vue',
      'vant'
    ]
  },
  css: {
    preprocessorOptions: {
      scss: {
        silenceDeprecations: ['legacy-js-api']
      }
    }
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (id.includes('node_modules/element-plus') || id.includes('node_modules/@element-plus')) {
            return 'vendor-element-plus'
          }
          if (id.includes('node_modules/vant')) {
            return 'vendor-vant'
          }
          if (id.includes('node_modules/vue') || id.includes('node_modules/@vue') ||
              id.includes('node_modules/vue-router') || id.includes('node_modules/pinia') ||
              id.includes('node_modules/axios') || id.includes('node_modules/dompurify') ||
              id.includes('node_modules/@better-scroll')) {
            return 'vendor-core'
          }
        }
      }
    }
  },
})
