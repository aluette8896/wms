SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS=0;
CREATE TABLE `customer`  (
  `id` bigint(20) NOT NULL COMMENT '客户表',
  `code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户编号',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户名',
  `customer_level` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户级别,参考sys_dict中的customer_level属性值',
  `customer_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户状态，参考sys_dict中的customer_status属性值',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电话号码',
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'E-Mail',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址',
  `city` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市',
  `province` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省份',
  `zipcode` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮编',
  `business_intro` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主营业务',
  `is_enabled` tinyint(1) NULL DEFAULT 1 COMMENT '激活状态：激活（1）,否则（0）;缺省为1',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `inbound`  (
  `id` bigint(20) NOT NULL,
  `inbound_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '入库单号',
  `supplier_id` bigint(20) NOT NULL COMMENT '供应商id，关联customer表',
  `supplier_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '供应商名称',
  `supplier_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '供应商电话',
  `supplier_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '供应商编码',
  `supplier_contact` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '供应商联系人',
  `warehouse_id` bigint(20) NULL DEFAULT NULL COMMENT '仓库id',
  `estimated_arrival_time` datetime(3) NULL DEFAULT NULL COMMENT '预计到达时间',
  `inbound_date` datetime(3) NULL DEFAULT NULL COMMENT '实际入库日期',
  `inbound_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '入库状态：待创建，进行中，已完成，已作废',
  `inbound_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '入库类型：采购入库、退货入库等',
  `remark` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '备注信息',
  `attachment_urls` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '附件URL列表，用逗号分隔',
  `create_time` datetime(3) NULL DEFAULT NULL COMMENT '创建时间',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建者id',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '修改者id',
  `update_time` datetime(3) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_inbound_no` (`inbound_no`) USING BTREE,
  INDEX `idx_supplier_id` (`supplier_id`) USING BTREE,
  INDEX `idx_warehouse_id` (`warehouse_id`) USING BTREE,
  INDEX `idx_inbound_date` (`inbound_date`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `inbound_details`  (
  `id` bigint(20) NOT NULL COMMENT '注意，该表存储入库时sku对应的入库信息，包括批号，数量，生产日期等',
  `inbound_id` bigint(20) NOT NULL COMMENT '入库单id',
  `sku_id` bigint(20) NULL DEFAULT NULL COMMENT '产品sku id',
  `batch_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品批号no',
  `production_date` date NULL DEFAULT NULL COMMENT '生产日期(年月日)',
  `product_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品状态，参考sys_dict',
  `storage_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品单位，参考sys_dict',
  `to_received_qty` decimal(20, 2) NULL DEFAULT NULL COMMENT '应收数量',
  `received_qty` decimal(20, 2) NULL DEFAULT NULL COMMENT '实收数量',
  `weight_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '重量单位',
  `total_weight` decimal(20, 2) NULL DEFAULT NULL COMMENT '总重量',
  `pallet_count` int(10) NULL DEFAULT NULL COMMENT '所需托盘数量',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_inbound_id`(`inbound_id`) USING BTREE COMMENT '入库单id索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `inbound_receiving_task`  (
  `id` bigint(20) NOT NULL COMMENT '注意：一条入库详情对应一个sku商品，一个SKU商品可以对应多个收货任务，即多个托盘来收货。',
  `inbound_details_id` bigint(20) NOT NULL COMMENT '入库单详情id',
  `pallet_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '托盘名,例如 “PLT#1\"',
  `to_received_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '应收数量',
  `received_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '实收数量',
  `task_status` tinyint(4) NULL DEFAULT NULL COMMENT '任务完成状态',
  `bin_id` bigint(20) NULL DEFAULT NULL COMMENT '入库库位Id，外键关联warehouse_bin表',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人id',
  `operation_time` datetime(3) NULL DEFAULT NULL COMMENT '操作时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_inbound_details_id`(`inbound_details_id`) USING BTREE COMMENT '入库详情id索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `inventory_batch`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'sku, batch_no, in warehouse: 描述在各仓库中，sku在各batch_no的存储情况',
  `warehouse_id` bigint(20) NOT NULL COMMENT '仓库id',
  `sku_id` bigint(20) NOT NULL COMMENT 'SKU id',
  `batch_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '入库的批号',
  `total_qty` decimal(20, 2) UNSIGNED ZEROFILL NULL DEFAULT NULL COMMENT '本批次的总数量',
  `available_qty` decimal(20, 2) NULL DEFAULT NULL COMMENT '本批次的可用数量',
  `frozen_qty` decimal(20, 2) NULL DEFAULT NULL COMMENT '本批次的冻结数量',
  `fda_hold` tinyint(1) NULL DEFAULT 0 COMMENT 'fda hold 是否被海关扣压: 默认0；否则1',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_sku_batch`(`sku_id`, `batch_no`) USING BTREE COMMENT 'sku+批号联合索引'
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `inventory_bin`  (
  `id` bigint(20) UNSIGNED ZEROFILL NOT NULL COMMENT '此表为 库位与sku，batch_no之间的关联表: 描述该库位上，该批次的sku对应的库存情况',
  `bin_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '库位id, 库位表外键，关联warehouse_bin表',
  `batch_id` bigint(20) NOT NULL COMMENT '批次id, 关联inventory_batch表',
  `product_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品状态：合格或不合格，具体值参考sys_dict',
  `total_qty` decimal(20, 2) NULL DEFAULT NULL COMMENT '库位中该批次产品存储的总数',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_batch_id`(`batch_id`) USING BTREE COMMENT '批次id索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `inventory_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录库存库位的变化流水',
  `bin_id` bigint(20) NULL DEFAULT NULL COMMENT '库存库位id, 外键关联inventory_bin表',
  `before_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '变更前数量',
  `after_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '变更后数量',
  `diff_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '变更数量',
  `inventory_op_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '库存操作类型, 参考sys_dict表',
  `related_order_id` bigint(20) NULL DEFAULT NULL COMMENT '关联单据id，例如出库单或入库单',
  `operation_date` datetime(3) NULL DEFAULT NULL COMMENT '操作时间',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人员id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_bin_id`(`bin_id`) USING BTREE COMMENT '库位id索引'
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '库存记录' ROW_FORMAT = DYNAMIC;

CREATE TABLE `inventory_summary`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `sku_id` bigint(20) NULL DEFAULT NULL COMMENT '规格ID',
  `total_qty` decimal(20, 2) NULL DEFAULT NULL COMMENT '库存总数量',
  `available_qty` decimal(20, 2) NULL DEFAULT NULL COMMENT '库存可用总数',
  `frozen_qty` decimal(20, 2) NULL DEFAULT NULL COMMENT '库存冻结总数',
  `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_sku_id`(`sku_id`) USING BTREE COMMENT 'sku id索引'
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '库存表' ROW_FORMAT = DYNAMIC;

CREATE TABLE `outbound`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '出库单表',
  `outbound_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '出库单号',
  `warehouse_id` bigint(20) NOT NULL COMMENT '出库仓库',
  `outbound_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '出库状态，参考sys_dict表',
  `customer_id` bigint(20) NULL DEFAULT NULL COMMENT '客户，关联customer表',
  `customer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户名称',
  `customer_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '客户电话',
  `outbound_status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '出库状态：待创建，进行中，已完成，已作废',
  `create_by` bigint(20) NULL DEFAULT NULL COMMENT '创建者id,外键关联sys_user',
  `create_time` datetime(3) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` bigint(20) NULL DEFAULT NULL COMMENT '修改者id',
  `update_time` datetime(3) NULL DEFAULT NULL COMMENT '修改时间',
  `outbound_date` date NULL DEFAULT NULL COMMENT '出货日期',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_outbound_no` (`outbound_no`) USING BTREE,
  INDEX `idx_customer_id`(`customer_id`) USING BTREE COMMENT '客户id索引'
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `outbound_details`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '出库单详情',
  `outbound_id` bigint(20) NOT NULL COMMENT '出库单id, 关联outbound表',
  `sku_id` bigint(20) NOT NULL COMMENT '出库产品sku id,关联prod_sku表',
  `out_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '出库数量',
  `qty_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '出库数量单位，参考sys_dict中的storage_unit属性值',
  `out_weight` decimal(10, 2) NULL DEFAULT NULL COMMENT '出库重量',
  `non_standard_weight` decimal(10, 2) NULL DEFAULT NULL COMMENT '非标品重量，针对非整箱出库',
  `weight_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '出库重量单位，参考sys_dict中的weight_unit属性值',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_outbound_id`(`outbound_id`) USING BTREE COMMENT '出库单id索引'
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `outbound_picking_task`  (
  `id` bigint(20) NOT NULL COMMENT '拣货任务表，实现出库，并详细记录从哪个库位出了哪个sku的哪个批次的货。',
  `outbound_details_id` bigint(20) NULL DEFAULT NULL COMMENT '出库详情id，对应一个sku',
  `inventory_bin_id` bigint(20) NULL DEFAULT NULL COMMENT '出库库存库位id, 对应着可以出库的sku',
  `pallet_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '托盘名字，如果需要托盘，则需要设置托盘名字',
  `task_status` tinyint(1) NULL DEFAULT NULL COMMENT '任务状态',
  `to_picked_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '计划出库数量',
  `picked_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '实际出库数量',
  `qty_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '出库单位，参考sys_dict中的storage_type',
  `operation_time` datetime(3) NULL DEFAULT NULL COMMENT '操作时间',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作员id',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注，如果作废，可以备注失败原因。',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_outbound_details_id`(`outbound_details_id`) USING BTREE COMMENT '出库详情id索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `picking_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '拣货记录id',
  `picking_task_id` bigint(20) NULL DEFAULT NULL COMMENT '拣货任务id，关联outbound_picking_task表',
  `outbound_id` bigint(20) NULL DEFAULT NULL COMMENT '出库单id，关联outbound表',
  `outbound_detail_id` bigint(20) NULL DEFAULT NULL COMMENT '出库单详情id，关联outbound_details表',
  `sku_id` bigint(20) NULL DEFAULT NULL COMMENT '产品sku id，关联prod_sku表',
  `sku_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'SKU编码',
  `sku_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'SKU名称',
  `pick_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '计划拣货数量',
  `actual_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '实际拣货数量',
  `warehouse_id` bigint(20) NULL DEFAULT NULL COMMENT '仓库id',
  `zone_id` bigint(20) NULL DEFAULT NULL COMMENT '库区id',
  `rack_id` bigint(20) NULL DEFAULT NULL COMMENT '货架id',
  `bin_id` bigint(20) NULL DEFAULT NULL COMMENT '库位id',
  `bin_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '库位编码',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批次号',
  `picker` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拣货员',
  `pick_time` datetime(3) NULL DEFAULT NULL COMMENT '拣货时间',
  `status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '拣货状态：待拣货、拣货中、已完成、已取消',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_picking_task_id` (`picking_task_id`) USING BTREE,
  INDEX `idx_outbound_id` (`outbound_id`) USING BTREE,
  INDEX `idx_sku_id` (`sku_id`) USING BTREE,
  INDEX `idx_bin_id` (`bin_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `prod_category`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '类别id',
  `parent_id` bigint(20) NULL DEFAULT 0 COMMENT '父类型id',
  `category_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '类型名称',
  `order_num` int(11) NULL DEFAULT 0 COMMENT '显示顺序',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '1' COMMENT '类型状态（0停用 1正常）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id`) USING BTREE COMMENT '父分类id索引'
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '物料类型表' ROW_FORMAT = DYNAMIC;

CREATE TABLE `prod_sku`  (
  `id` bigint(20) NOT NULL COMMENT '自增长',
  `sku_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `prod_name_eng` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '产品名（英文)',
  `prod_name_chn` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '产品名（中文)',
  `category_id` bigint(20) NULL DEFAULT NULL COMMENT '三级分类id',
  `second_category_id` bigint(20) NULL DEFAULT NULL COMMENT '二级分类id',
  `first_category_id` bigint(20) NULL DEFAULT NULL COMMENT '一级分类id',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品图片地址',
  `outer_image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品外包装图片地址',
  `inner_image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品内包装图片地址',
  `is_enabled` tinyint(1) NULL DEFAULT NULL COMMENT '是否可用',
  `sale_storage_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '价格单位，关联sys_dict字典中的storage_unit属性，例如磅，箱',
  `storage_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '库存单位，关联sys_dict字典中的存储单位',
  `conversion_storage_to_sale_unit` decimal(10, 2) NULL DEFAULT NULL COMMENT '库存单位到价格单位的转换',
  `pallet_storage_capacity` decimal(10, 2) NULL DEFAULT NULL COMMENT '托盘容量，即一个托盘能存放多少库存单位的产品',
  `cost` decimal(10, 2) NULL DEFAULT NULL COMMENT '成本价',
  `weight` decimal(10, 3) NULL DEFAULT NULL COMMENT '重量',
  `volume` decimal(10, 3) NULL DEFAULT NULL COMMENT '体积',
  `prod_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产品类型，关联sys_dict字典中的product_type',
  `storage_type_id` bigint(20) NULL DEFAULT NULL COMMENT '存放类型id',
  `origin` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '产地',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `update_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category_id`(`category_id`) USING BTREE COMMENT '分类id索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `prod_storage_type`  (
  `id` bigint(20) NOT NULL,
  `storage_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '存放类型',
  `validity_days` int(11) NULL DEFAULT NULL COMMENT '保质期（天）',
  `alert_days` int(11) NULL DEFAULT NULL COMMENT '预警天数',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `prod_tag`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tag_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '标签名称',
  `is_inventory_alert_enabled` tinyint(1) NULL DEFAULT NULL COMMENT '启用库存预警',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建者',
  `create_time` datetime(3) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '更新者',
  `update_time` datetime(3) NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '商品品牌表' ROW_FORMAT = DYNAMIC;

CREATE TABLE `prod_tag_sku`  (
  `id` bigint(20) NOT NULL,
  `tag_id` bigint(20) NOT NULL COMMENT 'tag_id',
  `sku_id` bigint(20) NULL DEFAULT NULL COMMENT 'sku_id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_tag_sku`(`tag_id`, `sku_id`) USING BTREE COMMENT '标签+sku联合索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `product_edit_history`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '编辑历史id',
  `sku_id` bigint(20) NULL DEFAULT NULL COMMENT '产品sku id，关联prod_sku表',
  `field` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改的字段',
  `old_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '旧值',
  `new_value` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '新值',
  `operation_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作类型：新增、修改、删除',
  `operator` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '操作人',
  `operation_time` datetime(3) NULL DEFAULT NULL COMMENT '操作时间',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_sku_id` (`sku_id`) USING BTREE,
  INDEX `idx_operation_time` (`operation_time`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `putaway_strategy`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '策略id',
  `strategy_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略编码',
  `strategy_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略名称',
  `strategy_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略类型',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略描述',
  `priority` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '优先级',
  `is_active` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否启用',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime(3) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime(3) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_strategy_code` (`strategy_code`) USING BTREE,
  INDEX `idx_strategy_type` (`strategy_type`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `receiving_record`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '收货记录id',
  `receiving_task_id` bigint(20) NULL DEFAULT NULL COMMENT '收货任务id，关联inbound_receiving_task表',
  `inbound_id` bigint(20) NULL DEFAULT NULL COMMENT '入库单id，关联inbound表',
  `inbound_detail_id` bigint(20) NULL DEFAULT NULL COMMENT '入库单详情id，关联inbound_details表',
  `sku_id` bigint(20) NULL DEFAULT NULL COMMENT '产品sku id，关联prod_sku表',
  `sku_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'SKU编码',
  `sku_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'SKU名称',
  `receive_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '计划收货数量',
  `actual_qty` decimal(10, 2) NULL DEFAULT NULL COMMENT '实际收货数量',
  `warehouse_id` bigint(20) NULL DEFAULT NULL COMMENT '仓库id',
  `zone_id` bigint(20) NULL DEFAULT NULL COMMENT '库区id',
  `rack_id` bigint(20) NULL DEFAULT NULL COMMENT '货架id',
  `bin_id` bigint(20) NULL DEFAULT NULL COMMENT '库位id',
  `bin_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '库位编码',
  `batch_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批次号',
  `receiver` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收货员',
  `receive_time` datetime(3) NULL DEFAULT NULL COMMENT '收货时间',
  `status` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '收货状态：待收货、收货中、已完成、已取消',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_receiving_task_id` (`receiving_task_id`) USING BTREE,
  INDEX `idx_inbound_id` (`inbound_id`) USING BTREE,
  INDEX `idx_sku_id` (`sku_id`) USING BTREE,
  INDEX `idx_bin_id` (`bin_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `supplier`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '供应商id',
  `supplier_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '供应商编码',
  `supplier_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '供应商名称',
  `supplier_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '供应商级别',
  `supplier_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '供应商状态',
  `contact_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市',
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '省份',
  `zipcode` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮编',
  `business_scope` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '经营范围',
  `is_enabled` tinyint(1) NULL DEFAULT NULL COMMENT '是否启用',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_supplier_code` (`supplier_code`) USING BTREE,
  INDEX `idx_supplier_name` (`supplier_name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `unit`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '单位id',
  `unit_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位编码',
  `unit_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位名称',
  `unit_symbol` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位符号',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '单位描述',
  `is_active` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否启用',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime(3) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime(3) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_unit_code` (`unit_code`) USING BTREE,
  INDEX `idx_unit_name` (`unit_name`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `sys_dict`  (
  `id` bigint(20) NOT NULL,
  `dict_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典类型',
  `dict_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '字典选项编码',
  `dict_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '字典选项名',
  `sort` int(4) NULL DEFAULT NULL COMMENT '显示时的顺序',
  `is_enable` tinyint(1) NOT NULL COMMENT '是否启用',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_dict_type`(`dict_type`) USING BTREE COMMENT '字典类型索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `sys_menu`  (
  `menu_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `menu_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '菜单名称',
  `parent_id` bigint(20) NULL DEFAULT 0 COMMENT '父菜单ID',
  `order_num` int(4) NULL DEFAULT 0 COMMENT '显示顺序',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '路由地址',
  `menu_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '菜单类型（M目录 C菜单 F按钮）',
  `visible` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '显示状态（0显示 1隐藏）',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '菜单状态（0正常 1停用）',
  `perms` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限标识',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '#' COMMENT '菜单图标',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '备注',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '菜单权限表' ROW_FORMAT = DYNAMIC;

CREATE TABLE `sys_role`  (
  `role_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色权限字符串',
  `role_sort` int(4) NOT NULL COMMENT '显示顺序',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '角色状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色信息表' ROW_FORMAT = DYNAMIC;

CREATE TABLE `sys_role_menu`  (
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `menu_id` bigint(20) NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色和菜单关联表' ROW_FORMAT = DYNAMIC;

CREATE TABLE `sys_user`  (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `family_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户姓',
  `given_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户名',
  `nick_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户昵称',
  `user_type` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT 'sys_user' COMMENT '用户类型（类似部门）',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '用户邮箱',
  `phonenumber` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '手机号码',
  `sex` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '用户性别（0男 1女 2未知）',
  `avatar` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '头像地址',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '密码',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '帐号状态（0正常 1停用）',
  `del_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '0' COMMENT '删除标志（0代表存在 2代表删除）',
  `login_ip` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '最后登录IP',
  `login_date` datetime(0) NULL DEFAULT NULL COMMENT '最后登录时间',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '创建者',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '更新者',
  `update_time` datetime(0) NULL DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户信息表' ROW_FORMAT = DYNAMIC;

CREATE TABLE `sys_user_role`  (
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`, `role_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户和角色关联表' ROW_FORMAT = DYNAMIC;

CREATE TABLE `warehouse`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `warehouse_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编号',
  `warehouse_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '名称',
  `length` decimal(10, 3) NULL DEFAULT NULL COMMENT '长度（M）',
  `width` decimal(10, 3) NULL DEFAULT NULL COMMENT '宽（M)',
  `is_active` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否可用：可用（1）；不可用（0）',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '地址',
  `city` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '城市',
  `state` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '州或省',
  `postal_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮编',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `order_num` bigint(20) NULL DEFAULT 0 COMMENT '排序',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime(3) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime(3) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '仓库' ROW_FORMAT = DYNAMIC;

CREATE TABLE `warehouse_bin`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '库位id',
  `bin_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '库位名',
  `warehouse_id` bigint(20) NULL DEFAULT NULL COMMENT '仓库id',
  `zone_id` bigint(20) NULL DEFAULT NULL COMMENT '库区id',
  `on_zoom_level` int(11) NULL DEFAULT NULL COMMENT '所在库区的层数',
  `rack_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '货架类型',
  `bin_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '库位类型',
  `maximum_capcity` decimal(10, 3) NULL DEFAULT NULL COMMENT '最大单库位容量',
  `capcity_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '库位容量单位',
  `maximum_volume` decimal(10, 3) NULL DEFAULT NULL COMMENT '最大单库位体积',
  `volume_unit` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '库位体积单位',
  `storage_rule` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '存放规则',
  `is_enabled` tinyint(1) NULL DEFAULT NULL COMMENT '是否可用',
  `low_storage_alert_rato` decimal(10, 2) NULL DEFAULT NULL COMMENT '低存储率提醒值（%）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_bin_name`(`bin_name`) USING BTREE COMMENT '库位名唯一索引',
  INDEX `idx_zone_bin`(`zone_id`) USING BTREE COMMENT '库区-库位关联索引'
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `warehouse_rack`  (
  `id` bigint(20) NOT NULL COMMENT '货架id',
  `rack_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '货架名',
  `warehouse_id` bigint(20) NULL DEFAULT NULL COMMENT '仓库id',
  `zone_id` bigint(20) NULL DEFAULT NULL COMMENT '所属货区id',
  `length` decimal(10, 3) NULL DEFAULT NULL COMMENT '货架长度',
  `width` decimal(10, 3) NULL DEFAULT NULL COMMENT '货架宽度',
  `rack_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '货架类型(参考sys_dict的rack_type)',
  `is_double` tinyint(1) NULL DEFAULT NULL COMMENT '双排货架',
  `position_in_double` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '双排位置（0内/1外，参考sys_dict）',
  `related_rack` bigint(20) NULL DEFAULT NULL COMMENT '关联货架（双排时）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_zone_rack`(`zone_id`) USING BTREE COMMENT '库区-货架关联索引'
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `warehouse_zone`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '库区id',
  `zone_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '库区编号',
  `zone_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '库区名',
  `internal_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '内部名称',
  `warehouse_id` bigint(20) NULL DEFAULT NULL COMMENT '仓库id',
  `layers` int(4) NULL DEFAULT NULL COMMENT '拥有的层数',
  `length` decimal(10, 3) NULL DEFAULT NULL COMMENT '长度',
  `width` decimal(10, 3) NULL DEFAULT NULL COMMENT '宽度',
  `is_enabled` tinyint(1) NULL DEFAULT NULL COMMENT '是否可用：1可用；0不可用',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_warehouse_zone`(`warehouse_id`) USING BTREE COMMENT '仓库-库区关联索引'
) ENGINE = InnoDB  CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;

CREATE TABLE `picking_strategy`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '策略id',
  `strategy_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略编码',
  `strategy_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略名称',
  `strategy_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略类型',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '策略描述',
  `priority` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '优先级',
  `is_active` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '是否启用',
  `create_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '创建人',
  `create_time` datetime(3) NULL DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '修改人',
  `update_time` datetime(3) NULL DEFAULT NULL COMMENT '修改时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_strategy_code` (`strategy_code`) USING BTREE,
  INDEX `idx_strategy_type` (`strategy_type`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = DYNAMIC;
INSERT INTO `sys_dict` VALUES (1, 'bin_type', '0', '存货库位', 0, 1, '库位类型');
INSERT INTO `sys_dict` VALUES (2, 'bin_type', '1', '拣货库位', 1, 1, '库位类型');
INSERT INTO `sys_dict` VALUES (3, 'bin_type', '2', '退货库位', 2, 1, NULL);
INSERT INTO `sys_dict` VALUES (4, 'storage_rule', '0', '单SKU存放', 0, 1, NULL);
INSERT INTO `sys_dict` VALUES (5, 'storage_rule', '1', 'SKU混放', 1, 1, NULL);
INSERT INTO `sys_dict` VALUES (6, 'rack_type', '0', '通用货架', 0, 1, NULL);
INSERT INTO `sys_dict` VALUES (7, 'rack_type', '1', '穿梭货架', 1, 1, NULL);
INSERT INTO `sys_dict` VALUES (8, 'weight_unit', '0', 'lb', 0, 1, NULL);
INSERT INTO `sys_dict` VALUES (9, 'weight_unit', '1', 'kg', 1, 1, NULL);
INSERT INTO `sys_dict` VALUES (10, 'weight_unit', '2', 't', 2, 1, NULL);
INSERT INTO `sys_dict` VALUES (11, 'volume_unit', '0', 'ft³', 0, 1, NULL);
INSERT INTO `sys_dict` VALUES (12, 'volume_unit', '1', 'cm³', 1, 1, NULL);
INSERT INTO `sys_dict` VALUES (13, 'position_in_double', '0', '内', 0, 1, NULL);
INSERT INTO `sys_dict` VALUES (14, 'position_in_double', '1', '外', 1, 1, NULL);
INSERT INTO `sys_dict` VALUES (15, 'storage_unit', '0', 'LB', 0, 1, '库存单位：磅');
INSERT INTO `sys_dict` VALUES (16, 'storage_unit', '1', 'CS', 1, 1, '库存单位：箱');
INSERT INTO `sys_dict` VALUES (17, 'product_type', '0', '普通商品', 0, 1, '商品类型');
INSERT INTO `sys_dict` VALUES (18, 'product_type', '1', '贵重商品', 1, 1, NULL);
INSERT INTO `sys_dict` VALUES (19, 'product_status', '0', '合格品', 0, 1, '产品质量状态');
INSERT INTO `sys_dict` VALUES (20, 'product_status', '1', '不合格', 1, 1, NULL);
INSERT INTO `sys_dict` VALUES (21, 'customer_level', '1', 'Lv1', 0, 1, '客户级别');
INSERT INTO `sys_dict` VALUES (22, 'customer_level', '2', 'Lv2', 1, 1, '客户级别');
INSERT INTO `sys_dict` VALUES (23, 'customer_level', '3', 'Lv3', 2, 1, '客户级别');
INSERT INTO `sys_dict` VALUES (24, 'inbound_status', '0', '待入库', 0, 1, '入库状态');
INSERT INTO `sys_dict` VALUES (25, 'inbound_status', '1', '进行中', 1, 1, NULL);
INSERT INTO `sys_dict` VALUES (26, 'inbound_status', '2', '已完成', 2, 1, NULL);
INSERT INTO `sys_dict` VALUES (27, 'inbound_status', '3', '已作废', 3, 1, NULL);
INSERT INTO `sys_dict` VALUES (28, 'outbound_status', '0', '待出库', 0, 1, '出库状态');
INSERT INTO `sys_dict` VALUES (29, 'outbound_status', '1', '进行中', 1, 1, NULL);
INSERT INTO `sys_dict` VALUES (30, 'outbound_status', '2', '已完成', 2, 1, NULL);
INSERT INTO `sys_dict` VALUES (31, 'outbound_status', '3', '已作废', 3, 1, NULL);
INSERT INTO `sys_dict` VALUES (32, 'inventory_op_type', 'IN', '入库', 0, 1, '库存操作类型');
INSERT INTO `sys_dict` VALUES (33, 'inventory_op_type', 'OUT', '出库', 1, 1, '库存操作类型');
INSERT INTO `sys_menu` VALUES (1, '系统管理', 0, 110, 'system', 'M', '1', '1', '', 'system', 'admin', '2024-06-13 16:06:26', 'admin', '2024-08-20 13:45:48', '系统管理目录');
INSERT INTO `sys_menu` VALUES (2, '系统监控', 0, 120, 'monitor', 'M', '1', '1', '', 'monitor', 'admin', '2024-06-13 16:06:26', 'admin', '2024-08-20 13:45:57', '系统监控目录');
INSERT INTO `sys_role` VALUES (1, '管理员', 'admin', 1, '0', '0', 'admin', '2024-01-01 00:00:00', 'admin', '2024-01-01 00:00:00', '系统管理员');
INSERT INTO `sys_role_menu` VALUES (1, 1);
INSERT INTO `sys_role_menu` VALUES (1, 2);
INSERT INTO sys_user (user_id,family_name,given_name,nick_name,password,status) VALUES (1,'Demo','Admin','admin','{uninitialized}','0');
INSERT INTO sys_user_role (user_id,role_id) VALUES (1,1);
SET FOREIGN_KEY_CHECKS=1;
