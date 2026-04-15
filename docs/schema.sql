-- 企业产品及案例展示系统 - 数据库定义（与 backend 实体对齐；开发环境也可用 spring.jpa.hibernate.ddl-auto=update 自动建表）
-- MySQL 8.x，字符集 utf8mb4

CREATE DATABASE IF NOT EXISTS `where`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `where`;

-- ---------------------------------------------------------------------------
-- 用户：昵称、是否管理员；口令为应用层按日计算，不入库
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(64) NOT NULL COMMENT '登录名，唯一',
  `nickname` VARCHAR(128) NULL COMMENT '昵称',
  `is_admin` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否管理员',
  `created_at` DATETIME(6) NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- 分类：树形 parent_id（两级）
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NULL,
  `parent_id` BIGINT NULL COMMENT '父分类 id，NULL 表示顶层',
  `sort_order` INT NULL,
  `icon` VARCHAR(128) NULL COMMENT '前端图标名，如 HomeOutline',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- 产品 / 案例条目
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `category_id` BIGINT NULL,
  `name` VARCHAR(255) NULL,
  `description` TEXT NULL,
  `cover_image` VARCHAR(255) NULL,
  `product_type` VARCHAR(32) NOT NULL DEFAULT 'STANDARD_DELIVERY' COMMENT 'STANDARD_DELIVERY=标准交付, PROJECT_CASE=项目案例',
  `status` VARCHAR(32) NOT NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE=可用, MAINTENANCE=维护中',
  `url` VARCHAR(1024) NULL COMMENT '链接地址',
  `login_info` VARCHAR(255) NULL COMMENT '登录信息',
  `sort_order` INT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- 站点展示配置：单行四列（id 固定为 1）
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `site_config` (
  `id` BIGINT NOT NULL DEFAULT 1,
  `login_bg` VARCHAR(255) NULL COMMENT '登录页背景图文件路径',
  `login_icon` VARCHAR(255) NULL COMMENT '登录页 icon 文件路径',
  `company_icon` VARCHAR(255) NULL COMMENT '公司 icon 文件路径',
  `system_name` VARCHAR(255) NULL COMMENT '系统名称（顶栏）',
  `ai_api_key` VARCHAR(512) NULL COMMENT '硅基流动 API Key',
  `ai_model` VARCHAR(255) NULL COMMENT 'AI 模型名称，如 deepseek-ai/DeepSeek-V3',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO `site_config` (`id`) VALUES (1);
