# 微商城后端 — shop-springboot

Spring Boot 重构版微商城后端，基于 ThinkJS 原版迁移而来。作为《移动互联网软件综合实训》课程的基础教学项目。

## 技术栈

| 组件 | 版本 |
|------|------|
| Spring Boot | 3.3.6 |
| Java | 17 |
| MyBatis-Plus | 3.5.7 |
| MySQL | 8.x |
| JWT (jjwt) | 0.12.6 |
| Testcontainers | 1.20.1 |

## 快速启动

### 1. 初始化数据库

```bash
mysql -u root -p < ../shop.sql
```

脚本创建 `demo3` 数据库，包含管理员、用户、分类、商品、订单等全套表结构及演示数据。

### 2. 启动服务

```bash
./mvnw spring-boot:run
```

服务默认监听 `http://127.0.0.1:8080`。

### 2a. IntelliJ IDEA 启动

打开项目 → 找到 `src/main/java/cn/edu/zwu/shop/ShopApplication.java` → 右键 **Run 'ShopApplication'**。

需要先完成步骤 1（初始化数据库），IDEA 会自动使用 `application.yml` 中的配置连接数据库。

如果启动报 `lombok` 相关错误，需安装 **Lombok 插件**（File → Settings → Plugins → 搜索 Lombok → Install）并启用注解处理（Settings → Build → Compiler → Annotation Processors → Enable annotation processing）。

### 3. 验证

```bash
curl http://127.0.0.1:8080/admin/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

成功返回 JWT token。

## 配置信息

**数据库**（`application.yml`）：

| 项 | 值 |
| 库名 | `demo3` |
| 用户名 | `shop` |
| 密码 | `123456` |

**应用配置**（`application.yml` `shop.*`）：

| 项 | 说明 | 默认值 |
|---|------|--------|
| `shop.static-url` | 静态资源访问基地址 | `http://127.0.0.1:8080/` |
| `shop.jwt.header-name` | JWT 请求头名称 | `jwt` |
| `shop.jwt.secret` | JWT 签名密钥 | — |
| `shop.storage-root` | 文件上传存储根目录 | `${user.dir}/storage` |

**测试**：覆盖测试数据库配置，复制 `src/test/resources/application-test-local.yml` 按需修改。

## API 概览

### 后台管理（需 JWT 鉴权）

| 路径 | 说明 |
|------|------|
| `POST /admin/login` | 管理员登录 |
| `GET /admin/admin` | 获取管理员信息 |
| `POST /admin/admin/changePassword` | 修改密码 |
| `POST /admin/admin/changeAvatar` | 修改头像 |
| `GET /admin/goods/list` | 商品列表 |
| `POST /admin/goods/add` | 添加商品 |
| `POST /admin/goods/save` | 编辑商品 |
| `POST /admin/goods/del` | 删除商品 |
| `GET /admin/category/list` | 分类列表 |
| `POST /admin/category/add` | 添加分类 |
| `POST /admin/category/save` | 编辑分类 |
| `POST /admin/category/del` | 删除分类 |
| `POST /admin/upload/picture` | 上传图片 |

### 前台接口

| 路径 | 说明 |
|------|------|
| `POST /home/login` | 用户登录 |
| `POST /home/register` | 用户注册 |
| `GET /home/goods` | 商品详情 |
| `GET /home/goods/list` | 商品列表/搜索 |
| `GET /home/goods/album` | 商品轮播图 |
| `GET /home/goods/cart` | 购物车推荐 |
| `GET /home/category/list` | 分类列表 |
| `GET /home/user` | 用户信息（需鉴权） |

所有接口返回统一格式 `{ errno, errmsg, data }`。

## 项目结构

```
src/main/java/cn/edu/zwu/shop/
├── ShopApplication.java           # 启动入口
├── common/                       # 公共基础设施
│   ├── api/ApiResponse.java      #   统一响应封装
│   ├── config/                   #   Spring 配置（鉴权拦截器、静态资源）
│   ├── exception/                #   业务异常
│   ├── filter/                   #   CORS 过滤器
│   ├── media/                    #   媒体 URL 解析
│   ├── properties/               #   配置属性绑定
│   ├── security/                 #   JWT + 鉴权拦截器 + 用户上下文
│   ├── util/                     #   工具类
│   └── web/GlobalExceptionHandler.java
├── controller/                   # 控制器层
│   ├── admin/                    #   后台管理接口
│   └── home/                     #   前台用户接口
└── domain/                       # 领域层
    ├── category/                 #   分类
    ├── goods/                    #   商品
    └── user/                     #   用户
```

采用标准分层：`controller → service（接口+实现） → mapper（MyBatis-Plus） → entity`。

## 测试

集成测试基于 Testcontainers + MySQL，需 Docker 环境：

```bash
./mvnw test
```

## 构建

生成可执行 JAR：

```bash
./mvnw package
java -jar target/shop-springboot-1.0.0-SNAPSHOT.jar
```
