-- 生活垃圾管理平台数据库初始化脚本

CREATE DATABASE IF NOT EXISTS garbage_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE garbage_management;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(50) COMMENT '昵称',
  `avatar` VARCHAR(255) COMMENT '头像',
  `phone` VARCHAR(20) COMMENT '手机号',
  `email` VARCHAR(100) COMMENT '邮箱',
  `points` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '积分',
  `role` INT DEFAULT 0 COMMENT '角色：0普通用户，1管理员',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 垃圾类型表
CREATE TABLE IF NOT EXISTS `garbage_type` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(50) NOT NULL COMMENT '类型名称',
  `description` VARCHAR(500) COMMENT '类型描述',
  `color` VARCHAR(20) COMMENT '颜色',
  `icon` VARCHAR(255) COMMENT '图标',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='垃圾类型表';

-- 垃圾信息表
CREATE TABLE IF NOT EXISTS `garbage_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '垃圾名称',
  `type_id` BIGINT NOT NULL COMMENT '类型ID',
  `description` VARCHAR(500) COMMENT '描述',
  `image` VARCHAR(255) COMMENT '图片',
  `tips` VARCHAR(500) COMMENT '投放提示',
  `search_count` INT DEFAULT 0 COMMENT '搜索次数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`),
  KEY `idx_type_id` (`type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='垃圾信息表';

-- 投放点表
CREATE TABLE IF NOT EXISTS `drop_point` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '投放点名称',
  `address` VARCHAR(255) COMMENT '地址',
  `longitude` DECIMAL(10, 7) COMMENT '经度',
  `latitude` DECIMAL(10, 7) COMMENT '纬度',
  `open_time` VARCHAR(20) COMMENT '开放时间',
  `close_time` VARCHAR(20) COMMENT '关闭时间',
  `description` VARCHAR(500) COMMENT '描述',
  `image` VARCHAR(255) COMMENT '图片',
  `status` INT DEFAULT 1 COMMENT '状态：0禁用，1启用',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投放点表';

-- 投放点状态表
CREATE TABLE IF NOT EXISTS `drop_point_status` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `drop_point_id` BIGINT NOT NULL COMMENT '投放点ID',
  `fill_level` INT DEFAULT 0 COMMENT '满溢程度：0-100',
  `last_update_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后更新时间',
  `status` INT DEFAULT 0 COMMENT '状态：0正常，1满溢，2故障',
  `remark` VARCHAR(255) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`),
  KEY `idx_drop_point_id` (`drop_point_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投放点状态表';

-- 积分记录表
CREATE TABLE IF NOT EXISTS `points_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `points` DECIMAL(10, 2) NOT NULL COMMENT '积分数量',
  `type` INT NOT NULL COMMENT '类型：1获得，2消费',
  `description` VARCHAR(255) COMMENT '描述',
  `drop_point_id` BIGINT COMMENT '投放点ID',
  `operation_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- 兑换商品表
CREATE TABLE IF NOT EXISTS `exchange_product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `description` VARCHAR(500) COMMENT '描述',
  `image` VARCHAR(255) COMMENT '图片',
  `points` DECIMAL(10, 2) NOT NULL COMMENT '所需积分',
  `stock` INT DEFAULT 0 COMMENT '库存',
  `status` INT DEFAULT 1 COMMENT '状态：0下架，1上架',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='兑换商品表';

-- 兑换记录表
CREATE TABLE IF NOT EXISTS `exchange_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(100) COMMENT '商品名称',
  `quantity` INT DEFAULT 1 COMMENT '数量',
  `total_points` DECIMAL(10, 2) NOT NULL COMMENT '总积分',
  `status` INT DEFAULT 0 COMMENT '状态：0待处理，1已完成，2已取消',
  `exchange_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '兑换时间',
  `remark` VARCHAR(255) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='兑换记录表';

-- 预约回收表
CREATE TABLE IF NOT EXISTS `appointment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `garbage_type` VARCHAR(100) COMMENT '垃圾类型',
  `description` VARCHAR(500) COMMENT '描述',
  `address` VARCHAR(255) COMMENT '地址',
  `appointment_time` DATETIME COMMENT '预约时间',
  `contact_name` VARCHAR(50) COMMENT '联系人',
  `contact_phone` VARCHAR(20) COMMENT '联系电话',
  `status` INT DEFAULT 0 COMMENT '状态：0待处理，1已接单，2已完成，3已取消',
  `remark` VARCHAR(255) COMMENT '备注',
  `complete_time` DATETIME COMMENT '完成时间',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约回收表';

-- 清运任务表
CREATE TABLE IF NOT EXISTS `collection_task` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_no` VARCHAR(50) NOT NULL COMMENT '任务编号',
  `drop_point_id` BIGINT NOT NULL COMMENT '投放点ID',
  `vehicle_id` BIGINT COMMENT '车辆ID',
  `driver_id` BIGINT COMMENT '司机ID',
  `fill_level` INT DEFAULT 0 COMMENT '满溢程度',
  `appointment_time` DATETIME COMMENT '预约时间',
  `actual_start_time` DATETIME COMMENT '实际开始时间',
  `actual_end_time` DATETIME COMMENT '实际结束时间',
  `status` INT DEFAULT 0 COMMENT '状态：0待分配，1已分配，2进行中，3已完成，4已取消',
  `remark` VARCHAR(255) COMMENT '备注',
  `route` VARCHAR(500) COMMENT '路线',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_task_no` (`task_no`),
  KEY `idx_drop_point_id` (`drop_point_id`),
  KEY `idx_vehicle_id` (`vehicle_id`),
  KEY `idx_driver_id` (`driver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='清运任务表';

-- 车辆表
CREATE TABLE IF NOT EXISTS `vehicle` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `plate_number` VARCHAR(20) NOT NULL COMMENT '车牌号',
  `model` VARCHAR(50) COMMENT '车型',
  `capacity` INT DEFAULT 0 COMMENT '容量（升）',
  `status` INT DEFAULT 1 COMMENT '状态：0禁用，1空闲，2作业中',
  `location` VARCHAR(255) COMMENT '当前位置',
  `remark` VARCHAR(255) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plate_number` (`plate_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆表';

-- 司机表
CREATE TABLE IF NOT EXISTS `driver` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(50) NOT NULL COMMENT '姓名',
  `phone` VARCHAR(20) COMMENT '电话',
  `license_number` VARCHAR(50) COMMENT '驾驶证号',
  `status` INT DEFAULT 1 COMMENT '状态：0禁用，1空闲，2作业中',
  `remark` VARCHAR(255) COMMENT '备注',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` INT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='司机表';

-- 初始化数据
-- 插入垃圾类型数据
INSERT INTO `garbage_type` (`name`, `description`, `color`, `icon`, `sort`) VALUES
('可回收物', '适宜回收和资源利用的垃圾', '蓝色', 'recycle', 1),
('有害垃圾', '对人体健康或自然环境造成直接或潜在危害的垃圾', '红色', 'harmful', 2),
('厨余垃圾', '日常生活产生的易腐性垃圾', '绿色', 'kitchen', 3),
('其他垃圾', '除上述垃圾之外的其他生活垃圾', '灰色', 'other', 4);

-- 插入垃圾信息数据
INSERT INTO `garbage_info` (`name`, `type_id`, `description`, `tips`, `search_count`) VALUES
('矿泉水瓶', 1, '塑料矿泉水瓶属于可回收物', '请清空瓶内液体，压扁后投放', 100),
('废报纸', 1, '废报纸属于可回收物', '请保持干燥，叠放整齐后投放', 80),
('易拉罐', 1, '金属易拉罐属于可回收物', '请清空罐内物品，压扁后投放', 70),
('废电池', 2, '废电池属于有害垃圾', '请投放到专门的有害垃圾收集点', 150),
('过期药品', 2, '过期药品属于有害垃圾', '请连同包装一起投放到专门的有害垃圾收集点', 120),
('废灯管', 2, '废灯管属于有害垃圾', '请小心包装，避免破碎，投放到专门的有害垃圾收集点', 90),
('剩菜剩饭', 3, '剩菜剩饭属于厨余垃圾', '请沥干水分后投放，避免混入大骨头、贝壳等', 200),
('果皮', 3, '果皮属于厨余垃圾', '请沥干水分后投放', 180),
('茶渣', 3, '茶渣属于厨余垃圾', '请沥干水分后投放', 160),
('用过的纸巾', 4, '用过的纸巾属于其他垃圾', '请投放至其他垃圾桶', 110),
('陶瓷碎片', 4, '陶瓷碎片属于其他垃圾', '请小心包装，避免划伤', 85),
('烟蒂', 4, '烟蒂属于其他垃圾', '请熄灭后投放', 75);

-- 插入投放点数据
INSERT INTO `drop_point` (`name`, `address`, `longitude`, `latitude`, `open_time`, `close_time`, `description`, `status`) VALUES
('阳光小区北门投放点', '阳光小区北门入口右侧', 116.4074, 39.9042, '06:00', '22:00', '包含可回收物、有害垃圾、厨余垃圾、其他垃圾四个分类垃圾桶', 1),
('幸福家园投放点', '幸福家园小区中心花园旁', 116.4174, 39.9142, '07:00', '21:00', '智能投放点，支持扫码积分', 1),
('和谐社区投放点', '和谐社区1号楼前', 116.3974, 39.8942, '06:30', '22:30', '包含专门的大件垃圾临时堆放点', 1),
('美好家园投放点', '美好家园南门左侧', 116.4274, 39.9242, '05:30', '23:00', '24小时监控，专人定时巡查', 1);

-- 插入投放点状态数据
INSERT INTO `drop_point_status` (`drop_point_id`, `fill_level`, `last_update_time`, `status`, `remark`) VALUES
(1, 30, NOW(), 0, '正常'),
(2, 85, NOW(), 1, '厨余垃圾桶已满'),
(3, 45, NOW(), 0, '正常'),
(4, 60, NOW(), 0, '正常');

-- 插入兑换商品数据
INSERT INTO `exchange_product` (`name`, `description`, `image`, `points`, `stock`, `status`, `sort`) VALUES
('洗衣液', '500ml瓶装洗衣液，温和配方，适合各种衣物', '', 100.00, 50, 1, 1),
('洗洁精', '1kg瓶装洗洁精，强力去油，易冲洗', '', 80.00, 80, 1, 2),
('垃圾袋', '加厚垃圾袋，50只装，断点设计', '', 50.00, 100, 1, 3),
('抽纸', '原生木浆抽纸，3层100抽，10包/提', '', 120.00, 30, 1, 4),
('优惠券', '超市满50减10元优惠券，有效期30天', '', 200.00, 100, 1, 5);

-- 插入车辆数据
INSERT INTO `vehicle` (`plate_number`, `model`, `capacity`, `status`, `location`, `remark`) VALUES
('京A12345', '东风清运车', 5000, 1, '停车场A区', '车况良好'),
('京B67890', '福田清运车', 8000, 1, '停车场B区', '车况良好'),
('京C11111', '江淮清运车', 6000, 2, '阳光小区附近', '正在作业'),
('京D22222', '解放清运车', 10000, 0, '维修厂', '正在维修');

-- 插入司机数据
INSERT INTO `driver` (`name`, `phone`, `license_number`, `status`, `remark`) VALUES
('张三', '13800138001', 'A12345678', 1, '经验丰富，安全驾驶'),
('李四', '13800138002', 'B87654321', 1, '熟悉路线，效率高'),
('王五', '13800138003', 'C11223344', 2, '正在作业中'),
('赵六', '13800138004', 'D55667788', 0, '休假中');

-- 插入管理员用户
INSERT INTO `user` (`username`, `password`, `nickname`, `phone`, `points`, `role`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '管理员', '13800138000', 0.00, 1);

-- 插入普通用户
INSERT INTO `user` (`username`, `password`, `nickname`, `phone`, `points`, `role`) VALUES
('user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '测试用户1', '13800138005', 250.00, 0),
('user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '测试用户2', '13800138006', 180.00, 0);
