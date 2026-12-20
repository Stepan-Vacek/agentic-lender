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
                '/client': {
                    target: 'https://api4gpgp.pythonanywhere.com/',
                    changeOrigin: true,
                    configure: (proxy, options) => {
                        const username = apiUsername;
                        const password = apiPassword;
                        options.auth = `${username}:${password}`;
                    },
                },
                '/mortgage_records': {
                    target: 'https://api4gpgp.pythonanywhere.com/',
                    changeOrigin: true,
                    configure: (proxy, options) => {
                        const username = apiUsername;
                        const password = apiPassword;
                        options.auth = `${username}:${password}`;
                    },
                },
                '/web_users': {
                    target: 'https://api4gpgp.pythonanywhere.com/',
                    changeOrigin: true,
                    configure: (proxy, options) => {
                        const username = apiUsername;
                        const password = apiPassword;
                        options.auth = `${username}:${password}`;
                    },
                }
            },
        },
    }
});
