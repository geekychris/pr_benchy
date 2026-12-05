import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        // Backend requires HTTP Basic auth; set API_USERNAME/API_PASSWORD when running `npm run dev`.
        auth: process.env.API_PASSWORD
          ? `${process.env.API_USERNAME ?? 'admin'}:${process.env.API_PASSWORD}`
          : undefined,
      },
    },
  },
})
