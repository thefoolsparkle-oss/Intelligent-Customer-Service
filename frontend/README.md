# 微商城前端 — shop-frontend

Vue 3 微商城前端，基于教材第8章 `shop-system-template` 重构。包含后台管理系统（Element Plus）和前台商城（Vant）两套界面，作为《移动互联网软件综合实训》课程的基础教学项目。

## 技术栈

| 组件 | 版本 |
|------|------|
| Vue | 3.2.41 |
| Vite | 3.2.11 |
| Vue Router | 4.0.13 |
| Pinia | 2.0.27 |
| Axios | 1.2.2 |
| Element Plus | 2.2.27 |
| Vant | 4.0 |
| Sass | 1.57.1 |

## 快速启动

### 1. 安装依赖

```bash
npm install
```

### 2a. Windows 环境启动

```bash
npm run dev
```

服务默认监听 `http://127.0.0.1:8081`。

### 2b. WSL 环境启动（桥接模式）

```bash
npm run dev -- --host --port 8081
```

#### WSL 性能优化（可选）

若启动缓慢（>10秒无响应），将 `node_modules` 迁移到 WSL 原生文件系统：

```bash
CACHE_DIR="$HOME/.cache/shop-frontend"
mkdir -p "$CACHE_DIR"
cp package.json package-lock.json "$CACHE_DIR/"
cd "$CACHE_DIR" && npm install
rm -rf node_modules
ln -sf "$CACHE_DIR/node_modules" node_modules
```

原理：WSL 通过 9P 协议访问 Windows 分区（`/mnt/d/`）文件极慢。将 `node_modules` 迁移到 WSL 本地（`~`）后，Vite 依赖读取速度提升 1000 倍以上。

Windows 浏览器直接访问 `http://localhost:8081`。

### 访问入口

| 入口 | URL | 默认账号 |
|------|-----|---------|
| 前台商城 | `http://localhost:8081/#/home` | `demo1` / `123456` |
| 后台管理 | `http://localhost:8081/#/admin/login` | `admin` / `123456` |

注意：使用 `createWebHashHistory()`，URL 必须包含 `#`。

#### 后端联调

后端也在 WSL 中启动（`mvn spring-boot:run`，端口 8080）。`src/config.js` 指向 `localhost:8080`，WSL 内部直连。

### 3. 构建

```bash
npm run build
```

产物输出到 `dist/` 目录。

### 4. 预览构建产物

```bash
npm run preview
```

## 配置

**后端 API 地址**（`src/config.js`）：

```js
export default {
  baseURL: 'http://127.0.0.1:8080'
}
```

后端默认运行在 `http://127.0.0.1:8080`。如后端地址不同，修改 `src/config.js` 中的 `baseURL`。

## 路由

### 后台管理（`/admin/*`）

| 路径 | 页面 | 说明 |
|------|------|------|
| `/admin/login` | Login | 管理员登录 |
| `/admin/index` | Index | 仪表盘（统计数据 + ECharts 图表） |
| `/admin/category` | Category | 分类管理（树形CRUD） |
| `/admin/goods` | Goods | 商品管理（分页CRUD） |
| `/admin/setting` | Setting | 个人中心（头像上传 + 修改密码） |

后台路由需 JWT 鉴权，未登录自动跳转 `/admin/login`。

### 前台商城（`/` 开头的公开路由）

| 路径 | 页面 | 说明 |
|------|------|------|
| `/home` | Home | 首页（搜索、轮播、菜单、商品推荐） |
| `/category` | Category | 商品分类浏览 |
| `/message` | Message | 消息中心 |
| `/cart` | Cart | 购物车 |
| `/user` | User | 个人中心（登录/注册入口 + 个人资料） |
| `/login` | Login | 用户登录 |
| `/register` | Register | 用户注册 |
| `/goodslist` | GoodsList | 商品列表（按分类，参数 ?category_id=） |
| `/goodsDetail` | GoodsDetail | 商品详情（参数 ?id=） |

## 项目结构

```
src/
├── main.js                         # 应用入口（挂载 Vue/Element Plus/Vant/Router/Pinia）
├── App.vue                         # 根组件（<router-view />）
├── config.js                       # API 基础地址配置
├── style.css                       # 全局样式
│
├── router/                         # 路由
│   ├── index.js                    #   路由定义（admin 嵌套路由 + home 路由）+ 鉴权守卫
│   └── permission.js               #   权限守卫（兼容层，逻辑已合并至 index.js）
│
├── stores/                         # 状态管理（Pinia）
│   ├── token.js                    #   JWT token 持久化
│   ├── user.js                     #   当前登录用户信息
│   └── admin.js                    #   管理员信息 + token
│
├── utils/                          # 工具函数
│   ├── request.js                  #   Axios 实例 + 拦截器（自动注入 JWT、统一错误处理）
│   └── notification.js             #   通知提示（ElNotification 单例封装）
│
├── api/                            # API 接口封装
│   ├── index.js                    #   前台接口（登录、注册、商品、分类）
│   └── admin.js                    #   后台接口（管理员、分类、商品 CRUD、上传）
│
├── pages/                          # 页面组件
│   ├── admin/                      #   后台管理页面
│   │   ├── Login.vue               #     管理员登录
│   │   ├── Layout.vue              #     布局（菜单 + 顶栏 + 内容区）
│   │   └── subpages/
│   │       ├── Index.vue           #      仪表盘
│   │       ├── Category.vue        #      分类管理
│   │       ├── Goods.vue           #      商品管理
│   │       └── Setting.vue         #      个人中心
│   └── home/                       #   前台商城页面
│       ├── Home.vue                #     首页
│       ├── Category.vue            #     分类浏览
│       ├── Message.vue             #     消息
│       ├── Cart.vue                #     购物车
│       ├── User.vue                #     个人中心
│       ├── Login.vue               #     用户登录
│       ├── Register.vue            #     用户注册
│       ├── GoodsList.vue           #     商品列表
│       └── GoodsDetail.vue         #     商品详情
│
└── components/                     # 可复用组件
    ├── admin/                      #   后台组件
    │   ├── Header.vue              #     顶栏（用户信息 + 退出）
    │   ├── Aside.vue               #     侧边菜单
    │   └── CategoryEdit.vue        #     分类编辑弹窗
    └── home/                       #   前台组件
        ├── TabBar.vue              #     底部导航栏（5 个 tab）
        ├── HomeSwiper.vue          #     首页轮播
        ├── HomeGrid.vue            #     首页九宫格菜单
        ├── HomeProduct.vue         #     首页商品推荐
        ├── HomeNew.vue             #     每周上新
        └── HomeTop.vue             #     人气推荐
```

## 资源文件

- `public/images/` — 静态图片（轮播图、商品图），构建时原样复制
- `src/assets/images/` — 源码引用的图片（菜单图标、缺省头像），由 Vite 处理

## 构建产物

```bash
npm run build
```

输出 `dist/` 目录，可直接部署到任意静态服务器或 Nginx。
