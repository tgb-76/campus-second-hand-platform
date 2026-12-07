# campus-second-hand-platform
校园二手·交易平台课程项目
# 校园二手物品交易平台（完整可运行工程）

包含 `backend`（Spring Boot 后端 + 管理员审核网页）、`miniprogram`（微信小程序）、`sql`（建库脚本 + 演示数据）、演示图片资源。

## 测试账号

| 角色 | 账号 | 密码 | 说明 |
|------|------|------|------|
| 管理员 | `admin` | `123456` | 用于管理后台 http://localhost:8080/admin.html |
| 学生A | `2022001` | `123456` | 小程序登录 |
| 学生B | `2022002` | `123456` | 小程序登录（与A互发私信、下单演示） |

## 启动步骤

### 1. 环境要求
- JDK 11+（无需 Lombok，任何 JDK 均可编译）
- Maven 3.6+
- MySQL 5.7+ / 8.0
- Redis（可选，用于分类缓存；不启动也能跑，见下文 Redis 说明）

### 2. 初始化数据库
```bash
mysql -uroot -p < sql/init.sql
mysql -uroot -p campus_market < sql/demo_data.sql
```
数据库 `campus_market`，密码默认按 `root/root` 配置；若你的 MySQL 密码不同，请修改
`backend/src/main/resources/application.yml` 中的 `datasource.username/password`。

### 3. 启动 Redis（可选）
```bash
redis-server
```

### 4. 启动后端
```bash
cd backend
mvn spring-boot:run
```
启动成功后：
- 后端接口：http://localhost:8080/api/item/search
- **管理员审核网页（独立前端，Spring Boot 托管）**：http://localhost:8080/admin.html ，用 `admin / 123456` 登录

### 5. 启动小程序
1. 微信开发者工具 → 导入项目 → 选择 `miniprogram` 目录
2. 详情 → 本地设置 → 勾选「不校验合法域名」（本地 http 联调必须）
3. 编译即可看到演示商品；用 `2022001 / 123456` 登录

## 配置说明

### AppID 怎么配
- `miniprogram/project.config.json` 中 `"appid": "touristappid"` 是**游客测试模式**，可直接编译运行
- 正式使用时替换为你在 [微信公众平台](https://mp.weixin.qq.com) 注册的小程序 AppID（或申请「测试号」得到的 AppID）
- 本地模拟器调试用游客模式即可；真机预览建议换成自己的测试号 AppID

### Redis 怎么配
- 用途：**分类列表缓存**（`/api/category/list`），命中缓存时不再查 MySQL
- 配置在 `backend/src/main/resources/application.yml`：
  ```yaml
  spring:
    redis:
      host: localhost
      port: 6379
  ```
- 本机默认 `localhost:6379` 无密码；发布/修改分类后缓存自动失效（代码里删除 key）
- **没有 Redis 也能启动**：分类接口捕获连接异常后回退查数据库，只是少一层缓存

### 图片上传怎么配
- 小程序发布页通过 `wx.chooseMedia` 选图 → `wx.uploadFile` 上传到 `POST /api/file/upload`
- 后端 `FileController` 把文件保存到 **`backend/uploads/`**（`application.yml` 中 `file.upload-dir: ./uploads`，可改为绝对路径）
- 返回 `/uploads/xxx.png` 相对路径，由 `WebMvcConfig` 映射为静态资源直接访问：http://localhost:8080/uploads/xxx.png
- 限制：最大 5MB（`spring.servlet.multipart.max-file-size`）
- 数据库里 `item.image` 存逗号分隔的路径，最多 3 张

### 端口 / 地址
- 后端固定 `8080`；小程序 `app.js` 里 `BASE_URL` 改为 `http://<你的局域网IP>:8080` 才能真机调试

## 功能清单
- 学生端（小程序）：注册登录、未登录可逛、浏览/搜索/分类筛选、物品详情、发布闲置（带图，需审核）、收藏、下单（状态机：待确认→进行中→完成/取消）、私信（WebSocket 实时 + 敏感词过滤）、我的订单
- 管理端（admin.html 网页）：管理员登录、审核物品（通过/驳回+理由）、物品下架
- 其他：JWT 鉴权、BCrypt 密码、Redis 分类缓存、乐观锁防超卖

## 常见问题
- **登录 401**：检查请求头是否带 `Authorization: Bearer <token>`
- **图片不显示**：确认图片 URL 是否带上了 `http://localhost:8080` 前缀（小程序端已自动拼接）
- **WebSocket 连不上**：真机调试需 wss，模拟器用 `ws://localhost:8080/ws/chat` 即可
