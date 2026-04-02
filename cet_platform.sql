/*
 Navicat Premium Dump SQL

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80039 (8.0.39)
 Source Host           : localhost:3306
 Source Schema         : cet_platform

 Target Server Type    : MySQL
 Target Server Version : 80039 (8.0.39)
 File Encoding         : 65001

 Date: 08/03/2026 23:12:33
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for announcement
-- ----------------------------
DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `content_html` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'PUBLISHED',
  `created_by` bigint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of announcement
-- ----------------------------
INSERT INTO `announcement` VALUES (1, '系统公告：欢迎使用CET在线试题库系统', '<p>本系统支持题库导入、音频绑定、练习/模考、错题重组、个人笔记与学情分析。</p>', 'PUBLISHED', 1, '2026-03-06 13:50:32');

-- ----------------------------
-- Table structure for announcement_read
-- ----------------------------
DROP TABLE IF EXISTS `announcement_read`;
CREATE TABLE `announcement_read`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `announcement_id` bigint NOT NULL,
  `read_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_announcement`(`user_id` ASC, `announcement_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of announcement_read
-- ----------------------------

-- ----------------------------
-- Table structure for attempt
-- ----------------------------
DROP TABLE IF EXISTS `attempt`;
CREATE TABLE `attempt`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `paper_id` bigint NOT NULL,
  `mode` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `section` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'IN_PROGRESS',
  `started_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deadline_at` datetime NULL DEFAULT NULL,
  `submitted_at` datetime NULL DEFAULT NULL,
  `objective_score` decimal(6, 2) NOT NULL DEFAULT 0.00,
  `subjective_score` decimal(6, 2) NOT NULL DEFAULT 0.00,
  `total_score` decimal(6, 2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 31 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of attempt
-- ----------------------------
INSERT INTO `attempt` VALUES (1, 2, 1, 'PRACTICE', NULL, 'IN_PROGRESS', '2026-03-06 15:31:31', NULL, NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (2, 2, 1, 'MOCK', NULL, 'SUBMITTED', '2026-03-06 17:42:51', '2026-03-06 19:47:51', '2026-03-06 17:46:52', 78.10, 0.00, 78.10);
INSERT INTO `attempt` VALUES (3, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-06 17:58:47', '2026-03-06 20:03:47', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (4, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-06 18:09:16', '2026-03-06 20:14:16', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (5, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-06 18:09:23', '2026-03-06 20:14:23', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (6, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-06 18:09:32', '2026-03-06 20:14:32', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (7, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-06 18:09:54', '2026-03-06 20:14:54', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (8, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-06 18:18:17', '2026-03-06 20:23:17', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (9, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-06 18:18:24', '2026-03-06 20:23:24', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (10, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-06 18:35:32', '2026-03-06 20:40:32', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (11, 2, 1, 'PRACTICE', 'WRITING', 'IN_PROGRESS', '2026-03-07 00:45:16', NULL, NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (12, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-07 01:48:20', '2026-03-07 03:53:20', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (13, 2, 1, 'PRACTICE', 'LISTENING', 'IN_PROGRESS', '2026-03-08 11:03:11', NULL, NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (14, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-08 11:03:21', '2026-03-08 13:08:21', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (16, 2, 1, 'PRACTICE', 'READING', 'IN_PROGRESS', '2026-03-08 11:55:08', NULL, NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (18, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-08 13:34:11', '2026-03-08 15:39:11', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (19, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-08 13:55:24', '2026-03-08 16:00:24', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (20, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-08 14:45:24', '2026-03-08 16:50:24', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (27, 2, 7, 'WRONG', NULL, 'IN_PROGRESS', '2026-03-08 21:07:34', NULL, NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (28, 2, 7, 'WRONG', NULL, 'IN_PROGRESS', '2026-03-08 21:14:26', NULL, NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (29, 2, 1, 'MOCK', NULL, 'IN_PROGRESS', '2026-03-08 21:32:01', '2026-03-08 23:37:01', NULL, 0.00, 0.00, 0.00);
INSERT INTO `attempt` VALUES (30, 2, 1, 'PRACTICE', 'TRANSLATION', 'IN_PROGRESS', '2026-03-08 22:51:12', NULL, NULL, 0.00, 0.00, 0.00);

-- ----------------------------
-- Table structure for attempt_answer
-- ----------------------------
DROP TABLE IF EXISTS `attempt_answer`;
CREATE TABLE `attempt_answer`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `attempt_id` bigint NOT NULL,
  `question_id` bigint NOT NULL,
  `answer_text` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `is_correct` tinyint(1) NULL DEFAULT NULL,
  `saved_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_attempt_question`(`attempt_id` ASC, `question_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 70 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of attempt_answer
-- ----------------------------
INSERT INTO `attempt_answer` VALUES (1, 2, 1, 'Everyone wants to become a better person, and so do I. To improve myself, I have made a clear plan.\nFirst, I will keep reading every day. Books can open my mind and help me learn more knowledge. Second, I will exercise regularly to stay healthy, because a strong body is the 基础 of everything. Third, I will try to be more patient and polite when getting along with others.\nI also plan to learn new skills, such as English and computer technology. By sticking to small good habits, I believe I will make great progress step by step. Improving myself is a long journey, but I will keep going and never give up.', NULL, '2026-03-06 17:43:41');
INSERT INTO `attempt_answer` VALUES (2, 2, 2, 'A', 1, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (3, 2, 3, 'C', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (4, 2, 4, 'D', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (5, 2, 5, 'D', 1, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (6, 2, 6, 'B', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (7, 2, 7, 'B', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (8, 2, 8, 'C', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (9, 2, 9, 'A', 1, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (10, 2, 10, 'D', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (11, 2, 11, 'C', 1, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (12, 2, 12, 'A', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (13, 2, 13, 'D', 1, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (14, 2, 14, 'B', 1, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (15, 2, 15, 'A', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (16, 2, 17, 'A', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (17, 2, 16, 'A', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (18, 2, 18, 'C', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (19, 2, 19, 'A', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (20, 2, 21, 'C', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (21, 2, 20, 'B', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (22, 2, 22, 'D', 1, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (23, 2, 23, 'A', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (24, 2, 24, 'D', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (25, 2, 25, 'C', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (26, 2, 26, 'D', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (27, 2, 27, 'A', NULL, '2026-03-06 17:44:37');
INSERT INTO `attempt_answer` VALUES (28, 2, 28, 'B', NULL, '2026-03-06 17:44:42');
INSERT INTO `attempt_answer` VALUES (29, 2, 29, 'C', NULL, '2026-03-06 17:44:44');
INSERT INTO `attempt_answer` VALUES (30, 2, 30, 'D', NULL, '2026-03-06 17:44:46');
INSERT INTO `attempt_answer` VALUES (31, 2, 31, 'E', NULL, '2026-03-06 17:44:48');
INSERT INTO `attempt_answer` VALUES (32, 2, 32, 'F', NULL, '2026-03-06 17:44:50');
INSERT INTO `attempt_answer` VALUES (33, 2, 33, 'G', NULL, '2026-03-06 17:44:52');
INSERT INTO `attempt_answer` VALUES (34, 2, 34, 'H', NULL, '2026-03-06 17:44:54');
INSERT INTO `attempt_answer` VALUES (35, 2, 35, 'I', NULL, '2026-03-06 17:44:59');
INSERT INTO `attempt_answer` VALUES (36, 2, 36, 'J', NULL, '2026-03-06 17:45:01');
INSERT INTO `attempt_answer` VALUES (37, 2, 37, 'A', NULL, '2026-03-06 17:45:26');
INSERT INTO `attempt_answer` VALUES (38, 2, 38, 'B', NULL, '2026-03-06 17:45:28');
INSERT INTO `attempt_answer` VALUES (39, 2, 39, 'C', NULL, '2026-03-06 17:45:30');
INSERT INTO `attempt_answer` VALUES (40, 2, 40, 'D', NULL, '2026-03-06 17:45:33');
INSERT INTO `attempt_answer` VALUES (41, 2, 41, 'E', NULL, '2026-03-06 17:45:35');
INSERT INTO `attempt_answer` VALUES (42, 2, 42, 'F', NULL, '2026-03-06 17:45:38');
INSERT INTO `attempt_answer` VALUES (43, 2, 43, 'G', NULL, '2026-03-06 17:45:40');
INSERT INTO `attempt_answer` VALUES (44, 2, 44, 'H', NULL, '2026-03-06 17:45:43');
INSERT INTO `attempt_answer` VALUES (45, 2, 45, 'I', NULL, '2026-03-06 17:45:45');
INSERT INTO `attempt_answer` VALUES (46, 2, 46, 'J', NULL, '2026-03-06 17:45:47');
INSERT INTO `attempt_answer` VALUES (47, 2, 47, 'A', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (48, 2, 48, 'A', 1, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (49, 2, 49, 'B', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (50, 2, 50, 'C', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (51, 2, 51, 'D', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (52, 2, 52, 'C', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (53, 2, 53, 'C', 1, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (54, 2, 54, 'C', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (55, 2, 55, 'A', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (56, 2, 56, 'D', 0, '2026-03-06 17:46:52');
INSERT INTO `attempt_answer` VALUES (57, 2, 57, '阿福是u疾病发生了巨额罚款莫里斯兑换积分hi斯克北方', NULL, '2026-03-06 17:46:48');
INSERT INTO `attempt_answer` VALUES (58, 5, 5, 'D', NULL, '2026-03-06 18:09:27');
INSERT INTO `attempt_answer` VALUES (59, 5, 8, 'C', NULL, '2026-03-06 18:09:29');
INSERT INTO `attempt_answer` VALUES (60, 5, 6, 'A', NULL, '2026-03-06 18:09:30');
INSERT INTO `attempt_answer` VALUES (61, 7, 20, 'A', NULL, '2026-03-06 18:10:06');
INSERT INTO `attempt_answer` VALUES (62, 7, 22, 'A', NULL, '2026-03-06 18:10:08');
INSERT INTO `attempt_answer` VALUES (63, 9, 3, 'A', NULL, '2026-03-06 18:18:27');
INSERT INTO `attempt_answer` VALUES (64, 10, 4, 'D', NULL, '2026-03-06 18:35:40');
INSERT INTO `attempt_answer` VALUES (65, 10, 6, 'C', NULL, '2026-03-06 18:35:45');
INSERT INTO `attempt_answer` VALUES (66, 16, 27, 'B', NULL, '2026-03-08 23:08:42');
INSERT INTO `attempt_answer` VALUES (68, 16, 36, '', NULL, '2026-03-08 22:50:52');
INSERT INTO `attempt_answer` VALUES (69, 16, 28, 'A', NULL, '2026-03-08 23:08:46');

-- ----------------------------
-- Table structure for audio_pack
-- ----------------------------
DROP TABLE IF EXISTS `audio_pack`;
CREATE TABLE `audio_pack`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `level` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_by` bigint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of audio_pack
-- ----------------------------
INSERT INTO `audio_pack` VALUES (1, '2025年6月CET4_1音频', 'CET4', 1, '2026-03-06 15:25:57');

-- ----------------------------
-- Table structure for audio_resource
-- ----------------------------
DROP TABLE IF EXISTS `audio_resource`;
CREATE TABLE `audio_resource`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `pack_id` bigint NOT NULL,
  `audio_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `duration_sec` int NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_pack_code`(`pack_id` ASC, `audio_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of audio_resource
-- ----------------------------
INSERT INTO `audio_resource` VALUES (1, 1, 'cet4_2025_06_1', '/uploads/audio/1/cet4_2025_06_1.mp3', NULL);

-- ----------------------------
-- Table structure for favorite_question
-- ----------------------------
DROP TABLE IF EXISTS `favorite_question`;
CREATE TABLE `favorite_question`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `question_id` bigint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_question_favorite`(`user_id` ASC, `question_id` ASC) USING BTREE,
  INDEX `idx_favorite_question_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_favorite_question_question`(`question_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of favorite_question
-- ----------------------------

-- ----------------------------
-- Table structure for paper
-- ----------------------------
DROP TABLE IF EXISTS `paper`;
CREATE TABLE `paper`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `level` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `paper_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `bank_id` bigint NULL DEFAULT NULL,
  `audio_pack_id` bigint NULL DEFAULT NULL,
  `duration_sec` int NOT NULL,
  `created_by` bigint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of paper
-- ----------------------------
INSERT INTO `paper` VALUES (1, '2025年6月CET4_1', 'CET4', 'FIXED', 1, 1, 7500, 1, '2026-03-06 15:31:11');
INSERT INTO `paper` VALUES (7, '结构化错题强化卷', 'CET4', 'GENERATED_WRONG', 1, 1, 7500, 2, '2026-03-08 21:07:33');

-- ----------------------------
-- Table structure for paper_question
-- ----------------------------
DROP TABLE IF EXISTS `paper_question`;
CREATE TABLE `paper_question`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `paper_id` bigint NOT NULL,
  `question_id` bigint NOT NULL,
  `section` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `seq` int NOT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 350 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of paper_question
-- ----------------------------
INSERT INTO `paper_question` VALUES (1, 1, 1, 'WRITING', 1);
INSERT INTO `paper_question` VALUES (2, 1, 2, 'LISTENING', 1);
INSERT INTO `paper_question` VALUES (3, 1, 3, 'LISTENING', 2);
INSERT INTO `paper_question` VALUES (4, 1, 4, 'LISTENING', 3);
INSERT INTO `paper_question` VALUES (5, 1, 5, 'LISTENING', 4);
INSERT INTO `paper_question` VALUES (6, 1, 6, 'LISTENING', 5);
INSERT INTO `paper_question` VALUES (7, 1, 7, 'LISTENING', 6);
INSERT INTO `paper_question` VALUES (8, 1, 8, 'LISTENING', 7);
INSERT INTO `paper_question` VALUES (9, 1, 9, 'LISTENING', 8);
INSERT INTO `paper_question` VALUES (10, 1, 10, 'LISTENING', 9);
INSERT INTO `paper_question` VALUES (11, 1, 11, 'LISTENING', 10);
INSERT INTO `paper_question` VALUES (12, 1, 12, 'LISTENING', 11);
INSERT INTO `paper_question` VALUES (13, 1, 13, 'LISTENING', 12);
INSERT INTO `paper_question` VALUES (14, 1, 14, 'LISTENING', 13);
INSERT INTO `paper_question` VALUES (15, 1, 15, 'LISTENING', 14);
INSERT INTO `paper_question` VALUES (16, 1, 16, 'LISTENING', 15);
INSERT INTO `paper_question` VALUES (17, 1, 17, 'LISTENING', 16);
INSERT INTO `paper_question` VALUES (18, 1, 18, 'LISTENING', 17);
INSERT INTO `paper_question` VALUES (19, 1, 19, 'LISTENING', 18);
INSERT INTO `paper_question` VALUES (20, 1, 20, 'LISTENING', 19);
INSERT INTO `paper_question` VALUES (21, 1, 21, 'LISTENING', 20);
INSERT INTO `paper_question` VALUES (22, 1, 22, 'LISTENING', 21);
INSERT INTO `paper_question` VALUES (23, 1, 23, 'LISTENING', 22);
INSERT INTO `paper_question` VALUES (24, 1, 24, 'LISTENING', 23);
INSERT INTO `paper_question` VALUES (25, 1, 25, 'LISTENING', 24);
INSERT INTO `paper_question` VALUES (26, 1, 26, 'LISTENING', 25);
INSERT INTO `paper_question` VALUES (27, 1, 27, 'READING', 1);
INSERT INTO `paper_question` VALUES (28, 1, 28, 'READING', 2);
INSERT INTO `paper_question` VALUES (29, 1, 29, 'READING', 3);
INSERT INTO `paper_question` VALUES (30, 1, 30, 'READING', 4);
INSERT INTO `paper_question` VALUES (31, 1, 31, 'READING', 5);
INSERT INTO `paper_question` VALUES (32, 1, 32, 'READING', 6);
INSERT INTO `paper_question` VALUES (33, 1, 33, 'READING', 7);
INSERT INTO `paper_question` VALUES (34, 1, 34, 'READING', 8);
INSERT INTO `paper_question` VALUES (35, 1, 35, 'READING', 9);
INSERT INTO `paper_question` VALUES (36, 1, 36, 'READING', 10);
INSERT INTO `paper_question` VALUES (37, 1, 37, 'READING', 11);
INSERT INTO `paper_question` VALUES (38, 1, 38, 'READING', 12);
INSERT INTO `paper_question` VALUES (39, 1, 39, 'READING', 13);
INSERT INTO `paper_question` VALUES (40, 1, 40, 'READING', 14);
INSERT INTO `paper_question` VALUES (41, 1, 41, 'READING', 15);
INSERT INTO `paper_question` VALUES (42, 1, 42, 'READING', 16);
INSERT INTO `paper_question` VALUES (43, 1, 43, 'READING', 17);
INSERT INTO `paper_question` VALUES (44, 1, 44, 'READING', 18);
INSERT INTO `paper_question` VALUES (45, 1, 45, 'READING', 19);
INSERT INTO `paper_question` VALUES (46, 1, 46, 'READING', 20);
INSERT INTO `paper_question` VALUES (47, 1, 47, 'READING', 21);
INSERT INTO `paper_question` VALUES (48, 1, 48, 'READING', 22);
INSERT INTO `paper_question` VALUES (49, 1, 49, 'READING', 23);
INSERT INTO `paper_question` VALUES (50, 1, 50, 'READING', 24);
INSERT INTO `paper_question` VALUES (51, 1, 51, 'READING', 25);
INSERT INTO `paper_question` VALUES (52, 1, 52, 'READING', 26);
INSERT INTO `paper_question` VALUES (53, 1, 53, 'READING', 27);
INSERT INTO `paper_question` VALUES (54, 1, 54, 'READING', 28);
INSERT INTO `paper_question` VALUES (55, 1, 55, 'READING', 29);
INSERT INTO `paper_question` VALUES (56, 1, 56, 'READING', 30);
INSERT INTO `paper_question` VALUES (57, 1, 57, 'TRANSLATION', 1);
INSERT INTO `paper_question` VALUES (318, 7, 1, 'WRITING', 1);
INSERT INTO `paper_question` VALUES (319, 7, 27, 'READING', 1);
INSERT INTO `paper_question` VALUES (320, 7, 28, 'READING', 2);
INSERT INTO `paper_question` VALUES (321, 7, 29, 'READING', 3);
INSERT INTO `paper_question` VALUES (322, 7, 30, 'READING', 4);
INSERT INTO `paper_question` VALUES (323, 7, 31, 'READING', 5);
INSERT INTO `paper_question` VALUES (324, 7, 32, 'READING', 6);
INSERT INTO `paper_question` VALUES (325, 7, 33, 'READING', 7);
INSERT INTO `paper_question` VALUES (326, 7, 34, 'READING', 8);
INSERT INTO `paper_question` VALUES (327, 7, 35, 'READING', 9);
INSERT INTO `paper_question` VALUES (328, 7, 36, 'READING', 10);
INSERT INTO `paper_question` VALUES (329, 7, 37, 'READING', 11);
INSERT INTO `paper_question` VALUES (330, 7, 38, 'READING', 12);
INSERT INTO `paper_question` VALUES (331, 7, 39, 'READING', 13);
INSERT INTO `paper_question` VALUES (332, 7, 40, 'READING', 14);
INSERT INTO `paper_question` VALUES (333, 7, 41, 'READING', 15);
INSERT INTO `paper_question` VALUES (334, 7, 42, 'READING', 16);
INSERT INTO `paper_question` VALUES (335, 7, 43, 'READING', 17);
INSERT INTO `paper_question` VALUES (336, 7, 44, 'READING', 18);
INSERT INTO `paper_question` VALUES (337, 7, 45, 'READING', 19);
INSERT INTO `paper_question` VALUES (338, 7, 46, 'READING', 20);
INSERT INTO `paper_question` VALUES (339, 7, 47, 'READING', 21);
INSERT INTO `paper_question` VALUES (340, 7, 48, 'READING', 22);
INSERT INTO `paper_question` VALUES (341, 7, 49, 'READING', 23);
INSERT INTO `paper_question` VALUES (342, 7, 50, 'READING', 24);
INSERT INTO `paper_question` VALUES (343, 7, 51, 'READING', 25);
INSERT INTO `paper_question` VALUES (344, 7, 52, 'READING', 26);
INSERT INTO `paper_question` VALUES (345, 7, 53, 'READING', 27);
INSERT INTO `paper_question` VALUES (346, 7, 54, 'READING', 28);
INSERT INTO `paper_question` VALUES (347, 7, 55, 'READING', 29);
INSERT INTO `paper_question` VALUES (348, 7, 56, 'READING', 30);
INSERT INTO `paper_question` VALUES (349, 7, 57, 'TRANSLATION', 1);

-- ----------------------------
-- Table structure for question
-- ----------------------------
DROP TABLE IF EXISTS `question`;
CREATE TABLE `question`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bank_id` bigint NOT NULL,
  `group_id` bigint NULL DEFAULT NULL,
  `q_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `stem` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `options_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `answer_json` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `analysis` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `sample_answer` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `score` decimal(6, 2) NOT NULL DEFAULT 0.00,
  `sort_no` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 58 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of question
-- ----------------------------
INSERT INTO `question` VALUES (1, 1, 13, 'WRITE', '请根据左侧要求，在下方作答区完成写作：', NULL, NULL, '主观题，参考范文见 sample_answer。', 'As a fundamental discipline, College Chinese plays a crucial role in higher education. I firmly support making it a compulsory course because it enhances students\' language proficiency, cultural literacy, and analytical abilities.\n\nFirst, College Chinese strengthens students\' reading comprehension and writing skills, which are indispensable for academic papers and professional reports. Many graduates struggle with formal documentation, and this course provides systematic training. Second, through studying classical and contemporary Chinese works, students gain deeper cultural insights and develop national identity, which is particularly valuable in today\'s globalized world. Most importantly, College Chinese cultivates sophisticated analytical skills. By interpreting complex texts such as ancient poems and philosophical essays, students learn to identify implicit meanings, evaluate different perspectives, and construct well-reasoned arguments - abilities that go beyond academic boundaries and are highly applicable to careers in law, business, and medicine.\n\nIn conclusion, mandating College Chinese ensures students acquire essential communication skills, cultural literacy, and analytical thinking capabilities. These competencies make graduates more competitive in the job market while preserving China\'s literary heritage. Universities should therefore recognize its comprehensive benefits.', 0.00, 1);
INSERT INTO `question` VALUES (2, 1, 1, 'LISTEN_NEWS', '1. How did Tariq make corn taste better?', '{\"A\":\"By slapping some butter on it.\",\"B\":\"By enhancing its nourishment.\",\"C\":\"By growing it in South Dakota.\",\"D\":\"By cooking it in vegetable oil.\"}', '{\"ans\":\"A\"}', '参考答案：A。', NULL, 7.10, 2);
INSERT INTO `question` VALUES (3, 1, 1, 'LISTEN_NEWS', '2. Why were Tariq and his family invited to South Dakota?', '{\"A\":\"To introduce their corn to tourists.\",\"B\":\"To attend an honorary ceremony.\",\"C\":\"To share experience with other corn growers.\",\"D\":\"To exhibit their corn at the state\'s Corn Palace.\"}', '{\"ans\":\"B\"}', '参考答案：B。', NULL, 7.10, 3);
INSERT INTO `question` VALUES (4, 1, 2, 'LISTEN_NEWS', '3. What did Jordan Jax and Tarod Goodman do according to a news release?', '{\"A\":\"Stole mail several times.\",\"B\":\"Forged postal keys illegally.\",\"C\":\"Attacked postmen on multiple occasions.\",\"D\":\"Broke a number of postal collection boxes.\"}', '{\"ans\":\"A\"}', '参考答案：A。', NULL, 7.10, 4);
INSERT INTO `question` VALUES (5, 1, 2, 'LISTEN_NEWS', '4. What do Jordan Jax and Tarod Goodman face?', '{\"A\":\"A sentence for life.\",\"B\":\"Loss of all their possessions.\",\"C\":\"Twenty-three years\' hard labor.\",\"D\":\"Up to fifteen years in prison.\"}', '{\"ans\":\"D\"}', '参考答案：D。', NULL, 7.10, 5);
INSERT INTO `question` VALUES (6, 1, 3, 'LISTEN_NEWS', '5. Why has the clothing industry come under attack?', '{\"A\":\"It escapes regulation and misleads consumers.\",\"B\":\"It ignores economically feasible recycling options.\",\"C\":\"It creates waste and severely impacts the environment.\",\"D\":\"It produces clothes affordable only to a tiny minority.\"}', '{\"ans\":\"C\"}', '参考答案：C。', NULL, 7.10, 6);
INSERT INTO `question` VALUES (7, 1, 3, 'LISTEN_NEWS', '6. Why did the researchers put forth such policies as production tax?', '{\"A\":\"To cut consumers\' expenses in buying quality clothes.\",\"B\":\"To enable the whole fast-fashion industry to be sustainable.\",\"C\":\"To incentivize manufacturers to be more consumer-friendly.\",\"D\":\"To urge manufacturers and consumers to reduce waste.\"}', '{\"ans\":\"D\"}', '参考答案：D。', NULL, 7.10, 7);
INSERT INTO `question` VALUES (8, 1, 3, 'LISTEN_NEWS', '7. What should be done first to eliminate the harm caused by the clothing industry?', '{\"A\":\"Recognizing the impact on consumers.\",\"B\":\"Identifying the source of the problem.\",\"C\":\"Abandoning the current business model.\",\"D\":\"Establishing powerful regulatory bodies.\"}', '{\"ans\":\"B\"}', '参考答案：B。', NULL, 7.10, 8);
INSERT INTO `question` VALUES (9, 1, 4, 'LISTEN_CONV', '8. Why is the woman complaining?', '{\"A\":\"The city\'s rush-hour traffic is intolerable.\",\"B\":\"She cannot avoid rush-hour traffic.\",\"C\":\"The local government is inefficient.\",\"D\":\"The city is too big to move around easily.\"}', '{\"ans\":\"A\"}', '参考答案：A。', NULL, 7.10, 9);
INSERT INTO `question` VALUES (10, 1, 4, 'LISTEN_CONV', '9. What does the woman suggest doing?', '{\"A\":\"Upgrading subway carriages.\",\"B\":\"Increasing the number of bus routes.\",\"C\":\"Air conditioning the city\'s subway.\",\"D\":\"Learning from other big cities.\"}', '{\"ans\":\"C\"}', '参考答案：C。', NULL, 7.10, 10);
INSERT INTO `question` VALUES (11, 1, 4, 'LISTEN_CONV', '10. What do we learn about the man from the conversation?', '{\"A\":\"He suffers from rush-hour crowding too.\",\"B\":\"He is fortunate to live very near to work.\",\"C\":\"He takes a half-hour bus ride to work.\",\"D\":\"He is going to move closer to his office.\"}', '{\"ans\":\"C\"}', '参考答案：C。', NULL, 7.10, 11);
INSERT INTO `question` VALUES (12, 1, 4, 'LISTEN_CONV', '11. What does the woman ask the man to do at the end of the conversation?', '{\"A\":\"Recommend to her a good house near his office.\",\"B\":\"Send her his housing agent\'s telephone number.\",\"C\":\"Tell her exactly what kind of property to look for.\",\"D\":\"Make sure the agent finds something good for her.\"}', '{\"ans\":\"B\"}', '参考答案：B。', NULL, 7.10, 12);
INSERT INTO `question` VALUES (13, 1, 5, 'LISTEN_CONV', '12. What does the man say about Johnny?', '{\"A\":\"He was remembered for the scar on his cheek.\",\"B\":\"He received a heart operation a few days ago.\",\"C\":\"He used to wear a sad face in school.\",\"D\":\"He had some plastic surgery done.\"}', '{\"ans\":\"D\"}', '参考答案：D。', NULL, 7.10, 13);
INSERT INTO `question` VALUES (14, 1, 5, 'LISTEN_CONV', '13. What does the woman find puzzling?', '{\"A\":\"The man\'s deep sympathy for Johnny.\",\"B\":\"The man\'s use of the expression \'fixed\'.\",\"C\":\"The man\'s covering up of what happened.\",\"D\":\"The man\'s good memory of his childhood.\"}', '{\"ans\":\"B\"}', '参考答案：B。', NULL, 7.10, 14);
INSERT INTO `question` VALUES (15, 1, 5, 'LISTEN_CONV', '14. What did the man think of Johnny\'s scar?', '{\"A\":\"It gave him a noticeable smartness.\",\"B\":\"It made him appear even more manly.\",\"C\":\"It seemed to give him a certain uniqueness.\",\"D\":\"It seemed to make up for his physical defects.\"}', '{\"ans\":\"C\"}', '参考答案：C。', NULL, 7.10, 15);
INSERT INTO `question` VALUES (16, 1, 5, 'LISTEN_CONV', '15. How could we describe the speakers\' attitude towards Johnny\'s girlfriend?', '{\"A\":\"Liberal.\",\"B\":\"Hostile.\",\"C\":\"Indifferent.\",\"D\":\"Critical.\"}', '{\"ans\":\"D\"}', '参考答案：D。', NULL, 7.10, 16);
INSERT INTO `question` VALUES (17, 1, 6, 'LISTEN_PASSAGE', '16. How did language come into being according to researchers?', '{\"A\":\"Through deliberation.\",\"B\":\"Through evolution.\",\"C\":\"Through invention.\",\"D\":\"Through collaboration.\"}', '{\"ans\":\"B\"}', '参考答案：B。', NULL, 7.10, 17);
INSERT INTO `question` VALUES (18, 1, 6, 'LISTEN_PASSAGE', '17. How did language start according to the first theory?', '{\"A\":\"With people imitating sounds around them.\",\"B\":\"With people interacting with animals close by.\",\"C\":\"With people showing each other things nearby.\",\"D\":\"With people trying to string sounds together.\"}', '{\"ans\":\"A\"}', '参考答案：A。', NULL, 7.10, 18);
INSERT INTO `question` VALUES (19, 1, 6, 'LISTEN_PASSAGE', '18. Why did people switch from gesturing to making sounds according to the more recent theory?', '{\"A\":\"Making sounds can free one\'s hands for doing other things.\",\"B\":\"Making sounds proves markedly easier than sign languages.\",\"C\":\"Making sounds enables one to express ideas more explicitly.\",\"D\":\"Making sounds helps one communicate with people they can\'t see.\"}', '{\"ans\":\"D\"}', '参考答案：D。', NULL, 7.10, 19);
INSERT INTO `question` VALUES (20, 1, 7, 'LISTEN_PASSAGE', '19. How would people describe someone who shows off their social status according to new research?', '{\"A\":\"Well disciplined.\",\"B\":\"Quite confident.\",\"C\":\"Somewhat selfish.\",\"D\":\"Highly intelligent.\"}', '{\"ans\":\"C\"}', '参考答案：C。', NULL, 7.10, 20);
INSERT INTO `question` VALUES (21, 1, 7, 'LISTEN_PASSAGE', '20. When were participants more likely to choose someone who signaled their wealth or status?', '{\"A\":\"When they wanted to have a competitive team member.\",\"B\":\"When they were looking for a cooperative workmate.\",\"C\":\"When they found collaboration essential to them.\",\"D\":\"When they were seeking someone to help them.\"}', '{\"ans\":\"A\"}', '参考答案：A。', NULL, 7.10, 21);
INSERT INTO `question` VALUES (22, 1, 7, 'LISTEN_PASSAGE', '21. What should people do when sharing their wealth and status online?', '{\"A\":\"Avoid frightening competitors.\",\"B\":\"Make clear their social goal.\",\"C\":\"Adopt persuasive strategies.\",\"D\":\"Consider the consequences.\"}', '{\"ans\":\"D\"}', '参考答案：D。', NULL, 7.10, 22);
INSERT INTO `question` VALUES (23, 1, 8, 'LISTEN_PASSAGE', '22. What can we see in the oldest cave paintings?', '{\"A\":\"Much evidence of humans capturing animals.\",\"B\":\"More images of animals than humans.\",\"C\":\"Fewer images of buildings than animals.\",\"D\":\"Little proof of human fascination with animals.\"}', '{\"ans\":\"B\"}', '参考答案：B。', NULL, 7.10, 23);
INSERT INTO `question` VALUES (24, 1, 8, 'LISTEN_PASSAGE', '23. What do we learn about the first-known collections of animals?', '{\"A\":\"They were open to the public.\",\"B\":\"They were primarily native.\",\"C\":\"They were kept by royalty.\",\"D\":\"They were hardly injured.\"}', '{\"ans\":\"C\"}', '参考答案：C。', NULL, 7.10, 24);
INSERT INTO `question` VALUES (25, 1, 8, 'LISTEN_PASSAGE', '24. What might be the reason the Egyptian Queen created the zoo?', '{\"A\":\"To enable the public to watch animals close by.\",\"B\":\"To introduce to Egyptians animals from Punt.\",\"C\":\"To protect the endangered animals.\",\"D\":\"To show off her riches and power.\"}', '{\"ans\":\"D\"}', '参考答案：D。', NULL, 7.10, 25);
INSERT INTO `question` VALUES (26, 1, 8, 'LISTEN_PASSAGE', '25. What do we learn about King Henry I\'s collection of animals in England?', '{\"A\":\"It was part of the royal estate.\",\"B\":\"It was a shelter for wild animals.\",\"C\":\"It was the kingdom\'s best-equipped zoo.\",\"D\":\"It was the first public exhibit of animals.\"}', '{\"ans\":\"A\"}', '参考答案：A。', NULL, 7.10, 26);
INSERT INTO `question` VALUES (27, 1, 9, 'READ_BANK', '26. Fill the blank with the best word from the word bank.', '{\"A\":\"accepted\",\"B\":\"audiences\",\"C\":\"building\",\"D\":\"complex\",\"E\":\"constitutes\",\"F\":\"deputies\",\"G\":\"previously\",\"H\":\"revolving\",\"I\":\"samples\",\"J\":\"selected\",\"K\":\"solemn\",\"L\":\"struggle\",\"M\":\"suddenly\",\"N\":\"understand\",\"O\":\"vary\"}', '{\"ans\":\"D\"}', '参考答案：D。词库见 material_text。', NULL, 3.55, 27);
INSERT INTO `question` VALUES (28, 1, 9, 'READ_BANK', '27. Fill the blank with the best word from the word bank.', '{\"A\":\"accepted\",\"B\":\"audiences\",\"C\":\"building\",\"D\":\"complex\",\"E\":\"constitutes\",\"F\":\"deputies\",\"G\":\"previously\",\"H\":\"revolving\",\"I\":\"samples\",\"J\":\"selected\",\"K\":\"solemn\",\"L\":\"struggle\",\"M\":\"suddenly\",\"N\":\"understand\",\"O\":\"vary\"}', '{\"ans\":\"G\"}', '参考答案：G。词库见 material_text。', NULL, 3.55, 28);
INSERT INTO `question` VALUES (29, 1, 9, 'READ_BANK', '28. Fill the blank with the best word from the word bank.', '{\"A\":\"accepted\",\"B\":\"audiences\",\"C\":\"building\",\"D\":\"complex\",\"E\":\"constitutes\",\"F\":\"deputies\",\"G\":\"previously\",\"H\":\"revolving\",\"I\":\"samples\",\"J\":\"selected\",\"K\":\"solemn\",\"L\":\"struggle\",\"M\":\"suddenly\",\"N\":\"understand\",\"O\":\"vary\"}', '{\"ans\":\"A\"}', '参考答案：A。词库见 material_text。', NULL, 3.55, 29);
INSERT INTO `question` VALUES (30, 1, 9, 'READ_BANK', '29. Fill the blank with the best word from the word bank.', '{\"A\":\"accepted\",\"B\":\"audiences\",\"C\":\"building\",\"D\":\"complex\",\"E\":\"constitutes\",\"F\":\"deputies\",\"G\":\"previously\",\"H\":\"revolving\",\"I\":\"samples\",\"J\":\"selected\",\"K\":\"solemn\",\"L\":\"struggle\",\"M\":\"suddenly\",\"N\":\"understand\",\"O\":\"vary\"}', '{\"ans\":\"E\"}', '参考答案：E。词库见 material_text。', NULL, 3.55, 30);
INSERT INTO `question` VALUES (31, 1, 9, 'READ_BANK', '30. Fill the blank with the best word from the word bank.', '{\"A\":\"accepted\",\"B\":\"audiences\",\"C\":\"building\",\"D\":\"complex\",\"E\":\"constitutes\",\"F\":\"deputies\",\"G\":\"previously\",\"H\":\"revolving\",\"I\":\"samples\",\"J\":\"selected\",\"K\":\"solemn\",\"L\":\"struggle\",\"M\":\"suddenly\",\"N\":\"understand\",\"O\":\"vary\"}', '{\"ans\":\"C\"}', '参考答案：C。词库见 material_text。', NULL, 3.55, 31);
INSERT INTO `question` VALUES (32, 1, 9, 'READ_BANK', '31. Fill the blank with the best word from the word bank.', '{\"A\":\"accepted\",\"B\":\"audiences\",\"C\":\"building\",\"D\":\"complex\",\"E\":\"constitutes\",\"F\":\"deputies\",\"G\":\"previously\",\"H\":\"revolving\",\"I\":\"samples\",\"J\":\"selected\",\"K\":\"solemn\",\"L\":\"struggle\",\"M\":\"suddenly\",\"N\":\"understand\",\"O\":\"vary\"}', '{\"ans\":\"O\"}', '参考答案：O。词库见 material_text。', NULL, 3.55, 32);
INSERT INTO `question` VALUES (33, 1, 9, 'READ_BANK', '32. Fill the blank with the best word from the word bank.', '{\"A\":\"accepted\",\"B\":\"audiences\",\"C\":\"building\",\"D\":\"complex\",\"E\":\"constitutes\",\"F\":\"deputies\",\"G\":\"previously\",\"H\":\"revolving\",\"I\":\"samples\",\"J\":\"selected\",\"K\":\"solemn\",\"L\":\"struggle\",\"M\":\"suddenly\",\"N\":\"understand\",\"O\":\"vary\"}', '{\"ans\":\"N\"}', '参考答案：N。词库见 material_text。', NULL, 3.55, 33);
INSERT INTO `question` VALUES (34, 1, 9, 'READ_BANK', '33. Fill the blank with the best word from the word bank.', '{\"A\":\"accepted\",\"B\":\"audiences\",\"C\":\"building\",\"D\":\"complex\",\"E\":\"constitutes\",\"F\":\"deputies\",\"G\":\"previously\",\"H\":\"revolving\",\"I\":\"samples\",\"J\":\"selected\",\"K\":\"solemn\",\"L\":\"struggle\",\"M\":\"suddenly\",\"N\":\"understand\",\"O\":\"vary\"}', '{\"ans\":\"B\"}', '参考答案：B。词库见 material_text。', NULL, 3.55, 34);
INSERT INTO `question` VALUES (35, 1, 9, 'READ_BANK', '34. Fill the blank with the best word from the word bank.', '{\"A\":\"accepted\",\"B\":\"audiences\",\"C\":\"building\",\"D\":\"complex\",\"E\":\"constitutes\",\"F\":\"deputies\",\"G\":\"previously\",\"H\":\"revolving\",\"I\":\"samples\",\"J\":\"selected\",\"K\":\"solemn\",\"L\":\"struggle\",\"M\":\"suddenly\",\"N\":\"understand\",\"O\":\"vary\"}', '{\"ans\":\"L\"}', '参考答案：L。词库见 material_text。', NULL, 3.55, 35);
INSERT INTO `question` VALUES (36, 1, 9, 'READ_BANK', '35. Fill the blank with the best word from the word bank.', '{\"A\":\"accepted\",\"B\":\"audiences\",\"C\":\"building\",\"D\":\"complex\",\"E\":\"constitutes\",\"F\":\"deputies\",\"G\":\"previously\",\"H\":\"revolving\",\"I\":\"samples\",\"J\":\"selected\",\"K\":\"solemn\",\"L\":\"struggle\",\"M\":\"suddenly\",\"N\":\"understand\",\"O\":\"vary\"}', '{\"ans\":\"M\"}', '参考答案：M。词库见 material_text。', NULL, 3.55, 36);
INSERT INTO `question` VALUES (37, 1, 10, 'READ_MATCH', '36. During the course of preparing for Design Ventura, teachers receive training and support while students get tutoring from designers.', NULL, '{\"ans\":\"H\"}', '参考答案：段落 H。', NULL, 7.10, 37);
INSERT INTO `question` VALUES (38, 1, 10, 'READ_MATCH', '37. A visit to the Design Museum shop in London can reduce the designers\' fears about the future supply of talents educated in Britain.', NULL, '{\"ans\":\"C\"}', '参考答案：段落 C。', NULL, 7.10, 38);
INSERT INTO `question` VALUES (39, 1, 10, 'READ_MATCH', '38. One of Design Ventura\'s judges says the competition adds vigour to the standard curriculum in schools.', NULL, '{\"ans\":\"L\"}', '参考答案：段落 L。', NULL, 7.10, 39);
INSERT INTO `question` VALUES (40, 1, 10, 'READ_MATCH', '39. Enrollment in Design and Technology decreased by nearly ten percent last year in the UK.', NULL, '{\"ans\":\"A\"}', '参考答案：段落 A。', NULL, 7.10, 40);
INSERT INTO `question` VALUES (41, 1, 10, 'READ_MATCH', '40. Participation of ninth graders in Design Ventura can motivate them to choose design technology as their subject.', NULL, '{\"ans\":\"M\"}', '参考答案：段落 M。', NULL, 7.10, 41);
INSERT INTO `question` VALUES (42, 1, 10, 'READ_MATCH', '41. Design Ventura is welcomed by teachers because it helps to prove the worth of design as a school subject.', NULL, '{\"ans\":\"G\"}', '参考答案：段落 G。', NULL, 7.10, 42);
INSERT INTO `question` VALUES (43, 1, 10, 'READ_MATCH', '42. The schools don\'t have to pay anything to take part in the Design Ventura competition.', NULL, '{\"ans\":\"K\"}', '参考答案：段落 K。', NULL, 7.10, 43);
INSERT INTO `question` VALUES (44, 1, 10, 'READ_MATCH', '43. Participants in Design Ventura are challenged to create sustainable and marketable products.', NULL, '{\"ans\":\"D\"}', '参考答案：段落 D。', NULL, 7.10, 44);
INSERT INTO `question` VALUES (45, 1, 10, 'READ_MATCH', '44. Students benefit from Design Ventura because they can learn about budgeting and marketing in addition to game design.', NULL, '{\"ans\":\"J\"}', '参考答案：段落 J。', NULL, 7.10, 45);
INSERT INTO `question` VALUES (46, 1, 10, 'READ_MATCH', '45. According to an officer of the Creative Industries Federation, there is difficulty now in recruiting engineers in the UK.', NULL, '{\"ans\":\"B\"}', '参考答案：段落 B。', NULL, 7.10, 46);
INSERT INTO `question` VALUES (47, 1, 11, 'READ_CAREFUL', '46. What do we learn from new research about pandas?', '{\"A\":\"They are losing habitat due to the building of roads and houses.\",\"B\":\"They have stopped seeking new mates for reproduction.\",\"C\":\"They may not adapt to the fragmentation of their habitat.\",\"D\":\"They may cease to exist as a result of enjoying too good a life.\"}', '{\"ans\":\"D\"}', '参考答案：D。', NULL, 14.20, 47);
INSERT INTO `question` VALUES (48, 1, 11, 'READ_CAREFUL', '47. What can we conclude from the new research by scientists at Michigan State University?', '{\"A\":\"Environmentalists\' long-time belief regarding panda conservation may be misleading.\",\"B\":\"Housing development near pandas\' homes may threaten their survival.\",\"C\":\"Pandas\' natural habitats are becoming less suitable for reproduction.\",\"D\":\"The increased panda population is attributed to the fragmentation of their habitat.\"}', '{\"ans\":\"A\"}', '参考答案：A。', NULL, 14.20, 48);
INSERT INTO `question` VALUES (49, 1, 11, 'READ_CAREFUL', '48. What is the experts\' conclusion regarding pandas?', '{\"A\":\"It is urgent to provide an ideal habitat for them to thrive.\",\"B\":\"It is very important to preserve their genetic diversity.\",\"C\":\"Their chances of finding new mates have a lot to do with their habitat.\",\"D\":\"Their environment for survival has been continuously worsening.\"}', '{\"ans\":\"C\"}', '参考答案：C。', NULL, 14.20, 49);
INSERT INTO `question` VALUES (50, 1, 11, 'READ_CAREFUL', '49. What can we infer from the passage about the Goldilocks principle?', '{\"A\":\"It needs to be confirmed by more studies on pandas.\",\"B\":\"It applies to the preservation of pandas too.\",\"C\":\"It has implications for future panda research.\",\"D\":\"It can be used to locate the right spot for pandas.\"}', '{\"ans\":\"B\"}', '参考答案：B。', NULL, 14.20, 50);
INSERT INTO `question` VALUES (51, 1, 11, 'READ_CAREFUL', '50. What can the new findings do according to Professor Sillero?', '{\"A\":\"Help discover new ways for the conservation of pandas.\",\"B\":\"Help remove pandas from the list of endangered species.\",\"C\":\"Shed light on the conservation of most large meat-eating animals.\",\"D\":\"Show the complexity of interactions between humans and animals.\"}', '{\"ans\":\"C\"}', '参考答案：C。', NULL, 14.20, 51);
INSERT INTO `question` VALUES (52, 1, 12, 'READ_CAREFUL', '51. What does the passage say about people born with natural talents?', '{\"A\":\"They seem to outdo others without hard work.\",\"B\":\"They appear to know all the secrets to success.\",\"C\":\"They feel it only too logical to succeed.\",\"D\":\"They are bound to excel effortlessly.\"}', '{\"ans\":\"A\"}', '参考答案：A。', NULL, 14.20, 52);
INSERT INTO `question` VALUES (53, 1, 12, 'READ_CAREFUL', '52. What does Duckworth say about talent?', '{\"A\":\"It is a new concept much too overrated.\",\"B\":\"It proves necessary for big achievements.\",\"C\":\"It plays a lesser role in one\'s success.\",\"D\":\"It is a guarantee for real success in life.\"}', '{\"ans\":\"C\"}', '参考答案：C。', NULL, 14.20, 53);
INSERT INTO `question` VALUES (54, 1, 12, 'READ_CAREFUL', '53. What does the passage say about people thinking of attaining success?', '{\"A\":\"They are puzzled how to present their best to the employer.\",\"B\":\"They are burdened by their expectation of perfection.\",\"C\":\"They will try hard to land a job that fits their skills best.\",\"D\":\"They will find themselves lacking in all the skills they need.\"}', '{\"ans\":\"B\"}', '参考答案：B。', NULL, 14.20, 54);
INSERT INTO `question` VALUES (55, 1, 12, 'READ_CAREFUL', '54. How does the author think grit can be helpful to us?', '{\"A\":\"It allows us to know what we are good at.\",\"B\":\"It opens our eyes to new opportunities.\",\"C\":\"It focuses our attention on what we do.\",\"D\":\"It lets us reconsider the goals to achieve.\"}', '{\"ans\":\"D\"}', '参考答案：D。', NULL, 14.20, 55);
INSERT INTO `question` VALUES (56, 1, 12, 'READ_CAREFUL', '55. What message does Duckworth try to convey in her book Grit?', '{\"A\":\"We should perfect ourselves to ensure success.\",\"B\":\"We should stay persistent even in face of failures.\",\"C\":\"We can never master a skill without constant practice.\",\"D\":\"We can never expect to reach our goals without passion.\"}', '{\"ans\":\"B\"}', '参考答案：B。', NULL, 14.20, 56);
INSERT INTO `question` VALUES (57, 1, 14, 'TRANSLATE', '请将左侧段落翻译为对应的语言：', NULL, NULL, '主观题，参考译文见 sample_answer。', 'Yuan Longping, known globally as the \"Father of Hybrid Rice\", and his research team overcame numerous challenges to successfully develop a super hybrid rice variety. This technology has been universally recognized as a tremendous success. Through the application of this technology, the rice exhibits stronger drought and disease resistance, adapts to diverse climatic and soil conditions, and achieves a 20-30% increase in yield. The super hybrid rice is also more nutritious and has a superior taste. Currently, the technology has been widely applied in many countries, making significant contributions to global food security.', 0.00, 57);

-- ----------------------------
-- Table structure for question_bank
-- ----------------------------
DROP TABLE IF EXISTS `question_bank`;
CREATE TABLE `question_bank`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `level` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `source` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `created_by` bigint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of question_bank
-- ----------------------------
INSERT INTO `question_bank` VALUES (1, '2025年6月CET4_1', 'CET4', '管理员上传', 1, '2026-03-06 15:25:20');

-- ----------------------------
-- Table structure for question_group
-- ----------------------------
DROP TABLE IF EXISTS `question_group`;
CREATE TABLE `question_group`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bank_id` bigint NOT NULL,
  `group_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `group_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `material_text` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `material_translation` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `audio_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_bank_group`(`bank_id` ASC, `group_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of question_group
-- ----------------------------
INSERT INTO `question_group` VALUES (1, 1, 'L1', 'LISTENING', 'News Report One\nEverything changed for 7-year-old Tariq when he slapped some butter on an ear of corn. He knew it tasted good, but butter made it better. His passion for produce got him a position as South Dakota\'s official Corn Ambassador. Tariq\'s profession of love for his favorite vegetable earned him the name \"the Corn Kid\" after his online interview attracted millions of views and was made into a song. South Dakota is one of the top corn producers in America. The corn provides nourishment across the globe. Tariq said, \"Not everyone has to like corn, but everyone should definitely try it, especially with butter.\" Tariq and his family were invited to South Dakota to attend the honorary ceremony at the state\'s Corn Palace. Officials wanted to highlight South Dakota\'s two largest industries: tourism and agriculture. Tariq couldn\'t believe his eyes when he saw the palace made of corn.', '新闻报道一\r\n对 7 岁的塔里克来说，当他给一根玉米抹上黄油时，一切都变了。他知道玉米本身就很好吃，而黄油让它变得更美味。他对农产品的热爱，让他获得了南达科他州官方玉米大使的职位。塔里克对自己最爱的蔬菜的真情表白，让他在网络采访收获数百万播放量、并被改编成歌曲后，得到了 “玉米小孩” 的称号。南达科他州是美国顶级玉米产区之一，这里的玉米为全球提供营养。塔里克说：“不是每个人都必须喜欢玉米，但每个人都绝对应该尝一尝，尤其是抹上黄油的玉米。”塔里克和家人受邀前往南达科他州，出席在该州玉米宫举行的荣誉授予仪式。当地官员希望借此宣传南达科他州两大支柱产业：旅游业和农业。当看到这座用玉米建成的宫殿时，塔里克简直不敢相信自己的眼睛。', 'cet4_2025_06_1');
INSERT INTO `question_group` VALUES (2, 1, 'L2', 'LISTENING', 'News Report Two\nTwo arrests were announced Thursday. The arrests were in connection with a string of mail thefts from U.S. Postal Service collection boxes in Marion County and for possession of a stolen postal key, according to the Department of Justice. Jordan Jax and Tarod Goodman, both 23, were arrested after evidence gathered in an investigation showed the pair stole mail on multiple occasions using a postal key. Jax and Goodman stole mail for around four months. Investigators reviewed videos of the collection boxes; the video showed the two men loading the stolen mail into Jax\'s vehicle. Investigators were also able to recover the key that was used to open the collection boxes. Jax and Goodman each face up to five years in federal prison for the mail thefts and up to ten years for possession of the postal key.', '新闻报道二\r\n美国司法部周四宣布，两人已被逮捕。他们涉嫌在马里恩县多次盗窃美国邮政服务投递箱中的邮件，并持有被盗的邮政专用钥匙。23 岁的乔丹・贾克斯和塔罗德・古德曼因调查证据显示，两人多次使用邮政钥匙盗窃邮件而被捕。他们的盗窃行为持续了大约四个月。调查人员查看了投递箱的监控录像，视频显示两人将偷来的邮件装进贾克斯的车内。调查人员还追回了用于打开邮政投递箱的那把钥匙。贾克斯和古德曼均面临指控：邮件盗窃罪：最高可判处5 年联邦监禁，非法持有邮政钥匙罪：最高可判处10 年联邦监禁', 'cet4_2025_06_1');
INSERT INTO `question_group` VALUES (3, 1, 'L3', 'LISTENING', 'News Report Three\nCan fast fashion be sustainable? Researchers think yes. Identifying why the fast-fashion business model creates waste and determining whether regulators can establish incentives for consumers and manufacturers are steps to reduce waste. Recently, the clothing industry has come under attack for creating a waste problem with serious environmental consequences. In the absence of environmentally and economically feasible recycling options, fast-fashion manufacturers pump out low-quality clothes produced in high volumes that are worn only a few times and then discarded. The researchers put forth policy contributions, ranging from sustainable disposal of leftover stock to production tax to incentivize both manufacturers and consumers to be more waste conscious. In order to devise effective policies to curb the environmental impact of the clothing industry, it is important to identify the source of the problem in the supply chain. Manufacturers, consumers, and regulatory bodies can then take an informed approach to recognize the environmental impact of fast fashion and to design an ecosystem to reduce waste, incentivize innovation, and create new business models to manage waste.', '新闻报道三\r\n快时尚能做到可持续发展吗？研究人员认为可以。找出快时尚商业模式产生浪费的原因，并确定监管机构能否为消费者和生产商制定激励机制，是减少浪费的关键步骤。近来，服装行业因造成严重环境后果的浪费问题而备受批评。在缺乏环保且经济可行的回收方案的情况下，快时尚厂商大量生产低质量衣物，这些衣服只穿几次就会被丢弃。研究人员提出了相关政策建议，从可持续处理库存尾货到征收生产税，以此激励生产商和消费者增强节约意识。要制定有效政策来抑制服装行业对环境的影响，关键是找出供应链中问题的根源。生产商、消费者和监管机构才能采取有依据的措施，正视快时尚对环境的影响，构建减少浪费、鼓励创新、建立新型商业模式的生态系统，从而解决浪费问题。', 'cet4_2025_06_1');
INSERT INTO `question_group` VALUES (4, 1, 'L4', 'LISTENING', 'Conversation One\nM: Hey Mary, you seem to be very much annoyed. What happened?\nW: Rush hour in this city is killing me.\nM: Ah, yes. Rush hour is terrible, especially in the morning between 8 and 9. But what else can you expect in a city this big?\nW: Well, I think the local government could help improve things. I mean, getting rid of rush hour may be impossible, but it could be made more tolerable, don\'t you think?\nM: Um... but I\'m not sure how.\nW: Well, for example, the subway system could have air conditioning. I know many cities in the world have air conditioning in their subway, so why can\'t we? It gets so hot in the summer. I can hardly breathe down there. And add to that the rush-hour crowds with strangers packed close together in the subway carriages, the whole thing is just horrible.\nM: Ah, yes, you are completely right. The trains here are too old. The government should definitely invest in new ones with air conditioning. I guess I\'m fortunate I take the bus instead.\nW: Oh, that\'s much better.\nM: Yeah, it\'s more convenient. Bus No. 36 goes straight from my house to the office. It\'s a 30-minute ride and I don\'t have to make any changes.\nW: That sounds nice. I tell you, my current commute is killing me. Maybe I should move closer to the office.\nM: Well, I know a great housing agent. I found the flat I\'m living in now through him. And I love it.\nW: Hmm, could you send me his number, please?\nM: Sure thing. Just tell him exactly what you are looking for and I\'m sure he will find something good.', '对话一\r\n男：嘿，玛丽，你看起来很恼火。怎么了？\r\n女：这个城市的早晚高峰快把我逼疯了。\r\n男：啊，可不是嘛。早晚高峰太糟了，尤其是早上 8 点到 9 点。但在这么大的城市里，你还能指望什么呢？\r\n女：我觉得当地政府可以帮忙改善一下。我的意思是，消除高峰时段可能不现实，但至少可以让它好受一点，你不觉得吗？\r\n男：嗯…… 但我不确定该怎么做。\r\n女：比如说，地铁可以装空调啊。我知道世界上很多城市的地铁都有空调，为什么我们不行？夏天里面太热了，我在下面几乎喘不过气。再加上高峰时段车厢里人挤人，陌生人紧紧贴在一起，整个体验简直糟透了。\r\n男：啊，对，你说得太对了。这里的地铁太旧了。政府绝对应该投资换新的、带空调的地铁。我还算幸运，我坐公交车。\r\n女：哦，那好多了。\r\n男：是啊，方便多了。36 路公交车从我家直达办公室，车程 30 分钟，不用换乘。\r\n女：听起来不错。跟你说，我现在上下班通勤快把我折磨死了。也许我应该搬到离公司近一点的地方。\r\n男：我认识一个很不错的房产中介。我现在住的房子就是通过他找的，我特别满意。\r\n女：嗯，你能把他的号码发给我吗？\r\n男：没问题。你跟他说清楚你想要什么样的，我相信他肯定能找到好房子。', 'cet4_2025_06_1');
INSERT INTO `question_group` VALUES (5, 1, 'L5', 'LISTENING', 'Conversation Two\nM: Did you hear about Johnny?\nW: No. Why? Is he okay?\nM: He had some plastic surgery done.\nW: What? Why?\nM: Do you remember he had a scar on his face?\nW: Yes, of course. He always had that. I\'ve known him since primary school, and I always remember him having that on his cheek.\nM: Well, he had it fixed.\nW: Fixed? What do you mean? You can\'t fix a scar.\nM: You know what I mean? He had an operation done on it, plastic surgery, in order to cover it and make it less noticeable.\nW: Oh, well, that\'s ridiculous, isn\'t it? It was noticeable, sure. But it wasn\'t an ugly scar. It never occurred to me that he should have it taken care of like that.\nM: I agree. I can understand some scars and physical defects can be ugly and distracting, but not Johnny\'s. In fact, I thought it added character - like it gave him a certain uniqueness.\nW: He must have felt differently though. He must have felt self-conscious and insecure, perhaps.\nM: No, no, that\'s not the reason. He was totally fine with his scar. As you said, he had had it for most of his life.\nW: Then why did he have the operation?\nM: Because his girlfriend wanted him to.\nW: That\'s so superficial and selfish of her. If Johnny\'s girlfriend doesn\'t like him for who he is, then she does not deserve to be his girlfriend.\nM: You are right. So he is insane to give in to her like that. But when I told him, he said he loves her and would just do what she wants him to.\nW: What a fool he is.', '对话二\r\n男：你听说约翰尼的事了吗？\r\n女：没有，怎么了？他还好吗？\r\n男：他去做整容手术了。\r\n女：什么？为什么？\r\n男：你还记得他脸上有个疤吗？\r\n女：当然记得，一直都有。我小学就认识他了，他脸颊上一直有那个疤。\r\n男：他把疤处理掉了。\r\n女：处理掉？你什么意思？疤哪能说处理就处理。\r\n男：你懂我意思吧？他去做手术了，整容手术，就是为了遮住疤痕，让它不那么明显。\r\n女：哦，这也太荒唐了吧。那个疤是挺明显的，但又不难看。我从来没想过他要这么去弄它。\r\n男：我同意。我能理解有些疤痕和外貌缺陷确实难看、让人分心，但约翰尼的不是。其实我觉得那疤还挺有特点的，让他显得很独特。\r\n女：不过他自己肯定不这么想。他可能一直很在意、很没自信吧。\r\n男：不不，不是这个原因。他以前对那个疤完全无所谓，就像你说的，那疤跟了他大半辈子了。\r\n女：那他为什么还要做手术？\r\n男：因为他女朋友想让他做。\r\n女：她也太肤浅、太自私了。如果她喜欢的不是约翰尼本来的样子，那她根本不配当他女朋友。\r\n男：你说得对。他这么迁就她也太不理智了。但我跟他说的时候，他说他爱她，愿意按她的要求做。\r\n女：他真是太傻了。', 'cet4_2025_06_1');
INSERT INTO `question_group` VALUES (6, 1, 'L6', 'LISTENING', 'Passage One\nTalking is unique to humans. An animal might make 10 different sounds, but an adult human knows more than 20,000 words. Additionally, we are the only animal that expresses thoughts in full sentences. Researchers don\'t think language was invented; instead, they think it evolved. How did talking evolve? There are two main theories. The first theory is that language started with people making different sounds, mostly imitating the things around them, like animal calls, nature sounds, and the sounds of tools. Perhaps they made the sound of wind to comment on the weather or imitated the sound of a bird to tell a friend that there was a bird nearby. Then over hundreds of thousands of years, those sounds turned into words that people began to learn as part of their language. At some point, people started stringing the words together to form sentences. The other main theory, which is more recent, is that people started off by gesturing - pointing at things with their hands and imitating actions using their bodies. Eventually these gestures turned into a full sign language. This theory guesses that after developing sign languages, people eventually started making sounds along with their gestures. At some point, they switched to mostly making sounds that became words instead of just using their bodies. The reason they switched to making sounds, the theory goes, is that talking out loud lets you communicate with someone even when you can\'t see them.', '文章一\r\n说话是人类独有的能力。动物可能只会发出 10 种不同的声音，但一个成年人类却掌握超过两万个单词。此外，我们是唯一能用完整句子表达思想的生物。研究人员认为语言并非被 “发明”，而是逐步进化而来的。语言是如何进化的？主要有两种理论。第一种理论认为，语言起源于人类发出不同的声音，大多是模仿周围的事物，比如动物的叫声、大自然的声音、工具的声响。也许他们模仿风声来谈论天气，模仿鸟叫来告诉同伴附近有鸟。在数十万年的时间里，这些声音逐渐演变成单词，成为人们语言的一部分。后来，人类开始把单词串联起来形成句子。另一种较新的主流理论认为，人类最初是通过手势交流 —— 用手指物品、用身体模仿动作。最终，这些手势发展完整的手语。该理论推测，在手语发展之后，人们开始在做手势的同时发出声音。后来，人类逐渐转向以声音为主，这些声音就变成了单词，不再只依靠肢体。理论认为，转向发声交流的原因是：大声说话可以让你在看不见对方时也能沟通。', 'cet4_2025_06_1');
INSERT INTO `question_group` VALUES (7, 1, 'L7', 'LISTENING', 'Passage Two\nIs it a good idea to display luxury brands and other signals of status? It depends on the situation. Studies have shown that people who appear to be wealthy tend to be considered more intelligent, disciplined, and competent than those who do not. But new research found that people believe someone who shows off their social status cares more about benefiting themselves than helping others. This means people are less willing to collaborate with them. Modesty may be key when cooperation is essential, but the researchers also found that in some cases, status signaling has advantages. Experiments showed that participants were less likely to choose someone who signals their wealth or status to join a group seeking cooperative members. But participants were more likely to choose that person when they are looking for a competitive team member. These findings suggest that people should change how they present themselves depending on their social goal. This is the era of social media. People can easily share their wealth and status to large audiences, but they need to consider the consequences. Posting about luxury purchases and expensive vacations online may help you persuade others and frighten competitors, but it could also signal to potential friends or future employers that you are unlikely to think about the needs of others. This makes things tricky for people who may want to impress others while also demonstrating that they are a team player.', '文章二\r\n炫耀奢侈品牌和其他身份象征到底好不好？这要视情况而定。研究表明，看起来有钱的人，往往会被认为比普通人更聪明、更自律、更有能力。但新研究发现：人们会觉得那些炫耀社会地位的人，更关心自己的利益，而不是帮助别人。这意味着人们不太愿意和他们合作。当合作很重要时，谦虚可能是关键。但研究者也发现，在某些情况下，展示身份是有优势的。实验显示：如果团队需要合作型成员，人们不太会选那些炫富、秀身份的人；但如果需要竞争型成员，人们反而更愿意选这类人。这些发现说明：人应该根据自己的社交目标，改变自我展示的方式。现在是社交媒体时代，人们可以轻易向大量人群展示财富和地位，但必须考虑后果。在网上晒奢侈品、昂贵的旅行，也许能让你说服别人、震慑竞争对手，但也可能让潜在朋友、未来雇主觉得：你不太会考虑别人的需求。对于那些既想让人刮目相看，又想表现出自己有团队精神的人来说，这就变得很棘手。', 'cet4_2025_06_1');
INSERT INTO `question_group` VALUES (8, 1, 'L8', 'LISTENING', 'Passage Three\nHuman fascination with animals goes back as far as humans do. Of the oldest cave paintings discovered, some are up to 40,000 years old, and there are more images of animals than humans. At some point, humans began to capture and hold animals. The first-known collections were held by royalty and were not open to the public. In Egypt, researchers have found buildings from around 3500 B.C., containing the remains of animals, including elephants, which were not native to Egypt. But life wasn\'t easy for these animals. They probably had short lives, and their remains show evidence of severe injuries. The first public exhibit of animals may have been created by Egypt\'s Queen Hatshepsut around 1480 B.C. Researchers think the zoo was started with animals brought home from a far-off land known as Punt. It is unclear why the Queen built the zoo, but it might have been to show off her wealth and power. Early zoos are found all over the world. In China, Emperor Wenwang is said to have built a Garden of Intelligence around 1060 B.C. It included deer, birds, and many fish. In England, King Henry I set up a collection of animals in about 1110 as part of the royal estate. His collection included tigers and lions. This collection eventually moved to the Tower of London in 1235. The collection stayed at that location for 600 years.', '文章三\r\n人类对动物的迷恋，自有人类以来就一直存在。在已发现的最古老洞穴壁画中，有些距今已有 4 万年，其中动物形象比人物形象还要多。后来，人类开始捕捉并圈养动物。已知最早的动物收藏由皇室拥有，并不对公众开放。在埃及，研究人员发现了约公元前 3500 年的建筑，里面有动物遗骸，包括并非埃及本土的大象。但这些动物的生活并不好，它们寿命可能很短，遗骸上也有严重受伤的痕迹。已知最早对公众开放的动物展览，可能是由埃及哈特谢普苏特女王在公元前 1480 年左右建立的。研究人员认为，这个动物园里的动物是从一个名为 “蓬特” 的遥远地区带回的。目前尚不清楚女王建园的原因，但可能是为了炫耀她的财富与权力。早期动物园在世界各地都有出现：在中国，周文王据说在公元前 1060 年左右建造了 “灵囿”，里面有鹿、鸟类和多种鱼类。在英国，亨利一世国王于 1110 年左右在皇家领地建立了动物收藏，包括老虎和狮子。这批动物最终在 1235 年迁至伦敦塔，并在那里存放了 600 年。', 'cet4_2025_06_1');
INSERT INTO `question_group` VALUES (9, 1, 'R1', 'READING', 'Psychologists have long been interested in how we construct our identities and the sorts of strategies that we use to \npresent ourselves in society. New findings suggest that the kinds of ___26___ and strategic self-presentation behaviour we \nsee in adults appear at a much younger age than ___27___ known. \nResearch shows that a child\'s awareness of social standing comes from adults. Like grown-ups, kids want to be ___28___ \nby those they admire. Interactive experiences may provide opportunities for children to learn about what ___29___ a desirable \nreputation and the kinds of strategies that are effective for ___30___ a good reputation in their social environment. \nFive-year-olds aren\'t just aware of their reputations, they also behave strategically to alter their outward image. They \nwill ___31___ their behaviour in order to appear moral or socially good in the eyes of key observers. While we know that \nadults use a large variety of attributes to manage and create impressions, we don\'t yet know whether children ___32___ and \nuse the fact that different attributes are valuable at different times to different ___33___. It\'s important for us to further \nconsider where in this process children succeed in controlling their reputation and where they ___34___. \nA question to think about is, “What happens even earlier than age five?” Children don\'t just show up to the first day of \nkindergarten and have the idea of reputation pop ___35___ into existence. The logical question to ask is, “What happens even \nearlier?” \n \n', '心理学家长期以来一直关注我们如何构建自我身份，以及我们在社会中展示自己所使用的各类策略。新的研究结果表明，我们在成年人身上看到的那种复杂的、有策略的自我展示行为，出现的年龄比之前所知的要小得多。研究表明，孩子对社会地位的意识来自成年人。和成年人一样，孩子也希望被自己仰慕的人接纳。互动体验可以让孩子了解什么构成了良好的声誉，以及在社交环境中有效建立良好声誉的各类策略。五岁的孩子不仅意识到自己的声誉，还会有策略地改变外在形象。他们会调整自己的行为，以便在重要观察者眼中显得有道德、受欢迎。虽然我们知道成年人会运用多种特质来管理和塑造印象，但我们尚不清楚孩子是否理解并运用这一事实：不同特质在不同时期对不同对象是有价值的。我们有必要进一步研究：在这个过程中，孩子在哪些方面能成功控制自己的声誉，又在哪些方面感到吃力 / 做不到。一个值得思考的问题是：“在五岁之前会发生什么？”孩子并不是在上幼儿园第一天，就突然产生了声誉这个概念。顺理成章的问题是：“更早的时候发生了什么？”', NULL);
INSERT INTO `question_group` VALUES (10, 1, 'R2', 'READING', 'Getting young minds into design \nA) Recently, a leading design federation in the UK warned that the UK could face a creative skills shortage, after the latest \nfigures revealed a drop of almost 10 percent in students studying Design and Technology. These figures showed that the \nnumber of pupils that sat exams in Design and Technology fell 10 percent from 204,788 to 185,279 last year. \nB) Chief executive John Kampfner of the Creative Industries Federation thinks that this drop in figures has worrying \nimplications for the skills pipeline in Britain\'s hugely successful arts and creative industries. He said, “We already have \nskills shortages in many jobs such as animation (动画制作) and special effects.” He added: “Engineering, which requires \na similar mix of creative and technical skills, also has recruitment problems.” \nC) Many other designers and architects have expressed concern over the future supply of home-grown talent for UK firms, \nand industry bodies have pointed out that there has been a lack of roots-level support. However, if these designers had \nvisited the Design Museum shop in London earlier this year their fears may have been eased. With £10 to spend, they could \n\nhave bought a fascinating children\'s toy called “Dazzle Racer”. An automotive cylinder(圆柱体), it included a wind-up, \nelastic (有弹性的)-band-powered mechanism, minimal parts, all 100 percent recycled and lots of stickers. It was good fun, \nsimple, eye-catching and very original. \nD) Well you\'d expect the Design Museum to commission and make some interesting items, but this one was different. \nDesigned by a group of six Year 9 and Year 10 boys from Finchley Catholic High School, the toy was the winning entry in \nthe museum\'s 2015 Design Ventura competition, which brings the business of design to life for students aged 13 to 16 by \nchallenging them to develop a new creative, sustainable and commercially feasible product for the Design Museum shop \nand attracts hundreds of entries nationwide. \nE) “We did Design Ventura in my previous school,” says Liam Hourican, Finchley Catholic High School\'s design technology \ncurriculum leader. “Then when I changed schools four years ago, I introduced it here because it helps to develop so many \nskills.” \nF) The theme for last year\'s competition was “Move”, and Hourican began with three groups working in lunch breaks and \nafter school before selecting the group with the most innovative idea. Each participating school may submit just one \nproposal. “It\'s the taking part and doing the work which is important,” he says. “And I never dreamt we\'d win.” \nG) Catherine Ritman Smith, head of learning at the Design Museum, is expecting around 10,000 participants aged 13 to 16 \nto take part this year and says that the project - funded by Deutsche Bank as part of its youth engagement programme \nBorn To Be - is the biggest event in the museum\'s calendar. “We started Design Ventura with around 800 young people \nin 2010 and it has grown steadily since,” she says. “Teachers like it because the skills are all transferable and it helps to \nvalidate the value of design as a subject,” she explains, telling me that nearly 600 schools have taken part so far. \nH) So how does the competition work? A single-word theme is announced in the summer. This year it is “Change”. Schools \nwork with groups to produce imaginative design ideas for a product in simple materials that could sell for £10 in the Design \nMuseum Shop. Participating schools then register by November and eventually submit their design idea. Along the way \nthere is training and support for teachers and tutoring for students from designers. An additional bonus is when the winners \nsee their design on sale in the spring of the following year. \nI) Hourican and his pupils have happy memories of spending a whole day at the museum, having been selected as one of 10 \nshortlisted schools to present their idea to a panel of judges, including designer Jasper Conran. Then they worked with the \nKin Design Studio in Shoreditch, met designers at their school and attended a lunch with Deutsche Bank employees. The \nstudents helped to make decisions and there were plenty of discussions - they changed the product\'s name, for example. \nJ) “One of the really useful things about this competition,” says Hourican, “is that there\'s a commercial element because the \nproduct is going on sale for real and the boys had to learn about budgeting and marketing, as well as designing their game.” \nProfits go to charity. “The winning team chooses where it wants the profits to go,” says Ritman Smith. “The Finchley \nCatholic High School product raised about £1,000 for Great Ormond Street Hospital.” Winning entries in past years have \nincluded a make-your-own cloth kit called Dove Bunting and a threefold, wallet-sized travel game with goals at each end, \ncalled Badoiiing. \nK) It costs the schools nothing to participate in Design Ventura; the professional designers provide their services for free. \nAmong them are architect Asif Khan, a Design Museum trustee who has worked as designer-in-residence at the museum, \nhelping emerging architects. He has recently been commissioned to design the new Museum of London building in \nSmithfield. \nL) Another is television presenter and interior designer Naomi Cleaver, who is one of the competition\'s judges. “I\'m very \nkeen to encourage young people,” she says, observing that design brings together other subjects such as literature, art, \nhistory, geography and science. “Now that design education is limited in the curriculum, I\'m all in favour of competitions \nsuch as Design Ventura, which helps to bring the standard curriculum to life,” says Cleaver. “And the judging day is terrific \nfun. Some of these students are very imaginative. One group presented their idea in the form of a puppet show and we see \nsome marvelous demonstration models. “I\'m always impressed by the levels of confidence and the support the students get \nfrom their teachers.” \nM) Ritman Smith adds: “Design technology has become a tricky subject to make a case for, and we\'ve heard of departments \nclosing in some schools. We find that if pupils take part in Design Ventura in Year Nine it can be the trigger which leads \nthem to opt for it at General Certificate of Secondary Education, so we are helping to keep alive something which is crucial \nto industry and entrepreneurship.”', NULL, NULL);
INSERT INTO `question_group` VALUES (11, 1, 'R3', 'READING', 'New research suggests that pandas may be at risk of dying out because they are too comfortable. Experts say too much \nhappiness can stop the bears from searching for new mates. \nEnvironmentalists have long believed that building roads or homes near the bears may threaten their survival by \n“reducing or fragmenting their natural habitats”, The Times reported. But the new research suggests that a “modest degree of \ndiscomfort and fragmentation” may actually help preserve panda populations. \nThe research was conducted by scientists from Michigan State University. It concluded that pandas fail to wander off in \nsearch of new mates if they find their habitat too comfortable, resulting in a lack of vital genetic diversity. \nFor their study - outlined in a paper in the journal Conservation Biology - the team looked at genetic diversity and \nspread among a Chinese panda population. The ideal level of perfectly livable habitat was found to be only 80% of an area, \nwith the remainder either too harsh or too affected by human activity. \nThe experts concluded that pandas should ideally “be happy enough to thrive, but not so content that they don\'t want to \nmove around and find new mates”. \nTheir conclusions about what The Guardian described as this “sweet spot” are in line with the so-called Goldilocks \nprinciple: that there can be just the right amount of something. The concept has been applied to a wide range of disciplines, \nfrom developmental psychology to economics and engineering. \nClaudio Sillero, a professor of conservation biology at Oxford University, told the newspaper that the new findings could \nhave implications beyond panda conservation. \n“Most large animals that eat meat live in increasingly fragmented landscapes,” said Sillero, who was not involved in the \nresearch. “It may well be that the messy nature of their relationship with human efforts induces more animals to scatter or \ntravel further, and might result in greater genetic connectivity and enhanced population persistence.” \nThe most recent count of pandas found that there were more than 1,800 left in the wild, putting them on the list of \nvulnerable, but not endangered, species.', '新研究表明，大熊猫可能面临灭绝风险，原因竟是它们过得太安逸了。专家称，过度 “安逸幸福” 会让熊猫不再去寻找新的配偶。长期以来，环保人士认为，在熊猫栖息地附近修建公路或房屋，会减少或分割它们的自然栖息地，从而威胁其生存，《泰晤士报》报道。但新研究发现，适度的不适与栖息地分割，反而有助于保护熊猫种群。这项研究由密歇根州立大学的科学家开展。研究结论是：如果熊猫觉得栖息地过于舒适，就不会外出寻找新配偶，从而导致关键的基因多样性不足。在发表于《保护生物学》期刊的论文中，研究团队分析了中国某一熊猫种群的基因多样性与分布情况。研究发现，一个区域内最理想的宜居栖息地比例仅为 80%，剩下 20% 要么环境过于恶劣，要么受人类活动影响。专家总结道：最理想的状态是，熊猫过得足够幸福以繁衍生存，但又不至于满足到不愿走动、不愿寻找新配偶。《卫报》将这种状态称为 **“最佳平衡点”，这一结论符合所谓的金发姑娘原则 **（Goldilocks principle）：凡事都有一个刚刚好的度。这一概念已被应用于从发展心理学到经济学、工程学等众多领域。牛津大学保护生物学教授克劳迪奥・西勒罗对媒体表示，这项新发现的意义可能不只限于熊猫保护。“大多数大型食肉动物都生活在日益被分割的环境中，” 并未参与该研究的西勒罗说，“很可能正是这种与人类活动交织的复杂环境，促使更多动物扩散或远行，进而带来更强的基因交流，提高种群延续的可能性。”最近一次熊猫普查显示，野生大熊猫数量已超过 1800 只，这使它们从濒危物种降级为易危物种。', NULL);
INSERT INTO `question_group` VALUES (12, 1, 'R4', 'READING', 'With those born with natural talents, it feels as if they excel without really trying. But what about those of us who don\'t \nhave a natural talent? We\'ve been told all our lives that if you work hard, you too can succeed. But with the release of Angela \nDuckworth\'s Grit, we are given a new key to success. \n“As much as talent counts, effort counts twice,” says Duckworth in Grit. She introduces a new concept that talent may be \noverrated, and if you want real success, what you need is grit the perfect combination of passion and persistence. Even if you \nhave natural talent it\'s nothing without grit. \nDuckworth says grit is the difference between success and failure. A person who has grit is more likely to succeed than a \nperson who does not. When we think about attaining success - whether it\'s landing that job or learning that new skill - \nour thoughts are immediately burdened by all the things we must first learn. If you want that new job, you have to learn the \njob skills, then the interview skills, then the dress part - and you must be perfect at all of them. Grit is different because it \ntells us that perfection isn\'t the goal. \nGrit lifts the unreasonable expectations off our shoulders. Grit tells us that the door is open wider than we first thought \npossible. Grit allows us to redefine our goals. Think about it: what\'s something you\'ve always wanted to do, but gave up \nbecause you “don\'t have the skills for it”? What\'s something you love but aren\'t good at? \nThe real workings of grit are to have sustainable passion and continue to try. Effort means more than your natural ability. \nEven if you haven\'t mastered a skill, grit tells you that you can still succeed if you can transform your passion into action. In \na way, Duckworth is giving new hope to people who have shut the doors on their dreams. She is saying it is possible that you \ncan accomplish anything. If at first you fail, then try one more time with grit.', '那些天生有天赋的人，看起来好像不用怎么努力就能脱颖而出。可我们这些没有天赋的人呢？我们一辈子都被教导：只要努力，就能成功。而随着安吉拉・达克沃斯《坚毅》一书的出版，我们得到了一把通往成功的新钥匙。“天赋固然重要，但努力的价值是天赋的两倍。” 达克沃斯在书中写道。她提出一个新观点：天赋可能被高估了。如果你想获得真正的成功，你需要的是坚毅—— 热情与坚持的完美结合。就算你有天生的天赋，没有坚毅也一文不值。达克沃斯说，坚毅是成功与失败的分水岭。有坚毅品质的人，比没有的人更容易成功。当我们想取得成功时 —— 无论是得到那份工作，还是学会一项新技能 —— 我们的脑子里立刻会被各种必须先学会的东西压得喘不过气。想要那份新工作，你得学职业技能、面试技巧，还要注意着装，而且必须样样都做到完美。但坚毅不一样，它告诉我们：完美不是目标。坚毅卸下了我们肩上那些不切实际的期待。它告诉我们，成功的大门比我们想象的更宽敞。坚毅让我们重新定义目标。想一想：有没有什么事你一直想做，却因为 “没天赋” 而放弃？有没有什么你热爱却不擅长的事？坚毅的真正内核，是拥有可持续的热情，并且不断尝试。努力比天生能力更重要。就算你还没精通一项技能，坚毅也会告诉你：只要把热情化为行动，你依然可以成功。在某种意义上，达克沃斯给那些对梦想关上大门的人带来了新希望。她想表达的是：你完全有可能做成任何事。如果一开始失败了，那就带着坚毅，再试一次。', NULL);
INSERT INTO `question_group` VALUES (13, 1, 'W1', 'WRITING', 'Write an essay to express your view on the necessity of making College Chinese a compulsory course. Write at least 120 words but no more than 180 words.', NULL, NULL);
INSERT INTO `question_group` VALUES (14, 1, 'T1', 'TRANSLATION', '被誉为“杂交水稻(hybrid rice)之父”的袁隆平和他的科研团队克服重重困难,研发出了一种超级杂交水稻。这项技术获得了举世公认的巨大成功。通过这项技术的应用,水稻抗旱抗病能力更强,能适应不同的气候和土壤条件,产量可提高20-30%。超级杂交水稻营养丰富,口感更佳。目前,这项技术已经在许多国家得到广泛应用,为全球粮食安全做出了重大贡献。', NULL, NULL);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `password_hash` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2b$12$.5BEfpPwF6xWMKQsSBl35.tYPaAKp21frrRy2L47/uK.4/080ud.G', '管理员', 'ADMIN', '2026-03-06 13:50:32');
INSERT INTO `sys_user` VALUES (2, '2026001', '$2a$10$keZlSZoLqKeJQgpJqSIqm./r5Dov5TYRYuSkcHSXVG4CVH4oC/Ahi', '张三', 'STUDENT', '2026-03-06 13:50:32');
INSERT INTO `sys_user` VALUES (3, '2026002', '$2a$10$sOtpSfU/KKFJgjfidLFBuufDRVrRUpp91klsUJzTqVMQpqQW9u5KO', '李四', 'STUDENT', '2026-03-06 14:14:59');

-- ----------------------------
-- Table structure for user_note
-- ----------------------------
DROP TABLE IF EXISTS `user_note`;
CREATE TABLE `user_note`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `question_id` bigint NOT NULL,
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_note`(`user_id` ASC, `question_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_note
-- ----------------------------

-- ----------------------------
-- Table structure for wrong_question
-- ----------------------------
DROP TABLE IF EXISTS `wrong_question`;
CREATE TABLE `wrong_question`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `question_id` bigint NOT NULL,
  `wrong_count` int NOT NULL DEFAULT 1,
  `last_wrong_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_question`(`user_id` ASC, `question_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of wrong_question
-- ----------------------------
INSERT INTO `wrong_question` VALUES (1, 2, 3, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (2, 2, 4, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (3, 2, 6, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (4, 2, 7, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (5, 2, 8, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (6, 2, 10, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (7, 2, 12, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (8, 2, 15, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (9, 2, 16, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (10, 2, 17, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (11, 2, 18, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (12, 2, 19, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (13, 2, 20, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (14, 2, 21, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (15, 2, 23, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (16, 2, 24, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (17, 2, 25, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (18, 2, 26, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (19, 2, 47, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (20, 2, 49, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (21, 2, 50, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (22, 2, 51, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (23, 2, 52, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (24, 2, 54, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (25, 2, 55, 1, '2026-03-06 17:46:52');
INSERT INTO `wrong_question` VALUES (26, 2, 56, 1, '2026-03-06 17:46:52');

-- ----------------------------
-- Table structure for wrong_section
-- ----------------------------
DROP TABLE IF EXISTS `wrong_section`;
CREATE TABLE `wrong_section`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `bank_id` bigint NOT NULL,
  `wrong_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `wrong_count` int NOT NULL DEFAULT 1,
  `last_wrong_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_bank_wrong_type`(`user_id` ASC, `bank_id` ASC, `wrong_type` ASC) USING BTREE,
  INDEX `idx_wrong_section_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_wrong_section_bank`(`bank_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of wrong_section
-- ----------------------------
INSERT INTO `wrong_section` VALUES (1, 2, 1, 'SECTION_C', 8, '2026-03-06 17:46:52');

SET FOREIGN_KEY_CHECKS = 1;
