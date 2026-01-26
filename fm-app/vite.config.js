const { defineConfig } = require('vite')
const uni = require('@dcloudio/vite-plugin-uni').default

module.exports = defineConfig({
    plugins: [uni()],
    css: {
        preprocessorOptions: {
            scss: {
                additionalData: `@import "./src/uni.scss";`,
                quietDeps: true  // 减少依赖警告
            }
        }
    },
    server: {
        port: 8080,
        host: true
    }
})
