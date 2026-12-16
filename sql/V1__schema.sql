-- =============================================================
-- 二手集市 second_mall 建表脚本（Flyway V1）
-- 前置：CREATE DATABASE second_mall DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
-- 约束：数据库时区必须 UTC（my.cnf: default-time-zone='+00:00'）
-- 约定：无物理外键（应用层保证）；布尔列 is_xxx tinyint unsigned；金额 DECIMAL(12,2)
-- =============================================================

SET NAMES utf8mb4;
SET time_zone = '+00:00';

-- 1. 账号
CREATE TABLE user_account (
  id             bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_no        varchar(16)     NOT NULL COMMENT '业务号 U+8位，对外唯一标识',
  mobile         varchar(20)     NOT NULL COMMENT '手机号，唯一',
  password_hash  varchar(72)     NOT NULL COMMENT 'BCrypt 哈希',
  nickname       varchar(32)     NOT NULL DEFAULT '' COMMENT '昵称',
  avatar_url     varchar(255)    NULL COMMENT '头像 URL',
  role           tinyint unsigned NOT NULL DEFAULT 1 COMMENT 'UserRoleEnum: 1 USER, 2 ADMIN',
  status         tinyint unsigned NOT NULL DEFAULT 1 COMMENT 'UserStatusEnum: 1 NORMAL, 2 FROZEN, 3 CLOSED',
  last_login_time datetime       NULL COMMENT '最近登录时间(UTC)',
  is_deleted     tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否删除: 0 否, 1 是',
  create_time    datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间(UTC)',
  update_time    datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(UTC)',
  PRIMARY KEY (id),
  UNIQUE KEY uk_user_no (user_no),
  UNIQUE KEY uk_mobile (mobile),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='账号';

-- 2. 收货地址
CREATE TABLE user_address (
  id              bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  user_id         bigint unsigned NOT NULL COMMENT 'user_account.id',
  receiver_name   varchar(32)     NOT NULL COMMENT '收件人',
  receiver_mobile varchar(20)     NOT NULL COMMENT '收件手机号',
  province        varchar(32)     NOT NULL COMMENT '省',
  city            varchar(32)     NOT NULL COMMENT '市',
  district        varchar(32)     NOT NULL COMMENT '区县',
  detail          varchar(128)    NOT NULL COMMENT '详细地址',
  is_default      tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否默认: 0 否, 1 是',
  is_deleted      tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否删除: 0 否, 1 是',
  create_time     datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间(UTC)',
  update_time     datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(UTC)',
  PRIMARY KEY (id),
  KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收货地址';

-- 3. 分类（两级树）
CREATE TABLE category (
  id          bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键，一级 1-9，子类 11+',
  parent_id   bigint unsigned NOT NULL DEFAULT 0 COMMENT '父分类 id，0 为一级',
  name        varchar(32)     NOT NULL COMMENT '分类名',
  sort_no     int unsigned    NOT NULL DEFAULT 0 COMMENT '展示排序，升序',
  is_deleted  tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否删除: 0 否, 1 是',
  create_time datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间(UTC)',
  update_time datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(UTC)',
  PRIMARY KEY (id),
  KEY idx_parent_sort (parent_id, sort_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分类';

-- 4. 商品
CREATE TABLE item (
  id              bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  item_no         varchar(20)     NOT NULL COMMENT '业务号 IT+yyyyMMdd+6位',
  seller_id       bigint unsigned NOT NULL COMMENT '卖家 user_account.id',
  category_id     bigint unsigned NOT NULL COMMENT '二级分类 id',
  title           varchar(80)     NOT NULL COMMENT '标题 4-40 字符',
  description     varchar(2000)   NOT NULL DEFAULT '' COMMENT '描述 <=2000 字符',
  price           decimal(12,2)   NOT NULL COMMENT '一口价 0.01-50000.00',
  shipping_fee    decimal(12,2)   NOT NULL DEFAULT 0.00 COMMENT '运费 0.00-999.00，面交必为 0',
  trade_mode      tinyint unsigned NOT NULL COMMENT 'TradeModeEnum: 1 EXPRESS, 2 MEETUP',
  meetup_place    varchar(100)    NULL COMMENT '面交地点，MEETUP 必填',
  condition_level tinyint unsigned NOT NULL COMMENT 'ItemConditionEnum: 1-4',
  status          tinyint unsigned NOT NULL DEFAULT 1 COMMENT 'ItemStatusEnum: 0 保留,1 PENDING_AUDIT,2 ON_SALE,3 LOCKED,4 SOLD,5 OFF_SHELF,6 REJECTED',
  lock_order_no   varchar(20)     NULL COMMENT '锁定该商品的订单号，LOCKED 时非空',
  audit_remark    varchar(255)    NULL COMMENT '最近一次审核驳回理由',
  cover_url       varchar(255)    NOT NULL DEFAULT '' COMMENT '封面图 URL（冗余，列表用）',
  request_id      varchar(64)     NOT NULL COMMENT '发布幂等键',
  version         int unsigned    NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
  publish_time    datetime        NULL COMMENT '上架时间(UTC)',
  sold_time       datetime        NULL COMMENT '售出时间(UTC)',
  is_deleted      tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否删除: 0 否, 1 是',
  create_time     datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间(UTC)',
  update_time     datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(UTC)',
  PRIMARY KEY (id),
  UNIQUE KEY uk_item_no (item_no),
  UNIQUE KEY uk_request_id (request_id),
  KEY idx_seller_status (seller_id, status),
  KEY idx_category_status_time (category_id, status, create_time),
  KEY idx_status_time (status, create_time),
  KEY idx_lock_order (lock_order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品';

-- 5. 商品图片
CREATE TABLE item_image (
  id          bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  item_id     bigint unsigned NOT NULL COMMENT 'item.id',
  image_url   varchar(255)    NOT NULL COMMENT '对象存储 URL',
  sort_no     int unsigned    NOT NULL DEFAULT 0 COMMENT '顺序，0 为封面',
  is_deleted  tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否删除: 0 否, 1 是',
  create_time datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间(UTC)',
  update_time datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(UTC)',
  PRIMARY KEY (id),
  KEY idx_item_sort (item_id, sort_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品图片';

-- 6. 订单
CREATE TABLE trade_order (
  id               bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  order_no         varchar(20)     NOT NULL COMMENT '业务号 SO+yyyyMMdd+6位',
  item_id          bigint unsigned NOT NULL COMMENT 'item.id',
  item_no          varchar(20)     NOT NULL COMMENT '商品号冗余，归档后仍可追溯',
  item_title       varchar(80)     NOT NULL COMMENT '标题快照',
  buyer_id         bigint unsigned NOT NULL COMMENT '买家 user_account.id',
  seller_id        bigint unsigned NOT NULL COMMENT '卖家 user_account.id',
  item_price       decimal(12,2)   NOT NULL COMMENT '商品价快照',
  shipping_fee     decimal(12,2)   NOT NULL DEFAULT 0.00 COMMENT '运费快照',
  pay_amount       decimal(12,2)   NOT NULL COMMENT '应付金额 = item_price + shipping_fee',
  trade_mode       tinyint unsigned NOT NULL COMMENT 'TradeModeEnum: 1 EXPRESS, 2 MEETUP',
  status           tinyint unsigned NOT NULL DEFAULT 0 COMMENT 'OrderStatusEnum: 0 CREATED,1 PAID,2 DELIVERED,3 COMPLETED,4 CANCELLED,5 REFUNDING,6 REFUNDED',
  request_id       varchar(64)     NOT NULL COMMENT '下单幂等键',
  cancel_reason    tinyint unsigned NULL COMMENT 'CancelReasonEnum: 1 买家,2 卖家,3 超时,4 管理员',
  receiver_name    varchar(32)     NULL COMMENT '收件人快照（快递）',
  receiver_mobile  varchar(20)     NULL COMMENT '收件手机号快照',
  receiver_address varchar(255)    NULL COMMENT '收货地址快照',
  deliver_channel  varchar(32)     NULL COMMENT '快递公司',
  deliver_no       varchar(64)     NULL COMMENT '快递单号',
  pay_deadline     datetime        NOT NULL COMMENT '支付截止时间(UTC)',
  paid_time        datetime        NULL COMMENT '支付时间(UTC)',
  delivered_time   datetime        NULL COMMENT '交付时间(UTC)',
  completed_time   datetime        NULL COMMENT '完成时间(UTC)',
  cancel_time      datetime        NULL COMMENT '取消时间(UTC)',
  version          int unsigned    NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
  is_deleted       tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否删除: 0 否, 1 是',
  create_time      datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间(UTC)',
  update_time      datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(UTC)',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_no (order_no),
  UNIQUE KEY uk_request_id (request_id),
  KEY idx_buyer_status_time (buyer_id, status, create_time),
  KEY idx_seller_status_time (seller_id, status, create_time),
  KEY idx_status_deadline (status, pay_deadline),
  KEY idx_item_id (item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单';

-- 7. 支付单
CREATE TABLE payment (
  id             bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  payment_no     varchar(20)     NOT NULL COMMENT '业务号 PA+yyyyMMdd+6位',
  order_no       varchar(20)     NOT NULL COMMENT '订单号',
  channel        varchar(16)     NOT NULL DEFAULT 'MOCKPAY' COMMENT '支付渠道',
  amount         decimal(12,2)   NOT NULL COMMENT '支付金额，等于订单 pay_amount',
  status         tinyint unsigned NOT NULL DEFAULT 0 COMMENT 'PaymentStatusEnum: 0 PENDING,1 SUCCESS,2 FAILED,3 CLOSED',
  third_trade_no varchar(64)     NULL COMMENT '网关流水号，回调去重键',
  paid_time      datetime        NULL COMMENT '支付成功时间(UTC)',
  fail_reason    varchar(128)    NULL COMMENT '失败原因',
  is_deleted     tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否删除: 0 否, 1 是',
  create_time    datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间(UTC)',
  update_time    datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(UTC)',
  PRIMARY KEY (id),
  UNIQUE KEY uk_payment_no (payment_no),
  UNIQUE KEY uk_channel_trade (channel, third_trade_no),
  KEY idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付单';

-- 8. 退款单
CREATE TABLE refund (
  id                 bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  refund_no          varchar(20)     NOT NULL COMMENT '业务号 RF+yyyyMMdd+6位',
  order_no           varchar(20)     NOT NULL COMMENT '订单号',
  payment_no         varchar(20)     NOT NULL COMMENT '原支付单号',
  amount             decimal(12,2)   NOT NULL COMMENT '退款金额，等于订单 pay_amount（全额）',
  reason             tinyint unsigned NOT NULL COMMENT 'RefundReasonEnum: 1-3,9',
  reason_desc        varchar(255)    NOT NULL DEFAULT '' COMMENT '补充说明，reason=9 必填',
  status             tinyint unsigned NOT NULL DEFAULT 0 COMMENT 'RefundStatusEnum: 0 APPLIED,1 AGREED,2 SUCCESS,3 REJECTED',
  apply_user_id      bigint unsigned NOT NULL COMMENT '申请人（买家）',
  order_status_before tinyint unsigned NOT NULL COMMENT '申请前订单状态：1 PAID 或 2 DELIVERED',
  third_refund_no    varchar(64)     NULL COMMENT '网关退款流水号',
  refund_time        datetime        NULL COMMENT '退款成功时间(UTC)',
  is_deleted         tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否删除: 0 否, 1 是',
  create_time        datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间(UTC)',
  update_time        datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(UTC)',
  PRIMARY KEY (id),
  UNIQUE KEY uk_refund_no (refund_no),
  KEY idx_order_no (order_no),
  KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='退款单';

-- 9. 业务事件流水（审核 + 状态迁移）
CREATE TABLE audit_log (
  id            bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  biz_type      tinyint unsigned NOT NULL COMMENT 'BizTypeEnum: 1 ITEM, 2 ORDER',
  biz_no        varchar(20)     NOT NULL COMMENT '商品号或订单号',
  action        varchar(32)     NOT NULL COMMENT '事件名：CREATE/AUDIT_PASS/AUDIT_REJECT/LOCK/PAY/DELIVER/CONFIRM/CANCEL/REFUND_SUCCESS/BAN 等',
  before_status tinyint unsigned NULL COMMENT '迁移前状态',
  after_status  tinyint unsigned NULL COMMENT '迁移后状态',
  operator_type tinyint unsigned NOT NULL COMMENT 'OperatorTypeEnum: 1 USER, 2 ADMIN, 3 SYSTEM',
  operator_id   bigint unsigned NULL COMMENT '操作人 user_account.id，系统操作为 NULL',
  remark        varchar(255)    NOT NULL DEFAULT '' COMMENT '备注（驳回理由/补偿原因）',
  is_deleted    tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否删除: 0 否, 1 是',
  create_time   datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间(UTC)',
  update_time   datetime        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间(UTC)',
  PRIMARY KEY (id),
  KEY idx_biz (biz_type, biz_no, create_time),
  KEY idx_action_time (action, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='业务事件流水';
