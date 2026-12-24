# WMS 仓库管理系统

软件工程课程设计项目，采用 Spring Boot、MyBatis 和 MySQL 实现后端，使用 React、Ant Design 和 Vite 构建前端。我的参与范围包括项目搭建和功能调试。仓库提供本地演示所需的前后端源码与数据库初始化脚本。

## 核心业务

| 模块 | 功能 | 源码入口 |
| --- | --- | --- |
| 商品与库位 | 维护 SKU、分类、单位、仓库、库区、货架和库位 | [商品页面](frontend/src/pages/Product.jsx) · [库位页面](frontend/src/pages/WarehouseBin.jsx) |
| 入库 | 创建入库单、生成收货任务、处理收货并记录库存变动 | [InboundServiceImpl](src/main/java/org/example/wms/service/impl/InboundServiceImpl.java) |
| 出库 | 根据库存分布生成拣货任务，处理库存冻结和扣减 | [OutboundServiceImpl](src/main/java/org/example/wms/service/impl/OutboundServiceImpl.java) |
| 库存 | 查看批次、库位、库存汇总和变动记录 | [库存页面](frontend/src/pages/Inventory.jsx) · [数据库结构](wms.sql) |
| 登录与看板 | 账号登录、JWT 请求鉴权、统计数据展示 | [登录接口](src/main/java/org/example/wms/controller/AuthController.java) · [看板](frontend/src/pages/Dashboard.jsx) |

### 示例：为什么生成拣货任务后不能再次扣减可用量？

假设某批次有 100 件可用库存，出库单要求拣货 20 件。以单批次、全额完成拣货为例，按服务代码推演的数量如下。

| 阶段 | 可用 | 冻结 | 总量 |
| --- | ---: | ---: | ---: |
| 创建任务前 | 100 | 0 | 100 |
| 生成拣货任务 | 80 | 20 | 100 |
| 完成拣货 | 80 | 0 | 80 |

在出库服务中，`generatePickingTask` 将本次分配量从可用量转入冻结量，`completePickingTask` 再扣减冻结量和总量。可对照这两个方法查看同一批次在不同阶段的变化。

## 本地运行

准备 JDK 21、Maven 3.9、Node.js 22 或 24、npm 和 MySQL 8。以下示例使用 PowerShell，命令从项目根目录执行。

### 1. 初始化空数据库

使用具有建库权限的账号打开 MySQL 客户端，在项目根目录执行下列 SQL。请使用全新的演示库。脚本包含 33 张表、基础字典和待初始化的管理员账号，未包含原有用户及仓储业务记录。

```sql
CREATE DATABASE wms_demo CHARACTER SET utf8mb4;
USE wms_demo;
SOURCE wms.sql;
```

为应用准备仅有该演示库读写权限的本地数据库账号。默认连接地址是 127.0.0.1:3306，其他地址可通过 `WMS_DB_URL` 设置完整 JDBC URL。

### 2. 启动后端

在 PowerShell 中输入本地配置。下面的命令仅为当前终端设置环境变量，不会把密码写入项目文件。

```powershell
$env:WMS_DB_USER = Read-Host 'MySQL username'
$env:WMS_DB_PASSWORD = [Net.NetworkCredential]::new('', (Read-Host 'MySQL password' -AsSecureString)).Password
$env:WMS_INITIAL_ADMIN_PASSWORD = [Net.NetworkCredential]::new('', (Read-Host 'First admin password' -AsSecureString)).Password
$bytes = New-Object byte[] 64
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:WMS_JWT_SECRET = [Convert]::ToBase64String($bytes)
mvn -DskipTests package
java -jar target/wms-0.0.1-SNAPSHOT.jar
```

首次启动时为 `admin` 设置至少 12 个字符且不超过 72 个 UTF-8 字节的密码。仅当数据库中的密码仍是初始化标记时才会生效。后续启动无需再次配置初始密码。生成新的 JWT 密钥会使旧令牌失效。后端默认仅监听本机 8081 端口。

### 3. 启动前端

另开终端，在项目根目录执行以下命令。

```powershell
cd frontend
npm ci --registry=https://registry.npmjs.org
npm run dev
```

访问 [本地演示页面](http://127.0.0.1:3002)，用 `admin` 和首次启动时设置的密码登录。Vite 将 `/api` 请求代理至本地后端。新数据库没有业务数据，登录后可先创建仓库与商品资料。

## 验证范围

已在 Windows 环境完成 JDK 21 后端打包、Node.js 24 前端构建，并在独立 MySQL 8.0.12 实例中验证建表、首次登录和携带令牌请求看板统计接口。未执行完整的入库、出库和并发库存测试。项目用于课程展示，建议仅在本地使用模拟数据运行。
