import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  // Port fixe : c'est la seule origine autorisée par la configuration CORS du backend
  server: { port: 5173, strictPort: true },
});
