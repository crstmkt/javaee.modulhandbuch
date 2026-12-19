import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// Entwicklung: Aufrufe an /api (und die API-Doku) gehen an das Spring-Boot-Backend, kein CORS nötig.
const backend = 'http://localhost:8080'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': backend,
      '/v3/api-docs': backend,
    },
  },
})
