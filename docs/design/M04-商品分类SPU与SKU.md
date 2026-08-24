# M04 商品分类、SPU 与 SKU

> Phase：1｜优先级：P0｜依赖：M01、M03、M13

## 1. 模块边界

负责分类、SPU、规格、SKU、商品媒体关联和发布状态。不直接修改库存数量，不负责首页编排、购物车和订单快照。

## 2. 领域模型

### Product

- 状态：`DRAFT/PUBLISHED/OFF_SHELF/ARCHIVED`。
- 字段：标题、副标题、分类、品牌文本、详情、售后说明、主图、排序、发布时间、版本。

### ProductSku

- 字段：SKU 编码、规格组合、销售价分、划线价分、重量克、状态、版本。
- SKU 编码全局唯一；规格组合在同一商品内唯一。

### Category

- 初版支持两级分类。
- 归档分类前必须处理仍在售商品，不能产生悬挂分类。

## 3. 数据表

- `category(id, parent_id, name, sort, status, version)`。
- `product(id, product_no, category_id, title, subtitle, description_html, status, main_file_id, version, ...)`。
- `product_image(product_id, file_id, image_type, sort)`。
- `product_attribute(product_id, name, sort)`。
- `product_attribute_value(attribute_id, value, sort)`。
- `product_sku(product_id, sku_code, spec_json, sale_price_cent, list_price_cent, weight_gram, status, version)`。

索引：商品状态/分类/排序组合索引、SKU 编码唯一索引。详情 HTML 写入前白名单清洗。

## 4. 用例

- 创建/编辑分类，调整排序和状态。
- 创建商品草稿，维护基础信息、图片、规格和 SKU。
- 发布前验证完整性。
- 上下架和归档。
- 查询商品详情快照，供购物车、结算和订单模块调用。

## 5. API 草案

### App API

- `GET /api/app/v1/products/{productNo}`。
- `GET /api/app/v1/products/{productNo}/skus`。
- `GET /api/app/v1/categories`。

### Admin API

- `GET/POST/PATCH /products`、`/products/{id}`。
- `POST /api/admin/v1/products/{id}/publish`。
- `POST /api/admin/v1/products/{id}/off-shelf`。
- `POST /api/admin/v1/products/{id}/archive`。
- `PUT /api/admin/v1/products/{id}/skus`。
- `GET/POST/PATCH /categories`。

## 6. 发布校验

- 标题、分类、主图和详情满足最小要求。
- 至少一个启用 SKU。
- 销售价大于等于 0，划线价不得低于销售价。
- SKU 规格组合完整且不重复。
- 关联文件均为已验证、可公开的商品图片。
- 库存记录已由 M05 初始化。

## 7. 一致性规则

- 编辑商品使用 `version` 乐观锁，避免两个运营人员覆盖。
- 已发布商品修改价格立即影响新结算，但不修改历史订单。
- 归档为不可逆业务动作；数据库记录保留。
- 商品公开查询只返回 `PUBLISHED` 且 SKU 可用的数据。

## 8. 权限与安全

- `product:read`、`product:write`、`product:publish` 分离。
- description 采用 HTML 白名单，禁止脚本、事件属性、iframe 和危险 URL。
- 排序字段使用服务端枚举，不接受任意 SQL 字段名。
- 商品复制只复制业务字段，不复制库存、销量和内部审计信息。

## 9. 测试设计

- 草稿缺字段不能发布。
- 重复 SKU 组合、重复 SKU 编码被拒绝。
- 并发编辑触发版本冲突。
- 下架商品的公开接口返回 404，但历史订单仍正常展示快照。
- 富文本 XSS 样本被清洗。

## 10. 待确认项

- 商品最多支持几个规格维度；建议初版最多 3 个。
- 是否需要品牌实体；初版可只保存品牌展示文本。
- 商品详情使用富文本还是结构化组件；建议先富文本白名单。
