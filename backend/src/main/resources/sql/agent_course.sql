/*
 Navicat Premium Data Transfer

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80031 (8.0.31)
 Source Host           : localhost:3306
 Source Schema         : course_platform

 Target Server Type    : MySQL
 Target Server Version : 80031 (8.0.31)
 File Encoding         : 65001

 Date: 20/03/2026 11:53:23
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for agent_course
-- ----------------------------
DROP TABLE IF EXISTS `agent_course`;
CREATE TABLE `agent_course`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `agent_id` bigint NOT NULL,
  `course_id` bigint NOT NULL,
  `sale_price` decimal(10, 2) NOT NULL,
  `enabled` tinyint NOT NULL DEFAULT 1,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_agent_course`(`agent_id` ASC, `course_id` ASC) USING BTREE,
  INDEX `idx_agent_course_agent`(`agent_id` ASC) USING BTREE,
  INDEX `idx_agent_course_course`(`course_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of agent_course
-- ----------------------------
INSERT INTO `agent_course` VALUES (1, 2, 1, 189.00, 1, 0, '2026-03-19 01:37:29', '2026-03-19 01:37:29');
INSERT INTO `agent_course` VALUES (2, 2, 2, 95.00, 1, 0, '2026-03-19 01:37:29', '2026-03-19 01:37:29');
INSERT INTO `agent_course` VALUES (3, 3, 2, 90.00, 1, 0, '2026-03-19 01:37:29', '2026-03-19 01:37:29');

-- ----------------------------
-- Table structure for audit_log
-- ----------------------------
DROP TABLE IF EXISTS `audit_log`;
CREATE TABLE `audit_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NULL DEFAULT NULL,
  `username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `role` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `action` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `http_method` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `query_string` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `request_body` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `success` tinyint NOT NULL,
  `error_message` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `duration_ms` bigint NOT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_audit_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_audit_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_audit_action`(`action` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 374 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of audit_log
-- ----------------------------
INSERT INTO `audit_log` VALUES (1, NULL, NULL, NULL, 'AuthController#login', 'POST', '/api/auth/login', NULL, '{\"username\":\"admin\",\"password\":\"***\"}', '0:0:0:0:0:0:0:1', 1, NULL, 1252, '2026-03-19 01:38:24');
INSERT INTO `audit_log` VALUES (2, NULL, NULL, NULL, 'AuthController#login', 'POST', '/api/auth/login', NULL, '{\"username\":\"agent_a\",\"password\":\"***\"}', '0:0:0:0:0:0:0:1', 1, NULL, 143, '2026-03-19 01:39:51');
INSERT INTO `audit_log` VALUES (3, NULL, NULL, NULL, 'AuthController#login', 'POST', '/api/auth/login', NULL, '{\"username\":\"student_a\",\"password\":\"***\"}', '0:0:0:0:0:0:0:1', 1, NULL, 138, '2026-03-19 01:40:18');
INSERT INTO `audit_log` VALUES (4, NULL, NULL, NULL, 'AuthController#login', 'POST', '/api/auth/login', NULL, '{\"username\":\"student_a\",\"password\":\"***\"}', '0:0:0:0:0:0:0:1', 1, NULL, 1017, '2026-03-19 09:26:31');
INSERT INTO `audit_log` VALUES (5, NULL, NULL, NULL, 'AuthController#login', 'POST', '/api/auth/login', NULL, '{\"username\":\"admin\",\"password\":\"***\"}', '0:0:0:0:0:0:0:1', 1, NULL, 146, '2026-03-19 09:29:08');
INSERT INTO `audit_log` VALUES (6, NULL, NULL, NULL, 'AuthController#login', 'POST', '/api/auth/login', NULL, '{\"username\":\"student_a\",\"password\":\"***\"}', '0:0:0:0:0:0:0:1', 1, NULL, 906, '2026-03-19 09:52:00');
INSERT INTO `audit_log` VALUES (7, 103, 'liuyufu', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 14, '2026-03-19 10:44:09');
INSERT INTO `audit_log` VALUES (8, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:44:09');
INSERT INTO `audit_log` VALUES (9, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-19 10:44:09');
INSERT INTO `audit_log` VALUES (10, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-19 10:44:09');
INSERT INTO `audit_log` VALUES (11, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 31, '2026-03-19 10:44:09');
INSERT INTO `audit_log` VALUES (12, 103, 'liuyufu', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 89, '2026-03-19 10:44:09');
INSERT INTO `audit_log` VALUES (13, 103, 'liuyufu', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-19 10:44:09');
INSERT INTO `audit_log` VALUES (14, 103, 'liuyufu', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-19 10:44:09');
INSERT INTO `audit_log` VALUES (15, 103, 'liuyufu', 'STUDENT', 'StudentController#createVipOrder', 'POST', '/api/student/vip/orders', NULL, '{\"planType\":\"MONTHLY\"}', '0:0:0:0:0:0:0:1', 1, NULL, 17, '2026-03-19 10:44:19');
INSERT INTO `audit_log` VALUES (16, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-19 10:44:20');
INSERT INTO `audit_log` VALUES (17, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-19 10:44:20');
INSERT INTO `audit_log` VALUES (18, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-19 10:44:20');
INSERT INTO `audit_log` VALUES (19, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 9, '2026-03-19 10:44:20');
INSERT INTO `audit_log` VALUES (20, 103, 'liuyufu', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-19 10:44:20');
INSERT INTO `audit_log` VALUES (21, 103, 'liuyufu', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 17, '2026-03-19 10:44:20');
INSERT INTO `audit_log` VALUES (22, 103, 'liuyufu', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-19 10:44:20');
INSERT INTO `audit_log` VALUES (23, 103, 'liuyufu', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-19 10:44:20');
INSERT INTO `audit_log` VALUES (24, 103, 'liuyufu', 'STUDENT', 'StudentController#payVipOrderMock', 'POST', '/api/student/vip/orders/VIP202603191044195711/pay-mock', 'channel=MOCK', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 41, '2026-03-19 10:44:27');
INSERT INTO `audit_log` VALUES (25, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:44:27');
INSERT INTO `audit_log` VALUES (26, 103, 'liuyufu', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-19 10:44:27');
INSERT INTO `audit_log` VALUES (27, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:44:27');
INSERT INTO `audit_log` VALUES (28, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:44:27');
INSERT INTO `audit_log` VALUES (29, 103, 'liuyufu', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 10, '2026-03-19 10:44:27');
INSERT INTO `audit_log` VALUES (30, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 29, '2026-03-19 10:44:27');
INSERT INTO `audit_log` VALUES (31, 103, 'liuyufu', 'STUDENT', 'AuthController#me', 'GET', '/api/auth/me', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:44:27');
INSERT INTO `audit_log` VALUES (32, 103, 'liuyufu', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:44:27');
INSERT INTO `audit_log` VALUES (33, 103, 'liuyufu', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 9, '2026-03-19 10:44:27');
INSERT INTO `audit_log` VALUES (34, 103, 'liuyufu', 'STUDENT', 'StudentController#createVipOrder', 'POST', '/api/student/vip/orders', NULL, '{\"planType\":\"YEARLY\"}', '0:0:0:0:0:0:0:1', 1, NULL, 25, '2026-03-19 10:44:56');
INSERT INTO `audit_log` VALUES (35, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:44:56');
INSERT INTO `audit_log` VALUES (36, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:44:56');
INSERT INTO `audit_log` VALUES (37, 103, 'liuyufu', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-19 10:44:56');
INSERT INTO `audit_log` VALUES (38, 103, 'liuyufu', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-19 10:44:56');
INSERT INTO `audit_log` VALUES (39, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-19 10:44:56');
INSERT INTO `audit_log` VALUES (40, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 9, '2026-03-19 10:44:56');
INSERT INTO `audit_log` VALUES (41, 103, 'liuyufu', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:44:56');
INSERT INTO `audit_log` VALUES (42, 103, 'liuyufu', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-19 10:44:56');
INSERT INTO `audit_log` VALUES (43, 103, 'liuyufu', 'STUDENT', 'StudentController#payVipOrderMock', 'POST', '/api/student/vip/orders/VIP202603191044567059/pay-mock', 'channel=MOCK', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 35, '2026-03-19 10:45:02');
INSERT INTO `audit_log` VALUES (44, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:45:02');
INSERT INTO `audit_log` VALUES (45, 103, 'liuyufu', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:45:02');
INSERT INTO `audit_log` VALUES (46, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-19 10:45:02');
INSERT INTO `audit_log` VALUES (47, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-19 10:45:02');
INSERT INTO `audit_log` VALUES (48, 103, 'liuyufu', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-19 10:45:02');
INSERT INTO `audit_log` VALUES (49, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 9, '2026-03-19 10:45:02');
INSERT INTO `audit_log` VALUES (50, 103, 'liuyufu', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-19 10:45:02');
INSERT INTO `audit_log` VALUES (51, 103, 'liuyufu', 'STUDENT', 'AuthController#me', 'GET', '/api/auth/me', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-19 10:45:02');
INSERT INTO `audit_log` VALUES (52, 103, 'liuyufu', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-19 10:45:02');
INSERT INTO `audit_log` VALUES (53, 103, 'liuyufu', 'STUDENT', 'AuthController#logout', 'POST', '/api/auth/logout', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 10, '2026-03-19 10:46:03');
INSERT INTO `audit_log` VALUES (54, 1, 'admin', 'SUPER_ADMIN', 'AdminController#allOrders', 'GET', '/api/admin/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 10:46:10');
INSERT INTO `audit_log` VALUES (55, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-19 10:46:10');
INSERT INTO `audit_log` VALUES (56, 1, 'admin', 'SUPER_ADMIN', 'AdminController#dashboard', 'GET', '/api/admin/dashboard', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 10, '2026-03-19 10:46:10');
INSERT INTO `audit_log` VALUES (57, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listAgents', 'GET', '/api/admin/agents', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 15, '2026-03-19 10:46:10');
INSERT INTO `audit_log` VALUES (58, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listRateLimitRules', 'GET', '/api/admin/ops/rate-limit/rules', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-19 10:46:10');
INSERT INTO `audit_log` VALUES (59, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listRateLimitCounters', 'GET', '/api/admin/ops/rate-limit/counters', 'limit=300', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 19, '2026-03-19 10:46:10');
INSERT INTO `audit_log` VALUES (60, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryLoginLogs', 'GET', '/api/admin/ops/login/logs', 'page=1&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 150, '2026-03-19 10:46:10');
INSERT INTO `audit_log` VALUES (61, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryAuditLogs', 'GET', '/api/admin/ops/audit/logs', 'page=1&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 152, '2026-03-19 10:46:10');
INSERT INTO `audit_log` VALUES (62, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseResources', 'GET', '/api/admin/courses/1/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-19 10:46:10');
INSERT INTO `audit_log` VALUES (63, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryAuditLogs', 'GET', '/api/admin/ops/audit/logs', 'page=2&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 22, '2026-03-19 10:48:15');
INSERT INTO `audit_log` VALUES (64, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryAuditLogs', 'GET', '/api/admin/ops/audit/logs', 'page=4&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 17, '2026-03-19 10:48:17');
INSERT INTO `audit_log` VALUES (65, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryAuditLogs', 'GET', '/api/admin/ops/audit/logs', 'page=5&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 10, '2026-03-19 10:48:18');
INSERT INTO `audit_log` VALUES (66, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryAuditLogs', 'GET', '/api/admin/ops/audit/logs', 'page=6&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 11, '2026-03-19 10:48:19');
INSERT INTO `audit_log` VALUES (67, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryAuditLogs', 'GET', '/api/admin/ops/audit/logs', 'page=7&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 10, '2026-03-19 10:48:20');
INSERT INTO `audit_log` VALUES (68, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryAuditLogs', 'GET', '/api/admin/ops/audit/logs', 'page=1&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 10, '2026-03-19 10:48:22');
INSERT INTO `audit_log` VALUES (69, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 14, '2026-03-19 15:13:15');
INSERT INTO `audit_log` VALUES (70, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 13, '2026-03-19 15:13:15');
INSERT INTO `audit_log` VALUES (71, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 16, '2026-03-19 15:13:15');
INSERT INTO `audit_log` VALUES (72, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-19 15:13:15');
INSERT INTO `audit_log` VALUES (73, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 31, '2026-03-19 15:13:15');
INSERT INTO `audit_log` VALUES (74, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-19 15:13:15');
INSERT INTO `audit_log` VALUES (75, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 53, '2026-03-19 15:13:15');
INSERT INTO `audit_log` VALUES (76, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-19 15:13:15');
INSERT INTO `audit_log` VALUES (77, 101, 'student_a', 'STUDENT', 'AuthController#logout', 'POST', '/api/auth/logout', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-19 15:13:24');
INSERT INTO `audit_log` VALUES (78, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-19 17:25:49');
INSERT INTO `audit_log` VALUES (79, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 19, '2026-03-19 17:25:49');
INSERT INTO `audit_log` VALUES (80, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 22, '2026-03-19 17:25:49');
INSERT INTO `audit_log` VALUES (81, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 30, '2026-03-19 17:25:49');
INSERT INTO `audit_log` VALUES (82, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 29, '2026-03-19 17:25:49');
INSERT INTO `audit_log` VALUES (83, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 63, '2026-03-19 17:25:49');
INSERT INTO `audit_log` VALUES (84, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-19 17:25:49');
INSERT INTO `audit_log` VALUES (85, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 14, '2026-03-19 17:25:49');
INSERT INTO `audit_log` VALUES (86, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-19 17:52:33');
INSERT INTO `audit_log` VALUES (87, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-19 17:52:33');
INSERT INTO `audit_log` VALUES (88, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 13, '2026-03-19 17:52:33');
INSERT INTO `audit_log` VALUES (89, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 27, '2026-03-19 17:52:33');
INSERT INTO `audit_log` VALUES (90, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 47, '2026-03-19 17:52:33');
INSERT INTO `audit_log` VALUES (91, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 78, '2026-03-19 17:52:33');
INSERT INTO `audit_log` VALUES (92, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 13, '2026-03-19 17:52:33');
INSERT INTO `audit_log` VALUES (93, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-19 17:52:33');
INSERT INTO `audit_log` VALUES (94, 101, 'student_a', 'STUDENT', 'AuthController#logout', 'POST', '/api/auth/logout', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-19 17:52:35');
INSERT INTO `audit_log` VALUES (95, 1, 'admin', 'SUPER_ADMIN', 'AdminController#allOrders', 'GET', '/api/admin/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-19 17:52:53');
INSERT INTO `audit_log` VALUES (96, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-19 17:52:53');
INSERT INTO `audit_log` VALUES (97, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCategories', 'GET', '/api/admin/categories', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-19 17:52:53');
INSERT INTO `audit_log` VALUES (98, 1, 'admin', 'SUPER_ADMIN', 'AdminController#dashboard', 'GET', '/api/admin/dashboard', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 16, '2026-03-19 17:52:53');
INSERT INTO `audit_log` VALUES (99, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listAgents', 'GET', '/api/admin/agents', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 25, '2026-03-19 17:52:53');
INSERT INTO `audit_log` VALUES (100, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseResources', 'GET', '/api/admin/courses/1/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-19 17:52:53');
INSERT INTO `audit_log` VALUES (101, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseChapters', 'GET', '/api/admin/courses/1/chapters', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 15, '2026-03-19 17:52:53');
INSERT INTO `audit_log` VALUES (102, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseResources', 'GET', '/api/admin/courses/1/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-19 17:52:53');
INSERT INTO `audit_log` VALUES (103, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseChapters', 'GET', '/api/admin/courses/1/chapters', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 36, '2026-03-19 17:52:54');
INSERT INTO `audit_log` VALUES (104, 1, 'admin', 'SUPER_ADMIN', 'AuthController#logout', 'POST', '/api/auth/logout', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 15, '2026-03-19 17:59:20');
INSERT INTO `audit_log` VALUES (105, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-19 17:59:31');
INSERT INTO `audit_log` VALUES (106, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 17, '2026-03-19 17:59:32');
INSERT INTO `audit_log` VALUES (107, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 21, '2026-03-19 17:59:32');
INSERT INTO `audit_log` VALUES (108, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 41, '2026-03-19 17:59:32');
INSERT INTO `audit_log` VALUES (109, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 26, '2026-03-19 17:59:32');
INSERT INTO `audit_log` VALUES (110, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 150, '2026-03-19 17:59:32');
INSERT INTO `audit_log` VALUES (111, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-19 17:59:32');
INSERT INTO `audit_log` VALUES (112, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 14, '2026-03-19 17:59:32');
INSERT INTO `audit_log` VALUES (113, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 18:06:37');
INSERT INTO `audit_log` VALUES (114, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-19 18:06:37');
INSERT INTO `audit_log` VALUES (115, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-19 18:06:37');
INSERT INTO `audit_log` VALUES (116, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-19 18:06:37');
INSERT INTO `audit_log` VALUES (117, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-19 18:06:37');
INSERT INTO `audit_log` VALUES (118, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 25, '2026-03-19 18:06:37');
INSERT INTO `audit_log` VALUES (119, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-19 18:06:37');
INSERT INTO `audit_log` VALUES (120, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-19 18:06:37');
INSERT INTO `audit_log` VALUES (121, 1, 'admin', 'SUPER_ADMIN', 'AdminController#allOrders', 'GET', '/api/admin/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 01:27:41');
INSERT INTO `audit_log` VALUES (122, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCategories', 'GET', '/api/admin/categories', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 11, '2026-03-20 01:27:41');
INSERT INTO `audit_log` VALUES (123, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 21, '2026-03-20 01:27:41');
INSERT INTO `audit_log` VALUES (124, 1, 'admin', 'SUPER_ADMIN', 'AdminController#dashboard', 'GET', '/api/admin/dashboard', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 28, '2026-03-20 01:27:41');
INSERT INTO `audit_log` VALUES (125, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listAgents', 'GET', '/api/admin/agents', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 31, '2026-03-20 01:27:41');
INSERT INTO `audit_log` VALUES (126, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseResources', 'GET', '/api/admin/courses/1/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 20, '2026-03-20 01:27:42');
INSERT INTO `audit_log` VALUES (127, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseChapters', 'GET', '/api/admin/courses/1/chapters', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 22, '2026-03-20 01:27:42');
INSERT INTO `audit_log` VALUES (128, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseResources', 'GET', '/api/admin/courses/1/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 01:27:42');
INSERT INTO `audit_log` VALUES (129, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseChapters', 'GET', '/api/admin/courses/1/chapters', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 30, '2026-03-20 01:27:42');
INSERT INTO `audit_log` VALUES (130, 1, 'admin', 'SUPER_ADMIN', 'AuthController#logout', 'POST', '/api/auth/logout', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 36, '2026-03-20 01:28:24');
INSERT INTO `audit_log` VALUES (131, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-20 01:28:36');
INSERT INTO `audit_log` VALUES (132, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 13, '2026-03-20 01:28:36');
INSERT INTO `audit_log` VALUES (133, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 01:28:36');
INSERT INTO `audit_log` VALUES (134, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 01:28:36');
INSERT INTO `audit_log` VALUES (135, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 13, '2026-03-20 01:28:36');
INSERT INTO `audit_log` VALUES (136, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 23, '2026-03-20 01:28:36');
INSERT INTO `audit_log` VALUES (137, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 19, '2026-03-20 01:28:36');
INSERT INTO `audit_log` VALUES (138, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 01:28:36');
INSERT INTO `audit_log` VALUES (139, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 01:50:11');
INSERT INTO `audit_log` VALUES (140, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-20 01:50:11');
INSERT INTO `audit_log` VALUES (141, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-20 01:50:11');
INSERT INTO `audit_log` VALUES (142, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-20 01:50:11');
INSERT INTO `audit_log` VALUES (143, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 20, '2026-03-20 01:50:11');
INSERT INTO `audit_log` VALUES (144, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 28, '2026-03-20 01:50:11');
INSERT INTO `audit_log` VALUES (145, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 01:50:11');
INSERT INTO `audit_log` VALUES (146, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 01:50:11');
INSERT INTO `audit_log` VALUES (147, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 38, '2026-03-20 09:11:26');
INSERT INTO `audit_log` VALUES (148, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:11:26');
INSERT INTO `audit_log` VALUES (149, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 38, '2026-03-20 09:11:26');
INSERT INTO `audit_log` VALUES (150, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 25, '2026-03-20 09:11:26');
INSERT INTO `audit_log` VALUES (151, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 40, '2026-03-20 09:11:26');
INSERT INTO `audit_log` VALUES (152, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 30, '2026-03-20 09:11:29');
INSERT INTO `audit_log` VALUES (153, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:11:33');
INSERT INTO `audit_log` VALUES (154, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:11:33');
INSERT INTO `audit_log` VALUES (155, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 11, '2026-03-20 09:11:33');
INSERT INTO `audit_log` VALUES (156, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-20 09:11:35');
INSERT INTO `audit_log` VALUES (157, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:11:36');
INSERT INTO `audit_log` VALUES (158, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:11:36');
INSERT INTO `audit_log` VALUES (159, 101, 'student_a', 'STUDENT', 'AuthController#myLoginLogs', 'GET', '/api/auth/login-logs', 'page=1&size=20', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 143, '2026-03-20 09:11:36');
INSERT INTO `audit_log` VALUES (160, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-20 09:11:43');
INSERT INTO `audit_log` VALUES (161, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 11, '2026-03-20 09:12:04');
INSERT INTO `audit_log` VALUES (162, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 09:12:04');
INSERT INTO `audit_log` VALUES (163, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-20 09:12:04');
INSERT INTO `audit_log` VALUES (164, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 09:12:04');
INSERT INTO `audit_log` VALUES (165, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 09:12:04');
INSERT INTO `audit_log` VALUES (166, 101, 'student_a', 'STUDENT', 'StudentController#createVipOrder', 'POST', '/api/student/vip/orders', NULL, '{\"planType\":\"MONTHLY\"}', '0:0:0:0:0:0:0:1', 1, NULL, 51, '2026-03-20 09:12:06');
INSERT INTO `audit_log` VALUES (167, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:12:06');
INSERT INTO `audit_log` VALUES (168, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:12:06');
INSERT INTO `audit_log` VALUES (169, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:12:06');
INSERT INTO `audit_log` VALUES (170, 101, 'student_a', 'STUDENT', 'StudentController#payVipOrderMock', 'POST', '/api/student/vip/orders/VIP202603200912066751/pay-mock', 'channel=MOCK', NULL, '0:0:0:0:0:0:0:1', 0, '\r\n### Error querying database.  Cause: java.sql.SQLSyntaxErrorException: Table \'course_platform.user\' doesn\'t exist\r\n### The error may exist in com/course/platform/mapper/UserMapper.java (best guess)\r\n### The error may involve com.course.platform.mapper.UserMapper.selectByIdForUpdate-Inline\r\n### The error occurred while setting parameters\r\n### SQL: SELECT * FROM `user` WHERE id = ?   AND deleted = 0 FOR UPDATE\r\n### Cause: java.sql.SQLSyntaxErrorException: Table \'course_platform.user\' doesn\'t exi', 256, '2026-03-20 09:12:19');
INSERT INTO `audit_log` VALUES (171, 101, 'student_a', 'STUDENT', 'StudentController#cancelVipOrder', 'POST', '/api/student/vip/orders/VIP202603200912066751/cancel', NULL, '{\"reason\":\"学员主动取消 VIP 订单\"}', '0:0:0:0:0:0:0:1', 1, NULL, 35, '2026-03-20 09:12:26');
INSERT INTO `audit_log` VALUES (172, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:12:26');
INSERT INTO `audit_log` VALUES (173, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:12:26');
INSERT INTO `audit_log` VALUES (174, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 09:12:26');
INSERT INTO `audit_log` VALUES (175, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:12:30');
INSERT INTO `audit_log` VALUES (176, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:12:30');
INSERT INTO `audit_log` VALUES (177, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:12:30');
INSERT INTO `audit_log` VALUES (178, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:12:30');
INSERT INTO `audit_log` VALUES (179, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-20 09:12:30');
INSERT INTO `audit_log` VALUES (180, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:12:46');
INSERT INTO `audit_log` VALUES (181, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:12:46');
INSERT INTO `audit_log` VALUES (182, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:12:46');
INSERT INTO `audit_log` VALUES (183, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 33, '2026-03-20 09:12:46');
INSERT INTO `audit_log` VALUES (184, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 46, '2026-03-20 09:12:46');
INSERT INTO `audit_log` VALUES (185, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 25, '2026-03-20 09:12:49');
INSERT INTO `audit_log` VALUES (186, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 28, '2026-03-20 09:12:49');
INSERT INTO `audit_log` VALUES (187, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 27, '2026-03-20 09:12:49');
INSERT INTO `audit_log` VALUES (188, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 38, '2026-03-20 09:12:49');
INSERT INTO `audit_log` VALUES (189, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 31, '2026-03-20 09:12:49');
INSERT INTO `audit_log` VALUES (190, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 15, '2026-03-20 09:12:52');
INSERT INTO `audit_log` VALUES (191, 101, 'student_a', 'STUDENT', 'AuthController#logout', 'POST', '/api/auth/logout', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 13, '2026-03-20 09:13:03');
INSERT INTO `audit_log` VALUES (192, 1, 'admin', 'SUPER_ADMIN', 'AdminController#dashboard', 'GET', '/api/admin/dashboard', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 37, '2026-03-20 09:13:14');
INSERT INTO `audit_log` VALUES (193, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCategories', 'GET', '/api/admin/categories', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 9, '2026-03-20 09:13:22');
INSERT INTO `audit_log` VALUES (194, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCategories', 'GET', '/api/admin/categories', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:13:30');
INSERT INTO `audit_log` VALUES (195, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 09:13:30');
INSERT INTO `audit_log` VALUES (196, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCategories', 'GET', '/api/admin/categories', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 09:13:34');
INSERT INTO `audit_log` VALUES (197, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCategories', 'GET', '/api/admin/categories', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:13:36');
INSERT INTO `audit_log` VALUES (198, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:13:36');
INSERT INTO `audit_log` VALUES (199, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 9, '2026-03-20 09:13:45');
INSERT INTO `audit_log` VALUES (200, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseResources', 'GET', '/api/admin/courses/1/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 09:13:45');
INSERT INTO `audit_log` VALUES (201, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseChapters', 'GET', '/api/admin/courses/1/chapters', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-20 09:13:45');
INSERT INTO `audit_log` VALUES (202, 1, 'admin', 'SUPER_ADMIN', 'AdminController#uploadCourseResource', 'POST', '/api/admin/courses/1/resources/upload', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 80, '2026-03-20 09:14:12');
INSERT INTO `audit_log` VALUES (203, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseResources', 'GET', '/api/admin/courses/1/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 13, '2026-03-20 09:14:12');
INSERT INTO `audit_log` VALUES (204, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listAgents', 'GET', '/api/admin/agents', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 44, '2026-03-20 09:14:20');
INSERT INTO `audit_log` VALUES (205, 1, 'admin', 'SUPER_ADMIN', 'AdminController#allOrders', 'GET', '/api/admin/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:14:22');
INSERT INTO `audit_log` VALUES (206, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listRateLimitRules', 'GET', '/api/admin/ops/rate-limit/rules', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 09:14:24');
INSERT INTO `audit_log` VALUES (207, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listRateLimitCounters', 'GET', '/api/admin/ops/rate-limit/counters', 'limit=100', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 9, '2026-03-20 09:14:24');
INSERT INTO `audit_log` VALUES (208, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryAuditLogs', 'GET', '/api/admin/ops/audit/logs', 'page=1&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 28, '2026-03-20 09:14:24');
INSERT INTO `audit_log` VALUES (209, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryLoginLogs', 'GET', '/api/admin/ops/login/logs', 'page=1&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 30, '2026-03-20 09:14:24');
INSERT INTO `audit_log` VALUES (210, 1, 'admin', 'SUPER_ADMIN', 'AdminController#dashboard', 'GET', '/api/admin/dashboard', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-20 09:14:25');
INSERT INTO `audit_log` VALUES (211, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCategories', 'GET', '/api/admin/categories', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:18:56');
INSERT INTO `audit_log` VALUES (212, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-20 09:18:56');
INSERT INTO `audit_log` VALUES (213, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 17, '2026-03-20 09:18:57');
INSERT INTO `audit_log` VALUES (214, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseResources', 'GET', '/api/admin/courses/1/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-20 09:18:57');
INSERT INTO `audit_log` VALUES (215, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseChapters', 'GET', '/api/admin/courses/1/chapters', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 16, '2026-03-20 09:18:57');
INSERT INTO `audit_log` VALUES (216, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listAgents', 'GET', '/api/admin/agents', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 09:19:34');
INSERT INTO `audit_log` VALUES (217, 1, 'admin', 'SUPER_ADMIN', 'AdminController#allOrders', 'GET', '/api/admin/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:19:36');
INSERT INTO `audit_log` VALUES (218, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listRateLimitCounters', 'GET', '/api/admin/ops/rate-limit/counters', 'limit=100', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:19:37');
INSERT INTO `audit_log` VALUES (219, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listRateLimitRules', 'GET', '/api/admin/ops/rate-limit/rules', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:19:37');
INSERT INTO `audit_log` VALUES (220, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryLoginLogs', 'GET', '/api/admin/ops/login/logs', 'page=1&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 26, '2026-03-20 09:19:37');
INSERT INTO `audit_log` VALUES (221, 1, 'admin', 'SUPER_ADMIN', 'AdminController#queryAuditLogs', 'GET', '/api/admin/ops/audit/logs', 'page=1&size=10', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 49, '2026-03-20 09:19:37');
INSERT INTO `audit_log` VALUES (222, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listAgents', 'GET', '/api/admin/agents', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-20 09:19:39');
INSERT INTO `audit_log` VALUES (223, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:19:40');
INSERT INTO `audit_log` VALUES (224, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseChapters', 'GET', '/api/admin/courses/1/chapters', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:19:40');
INSERT INTO `audit_log` VALUES (225, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseResources', 'GET', '/api/admin/courses/1/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:19:40');
INSERT INTO `audit_log` VALUES (226, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listAgents', 'GET', '/api/admin/agents', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 09:19:42');
INSERT INTO `audit_log` VALUES (227, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:19:43');
INSERT INTO `audit_log` VALUES (228, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseChapters', 'GET', '/api/admin/courses/1/chapters', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:19:43');
INSERT INTO `audit_log` VALUES (229, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseResources', 'GET', '/api/admin/courses/1/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:19:43');
INSERT INTO `audit_log` VALUES (230, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCategories', 'GET', '/api/admin/categories', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:19:44');
INSERT INTO `audit_log` VALUES (231, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 18, '2026-03-20 09:19:44');
INSERT INTO `audit_log` VALUES (232, 1, 'admin', 'SUPER_ADMIN', 'AuthController#logout', 'POST', '/api/auth/logout', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-20 09:19:47');
INSERT INTO `audit_log` VALUES (233, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:19:53');
INSERT INTO `audit_log` VALUES (234, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:19:53');
INSERT INTO `audit_log` VALUES (235, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:19:53');
INSERT INTO `audit_log` VALUES (236, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:19:53');
INSERT INTO `audit_log` VALUES (237, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:19:53');
INSERT INTO `audit_log` VALUES (238, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:19:57');
INSERT INTO `audit_log` VALUES (239, 101, 'student_a', 'STUDENT', 'StudentController#createOrder', 'POST', '/api/student/orders', NULL, '{\"agentCourseId\":1}', '0:0:0:0:0:0:0:1', 1, NULL, 32, '2026-03-20 09:20:02');
INSERT INTO `audit_log` VALUES (240, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:20:02');
INSERT INTO `audit_log` VALUES (241, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:20:02');
INSERT INTO `audit_log` VALUES (242, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-20 09:20:02');
INSERT INTO `audit_log` VALUES (243, 101, 'student_a', 'STUDENT', 'StudentController#payMock', 'POST', '/api/student/orders/ORD202603200920019739/pay-mock', 'channel=MOCK', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 14, '2026-03-20 09:20:13');
INSERT INTO `audit_log` VALUES (244, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:20:13');
INSERT INTO `audit_log` VALUES (245, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:20:13');
INSERT INTO `audit_log` VALUES (246, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:20:13');
INSERT INTO `audit_log` VALUES (247, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 15, '2026-03-20 09:20:19');
INSERT INTO `audit_log` VALUES (248, 101, 'student_a', 'STUDENT', 'StudentController#playResource', 'GET', '/api/student/resources/1/play', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-20 09:20:23');
INSERT INTO `audit_log` VALUES (249, 101, 'student_a', 'STUDENT', 'StudentController#downloadResource', 'GET', '/api/student/resources/1/download', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:20:37');
INSERT INTO `audit_log` VALUES (250, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:21:05');
INSERT INTO `audit_log` VALUES (251, 101, 'student_a', 'STUDENT', 'AuthController#myLoginLogs', 'GET', '/api/auth/login-logs', 'page=1&size=20', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 11, '2026-03-20 09:21:05');
INSERT INTO `audit_log` VALUES (252, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 13, '2026-03-20 09:21:05');
INSERT INTO `audit_log` VALUES (253, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:21:09');
INSERT INTO `audit_log` VALUES (254, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:21:11');
INSERT INTO `audit_log` VALUES (255, 101, 'student_a', 'STUDENT', 'AiController#chat', 'POST', '/api/ai/chat', NULL, '{\"sessionId\":null,\"content\":\"66\"}', '0:0:0:0:0:0:0:1', 1, NULL, 72, '2026-03-20 09:21:15');
INSERT INTO `audit_log` VALUES (256, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:21:15');
INSERT INTO `audit_log` VALUES (257, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:21:15');
INSERT INTO `audit_log` VALUES (258, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:21:28');
INSERT INTO `audit_log` VALUES (259, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:21:29');
INSERT INTO `audit_log` VALUES (260, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:21:29');
INSERT INTO `audit_log` VALUES (261, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:21:29');
INSERT INTO `audit_log` VALUES (262, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 09:21:30');
INSERT INTO `audit_log` VALUES (263, 101, 'student_a', 'STUDENT', 'StudentController#playResource', 'GET', '/api/student/resources/1/play', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-20 09:21:32');
INSERT INTO `audit_log` VALUES (264, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:21:41');
INSERT INTO `audit_log` VALUES (265, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 09:21:41');
INSERT INTO `audit_log` VALUES (266, 101, 'student_a', 'STUDENT', 'AuthController#myLoginLogs', 'GET', '/api/auth/login-logs', 'page=1&size=20', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-20 09:21:41');
INSERT INTO `audit_log` VALUES (267, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:21:49');
INSERT INTO `audit_log` VALUES (268, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 11, '2026-03-20 09:21:50');
INSERT INTO `audit_log` VALUES (269, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:21:51');
INSERT INTO `audit_log` VALUES (270, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:21:51');
INSERT INTO `audit_log` VALUES (271, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:21:51');
INSERT INTO `audit_log` VALUES (272, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 09:21:52');
INSERT INTO `audit_log` VALUES (273, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:21:53');
INSERT INTO `audit_log` VALUES (274, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:21:53');
INSERT INTO `audit_log` VALUES (275, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:21:53');
INSERT INTO `audit_log` VALUES (276, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-20 09:21:53');
INSERT INTO `audit_log` VALUES (277, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-20 09:21:53');
INSERT INTO `audit_log` VALUES (278, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:22:01');
INSERT INTO `audit_log` VALUES (279, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 09:22:01');
INSERT INTO `audit_log` VALUES (280, 101, 'student_a', 'STUDENT', 'AuthController#myLoginLogs', 'GET', '/api/auth/login-logs', 'page=1&size=20', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 9, '2026-03-20 09:22:01');
INSERT INTO `audit_log` VALUES (281, 101, 'student_a', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:22:05');
INSERT INTO `audit_log` VALUES (282, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 9, '2026-03-20 09:22:06');
INSERT INTO `audit_log` VALUES (283, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:22:07');
INSERT INTO `audit_log` VALUES (284, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:22:07');
INSERT INTO `audit_log` VALUES (285, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:22:07');
INSERT INTO `audit_log` VALUES (286, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:22:09');
INSERT INTO `audit_log` VALUES (287, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:22:10');
INSERT INTO `audit_log` VALUES (288, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 09:22:10');
INSERT INTO `audit_log` VALUES (289, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:22:10');
INSERT INTO `audit_log` VALUES (290, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:22:10');
INSERT INTO `audit_log` VALUES (291, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-20 09:22:10');
INSERT INTO `audit_log` VALUES (292, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 7, '2026-03-20 09:22:13');
INSERT INTO `audit_log` VALUES (293, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 09:22:17');
INSERT INTO `audit_log` VALUES (294, 101, 'student_a', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 10, '2026-03-20 09:22:22');
INSERT INTO `audit_log` VALUES (295, 101, 'student_a', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:22:23');
INSERT INTO `audit_log` VALUES (296, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:22:23');
INSERT INTO `audit_log` VALUES (297, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:22:23');
INSERT INTO `audit_log` VALUES (298, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:22:24');
INSERT INTO `audit_log` VALUES (299, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 09:22:24');
INSERT INTO `audit_log` VALUES (300, 101, 'student_a', 'STUDENT', 'AuthController#myLoginLogs', 'GET', '/api/auth/login-logs', 'page=1&size=20', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 10, '2026-03-20 09:22:24');
INSERT INTO `audit_log` VALUES (301, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 29, '2026-03-20 09:22:26');
INSERT INTO `audit_log` VALUES (302, 101, 'student_a', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 09:22:28');
INSERT INTO `audit_log` VALUES (303, 101, 'student_a', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 09:22:28');
INSERT INTO `audit_log` VALUES (304, 101, 'student_a', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 0, '2026-03-20 09:22:28');
INSERT INTO `audit_log` VALUES (305, 101, 'student_a', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 6, '2026-03-20 09:22:28');
INSERT INTO `audit_log` VALUES (306, 101, 'student_a', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 09:22:28');
INSERT INTO `audit_log` VALUES (307, 101, 'student_a', 'STUDENT', 'AuthController#logout', 'POST', '/api/auth/logout', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-20 09:22:30');
INSERT INTO `audit_log` VALUES (308, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 25, '2026-03-20 10:45:02');
INSERT INTO `audit_log` VALUES (309, 103, 'liuyufu', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 29, '2026-03-20 10:45:02');
INSERT INTO `audit_log` VALUES (310, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 46, '2026-03-20 10:45:02');
INSERT INTO `audit_log` VALUES (311, 103, 'liuyufu', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 96, '2026-03-20 10:45:02');
INSERT INTO `audit_log` VALUES (312, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 115, '2026-03-20 10:45:02');
INSERT INTO `audit_log` VALUES (313, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 80, '2026-03-20 10:54:17');
INSERT INTO `audit_log` VALUES (314, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 29, '2026-03-20 10:54:23');
INSERT INTO `audit_log` VALUES (315, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 13, '2026-03-20 10:54:23');
INSERT INTO `audit_log` VALUES (316, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 57, '2026-03-20 10:54:23');
INSERT INTO `audit_log` VALUES (317, 103, 'liuyufu', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 63, '2026-03-20 10:54:25');
INSERT INTO `audit_log` VALUES (318, 103, 'liuyufu', 'STUDENT', 'StudentController#createOrder', 'POST', '/api/student/orders', NULL, '{\"agentCourseId\":1}', '0:0:0:0:0:0:0:1', 1, NULL, 83, '2026-03-20 10:54:29');
INSERT INTO `audit_log` VALUES (319, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 8, '2026-03-20 10:54:29');
INSERT INTO `audit_log` VALUES (320, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 12, '2026-03-20 10:54:29');
INSERT INTO `audit_log` VALUES (321, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 19, '2026-03-20 10:54:29');
INSERT INTO `audit_log` VALUES (322, 103, 'liuyufu', 'STUDENT', 'StudentController#payMock', 'POST', '/api/student/orders/ORD202603201054298644/pay-mock', 'channel=MOCK', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 49, '2026-03-20 10:54:34');
INSERT INTO `audit_log` VALUES (323, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 10:54:34');
INSERT INTO `audit_log` VALUES (324, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 10:54:34');
INSERT INTO `audit_log` VALUES (325, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 10:54:34');
INSERT INTO `audit_log` VALUES (326, 103, 'liuyufu', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 20, '2026-03-20 10:54:47');
INSERT INTO `audit_log` VALUES (327, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 10:54:49');
INSERT INTO `audit_log` VALUES (328, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 10:54:49');
INSERT INTO `audit_log` VALUES (329, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 13, '2026-03-20 10:54:49');
INSERT INTO `audit_log` VALUES (330, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 38, '2026-03-20 10:54:51');
INSERT INTO `audit_log` VALUES (331, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 10:55:00');
INSERT INTO `audit_log` VALUES (332, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 17, '2026-03-20 10:55:00');
INSERT INTO `audit_log` VALUES (333, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 10, '2026-03-20 10:55:01');
INSERT INTO `audit_log` VALUES (334, 103, 'liuyufu', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 10:55:03');
INSERT INTO `audit_log` VALUES (335, 103, 'liuyufu', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 10:55:04');
INSERT INTO `audit_log` VALUES (336, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 11, '2026-03-20 10:55:04');
INSERT INTO `audit_log` VALUES (337, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 10:55:04');
INSERT INTO `audit_log` VALUES (338, 103, 'liuyufu', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 22, '2026-03-20 10:55:05');
INSERT INTO `audit_log` VALUES (339, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 25, '2026-03-20 10:55:05');
INSERT INTO `audit_log` VALUES (340, 103, 'liuyufu', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 10:56:52');
INSERT INTO `audit_log` VALUES (341, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 10:56:55');
INSERT INTO `audit_log` VALUES (342, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 10:56:55');
INSERT INTO `audit_log` VALUES (343, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 10:56:55');
INSERT INTO `audit_log` VALUES (344, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 9, '2026-03-20 10:56:56');
INSERT INTO `audit_log` VALUES (345, 103, 'liuyufu', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 10:56:57');
INSERT INTO `audit_log` VALUES (346, 103, 'liuyufu', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 15, '2026-03-20 10:56:57');
INSERT INTO `audit_log` VALUES (347, 103, 'liuyufu', 'STUDENT', 'AuthController#myLoginLogs', 'GET', '/api/auth/login-logs', 'page=1&size=20', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 155, '2026-03-20 10:56:57');
INSERT INTO `audit_log` VALUES (348, 103, 'liuyufu', 'STUDENT', 'AiController#sessions', 'GET', '/api/ai/sessions', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 10:56:58');
INSERT INTO `audit_log` VALUES (349, 103, 'liuyufu', 'STUDENT', 'AuthController#logout', 'POST', '/api/auth/logout', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 9, '2026-03-20 10:57:00');
INSERT INTO `audit_log` VALUES (350, 1, 'admin', 'SUPER_ADMIN', 'AdminController#dashboard', 'GET', '/api/admin/dashboard', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 10, '2026-03-20 10:57:07');
INSERT INTO `audit_log` VALUES (351, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 10:58:01');
INSERT INTO `audit_log` VALUES (352, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCategories', 'GET', '/api/admin/categories', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 5, '2026-03-20 10:58:01');
INSERT INTO `audit_log` VALUES (353, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 10:58:06');
INSERT INTO `audit_log` VALUES (354, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseResources', 'GET', '/api/admin/courses/1/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 18, '2026-03-20 10:58:06');
INSERT INTO `audit_log` VALUES (355, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourseChapters', 'GET', '/api/admin/courses/1/chapters', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 20, '2026-03-20 10:58:06');
INSERT INTO `audit_log` VALUES (356, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCategories', 'GET', '/api/admin/categories', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 10:58:08');
INSERT INTO `audit_log` VALUES (357, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCourses', 'GET', '/api/admin/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 10:58:08');
INSERT INTO `audit_log` VALUES (358, 1, 'admin', 'SUPER_ADMIN', 'AdminController#listCategories', 'GET', '/api/admin/categories', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 10:58:09');
INSERT INTO `audit_log` VALUES (359, 1, 'admin', 'SUPER_ADMIN', 'AuthController#logout', 'POST', '/api/auth/logout', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 29, '2026-03-20 11:00:12');
INSERT INTO `audit_log` VALUES (360, 103, 'liuyufu', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 11:00:26');
INSERT INTO `audit_log` VALUES (361, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 11:00:26');
INSERT INTO `audit_log` VALUES (362, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 4, '2026-03-20 11:00:26');
INSERT INTO `audit_log` VALUES (363, 103, 'liuyufu', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 51, '2026-03-20 11:00:26');
INSERT INTO `audit_log` VALUES (364, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 54, '2026-03-20 11:00:26');
INSERT INTO `audit_log` VALUES (365, 103, 'liuyufu', 'STUDENT', 'StudentController#vipStatus', 'GET', '/api/student/vip/status', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 11:00:29');
INSERT INTO `audit_log` VALUES (366, 103, 'liuyufu', 'STUDENT', 'StudentController#myOrders', 'GET', '/api/student/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 11:00:29');
INSERT INTO `audit_log` VALUES (367, 103, 'liuyufu', 'STUDENT', 'StudentController#vipOrders', 'GET', '/api/student/vip/orders', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 2, '2026-03-20 11:00:29');
INSERT INTO `audit_log` VALUES (368, 103, 'liuyufu', 'STUDENT', 'StudentController#listMarketCourses', 'GET', '/api/student/courses', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 3, '2026-03-20 11:00:29');
INSERT INTO `audit_log` VALUES (369, 103, 'liuyufu', 'STUDENT', 'StudentController#learningProgress', 'GET', '/api/student/progress', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 1, '2026-03-20 11:00:33');
INSERT INTO `audit_log` VALUES (370, 103, 'liuyufu', 'STUDENT', 'AuthController#myLoginLogs', 'GET', '/api/auth/login-logs', 'page=1&size=20', NULL, '0:0:0:0:0:0:0:1', 1, NULL, 22, '2026-03-20 11:00:33');
INSERT INTO `audit_log` VALUES (371, 103, 'liuyufu', 'STUDENT', 'StudentController#courseSummary', 'GET', '/api/student/progress/course-summary', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 26, '2026-03-20 11:00:33');
INSERT INTO `audit_log` VALUES (372, 103, 'liuyufu', 'STUDENT', 'StudentController#myResources', 'GET', '/api/student/resources', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 14, '2026-03-20 11:00:37');
INSERT INTO `audit_log` VALUES (373, 103, 'liuyufu', 'STUDENT', 'StudentController#playResource', 'GET', '/api/student/resources/1/play', NULL, NULL, '0:0:0:0:0:0:0:1', 1, NULL, 14, '2026-03-20 11:00:46');

-- ----------------------------
-- Table structure for chat_session
-- ----------------------------
DROP TABLE IF EXISTS `chat_session`;
CREATE TABLE `chat_session`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` bigint NOT NULL,
  `active` tinyint NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL,
  `last_active_at` datetime NOT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_chat_session_student`(`student_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_session
-- ----------------------------
INSERT INTO `chat_session` VALUES (1, 101, 1, '2026-03-20 09:21:15', '2026-03-20 09:21:15', 0);

-- ----------------------------
-- Table structure for course
-- ----------------------------
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `category` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `base_price` decimal(10, 2) NOT NULL,
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `sales_count` bigint NOT NULL DEFAULT 0,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `category_id` bigint NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_course_category_id`(`category_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course
-- ----------------------------
INSERT INTO `course` VALUES (1, 'AI 提示词实战', '职业技能', '从零到一掌握提示词设计', 199.00, 'ONLINE', 2, 0, '2026-03-19 01:37:29', '2026-03-20 10:54:34', 1);
INSERT INTO `course` VALUES (2, '短视频脚本写作', '兴趣爱好', '高转化脚本模板', 99.00, 'ONLINE', 0, 0, '2026-03-19 01:37:29', '2026-03-19 01:37:29', 2);
INSERT INTO `course` VALUES (3, 'Excel 自动化提效', '职业技能', '办公效率课程', 159.00, 'DRAFT', 0, 0, '2026-03-19 01:37:29', '2026-03-19 01:37:29', 1);

-- ----------------------------
-- Table structure for course_category
-- ----------------------------
DROP TABLE IF EXISTS `course_category`;
CREATE TABLE `course_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `sort_no` int NOT NULL DEFAULT 100,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `name`(`name` ASC) USING BTREE,
  INDEX `idx_course_category_sort`(`sort_no` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_category
-- ----------------------------
INSERT INTO `course_category` VALUES (1, '职业技能', 999, '2026-03-19 15:12:38', '2026-03-19 15:12:38', 0);
INSERT INTO `course_category` VALUES (2, '兴趣爱好', 999, '2026-03-19 15:12:38', '2026-03-19 15:12:38', 0);

-- ----------------------------
-- Table structure for course_chapter
-- ----------------------------
DROP TABLE IF EXISTS `course_chapter`;
CREATE TABLE `course_chapter`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `course_id` bigint NOT NULL,
  `title` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `sort_no` int NOT NULL DEFAULT 100,
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_course_chapter_course`(`course_id` ASC) USING BTREE,
  INDEX `idx_course_chapter_sort`(`course_id` ASC, `sort_no` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_chapter
-- ----------------------------
INSERT INTO `course_chapter` VALUES (1, 1, 'Default Chapter', 1, 'Auto generated for legacy data', '2026-03-19 15:12:38', '2026-03-19 15:12:38', 0);
INSERT INTO `course_chapter` VALUES (2, 3, 'Default Chapter', 1, 'Auto generated for legacy data', '2026-03-19 15:12:38', '2026-03-19 15:12:38', 0);
INSERT INTO `course_chapter` VALUES (3, 2, 'Default Chapter', 1, 'Auto generated for legacy data', '2026-03-19 15:12:38', '2026-03-19 15:12:38', 0);

-- ----------------------------
-- Table structure for course_resource
-- ----------------------------
DROP TABLE IF EXISTS `course_resource`;
CREATE TABLE `course_resource`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `course_id` bigint NOT NULL,
  `title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `content_type` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `file_size` bigint NOT NULL,
  `storage_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_by` bigint NULL DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `chapter_id` bigint NULL DEFAULT NULL,
  `resource_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `text_content` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_course_resource_course`(`course_id` ASC) USING BTREE,
  INDEX `idx_course_resource_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_course_resource_chapter`(`chapter_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of course_resource
-- ----------------------------
INSERT INTO `course_resource` VALUES (1, 1, 'Attention Is All You Need', 'Attention Is All You Need.pdf', 'application/pdf', 10291177, 'D:\\2025\\agent\\course\\backend\\data\\course-resources\\1\\165630f009254152960fe4cbcb3ee72b.pdf', 1, '2026-03-20 09:14:12', 0, 1, 'FILE', NULL);

-- ----------------------------
-- Table structure for flyway_schema_history
-- ----------------------------
DROP TABLE IF EXISTS `flyway_schema_history`;
CREATE TABLE `flyway_schema_history`  (
  `installed_rank` int NOT NULL,
  `version` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `script` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `checksum` int NULL DEFAULT NULL,
  `installed_by` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`) USING BTREE,
  INDEX `flyway_schema_history_s_idx`(`success` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of flyway_schema_history
-- ----------------------------
INSERT INTO `flyway_schema_history` VALUES (1, '1', '<< Flyway Baseline >>', 'BASELINE', '<< Flyway Baseline >>', NULL, 'root', '2026-03-19 01:37:26', 0, 1);
INSERT INTO `flyway_schema_history` VALUES (2, '2', 'payment and audit enhancements', 'SQL', 'V2__payment_and_audit_enhancements.sql', 1353763341, 'root', '2026-03-19 01:37:26', 55, 1);
INSERT INTO `flyway_schema_history` VALUES (3, '3', 'course resource', 'SQL', 'V3__course_resource.sql', 555466935, 'root', '2026-03-19 01:37:26', 6, 1);
INSERT INTO `flyway_schema_history` VALUES (4, '4', 'login log', 'SQL', 'V4__login_log.sql', 1276001391, 'root', '2026-03-19 01:37:27', 6, 1);
INSERT INTO `flyway_schema_history` VALUES (5, '5', 'vip and learning progress', 'SQL', 'V5__vip_and_learning_progress.sql', -697700361, 'root', '2026-03-19 01:37:27', 13, 1);
INSERT INTO `flyway_schema_history` VALUES (6, '6', 'vip order info', 'SQL', 'V6__vip_order_info.sql', -1982491017, 'root', '2026-03-19 01:37:27', 7, 1);
INSERT INTO `flyway_schema_history` VALUES (7, '7', 'course category chapter and text resource', 'SQL', 'V7__course_category_chapter_and_text_resource.sql', -1593751711, 'root', '2026-03-19 15:12:38', 415, 1);

-- ----------------------------
-- Table structure for login_log
-- ----------------------------
DROP TABLE IF EXISTS `login_log`;
CREATE TABLE `login_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NULL DEFAULT NULL,
  `username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `role` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `action` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `user_agent` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `message` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_login_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_login_username`(`username` ASC) USING BTREE,
  INDEX `idx_login_action`(`action` ASC) USING BTREE,
  INDEX `idx_login_created_at`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 33 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of login_log
-- ----------------------------
INSERT INTO `login_log` VALUES (1, 1, 'admin', 'SUPER_ADMIN', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 01:38:24');
INSERT INTO `login_log` VALUES (2, 2, 'agent_a', 'AGENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 01:39:51');
INSERT INTO `login_log` VALUES (3, 101, 'student_a', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 01:40:18');
INSERT INTO `login_log` VALUES (4, 101, 'student_a', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 09:26:31');
INSERT INTO `login_log` VALUES (5, 1, 'admin', 'SUPER_ADMIN', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 09:29:08');
INSERT INTO `login_log` VALUES (6, 101, 'student_a', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 09:51:59');
INSERT INTO `login_log` VALUES (7, 103, 'liuyufu', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 10:44:09');
INSERT INTO `login_log` VALUES (8, 103, 'liuyufu', 'STUDENT', 'LOGOUT', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '用户退出登录', '2026-03-19 10:46:03');
INSERT INTO `login_log` VALUES (9, 1, 'admin', 'SUPER_ADMIN', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 10:46:10');
INSERT INTO `login_log` VALUES (10, 101, 'student_a', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 15:13:15');
INSERT INTO `login_log` VALUES (11, 101, 'student_a', 'STUDENT', 'LOGOUT', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '用户退出登录', '2026-03-19 15:13:24');
INSERT INTO `login_log` VALUES (12, 101, 'student_a', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 17:25:48');
INSERT INTO `login_log` VALUES (13, 101, 'student_a', 'STUDENT', 'LOGOUT', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '用户退出登录', '2026-03-19 17:52:35');
INSERT INTO `login_log` VALUES (14, 1, 'admin', 'SUPER_ADMIN', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 17:52:53');
INSERT INTO `login_log` VALUES (15, 1, 'admin', 'SUPER_ADMIN', 'LOGOUT', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '用户退出登录', '2026-03-19 17:59:20');
INSERT INTO `login_log` VALUES (16, 101, 'student_a', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-19 17:59:31');
INSERT INTO `login_log` VALUES (17, NULL, 'admin', NULL, 'LOGIN_FAIL', '0:0:0:0:0:0:0:1', 'curl/8.18.0', '用户名或密码错误', '2026-03-19 18:08:44');
INSERT INTO `login_log` VALUES (18, 1, 'admin', 'SUPER_ADMIN', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-20 01:27:40');
INSERT INTO `login_log` VALUES (19, 1, 'admin', 'SUPER_ADMIN', 'LOGOUT', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '用户退出登录', '2026-03-20 01:28:24');
INSERT INTO `login_log` VALUES (20, 101, 'student_a', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-20 01:28:36');
INSERT INTO `login_log` VALUES (21, 101, 'student_a', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-20 09:11:26');
INSERT INTO `login_log` VALUES (22, 101, 'student_a', 'STUDENT', 'LOGOUT', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '用户退出登录', '2026-03-20 09:13:03');
INSERT INTO `login_log` VALUES (23, 1, 'admin', 'SUPER_ADMIN', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-20 09:13:13');
INSERT INTO `login_log` VALUES (24, 1, 'admin', 'SUPER_ADMIN', 'LOGOUT', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '用户退出登录', '2026-03-20 09:19:47');
INSERT INTO `login_log` VALUES (25, 101, 'student_a', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-20 09:19:53');
INSERT INTO `login_log` VALUES (26, 101, 'student_a', 'STUDENT', 'LOGOUT', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '用户退出登录', '2026-03-20 09:22:30');
INSERT INTO `login_log` VALUES (27, NULL, 'student_a', NULL, 'LOGIN_FAIL', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '用户名或密码错误', '2026-03-20 10:44:47');
INSERT INTO `login_log` VALUES (28, 103, 'liuyufu', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-20 10:45:02');
INSERT INTO `login_log` VALUES (29, 103, 'liuyufu', 'STUDENT', 'LOGOUT', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '用户退出登录', '2026-03-20 10:57:00');
INSERT INTO `login_log` VALUES (30, 1, 'admin', 'SUPER_ADMIN', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-20 10:57:07');
INSERT INTO `login_log` VALUES (31, 1, 'admin', 'SUPER_ADMIN', 'LOGOUT', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '用户退出登录', '2026-03-20 11:00:12');
INSERT INTO `login_log` VALUES (32, 103, 'liuyufu', 'STUDENT', 'LOGIN_SUCCESS', '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/145.0.0.0 Safari/537.36', '登录成功', '2026-03-20 11:00:26');

-- ----------------------------
-- Table structure for order_info
-- ----------------------------
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `student_id` bigint NOT NULL,
  `agent_id` bigint NOT NULL,
  `course_id` bigint NOT NULL,
  `amount` decimal(10, 2) NOT NULL,
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `pay_channel` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `pay_trade_no` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `paid_at` datetime NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no` ASC) USING BTREE,
  INDEX `idx_order_student`(`student_id` ASC) USING BTREE,
  INDEX `idx_order_agent`(`agent_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order_info
-- ----------------------------
INSERT INTO `order_info` VALUES (1, 'ORD202603200920019739', 101, 2, 1, 189.00, 'PAID', 'MOCK', 'TRADE-6795ffedc54443f3ad', '2026-03-20 09:20:02', '2026-03-20 09:20:13', '模拟支付成功', 0);
INSERT INTO `order_info` VALUES (2, 'ORD202603201054298644', 103, 2, 1, 189.00, 'PAID', 'MOCK', 'TRADE-5abe8cdc7eb04a999c', '2026-03-20 10:54:29', '2026-03-20 10:54:34', '模拟支付成功', 0);

-- ----------------------------
-- Table structure for service_message
-- ----------------------------
DROP TABLE IF EXISTS `service_message`;
CREATE TABLE `service_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` bigint NOT NULL,
  `student_id` bigint NOT NULL,
  `sender` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime NOT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_service_message_session`(`session_id` ASC) USING BTREE,
  INDEX `idx_service_message_student`(`student_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service_message
-- ----------------------------
INSERT INTO `service_message` VALUES (1, 1, 101, 'STUDENT', '66', '2026-03-20 09:21:15', 0);
INSERT INTO `service_message` VALUES (2, 1, 101, 'AI', '抱歉，我正在处理你的问题，请稍后再试。', '2026-03-20 09:21:15', 0);

-- ----------------------------
-- Table structure for student_learning_progress
-- ----------------------------
DROP TABLE IF EXISTS `student_learning_progress`;
CREATE TABLE `student_learning_progress`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` bigint NOT NULL,
  `course_id` bigint NOT NULL,
  `resource_id` bigint NOT NULL,
  `watched_seconds` bigint NOT NULL DEFAULT 0,
  `duration_seconds` bigint NOT NULL DEFAULT 0,
  `progress_percent` decimal(6, 2) NOT NULL DEFAULT 0.00,
  `completed` tinyint NOT NULL DEFAULT 0,
  `last_watched_at` datetime NOT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_learning_student_resource`(`student_id` ASC, `resource_id` ASC) USING BTREE,
  INDEX `idx_learning_student`(`student_id` ASC) USING BTREE,
  INDEX `idx_learning_course`(`course_id` ASC) USING BTREE,
  INDEX `idx_learning_last_watched`(`last_watched_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student_learning_progress
-- ----------------------------

-- ----------------------------
-- Table structure for sys_agent_perm
-- ----------------------------
DROP TABLE IF EXISTS `sys_agent_perm`;
CREATE TABLE `sys_agent_perm`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `agent_id` bigint NOT NULL,
  `perm_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_agent_perm`(`agent_id` ASC, `perm_code` ASC) USING BTREE,
  INDEX `idx_agent_id`(`agent_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_agent_perm
-- ----------------------------
INSERT INTO `sys_agent_perm` VALUES (1, 2, 'AGENT_COURSE_MANAGE', '2026-03-19 01:37:29');
INSERT INTO `sys_agent_perm` VALUES (2, 2, 'AGENT_ORDER_MANAGE', '2026-03-19 01:37:29');
INSERT INTO `sys_agent_perm` VALUES (3, 2, 'AGENT_STUDENT_VIEW', '2026-03-19 01:37:29');
INSERT INTO `sys_agent_perm` VALUES (4, 2, 'AGENT_DASHBOARD_VIEW', '2026-03-19 01:37:29');
INSERT INTO `sys_agent_perm` VALUES (5, 3, 'AGENT_ORDER_MANAGE', '2026-03-19 01:37:29');
INSERT INTO `sys_agent_perm` VALUES (6, 3, 'AGENT_DASHBOARD_VIEW', '2026-03-19 01:37:29');

-- ----------------------------
-- Table structure for sys_permission
-- ----------------------------
DROP TABLE IF EXISTS `sys_permission`;
CREATE TABLE `sys_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `perm_code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `perm_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `perm_code`(`perm_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_permission
-- ----------------------------
INSERT INTO `sys_permission` VALUES (1, 'AGENT_COURSE_MANAGE', '代理商课程管理', '2026-03-19 01:37:29', '2026-03-19 01:37:29');
INSERT INTO `sys_permission` VALUES (2, 'AGENT_ORDER_MANAGE', '代理商订单管理', '2026-03-19 01:37:29', '2026-03-19 01:37:29');
INSERT INTO `sys_permission` VALUES (3, 'AGENT_STUDENT_VIEW', '代理商学员查看', '2026-03-19 01:37:29', '2026-03-19 01:37:29');
INSERT INTO `sys_permission` VALUES (4, 'AGENT_DASHBOARD_VIEW', '代理商看板查看', '2026-03-19 01:37:29', '2026-03-19 01:37:29');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `password_hash` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `display_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `role` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `enabled` tinyint NOT NULL DEFAULT 1,
  `vip_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `vip_expire_at` datetime NULL DEFAULT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 104 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$Py4l6uDWhWgRXDjSOGLg/e3cZ6xzsR3wW0dzGMqkvFbINOKrAhrmq', '超级管理员', 'SUPER_ADMIN', 1, NULL, NULL, 0, '2026-03-19 01:37:29', '2026-03-19 01:37:29');
INSERT INTO `sys_user` VALUES (2, 'agent_a', '$2a$10$5fLjuJU/bzR6b1u1rQtf2eANX76qBZyXJzgUH2IgyiZF.8CzHFNEm', '代理商A', 'AGENT', 1, NULL, NULL, 0, '2026-03-19 01:37:29', '2026-03-19 01:37:29');
INSERT INTO `sys_user` VALUES (3, 'agent_b', '$2a$10$dD01IEpeZ2l2tcIZnyylYuYTvtAxyEbkqcyn5XB3dII6ufCwKW5re', '代理商B', 'AGENT', 1, NULL, NULL, 0, '2026-03-19 01:37:29', '2026-03-19 01:37:29');
INSERT INTO `sys_user` VALUES (101, 'student_a', '$2a$10$ap3ZqiWZ3Gqdz7Dgdu72A.c5thlbkHgIiVElQBOxmGCvjpSVM.SUm', '学员小王', 'STUDENT', 1, NULL, NULL, 0, '2026-03-19 01:37:29', '2026-03-19 01:37:29');
INSERT INTO `sys_user` VALUES (102, 'student_b', '$2a$10$iiaomqVmMvTMBGknWnChIu9Bq6owmgEZRLa/K7WbSegr85ZVD25WW', '学员小李', 'STUDENT', 1, NULL, NULL, 0, '2026-03-19 01:37:29', '2026-03-19 01:37:29');
INSERT INTO `sys_user` VALUES (103, 'liuyufu', '$2a$10$5FaUiVFQbTrVQ6dmHd.wyeE4ndbkZTR.Eord9P63ei3nfArNZWTlS', 'liuyufu', 'STUDENT', 1, 'YEARLY', '2027-04-19 10:44:27', 0, '2026-03-19 10:43:56', '2026-03-19 10:45:01');

-- ----------------------------
-- Table structure for vip_order_info
-- ----------------------------
DROP TABLE IF EXISTS `vip_order_info`;
CREATE TABLE `vip_order_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `student_id` bigint NOT NULL,
  `plan_type` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `amount` decimal(10, 2) NOT NULL,
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `pay_channel` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `pay_trade_no` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `vip_start_at` datetime NULL DEFAULT NULL,
  `vip_end_at` datetime NULL DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `paid_at` datetime NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
  `deleted` tinyint NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no` ASC) USING BTREE,
  INDEX `idx_vip_order_student`(`student_id` ASC) USING BTREE,
  INDEX `idx_vip_order_status`(`status` ASC) USING BTREE,
  INDEX `idx_vip_order_created`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of vip_order_info
-- ----------------------------
INSERT INTO `vip_order_info` VALUES (1, 'VIP202603191044195711', 103, 'MONTHLY', 39.90, 'PAID', 'MOCK', 'VIP-TRADE-c41ee8ce21db4f1d', '2026-03-19 10:44:27', '2026-04-19 10:44:27', '2026-03-19 10:44:19', '2026-03-19 10:44:27', 'VIP支付成功', 0);
INSERT INTO `vip_order_info` VALUES (2, 'VIP202603191044567059', 103, 'YEARLY', 399.00, 'PAID', 'MOCK', 'VIP-TRADE-e763cb9274d7440c', '2026-04-19 10:44:27', '2027-04-19 10:44:27', '2026-03-19 10:44:56', '2026-03-19 10:45:01', 'VIP支付成功', 0);
INSERT INTO `vip_order_info` VALUES (3, 'VIP202603200912066751', 101, 'MONTHLY', 39.90, 'CANCELED', 'ALIPAY_F2F', NULL, NULL, NULL, '2026-03-20 09:12:06', NULL, '学员主动取消 VIP 订单', 0);

SET FOREIGN_KEY_CHECKS = 1;
