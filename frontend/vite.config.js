import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Proxy hacia el backend Spring Boot (misma sesión HTTP, sin CORS)
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/export': 'http://localhost:8080',
    },
  },
  build: {
    outDir: 'dist',
  },
})
