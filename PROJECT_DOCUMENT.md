# 电商购物车系统 - 项目文档

## 一、项目概述

本项目是一个前后端分离的电商购物车系统，包含商品浏览、购物车管理、订单创建等核心功能。

### 技术栈

**后端：**
- Spring Boot 2.7.18
- MyBatis Plus 3.5.5
- MySQL 8.0
- 雪花算法（订单号生成）

**前端：**
- Vue 3.4
- Vite 5.0
- Element Plus
- Pinia + Vue Router
- Axios

---

## 二、数据库表结构设计

### 1. 商品分类表 (product_category)

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 分类ID | PRIMARY KEY |
| parent_id | BIGINT | 父分类ID | 默认0表示顶级分类 |
| name | VARCHAR(50) | 分类名称 | NOT NULL |
| icon | VARCHAR(255) | 分类图标 | |
| sort | INT | 排序 | 默认0 |
| status | TINYINT | 状态 | 0-禁用, 1-启用 |
| create_time | DATETIME | 创建时间 | |
| update_time | DATETIME | 更新时间 | |
| deleted | TINYINT | 逻辑删除 | 0-未删除, 1-已删除 |

### 2. 商品表 (product)

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 商品ID | PRIMARY KEY |
| category_id | BIGINT | 分类ID | NOT NULL |
| name | VARCHAR(100) | 商品名称 | NOT NULL |
| image | VARCHAR(255) | 商品图片 | |
| images | TEXT | 商品图片集 | JSON格式 |
| description | TEXT | 商品描述 | |
| price | DECIMAL(10,2) | 商品价格 | NOT NULL |
| stock | INT | 库存数量 | NOT NULL DEFAULT 0 |
| spec | VARCHAR(100) | 商品规格 | |
| status | TINYINT | 状态 | 0-下架, 1-上架 |
| create_time | DATETIME | 创建时间 | |
| update_time | DATETIME | 更新时间 | |
| deleted | TINYINT | 逻辑删除 | 0-未删除, 1-已删除 |

### 3. 购物车表 (cart)

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 购物车ID | PRIMARY KEY |
| user_id | BIGINT | 用户ID | NOT NULL |
| product_id | BIGINT | 商品ID | NOT NULL |
| spec | VARCHAR(100) | 商品规格 | |
| quantity | INT | 商品数量 | NOT NULL DEFAULT 1 |
| selected | TINYINT | 是否选中 | 0-未选中, 1-选中 |
| create_time | DATETIME | 创建时间 | |
| update_time | DATETIME | 更新时间 | |
| deleted | TINYINT | 逻辑删除 | 0-未删除, 1-已删除 |

**唯一索引：** uk_user_product(user_id, product_id, spec) - 同一用户同一商品同一规格只能有一条记录

### 4. 收货地址表 (user_address)

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 地址ID | PRIMARY KEY |
| user_id | BIGINT | 用户ID | NOT NULL |
| receiver | VARCHAR(50) | 收货人 | NOT NULL |
| phone | VARCHAR(20) | 手机号 | NOT NULL |
| province | VARCHAR(50) | 省份 | NOT NULL |
| city | VARCHAR(50) | 城市 | NOT NULL |
| district | VARCHAR(50) | 区县 | NOT NULL |
| detail_address | VARCHAR(255) | 详细地址 | NOT NULL |
| is_default | TINYINT | 是否默认 | 0-否, 1-是 |
| create_time | DATETIME | 创建时间 | |
| update_time | DATETIME | 更新时间 | |
| deleted | TINYINT | 逻辑删除 | 0-未删除, 1-已删除 |

### 5. 订单表 (`order`)

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 订单ID | PRIMARY KEY |
| order_no | VARCHAR(32) | 订单号 | UNIQUE NOT NULL（雪花算法生成） |
| user_id | BIGINT | 用户ID | NOT NULL |
| address_id | BIGINT | 收货地址ID | NOT NULL |
| receiver | VARCHAR(50) | 收货人 | NOT NULL |
| phone | VARCHAR(20) | 手机号 | NOT NULL |
| address | VARCHAR(500) | 收货地址 | NOT NULL |
| total_amount | DECIMAL(10,2) | 订单总金额 | NOT NULL |
| pay_amount | DECIMAL(10,2) | 实付金额 | NOT NULL |
| pay_type | TINYINT | 支付方式 | 1-支付宝, 2-微信 |
| status | TINYINT | 订单状态 | 见订单状态说明 |
| remark | VARCHAR(500) | 订单备注 | |
| expire_time | DATETIME | 过期时间 | 30分钟后自动取消 |
| pay_time | DATETIME | 支付时间 | |
| ship_time | DATETIME | 发货时间 | |
| finish_time | DATETIME | 完成时间 | |
| cancel_time | DATETIME | 取消时间 | |
| create_time | DATETIME | 创建时间 | |
| update_time | DATETIME | 更新时间 | |
| deleted | TINYINT | 逻辑删除 | 0-未删除, 1-已删除 |

### 6. 订单项表 (order_item)

| 字段名 | 类型 | 说明 | 约束 |
|--------|------|------|------|
| id | BIGINT | 订单项ID | PRIMARY KEY |
| order_id | BIGINT | 订单ID | NOT NULL |
| product_id | BIGINT | 商品ID | NOT NULL |
| product_name | VARCHAR(100) | 商品名称 | NOT NULL |
| product_image | VARCHAR(255) | 商品图片 | |
| spec | VARCHAR(100) | 商品规格 | |
| price | DECIMAL(10,2) | 商品单价 | NOT NULL |
| quantity | INT | 商品数量 | NOT NULL |
| total_price | DECIMAL(10,2) | 商品总价 | NOT NULL |
| create_time | DATETIME | 创建时间 | |

---

## 三、订单状态流转图

```
                  ┌──────────────┐
                  │   待支付     │ ←──────┐
                  │      1       │        │
                  └──────┬───────┘        │
                         │                │
              支付成功   │                │ 超时/手动取消
                         │                │
                  ┌──────▼───────┐  ┌─────┴───────┐
                  │   已支付     │  │   已取消     │
                  │      2       │  │      6       │
                  └──────┬───────┘  └─────────────┘
                         │
              商家发货   │
                         │
                  ┌──────▼───────┐
                  │   待发货     │
                  │      3       │
                  └──────┬───────┘
                         │
              商品出库   │
                         │
                  ┌──────▼───────┐
                  │   已发货     │
                  │      4       │
                  └──────┬───────┘
                         │
              确认收货   │
                         │
                  ┌──────▼───────┐
                  │   已完成     │
                  │      5       │
                  └──────────────┘
```

**状态说明：**
- **待支付(1)**: 订单创建成功，等待用户支付
- **已支付(2)**: 用户支付成功
- **待发货(3)**: 商家准备发货中
- **已发货(4)**: 商品已发出，等待收货
- **已完成(5)**: 用户确认收货，订单完成
- **已取消(6)**: 订单取消（30分钟未支付自动取消或用户手动取消）

---

## 四、API 接口文档

### 1. 商品分类接口

#### 获取分类树
- **接口地址：** `GET /api/categories/tree`
- **说明：** 获取多级分类树结构
- **返回示例：**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "name": "数码电器",
      "parentId": 0,
      "children": [
        {
          "id": 4,
          "name": "手机数码",
          "parentId": 1,
          "children": []
        }
      ]
    }
  ]
}
```

### 2. 商品接口

#### 商品分页查询
- **接口地址：** `GET /api/products/page`
- **请求参数：**
  | 参数名 | 类型 | 必填 | 说明 |
  |--------|------|------|------|
  | keyword | String | 否 | 搜索关键词 |
  | categoryId | Long | 否 | 分类ID |
  | pageNum | Integer | 否 | 页码，默认1 |
  | pageSize | Integer | 否 | 每页数量，默认12 |

#### 商品详情
- **接口地址：** `GET /api/products/{id}`
- **说明：** 获取单个商品详情信息

### 3. 购物车接口

#### 获取购物车列表
- **接口地址：** `GET /api/cart/list`

#### 计算选中商品总价
- **接口地址：** `GET /api/cart/total`

#### 添加商品到购物车
- **接口地址：** `POST /api/cart/add`
- **请求参数：**
  ```json
  {
    "productId": 1,
    "spec": "256GB",
    "quantity": 1
  }
  ```

#### 修改购物车
- **接口地址：** `PUT /api/cart/update`
- **请求参数：**
  ```json
  {
    "cartId": 1,
    "quantity": 2,
    "selected": 1
  }
  ```

#### 删除购物车商品
- **接口地址：** `DELETE /api/cart/{cartId}`

#### 全选/取消全选
- **接口地址：** `PUT /api/cart/select-all`
- **请求参数：** `{ "selected": 1 }` 1-全选，0-取消全选

### 4. 订单接口

#### 创建订单
- **接口地址：** `POST /api/orders/create`
- **请求参数：**
  ```json
  {
    "addressId": 1,
    "payType": 1,
    "remark": "请尽快发货"
  }
  ```

#### 订单列表
- **接口地址：** `GET /api/orders/page`
- **请求参数：** status(可选) - 按状态筛选

#### 订单详情
- **接口地址：** `GET /api/orders/{id}`

#### 取消订单
- **接口地址：** `PUT /api/orders/cancel/{id}`
- **说明：** 只有待支付状态的订单可取消

### 5. 收货地址接口

#### 地址列表
- **接口地址：** `GET /api/addresses/list`

#### 地址详情
- **接口地址：** `GET /api/addresses/{id}`

#### 新增地址
- **接口地址：** `POST /api/addresses/add`
- **请求参数：** 收货人、手机号、省市区、详细地址、是否默认

#### 编辑地址
- **接口地址：** `PUT /api/addresses/update`

#### 删除地址
- **接口地址：** `DELETE /api/addresses/{id}`

#### 设置默认地址
- **接口地址：** `PUT /api/addresses/default/{id}`

---

## 五、前后端交互流程

### 1. 购物流程

```
用户浏览商品
      ↓
点击商品进入详情页
      ↓
选择数量 → 加入购物车
      ↓
进入购物车 → 勾选商品
      ↓
去结算 → 选择收货地址
      ↓
确认订单信息 → 提交订单
      ↓
订单创建成功 ← 扣减库存 ← 清空购物车
      ↓
待支付状态（30分钟有效期）
      ↓
支付完成 → 订单状态变为"已支付"
```

### 2. 取消订单流程

```
触发取消（手动/超时）
      ↓
校验订单状态（仅待支付可取消）
      ↓
恢复商品库存
      ↓
更新订单状态为"已取消"
      ↓
记录取消时间
```

---

## 六、项目启动说明

### 后端启动

1. 创建MySQL数据库并执行初始化脚本：
   `src/main/resources/sql/init.sql`

2. 修改数据库配置：
   `src/main/resources/application.yml`

3. 启动Spring Boot应用：
   `ShoppingCartApplication.java`

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

访问：http://localhost:3000

---

## 七、核心业务约束

1. **购物车约束：**
   - 同一用户同一商品同一规格在购物车中只能有一条记录
   - 购物车商品数量不能超过库存数量

2. **订单约束：**
   - 订单金额精确到分，使用BigDecimal类型
   - 订单号使用雪花算法生成，保证全局唯一
   - 待支付订单30分钟后自动取消
   - 已取消订单不可恢复
   - 仅待支付状态订单可取消

3. **库存约束：**
   - 创建订单时扣减库存
   - 取消订单时恢复库存
   - 库存不足时禁止下单
