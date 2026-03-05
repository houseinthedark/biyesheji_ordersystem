# 本地 HTTPS 配置说明

## 1. 生成证书

在 `order-system-back` 目录执行：

```powershell
.\scripts\generate-local-https-cert.ps1
```

生成文件：

- `src/main/resources/ssl/local-https.p12`

默认密码：

- `changeit`

> 如果你改了密码，记得同步修改 `src/main/resources/application-local-https.yml` 中的 `server.ssl.key-store-password`。

## 2. HTTPS 启动后端

```powershell
.\scripts\start-local-https.ps1
```

启动地址：

- `https://localhost:8081`

## 3. 资源访问验证

示例：

- `https://localhost:8081/static/menu/banner-1.jpg`
- `https://localhost:8081/api/user/categories`

## 4. 小程序说明（关键）

微信小程序只允许 HTTPS 网络图片。  
如果仍出现证书相关拦截：

1. 本地开发可在开发工具中关闭域名校验（仅开发阶段）。
2. 真机或正式环境请使用受信任证书 + 合法域名（不能用 localhost）。

