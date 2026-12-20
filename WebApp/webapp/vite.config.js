import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'
import { defineConfig, loadEnv } from 'vite'

import dotenv from 'dotenv';
dotenv.config();



export default defineConfig(({ mode }) => {

    const env = loadEnv(mode, process.cwd());

    const apiUsername = `${env.VITE_USERNAME}`;
    const apiPassword = `${env.VITE_PASSWORD}`;

    return {
        plugins: [react(), tailwindcss()],
        base: './',
        server: {
            proxy: {
                '/api/mortgage-assessment': {
                    target: 'https://api4gpgp.pythonanywhere.com/',
                    changeOrigin: true,
                    configure: (proxy, options) => {
                        options.auth = `${apiUsername}:${apiPassword}`;
                    },
                },
                '/client': {
                    target: 'https://api4gpgp.pythonanywhere.com/',
                    changeOrigin: true,
                    configure: (proxy, options) => {
                        options.auth = `${apiUsername}:${apiPassword}`;
                    },
                },
                '/mortgage_records': {
                    target: 'https://api4gpgp.pythonanywhere.com/',
                    changeOrigin: true,
                    configure: (proxy, options) => {
                        options.auth = `${apiUsername}:${apiPassword}`;
                    },
                },
                '/web_users': {
                    target: 'https://api4gpgp.pythonanywhere.com/',
                    changeOrigin: true,
                    configure: (proxy, options) => {
                        options.auth = `${apiUsername}:${apiPassword}`;
                    },
                }
            },
        },
    }
});
