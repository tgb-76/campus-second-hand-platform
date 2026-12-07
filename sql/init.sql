-- 校园二手物品交易平台 数据库初始化 (MySQL 8.0, utf8mb4)
CREATE DATABASE IF NOT EXISTS campus_market DEFAULT CHARSET utf8mb4;
USE campus_market;

CREATE TABLE IF NOT EXISTS user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_no VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
  nickname VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL COMMENT 'BCrypt加密',
  phone VARCHAR(20),
  role TINYINT DEFAULT 0 COMMENT '0普通用户 1管理员',
  status TINYINT DEFAULT 0 COMMENT '0正常 1封禁',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) COMMENT '用户表';

CREATE TABLE IF NOT EXISTS category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  parent_id BIGINT DEFAULT 0,
  sort INT DEFAULT 0
) COMMENT '分类表';

CREATE TABLE IF NOT EXISTS item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  seller_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  title VARCHAR(100) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  description TEXT,
  cond TINYINT DEFAULT 1 COMMENT '成色 0全新 1九成新 2八成新 3七成新及以下',
  images VARCHAR(500) COMMENT '图片URL,逗号分隔',
  status TINYINT DEFAULT 0 COMMENT '0待审核 1在售 2已下架/已售 3审核驳回',
  publish_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_cat (category_id, status),
  KEY idx_seller (seller_id)
) COMMENT '物品表';

CREATE TABLE IF NOT EXISTS favorite (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  item_id BIGINT NOT NULL,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_fav (user_id, item_id)
) COMMENT '收藏表';

CREATE TABLE IF NOT EXISTS message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  from_id BIGINT NOT NULL,
  to_id BIGINT NOT NULL,
  item_id BIGINT,
  content VARCHAR(500) NOT NULL,
  is_read TINYINT DEFAULT 0,
  send_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_conv (from_id, to_id, send_time)
) COMMENT '私信表';

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  buyer_id BIGINT NOT NULL,
  seller_id BIGINT NOT NULL,
  item_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  status TINYINT DEFAULT 0 COMMENT '0待确认 1进行中 2已完成 3已取消',
  finish_time DATETIME,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_item (item_id)
) COMMENT '订单表';

CREATE TABLE IF NOT EXISTS audit_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  item_id BIGINT NOT NULL,
  auditor_id BIGINT NOT NULL,
  result TINYINT NOT NULL COMMENT '1通过 2驳回',
  reason VARCHAR(200),
  audit_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  KEY idx_item (item_id)
) COMMENT '审核记录表';
