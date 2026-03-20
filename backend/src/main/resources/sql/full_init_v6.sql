-- Full initialization SQL for course_platform (compatible with V1~V6)
-- Recommended MySQL version: 8.0+

CREATE DATABASE IF NOT EXISTS course_platform
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE course_platform;

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  display_name VARCHAR(100) NOT NULL,
  role VARCHAR(32) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  vip_type VARCHAR(16) NULL,
  vip_expire_at DATETIME NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS sys_permission (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  perm_code VARCHAR(64) NOT NULL UNIQUE,
  perm_name VARCHAR(128) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS sys_agent_perm (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  agent_id BIGINT NOT NULL,
  perm_code VARCHAR(64) NOT NULL,
  created_at DATETIME NOT NULL,
  UNIQUE KEY uk_agent_perm (agent_id, perm_code),
  INDEX idx_agent_id (agent_id)
);

CREATE TABLE IF NOT EXISTS course (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL,
  category VARCHAR(64) NOT NULL,
  description TEXT NOT NULL,
  base_price DECIMAL(10,2) NOT NULL,
  status VARCHAR(32) NOT NULL,
  sales_count BIGINT NOT NULL DEFAULT 0,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS agent_course (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  agent_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,
  sale_price DECIMAL(10,2) NOT NULL,
  enabled TINYINT NOT NULL DEFAULT 1,
  deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_agent_course (agent_id, course_id),
  INDEX idx_agent_course_agent (agent_id),
  INDEX idx_agent_course_course (course_id)
);

CREATE TABLE IF NOT EXISTS order_info (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(64) NOT NULL UNIQUE,
  student_id BIGINT NOT NULL,
  agent_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  status VARCHAR(32) NOT NULL,
  pay_channel VARCHAR(32) NULL,
  pay_trade_no VARCHAR(128) NULL,
  created_at DATETIME NOT NULL,
  paid_at DATETIME NULL,
  remark VARCHAR(255) NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  INDEX idx_order_student (student_id),
  INDEX idx_order_agent (agent_id)
);

CREATE TABLE IF NOT EXISTS chat_session (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  active TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL,
  last_active_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  INDEX idx_chat_session_student (student_id)
);

CREATE TABLE IF NOT EXISTS service_message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  session_id BIGINT NOT NULL,
  student_id BIGINT NOT NULL,
  sender VARCHAR(32) NOT NULL,
  content TEXT NOT NULL,
  created_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  INDEX idx_service_message_session (session_id),
  INDEX idx_service_message_student (student_id)
);

CREATE TABLE IF NOT EXISTS audit_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NULL,
  username VARCHAR(64) NULL,
  role VARCHAR(32) NULL,
  action VARCHAR(128) NOT NULL,
  http_method VARCHAR(16) NOT NULL,
  path VARCHAR(255) NOT NULL,
  query_string VARCHAR(500) NULL,
  request_body TEXT NULL,
  ip VARCHAR(64) NULL,
  success TINYINT NOT NULL,
  error_message VARCHAR(500) NULL,
  duration_ms BIGINT NOT NULL,
  created_at DATETIME NOT NULL,
  INDEX idx_audit_user_id (user_id),
  INDEX idx_audit_created_at (created_at),
  INDEX idx_audit_action (action)
);

CREATE TABLE IF NOT EXISTS login_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NULL,
  username VARCHAR(64) NOT NULL,
  role VARCHAR(32) NULL,
  action VARCHAR(32) NOT NULL,
  ip VARCHAR(64) NULL,
  user_agent VARCHAR(500) NULL,
  message VARCHAR(255) NULL,
  created_at DATETIME NOT NULL,
  INDEX idx_login_user_id (user_id),
  INDEX idx_login_username (username),
  INDEX idx_login_action (action),
  INDEX idx_login_created_at (created_at)
);

CREATE TABLE IF NOT EXISTS course_resource (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  course_id BIGINT NOT NULL,
  title VARCHAR(255) NOT NULL,
  file_name VARCHAR(255) NOT NULL,
  content_type VARCHAR(128) NULL,
  file_size BIGINT NOT NULL,
  storage_path VARCHAR(500) NOT NULL,
  created_by BIGINT NULL,
  created_at DATETIME NOT NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  INDEX idx_course_resource_course (course_id),
  INDEX idx_course_resource_created_at (created_at)
);

CREATE TABLE IF NOT EXISTS student_learning_progress (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_id BIGINT NOT NULL,
  course_id BIGINT NOT NULL,
  resource_id BIGINT NOT NULL,
  watched_seconds BIGINT NOT NULL DEFAULT 0,
  duration_seconds BIGINT NOT NULL DEFAULT 0,
  progress_percent DECIMAL(6,2) NOT NULL DEFAULT 0.00,
  completed TINYINT NOT NULL DEFAULT 0,
  last_watched_at DATETIME NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_learning_student_resource (student_id, resource_id),
  INDEX idx_learning_student (student_id),
  INDEX idx_learning_course (course_id),
  INDEX idx_learning_last_watched (last_watched_at)
);

CREATE TABLE IF NOT EXISTS vip_order_info (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(64) NOT NULL UNIQUE,
  student_id BIGINT NOT NULL,
  plan_type VARCHAR(16) NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  status VARCHAR(32) NOT NULL,
  pay_channel VARCHAR(32) NULL,
  pay_trade_no VARCHAR(128) NULL,
  vip_start_at DATETIME NULL,
  vip_end_at DATETIME NULL,
  created_at DATETIME NOT NULL,
  paid_at DATETIME NULL,
  remark VARCHAR(255) NULL,
  deleted TINYINT NOT NULL DEFAULT 0,
  INDEX idx_vip_order_student (student_id),
  INDEX idx_vip_order_status (status),
  INDEX idx_vip_order_created (created_at)
);

-- Upgrade compatibility for old schema (safe on fresh DB)
SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'order_info'
  AND COLUMN_NAME = 'pay_channel';

SET @ddl = IF(
  @col_exists = 0,
  'ALTER TABLE order_info ADD COLUMN pay_channel VARCHAR(32) NULL',
  'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'order_info'
  AND COLUMN_NAME = 'pay_trade_no';

SET @ddl = IF(
  @col_exists = 0,
  'ALTER TABLE order_info ADD COLUMN pay_trade_no VARCHAR(128) NULL',
  'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'sys_user'
  AND COLUMN_NAME = 'vip_type';

SET @ddl = IF(
  @col_exists = 0,
  'ALTER TABLE sys_user ADD COLUMN vip_type VARCHAR(16) NULL',
  'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SELECT COUNT(*) INTO @col_exists
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'sys_user'
  AND COLUMN_NAME = 'vip_expire_at';

SET @ddl = IF(
  @col_exists = 0,
  'ALTER TABLE sys_user ADD COLUMN vip_expire_at DATETIME NULL',
  'SELECT 1'
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
