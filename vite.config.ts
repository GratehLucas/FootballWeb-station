import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  server: {
    proxy: {
      '/api': {
        target: process.env.VITE_API_TARGET || 'http://192.168.120.130:8080',
        changeOrigin: true,
        // rewrite: (path) => path.replace(/^\/api/, '/api') // 保持 /api 路径不变
      },
      '/uploads': {
        target: process.env.VITE_API_TARGET || 'http://192.168.120.130:8080',
        changeOrigin: true,
      }
    }
  }
})
