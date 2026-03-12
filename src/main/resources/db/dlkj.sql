SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. 场馆类型表 
-- ----------------------------
DROP TABLE IF EXISTS `tb_venue_type`;
CREATE TABLE `tb_venue_type` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(32) DEFAULT NULL COMMENT '类型名称，如：羽毛球、篮球、网球',
  `icon` varchar(255) DEFAULT NULL COMMENT '图标',
  `sort` int(3) unsigned DEFAULT NULL COMMENT '顺序',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场馆类型表';

-- ----------------------------
-- 2. 场馆信息表 - 注意新增了 ai_summary 字段
-- ----------------------------
DROP TABLE IF EXISTS `tb_venue`;
CREATE TABLE `tb_venue` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(128) NOT NULL COMMENT '场馆名称',
  `type_id` bigint(20) unsigned NOT NULL COMMENT '场馆类型ID',
  `images` varchar(1024) NOT NULL COMMENT '场馆图片，多个图片以'',''隔开',
  `area` varchar(128) DEFAULT NULL COMMENT '所在商圈或区域',
  `address` varchar(255) NOT NULL COMMENT '详细地址',
  `x` double NOT NULL COMMENT '经度',
  `y` double NOT NULL COMMENT '纬度',
  `avg_price` bigint(10) DEFAULT NULL COMMENT '均价，取整数',
  `sold` int(10) unsigned NOT NULL DEFAULT '0' COMMENT '近期预定量/销量',
  `comments` int(10) unsigned NOT NULL DEFAULT '0' COMMENT '评价总数',
  `score` int(2) unsigned NOT NULL DEFAULT '50' COMMENT '评分，10~50代表1~5星',
  `open_hours` varchar(255) DEFAULT NULL COMMENT '营业时间，例如 08:00-22:00',
  `ai_summary` varchar(1024) DEFAULT NULL COMMENT 'AI智能评价摘要与标签（新增：由大模型异步生成）',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `foreign_key_type` (`type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运动场馆信息表';

-- ----------------------------
-- 3. 场地门票/预定时段表
-- ----------------------------
DROP TABLE IF EXISTS `tb_ticket`;
CREATE TABLE `tb_ticket` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `venue_id` bigint(20) unsigned DEFAULT NULL COMMENT '场馆ID',
  `title` varchar(255) NOT NULL COMMENT '门票/场地标题，如：周六晚黄金档羽毛球场',
  `sub_title` varchar(255) DEFAULT NULL COMMENT '副标题/说明',
  `rules` varchar(1024) DEFAULT NULL COMMENT '使用规则，如：需提前入场，自带球拍',
  `price` bigint(10) unsigned NOT NULL COMMENT '实际支付金额，单位：分',
  `original_price` bigint(10) unsigned NOT NULL COMMENT '原价，单位：分',
  `type` tinyint(1) unsigned NOT NULL DEFAULT '0' COMMENT '门票类型：0-普通票，1-秒杀稀缺票',
  `status` tinyint(1) unsigned NOT NULL DEFAULT '1' COMMENT '状态：1-上架，2-下架，3-过期',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场地门票/时段预定表';

-- ----------------------------
-- 4. 秒杀场地库存表
-- ----------------------------
DROP TABLE IF EXISTS `tb_seckill_ticket`;
CREATE TABLE `tb_seckill_ticket` (
  `ticket_id` bigint(20) unsigned NOT NULL COMMENT '关联门票/场地ID',
  `stock` int(8) NOT NULL COMMENT '剩余库存（场地数量）',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `begin_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '秒杀开始时间',
  `end_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '秒杀结束时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`ticket_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='秒杀场地库存表';

-- ----------------------------
-- 5. 场地订单表
-- ----------------------------
DROP TABLE IF EXISTS `tb_ticket_order`;
CREATE TABLE `tb_ticket_order` (
  `id` bigint(20) NOT NULL COMMENT '主键，订单id，这里使用雪花算法生成',
  `user_id` bigint(20) unsigned NOT NULL COMMENT '下单用户id',
  `ticket_id` bigint(20) unsigned NOT NULL COMMENT '购买的场地/门票id',
  `pay_type` tinyint(1) unsigned NOT NULL DEFAULT '1' COMMENT '支付方式：1-微信，2-支付宝',
  `status` tinyint(1) unsigned NOT NULL DEFAULT '1' COMMENT '订单状态：1-未支付，2-已支付，3-已核销，4-已取消，5-已退款',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `pay_time` timestamp NULL DEFAULT NULL COMMENT '支付时间',
  `use_time` timestamp NULL DEFAULT NULL COMMENT '核销/入场时间',
  `refund_time` timestamp NULL DEFAULT NULL COMMENT '退款时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场地预定订单表';

-- ----------------------------
-- 6. 约球动态表
-- ----------------------------
DROP TABLE IF EXISTS `tb_moment`;
CREATE TABLE `tb_moment` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键',
  `venue_id` bigint(20) NOT NULL COMMENT '关联场馆ID（可选，如果是单纯发找搭子动态可为空）',
  `user_id` bigint(20) unsigned NOT NULL COMMENT '发布用户ID',
  `title` varchar(255) NOT NULL COMMENT '动态标题/约球口号',
  `images` varchar(2048) NOT NULL COMMENT '图片，最多9张，多张以","隔开',
  `content` varchar(2048) NOT NULL COMMENT '正文内容，评价或约球要求',
  `liked` int(8) unsigned DEFAULT '0' COMMENT '点赞数量',
  `comments` int(8) unsigned DEFAULT '0' COMMENT '评论数量',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='约球动态与场馆评价表';

-- ----------------------------
-- 7. 动态与评价的评论表 
-- ----------------------------
DROP TABLE IF EXISTS `tb_moment_comments`;
CREATE TABLE `tb_moment_comments`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT '评论用户id',
  `moment_id` bigint(20) UNSIGNED NOT NULL COMMENT '关联的约球动态/场馆评价id (原blog_id)',
  `parent_id` bigint(20) UNSIGNED NOT NULL COMMENT '关联的1级评论id，如果是一级评论，则值为0',
  `answer_id` bigint(20) UNSIGNED NOT NULL COMMENT '回复的评论id',
  `content` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '回复的内容',
  `liked` int(8) UNSIGNED NULL DEFAULT NULL COMMENT '点赞数',
  `status` tinyint(1) UNSIGNED NULL DEFAULT NULL COMMENT '状态，0：正常，1：被举报违规，2：禁止查看',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Compact COMMENT = '约球动态与评价的评论表';

-- ----------------------------
-- 8. 用户关注表
-- ----------------------------
DROP TABLE IF EXISTS `tb_follow`;
CREATE TABLE `tb_follow`  (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) UNSIGNED NOT NULL COMMENT '用户id',
  `follow_user_id` bigint(20) UNSIGNED NOT NULL COMMENT '被关注的球友/运动达人用户id',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Compact COMMENT = '球友关注关系表';

-- ----------------------------
-- 9. 平台用户表
-- ----------------------------
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user`  (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '手机号码',
  `password` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '密码，加密存储',
  `nick_name` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '球友昵称，默认是用户id',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT '' COMMENT '用户头像',
  `create_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `update_time` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uniqe_key_phone`(`phone`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1010 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Compact COMMENT = '平台球友用户表';

SET FOREIGN_KEY_CHECKS = 1;