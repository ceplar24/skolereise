import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // Under utvikling sendes kall til /api videre til Spring Boot-backenden.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
