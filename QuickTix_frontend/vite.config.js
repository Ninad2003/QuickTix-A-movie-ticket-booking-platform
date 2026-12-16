import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import path from 'path'

// https://vite.dev/config/
export default defineConfig({
    define: {
        global: 'window',
    },
    plugins: [react()],
    resolve: {
        alias: {
            '@': path.resolve(__dirname, './src'),
        },
    },
    server: {
        proxy: {
            // Route browser requests through Vite so local services do not need
            // browser CORS configuration during development.
            '/theatres': {
                target: 'http://localhost:8083',
                changeOrigin: true,
            },
            '/screens': {
                target: 'http://localhost:8083',
                changeOrigin: true,
            },
            '/owners': {
                target: 'http://localhost:8083',
                changeOrigin: true,
            },
            '/api/shows': {
                target: 'http://localhost:8083',
                changeOrigin: true,
            },
            '/layouts': {
                target: 'http://localhost:8083',
                changeOrigin: true,
            },
            '/seats': {
                target: 'http://localhost:8083',
                changeOrigin: true,
            },
            '/seat-availability': {
                target: 'http://localhost:8083',
                changeOrigin: true,
            },
            '/api/show-seat': {
                target: 'http://localhost:8083',
                changeOrigin: true,
            },
            '/bookings': {
                target: 'http://localhost:8089',
                changeOrigin: true,
            },
            '/payments': {
                target: 'http://localhost:8089',
                changeOrigin: true,
            },
            '/ws': {
                target: 'http://localhost:8083',
                changeOrigin: true,
                ws: true,
            },
            '/catalogue-api': {
                target: 'http://localhost:8081',
                changeOrigin: true,
                rewrite: (path) => path.replace(/^\/catalogue-api/, ''),
            },
            '/identity-api': {
                target: 'http://localhost:8081',
                changeOrigin: true,
                rewrite: (path) => path.replace(/^\/identity-api/, ''),
            },
        },
        allowedHosts: [
            'unalliterated-flyable-lecia.ngrok-free.dev',
            'convenient-sublittoral-calandra.ngrok-free.dev',
            'peaky-vociferously-rose.ngrok-free.dev'
        ]
    }
})



