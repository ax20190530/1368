const { defineConfig } = require("@vue/cli-service");
const { resolve } = require("path");
module.exports = defineConfig({
    publicPath: '/',
    outputDir: 'html',
    devServer: {
        client: {
            overlay: false //编译错误时，取消全屏覆盖（建议关闭）
        },
        allowedHosts: ['gondola-reentry-wiring.ngrok-free.dev'],
        port: 8081,
        proxy: {
            '/api': {
                target: 'http://127.0.0.1:8088/',
                // target: 'http://192.168.1.220:8080/',
                ws: true,
                changeOrigin: true,
                pathRewrite: {
                    '^/api': ''
                }
            }
        }
    },
    configureWebpack: (config) => {
        config.devtool = "source-map"
    },
    chainWebpack: (config) => {
        // 内置的svg处理排除指定目录下的文件
        config.module.rule('svg').exclude.add(resolve('src/assets/icons')).end()

        config.module
            .rule('svg-sprite-loader')
            .test(/\.svg$/)
            .include.add(resolve('src/assets/icons'))
            .end()
            .use('svg-sprite-loader')
            .loader('svg-sprite-loader')
            .options({
                symbolId: 'icon-[name]'
            })
            .end()
            .before('svg-sprite-loader')
            .use('svgo-loader')
            .loader('svgo-loader')
            .options({
                plugins: [
                    {
                        name: 'removeAttrs',
                        params: {
                            attrs: '(fill|stroke)'
                        }
                    }
                ]
            })
            .end()
    }
})
