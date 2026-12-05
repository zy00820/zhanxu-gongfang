# 腕抽 · BlueOS 手表应用源码

- 设备：iQOO Watch GT（390×450 矩形表盘，BlueOS）
- 包名：`com.hengqing.watchlottery`
- versionName：1.0.0，versionCode：1

## 功能流程

1. **登录界面**（进入首页前）：
   - 扫码登录：手表展示二维码，手机在恒擎云网页端确认授权，手表轮询 `watch_pair_status`。
   - 账号登录：账号 + 密码，调用 `watch_password_login`。
2. **首页 · 签到抽奖**：金币 / 经验 / 连续天数；每日签到；每日免费抽奖一次，奖池与网页端一致。
3. **左滑 · 设置**：个人信息（独立界面）、退出登录。
4. **个人信息**：昵称、ID、等级、余额、金币，可返回设置。

## 目录

- `manifest.json`：包名、图标、路由、网络与存储权限。
- `src/app.ux`：应用入口。
- `src/pages/Index/index.ux`：登录 / 签到抽奖 / 设置 / 个人信息。
- `src/common/api.js`：Supabase RPC、REST 与本地 KV 封装（`@blueos.*`）。
- `src/assets/images/icon.png`：应用图标。

## 后端对接

- Supabase：`https://dtqvmhknipzqbuflutob.supabase.co`
- 已复用手表 RPC：`create_watch_pair`、`watch_pair_status`、`watch_password_login`、`watch_profile`。
- 手表签到 / 抽奖 RPC 由仓库迁移脚本创建：`supabase/watch-checkin-lottery.sql`
  - `watch_checkin(p_code)` → `{ coin, exp, days, label }`（当日幂等，+10 积分 +10 经验）
  - `watch_lottery(p_code)` → `{ coin, exp, label, date, ts, used, left }`（每日免费 5 次，奖励统一计入积分 coin，奖池 5/10/15/20/30 积分）
  - `watch_my_records(p_code)` → 最近 10 条签到 / 抽奖记录
- 积分即 `profiles.coin`，与网页端积分商城通用；`balance` 为余额（提现），`exp` 为经验。
- **落地步骤**：在 Supabase 控制台 → SQL Editor 粘贴执行 `supabase/watch-checkin-lottery.sql`（幂等，可重复运行）。脚本会补 `profiles.exp` 列、建 `watch_checkin_records` 表并授权给前端角色。
- 写操作未连接后端时直接提示失败，**不做本地伪造金币或记录**。

## 编译说明

本目录是 BlueOS Studio 工程源码。需要在安装 BlueOS Studio（内置 `blueos-pack`）的电脑上导入，编译打包 `.rpk`。
当前云端沙箱没有 BlueOS SDK / 打包器，不能直接生成可安装到手表的 `.rpk`；裸 JS 产物 BlueOS 引擎不认。

## 手工构建（不依赖 BlueOS Studio）

本工程附带一套手工打包链路，可在没有 Studio 的机器上直接产出可安装 rpk：

```
blueos-pack-src/           # 编译产物源（相当于 Studio 的中间产物）
  app.js / app.css.json
  manifest.json / packageInfo.json
  pages/index/index.js      # 已编译页面逻辑（$app_define$ 注册）
  pages/index/index.template.json
  pages/index/index.css.json
  common/icon.vug
tools/
  gen-template.js   # 生成 index.template.json + index.css.json（改 UI 先改这里）
  pack-rpk.js       # 组装 .vru（vivo union file）+ rpk
  make-zip.py       # 精确写入 META-INF/CERT 与 rpk 条目
  verify-pack.js    # 字段/方法/样式/语法/ styleObjectId 一致性检查
  runtime-sim.js    # 用真实页面对象渲染各状态，检查表达式与文案
```

命令：

```bash
node tools/gen-template.js   # 生成模板与样式
node tools/verify-pack.js    # 静态检查（必须全绿）
node tools/runtime-sim.js    # 运行时渲染模拟
node tools/pack-rpk.js       # 产出 dist/packages/com.hengqing.watchlottery-1.0.0.rpk
```

### rpk 结构（与官方 `com.blueos.watch.chouqian` 逐项对齐）

```
META-INF/                     目录条目
META-INF/CERT                 zip(hash.json，SHA-256 清单)
icon.vug                      应用图标
manifest.json
com.hengqing.watchlottery.vru
META-INF/build.txt
```

`.vru` 头结构：

```
0..63   "vivo union file"
64      u32 TOC 长度
68      u32 文件总长
72      包名（NUL 补齐到 176）
176     TOC: [u32 名字长][名字][u32 偏移][u32 长度]
之后    文件数据
```

### 已知差异与风险

- 官方包每个页面都带 `<page>.snapshot`（QuickJS 快照，编译期生成，无法伪造）。本包不含 snapshot，依赖引擎回退到 `.js` 运行；若真机白屏，说明该引擎强制要求 snapshot，只能在装有 BlueOS Studio 的电脑上用官方 `blueos-pack` 重编。
- 图标：`assets/icon-144.png` 为转盘抽奖图标，包内同时放 `common/icon.png`（新图标）与 `common/icon.vug`（旧 vug 兜底）。`.vug` 是 vivo 私有图形容器，尺寸字段未能可靠解析，因此无法自行编码；若真机仍显示旧图标，用 BlueOS Studio 导入源码重新编译会自动把 PNG 转成 vug。
- 模板里的绑定表达式按官方式存为「字段名」或 `function () { ... }` 源码字符串；引擎会 eval 后以组件实例为 this 调用。
