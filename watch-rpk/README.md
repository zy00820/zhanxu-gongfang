# 腕上畅聊（手表精简端）

适配 **iQOO Watch GT** 的手表快应用（rpk），与手机端「腕上畅聊 / 私信」共用同一套 Supabase 后端。

## 基本信息

| 项 | 值 |
| --- | --- |
| 应用名 | 腕上畅聊 |
| 包名 | `com.hengqing.watchchat` |
| 版本 | 1.2.8（versionCode 128） |
| 设计宽度 | 390（方屏 100% 撑满，根节点 width/height 100%） |
| 设备类型 | watch / watch-square |
| 图标 | 蓝色聊天气泡（`src/assets/images/icon.png`，144×144） |
| 后端 | Supabase `dtqvmhknipzqbuflutob`，RPC 配对码守卫 |

## 功能清单

- **登录**：扫码配对（生成 6 位配对码，手机端扫码授权）+ 账号密码登录；本地会话持久化，重进自动恢复。
- **社区发帖**：展示帖子列表（标题、作者、赞、评、正文）。
- **腕上畅聊**：
  - 好友列表，点好友直接进入聊天；
  - 右上角「＋加好友」，输入账号 / 手表 ID 发起申请；
  - 好友审核（同意 / 拒绝）；
  - 仅好友可聊天，非好友不可发消息；
  - 最近聊天只统计好友会话，按最新一条聚合。
- **我的**：头像、昵称、账号、手表 ID、等级、余额、积分；设置独立页：
  - 修改手表昵称（2–20 字）；
  - 快捷语言增删（本地存储，最多 20 条）；
  - 清除全部聊天记录；
  - 退出登录。

## 目录结构

```
watch-rpk/
├── src/
│   ├── manifest.json            # 应用清单（包名/图标/特性/路由/设备）
│   ├── app.ux                   # 应用级入口
│   ├── global.js
│   ├── common/api.js            # fetch RPC / 公开表读取 / 本地存储封装
│   ├── config-watch.json        # 手表设备配置（全屏竖屏）
│   ├── config-watch-square.json # 方表设备配置
│   ├── assets/images/icon.png    # 应用图标
│   └── pages/Main/index.ux      # 主界面（登录 + 三面板 + 二级视图）
├── sign/release/                # release 签名证书（私钥不入库）
├── dist/                        # 打包产物（rpk）
└── package.json
```

## 构建命令

```bash
# 调试包（内置 debug 签名）
npm run build

# 正式包（release 签名）
npm run release
```

产物位于 `dist/`：

- `com.hengqing.watchchat.debug.1.2.5.rpk`：调试安装包；
- `com.hengqing.watchchat.release.1.2.5.rpk`：release 签名包。

## 签名说明

`sign/release/` 下为自签名测试证书：

- `certificate.pem`：公钥证书（可入库）；
- `private.pem`：私钥（已在 `.gitignore` 排除，不提交公开仓库）。

正式上架前需替换为开发者自有证书；当前自签包仅供手表调试器 / 自测安装。

## 与网页端对应

- 手表端后端接口与 `watch.html` 完全一致：`create_watch_pair`、`watch_password_login`、`watch_pair_status`、`watch_profile`、`watch_posts`、`watch_dms`、`watch_send_dm`、`watch_friends`、`watch_friend_request`、`watch_friend_decide`、`watch_set_nickname`、`watch_clear_dms`。
- 手表端仅与手机端「腕上畅聊」好友体系同步，不与手机端旧私信群聊混用。

## 后端连接状态

- 设置页顶部展示后端连接状态（绿点已连接 / 红点未连接 / 黄点检测中），点击可重新探测。
- 探测逻辑：已登录调 `watch_profile`，未登录探测公开 `profiles` 表；离线时清空各列表并停止后续拉取。
- 发消息、加好友、好友审核、改昵称、清除记录等写操作，未连接后端时直接提示「发送失败 / 修改失败 / 操作失败：后端未连接」，**不做本地兜底**（不写入本地伪造记录冒充成功）。

## 已知限制

- 手表端登录二维码以 **6 位配对码** 形式展示；手机端通过扫码登录入口解析配对码完成授权。
- 工程基于快应用标准特性（`system.fetch` / `system.storage`），需在支持快应用 / BlueOS 兼容层的手表引擎中安装运行。

## 变更记录

- **1.2.7**：模块名切到官方 `@blueos.network.fetch` / `@blueos.storage.storage`（请求改回 `header` 字段并加 12s 硬超时）；页面根节点改为 `width/height:100%`，修复真机只显示深蓝底色；`onInit` 不再同步等存储，首帧必然出登录页；剔除包内 `.scss` 源码，安装包文件数降到 10。
- **1.2.8**：取消网络失败的任何本地兜底。发送私信失败只在输入框上方显示「发送失败：原因」并保留原文，不再往会话里插入失败气泡；加好友、好友审核、改昵称、清聊天记录失败一律直接报错，不写入本地假状态。
- 1.2.6：设置页拆分「快捷语言」独立页，避免 390 高方屏裁掉退出登录。
