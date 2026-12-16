# 栖爪 · 宠物之家管理系统

一个前后端分离的宠物救助与领养管理平台：从流浪宠物上报、线下救助、加入待领养列表，到领养审核、寄养分房、用品购买、发货收货，形成完整业务闭环。

![首页](screenshots/public-landing.png)

## 在线预览（GitHub Pages 静态演示）

- 演示地址：<https://wine1133.github.io/pet-home/>
- GitHub 仓库：<https://github.com/wine1133/pet-home>
- 演示账号：管理员 `admin / 123456`，普通用户 `zhangsan / 123456`
- 这是纯前端内存模拟演示：不依赖后端和数据库，所有点击操作在浏览器内完成，刷新页面后恢复演示数据；完整接口、MySQL、文件上传落盘和一键上网功能请按下方方式本地运行。

![GitHub Pages 静态演示](screenshots/pages-static.png)

## 图片预览

| 管理员 · 宠物信息 | 用户 · 流浪上报 |
| --- | --- |
| ![管理员宠物信息](screenshots/e2e-admin-pets.png) | ![用户流浪上报](screenshots/e2e-user-stray.png) |

## 技术栈

- 后端：Spring Boot 2.7.18 + MyBatis + Maven
- 前端：Vue 2.7.16 + ElementUI 2.15.14 + Axios（原生静态页面，无打包器依赖）
- 数据库：MySQL 5.7 / 8.0，共 10 张业务表
- 运行方式：前后端一体部署，Spring Boot 同时提供 `/api/**` 接口和静态前端资源
- 鉴权：自定义 HMAC Token + 拦截器角色隔离（管理员 / 普通用户）
- 密码：BCrypt 加密存储
- 公网访问：Cloudflare Quick Tunnel 优先，繁忙时自动切换 Tunnelmole

## 功能清单

### 管理员

- 登录、个人中心、修改密码
- 运营首页：宠物、用户、待审领养、寄养、待发货订单、待处理上报统计
- 宠物信息管理：新增、编辑、删除、按状态/关键词筛选
- 宠物房间管理：新增、编辑、删除、空闲/维护状态切换
- 宠物领养管理：审核通过/拒绝、查看归还记录
- 宠物寄养管理：分配空闲房间、结束寄养自动释放房间、取消待处理申请
- 宠物用品管理：上架/下架、编辑价格库存
- 购买订单管理：查看订单、发货操作
- 流浪宠物上报管理：线下处理登记；可同时将救助宠物加入待领养列表
- 系统公告管理：发布、编辑、删除公告
- 用户信息管理：新增、编辑、删除、余额维护
- 管理员信息管理：维护后台账号（超级管理员受保护）

### 普通用户

- 注册、登录、个人资料、修改密码
- 浏览待领养宠物与系统公告
- 宠物领养：提交领养申请、查看进度、已领养可归还平台
- 宠物寄养：提交寄养日期与备注、查看房间分配、取消待处理申请
- 宠物用品：卡片式逛店、余额充值、下单购买
- 我的订单：查看发货进度、确认收货
- 流浪宠物上报：填写地点与描述、拍照/上传现场照片、查看处理结果
- 个人中心：账户余额、资料维护

## 默认演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `123456` |
| 普通用户 | `zhangsan` | `123456` |
| 普通用户 | `lisi` | `123456` |
| 普通用户 | `wangwu` | `123456` |

登录弹窗里也提供了一键填充演示账号的按钮。

## 一键启动（推荐）

确保本机 **MySQL 已启动**，数据库账号为默认的 `root / root`（可用环境变量 `DB_USER`、`DB_PASSWORD` 覆盖）。

双击根目录：

- `一键启动.bat`：启动后端 + 建立公网地址 + 打开浏览器
- `仅本地启动.bat`：只启动本地服务并打开 `http://127.0.0.1:8080`
- `一键停止.bat`：停止后端和公网隧道

脚本说明：

```powershell
# 启动（自动尝试 Cloudflare，失败则切换 Tunnelmole）
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-all.ps1

# 仅本地
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\start-all.ps1 -NoTunnel

# 停止
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\stop-all.ps1
```

启动成功后：

- 本地地址：`http://127.0.0.1:8080`
- 公网地址：终端会直接打印，同时保存到 `run\public-url.txt`
- 后端 PID、隧道 PID、日志分别位于 `run\` 和 `logs\`

> **公网地址说明**：这里使用的是免费临时隧道，不注册账号、不保证服务商层面的 24 小时 SLA；只要这台电脑、后端进程和隧道进程保持运行，网址即可持续访问。如果关机、休眠或网络中断，重新双击 `一键启动.bat` 会生成新的公网地址。

## 重置数据库

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\init-db.ps1
```

脚本会自动寻找常见 MySQL 路径（包括 phpStudy），也可以手动指定：

```powershell
.\scripts\init-db.ps1 -MySqlExe "D:\你的路径\mysql.exe" -User root -Password root
```

> 该操作会清空当前数据并恢复为演示初始数据，请谨慎使用。

## 从源码重新构建

需要 JDK 8/17、Maven 3.8+、Node.js（构建前端复制静态文件时用到）。

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build-all.ps1
```

构建结果：`backend\target\pet-home-1.0.0.jar`。前端静态文件会被复制到 `backend\src\main\resources\static`，随后打进 jar。

生成 GitHub Pages 静态演示站点（输出到 `docs\`）：

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\build-pages.ps1
```

说明：

- 当前机器默认使用 `D:\java\jdk-17` 编译、Java 8 运行；项目编译目标为 1.8。
- 前端是原生 Vue2 + ElementUI 静态页面，不需要 Webpack/Vite；`frontend\vendor` 已内置本地依赖。
- 公网访问时页面会优先使用 jsDelivr 上的同版本 Vue/ElementUI/Axios，加载失败自动回退到本地 `vendor`，本地访问则直接用本地依赖。

## 数据库表（10 张）

| 表名 | 用途 |
| --- | --- |
| `sys_admin` | 管理员账号 |
| `sys_user` | 用户账号与余额 |
| `pet` | 宠物档案 |
| `pet_room` | 寄养房间 |
| `pet_adoption` | 领养申请与审核 |
| `pet_fostering` | 寄养申请与分房 |
| `pet_product` | 宠物用品 |
| `pet_order` | 购买订单 |
| `stray_report` | 流浪宠物上报 |
| `sys_announcement` | 系统公告 |

建表与初始数据：`database\pet_home.sql`。

## 核心业务闭环

1. **流浪救助 → 领养**：用户上报 → 管理员线下处理 → 可选生成一条 `RESCUED` 待领养宠物 → 用户申请领养 → 管理员审核。
2. **领养状态机**：`AVAILABLE` → `ADOPTING` → `ADOPTED` / `AVAILABLE`（拒绝）→ `RETURNED`（归还）。
3. **寄养分房**：`PENDING` → `BOARDING`（占用房间）→ `COMPLETED`（释放房间）；待处理可取消。
4. **用品购买**：余额充值 → 下单扣余额/扣库存 → `PENDING_SHIPMENT` → 管理员发货 `SHIPPED` → 用户确认收货 `RECEIVED`。

## 目录结构

```text
pet-home/
├─ backend/                 Spring Boot 2 + MyBatis 后端
│  └─ src/main/
│     ├─ java/com/pethome/  Controller / Service / Mapper / Auth / Config
│     └─ resources/
│        ├─ mapper/         MyBatis XML
│        ├─ static/         构建后的前端静态资源
│        └─ application.yml
├─ database/pet_home.sql    建库、建表、演示数据
├─ frontend/
│  ├─ src/                  index.html、app.js、styles.css、图片素材
│  ├─ vendor/               Vue2 / ElementUI / Axios 本地文件
│  └─ scripts/build.ps1     复制前端到 Spring Boot static
├─ scripts/
│  ├─ init-db.ps1           重置数据库
│  ├─ build-all.ps1         构建前端 + 后端
│  ├─ start-all.ps1         一键启动 + 公网隧道
│  └─ stop-all.ps1          一键停止
├─ docs/                    环境安装、运行手册、从零带敲笔记
├─ screenshots/             页面截图
├─ run/                     运行期 PID 与公网地址
├─ logs/                    运行日志
├─ uploads/                 用户上传的图片
├─ 一键启动.bat
├─ 仅本地启动.bat
└─ 一键停止.bat
```

## 详细文档

- [环境安装文档](docs/环境安装文档.md)
- [项目运行文档](docs/项目运行文档.md)
- [从零带敲学习笔记](docs/从零带敲学习笔记.md)

## 已验证项目

- 管理员 12 个页面、用户 7 个页面逐页打开检查
- 注册、充值、下单、发货、确认收货
- 领养申请、审核、归还平台
- 寄养申请、分配房间、结束寄养释放房间
- 流浪上报、照片上传、管理员处理并生成救助宠物
- 管理员宠物/房间/用品/公告等 CRUD
- 390px 手机宽度首页无横向溢出
- 公网地址真实加载、登录并用真实接口返回数据

## 常见问题

**Q：公网网址打不开？**
先确认本机 `http://127.0.0.1:8080` 能打开，再查看 `run\public-url.txt` 是否为最新地址；重新运行 `一键启动.bat` 即可重建隧道。

**Q：启动提示端口 8080 被占用？**
先双击 `一键停止.bat`，或检查其他程序是否占用 8080 端口。脚本也能复用已经在运行的本项目后端。

**Q：数据库连接失败？**
确认 MySQL 服务已启动、`pet_home` 已导入，账号密码默认是 `root/root`。可在启动前设置环境变量 `DB_USER`、`DB_PASSWORD`。


