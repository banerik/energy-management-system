import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    proxy: {
      '/users': {
        target: 'http://localhost',
        changeOrigin: true
      },
      '/devices': {
        target: 'http://localhost',
        changeOrigin: true
      },
      '/auth': {
        target: 'http://localhost',
        changeOrigin: true
      }
    }
  }
});

