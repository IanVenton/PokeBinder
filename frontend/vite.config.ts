// vite.config.ts
import { defineConfig } from 'vite';

export default defineConfig({
    server: {
        port: 5173,
        proxy: {
            '/binder': {
                target: 'http://localhost:8889',
                changeOrigin: true,
                secure: false,
                // ✅ CRITICAL: Send cookies with requests
                configure: (proxy, _options) => {
                    proxy.on('proxyReq', (proxyReq, req, _res) => {
                        // Forward cookies
                        if (req.headers.cookie) {
                            proxyReq.setHeader('cookie', req.headers.cookie);
                        }
                    });
                }
            },
            '/users': {
                target: 'http://localhost:8889',
                changeOrigin: true,
                secure: false,
                configure: (proxy, _options) => {
                    proxy.on('proxyReq', (proxyReq, req, _res) => {
                        if (req.headers.cookie) {
                            proxyReq.setHeader('cookie', req.headers.cookie);
                        }
                    });
                }
            },
            '/cards': {
                target: 'http://localhost:8889',
                changeOrigin: true,
                secure: false,
                configure: (proxy, _options) => {
                    proxy.on('proxyReq', (proxyReq, req, _res) => {
                        if (req.headers.cookie) {
                            proxyReq.setHeader('cookie', req.headers.cookie);
                        }
                    });
                }
            },
            '/login': {
                target: 'http://localhost:8889',
                changeOrigin: true,
                secure: false,
                configure: (proxy, _options) => {
                    proxy.on('proxyReq', (proxyReq, req, _res) => {
                        if (req.headers.cookie) {
                            proxyReq.setHeader('cookie', req.headers.cookie);
                        }
                    });
                }
            },
            '/oauth2': {
                target: 'http://localhost:8889',
                changeOrigin: true,
                secure: false,
                configure: (proxy, _options) => {
                    proxy.on('proxyReq', (proxyReq, req, _res) => {
                        if (req.headers.cookie) {
                            proxyReq.setHeader('cookie', req.headers.cookie);
                        }
                    });
                }
            },
            '/logout': {
                target: 'http://localhost:8889',
                changeOrigin: true,
                secure: false,
                configure: (proxy, _options) => {
                    proxy.on('proxyReq', (proxyReq, req, _res) => {
                        if (req.headers.cookie) {
                            proxyReq.setHeader('cookie', req.headers.cookie);
                        }
                    });
                }
            }
        }
    }
});