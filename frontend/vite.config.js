import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath } from 'node:url'

const root = fileURLToPath(new URL('../', import.meta.url))
export default defineConfig(({ mode }) => {
  const env = { ...loadEnv(mode, root, ''), ...process.env }
  const proxy = (port, prefix) => ({
    target: 'http://127.0.0.1:' + port,
    changeOrigin: true,
    rewrite: path => path.slice(prefix.length),
  })
  return {
    plugins: [vue()],
    server: {
      host: '127.0.0.1',
      port: Number(env.HELPDESK_UI_PORT || 5174),
      strictPort: true,
      proxy: {
        '/api/': proxy(env.TICKET_SERVICE_PORT || 18081, '/api'),
        '/auth-api/': proxy(env.AUTH_SERVICE_PORT || 8083, '/auth-api'),
        '/notification-api/notifications': proxy(env.NOTIFICATION_SERVICE_PORT || 8082, '/notification-api'),
      },
    },
  }
})
