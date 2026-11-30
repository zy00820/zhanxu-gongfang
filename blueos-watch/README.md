# 恒擎云手表版 BlueOS 源码

- 设备：iQOO Watch GT（390×450 矩形表盘，BlueOS）
- 登录：手表展示二维码，手机扫描后在恒擎云网页端确认授权；手表轮询后端 `watch_pairs` 状态进入。
- 首页：帖子；左滑：私信；再左滑：我的。

## 目录

- `manifest.json`：应用包名、图标、路由、网络与存储权限声明。
- `src/app.ux`：应用入口。
- `src/pages/Index/index.ux`：手表主页面，含登录二维码与三面板 Swiper。
- `src/common/api.js`：Supabase RPC、REST 与本地 KV 存储封装。
- `src/assets/images/icon.png`：应用图标。

## 编译说明

本目录是 BlueOS Studio 工程源码；需要在安装 BlueOS Studio、Node 依赖与签名配置后，编译打包 `.rpk`。当前云端沙箱没有 BlueOS SDK，不能直接生成可安装到手表的 `.rpk`。

网页预览同仓库根目录 `watch.html`：`https://zy00820.github.io/zhanxu-gongfang/watch.html`。
