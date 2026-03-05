module.exports = {
	transpileDependencies: ['z-paging'],
	// H5 开发时代理 /api 到后端，与后端端口一致
	devServer: {
		port: 3000,
		proxy: {
			'/api': {
				target: 'http://localhost:8081',
				changeOrigin: true,
			},
		},
	},
}