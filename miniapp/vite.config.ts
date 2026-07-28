import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'
import path from 'node:path'
import fs from 'node:fs'

const manifest = JSON.parse(fs.readFileSync(path.resolve(__dirname, 'src/manifest.json'), 'utf-8'))

export default defineConfig({
  plugins: [uni()],
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: '@import "@/styles/global.scss";',
        silenceDeprecations: ['import', 'legacy-js-api'],  // 🆕 屏蔽 @import 弃用警告
      },
    },
  },
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src'),
    },
  },
  define: {
    __APP_VERSION__: JSON.stringify(manifest.versionName),
    __APP_VERSION_CODE__: JSON.stringify(manifest.versionCode),
  },
})
