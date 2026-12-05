# 腕上畅聊 Pro（手表精简端）

适配 **iQOO Watch GT** 的手表快应用（rpk），与手机端「腕上畅聊 / 私信」共用同一套 Supabase 后端。Pro 版在标准版基础上新增**应用内自定义键盘**，可切换 26 键 / 9 键 / 符号 / 系统输入法。

## 基本信息

| 项 | 值 |
| --- | --- |
| 应用名 | 腕上畅聊 Pro |
| 包名 | `com.hengqing.watchchatpro` |
| 版本 | 1.2.5（versionCode 126） |
| 设计宽度 | 390（竖屏全屏） |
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
  - **键盘输入法**（独立界面）：26 键 / 9 键 / 符号键盘 / 系统输入法；
  - 清除全部聊天记录；
  - 退出登录。

## 键盘输入法

设置 → 键盘输入法，单独界面单选，选择结果本地持久化（`hq_watch_kbd`）：

| 选项 | 类型 | 说明 |
| --- | --- | --- |
| 26 键 | 应用内自定义 | QWERTY 全字母布局，含空格、删除 |
| 9 键 | 应用内自定义 | T9 数字九宫格，带常用词联想组词，点候选上屏 |
| 符号键盘 | 应用内自定义 | 常用标点与符号网格 |
| 系统输入法 | 原生 | 唤起手表系统自带键盘 |

聊天详情页根据所选键盘渲染：选系统输入法时使用原生输入框；其余三种显示应用内键盘面板，点键追加到输入框，支持空格、删除与发送。

## 目录结构

```
watch-rpk-pro/
├── src/
│   ├── manifest.json            # 应用清单（包名/图标/特性/路由/设备）
│   ├── app.ux                   # 应用级入口
│   ├── global.js
│   ├── common/api.js            # fetch RPC / 公开表读取 / 本地存储封装
│   ├── config-watch.json        # 手表设备配置（全屏竖屏）
│   ├── config-watch-square.json # 方表设备配置
│   ├── assets/images/icon.png    # 应用图标
│   └── pages/Main/index.ux      # 主界面（登录 + 三面板 + 键盘/设置二级视图）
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

- `com.hengqing.watchchatpro.debug.1.2.5.rpk`：调试安装包；
- `com.hengqing.watchchatpro.release.1.2.5.rpk`：release 签名包。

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
- 9 键为内置常用中英文词表的 T9 联想，候选按拼音首字母 / 英文全拼数字前缀匹配；词表为内置精简版，未覆盖的词可用「数字」键直接输入数字，或切换其他键盘。
- 工程基于快应用标准特性（`system.fetch` / `system.storage`），需在支持快应用 / BlueOS 兼容层的手表引擎中安装运行。
