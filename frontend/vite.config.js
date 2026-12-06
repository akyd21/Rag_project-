import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  build: {
    outDir: '../backend/src/main/resources/static',
    emptyOutDir: true
  },
  server: {
    proxy: {
      '/api': { target: 'http://localhost:8080' },
      '/oauth2': { target: 'http://localhost:8080' },
      '/login': { target: 'http://localhost:8080' },
      '/logout': { target: 'http://localhost:8080' }
    }
  }
});
