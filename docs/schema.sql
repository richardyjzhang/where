-- 企业产品及案例展示系统 - 数据库定义（与 backend 实体对齐；开发环境也可用 spring.jpa.hibernate.ddl-auto=update 自动建表）
-- MySQL 8.x，字符集 utf8mb4
-- 登录口令不在库中保存；admin 账号为按日动态明文（见 AuthService），与前端 SHA-256("admin"+明文) 比对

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

-- 若从旧版（含 password_hash）升级，可执行：
-- ALTER TABLE `user` DROP COLUMN `password_hash`;

-- ---------------------------------------------------------------------------
-- 分类：树形 parent_id；type 为枚举字符串 STANDARD_DELIVERY / PROJECT_CASE
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NULL,
  `parent_id` BIGINT NULL COMMENT '父分类 id，NULL 表示顶层',
  `type` VARCHAR(255) NULL COMMENT 'STANDARD_DELIVERY | PROJECT_CASE',
  `sort_order` INT NULL,
  `created_at` DATETIME(6) NULL,
  `updated_at` DATETIME(6) NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- 产品 / 案例条目
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `category_id` BIGINT NULL,
  `name` VARCHAR(255) NULL,
  `description` VARCHAR(255) NULL,
  `cover_image` VARCHAR(255) NULL,
  `content_json` TEXT NULL COMMENT '扩展 JSON',
  `sort_order` INT NULL,
  `created_at` DATETIME(6) NULL,
  `updated_at` DATETIME(6) NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
