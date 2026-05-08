import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Remove crossorigin from local assets (causes blank page when served from same origin)
const removeLocalCrossorigin = () => ({
  name: 'remove-local-crossorigin',
  transformIndexHtml(html: string) {
    return html
      .replace(/<script([^>]*?) crossorigin([^>]*?)>/g, '<script$1$2>')
      .replace(/<link rel="stylesheet" crossorigin /g, '<link rel="stylesheet" ')
  },
})

export default defineConfig({
  plugins: [react(), removeLocalCrossorigin()],
  define: {
    global: 'globalThis',
  },
  server: {
    host: '0.0.0.0',
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
  preview: {
    host: '0.0.0.0',
    port: 3000,
  },
})
