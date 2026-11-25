-- ========================================
-- 车辆管理信息系统 数据库脚本
-- 数据库: vehicle_management
-- 编码: UTF-8
-- ========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS vehicle_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE vehicle_management;

-- ========================================
-- 1. 用户表
-- ========================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像路径',
    sex TINYINT DEFAULT 0 COMMENT '性别(0-未知 1-男 2-女)',
    status TINYINT DEFAULT 1 COMMENT '状态(0-禁用 1-正常)',
    login_fail_count INT DEFAULT 0 COMMENT '登录失败次数',
    lock_time DATETIME COMMENT '锁定时间',
    dept VARCHAR(100) COMMENT '部门',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除(0-正常 1-删除)',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ========================================
-- 2. 角色表
-- ========================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态(0-禁用 1-正常)',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ========================================
-- 3. 用户角色关联表
-- ========================================
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ========================================
-- 4. 菜单权限表
-- ========================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    sort INT DEFAULT 0 COMMENT '排序',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    menu_type CHAR(1) COMMENT '菜单类型(M-目录 C-菜单 F-按钮)',
    perms VARCHAR(100) COMMENT '权限标识',
    icon VARCHAR(100) COMMENT '图标',
    visible TINYINT DEFAULT 1 COMMENT '是否可见(0-隐藏 1-显示)',
    status TINYINT DEFAULT 1 COMMENT '状态(0-禁用 1-正常)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单权限表';

-- ========================================
-- 5. 角色菜单关联表
-- ========================================
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    INDEX idx_role_id (role_id),
    INDEX idx_menu_id (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ========================================
-- 6. 字典类型表
-- ========================================
DROP TABLE IF EXISTS sys_dict_type;
CREATE TABLE sys_dict_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    dict_name VARCHAR(100) NOT NULL COMMENT '字典名称',
    dict_type VARCHAR(100) NOT NULL UNIQUE COMMENT '字典类型',
    status TINYINT DEFAULT 1 COMMENT '状态',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典类型表';

-- ========================================
-- 7. 字典数据表
-- ========================================
DROP TABLE IF EXISTS sys_dict_data;
CREATE TABLE sys_dict_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    dict_type VARCHAR(100) NOT NULL COMMENT '字典类型',
    dict_label VARCHAR(100) NOT NULL COMMENT '字典标签',
    dict_value VARCHAR(100) NOT NULL COMMENT '字典值',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_dict_type (dict_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典数据表';

-- ========================================
-- 8. 操作日志表
-- ========================================
DROP TABLE IF EXISTS sys_log;
CREATE TABLE sys_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    operator VARCHAR(50) COMMENT '操作人',
    operation_time DATETIME COMMENT '操作时间',
    module VARCHAR(50) COMMENT '操作模块',
    operation_type VARCHAR(50) COMMENT '操作类型',
    content VARCHAR(500) COMMENT '操作内容',
    ip VARCHAR(50) COMMENT 'IP地址',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_operator (operator),
    INDEX idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ========================================
-- 9. 系统公告表
-- ========================================
DROP TABLE IF EXISTS sys_notice;
CREATE TABLE sys_notice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    notice_type TINYINT DEFAULT 1 COMMENT '公告类型(1-通知 2-公告)',
    status TINYINT DEFAULT 1 COMMENT '状态(0-关闭 1-正常)',
    publisher VARCHAR(50) COMMENT '发布人',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';

-- ========================================
-- 10. 车辆信息表
-- ========================================
DROP TABLE IF EXISTS vehicle;
CREATE TABLE vehicle (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '车辆ID',
    plate_number VARCHAR(20) NOT NULL UNIQUE COMMENT '车牌号',
    brand VARCHAR(50) COMMENT '品牌',
    model VARCHAR(50) COMMENT '型号',
    vehicle_type VARCHAR(20) COMMENT '车辆类型(轿车/SUV/商务车/货车)',
    color VARCHAR(20) COMMENT '颜色',
    seats INT COMMENT '座位数',
    engine_number VARCHAR(50) COMMENT '发动机号',
    frame_number VARCHAR(50) COMMENT '车架号',
    purchase_date DATE COMMENT '购买日期',
    purchase_price DECIMAL(12,2) COMMENT '购买价格',
    dept VARCHAR(100) COMMENT '所属部门',
    status VARCHAR(20) DEFAULT '空闲' COMMENT '车辆状态(空闲/出车中/维修中/已报废)',
    photos VARCHAR(1000) COMMENT '车辆照片(多张逗号分隔)',
    scrap_reason VARCHAR(255) COMMENT '报废原因',
    scrap_date DATE COMMENT '报废日期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_plate_number (plate_number),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆信息表';

-- ========================================
-- 11. 驾驶员表
-- ========================================
DROP TABLE IF EXISTS driver;
CREATE TABLE driver (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '驾驶员ID',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    sex TINYINT DEFAULT 1 COMMENT '性别(1-男 2-女)',
    phone VARCHAR(20) COMMENT '手机号',
    id_card VARCHAR(20) COMMENT '身份证号',
    license_number VARCHAR(50) COMMENT '驾照号',
    license_type VARCHAR(10) COMMENT '驾照类型(C1/C2/B1/B2/A1/A2)',
    license_expire_date DATE COMMENT '驾照有效期',
    license_photo VARCHAR(255) COMMENT '驾照照片',
    entry_date DATE COMMENT '入职日期',
    status VARCHAR(20) DEFAULT '在岗' COMMENT '状态(在岗/休假/离职)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_name (name),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='驾驶员表';

-- ========================================
-- 12. 用车申请表
-- ========================================
DROP TABLE IF EXISTS vehicle_apply;
CREATE TABLE vehicle_apply (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请ID',
    apply_user_id BIGINT NOT NULL COMMENT '申请人ID',
    apply_user_name VARCHAR(50) COMMENT '申请人姓名',
    reason VARCHAR(500) NOT NULL COMMENT '用车事由',
    departure VARCHAR(200) COMMENT '出发地',
    destination VARCHAR(200) COMMENT '目的地',
    start_time DATETIME COMMENT '用车开始时间',
    expected_end_time DATETIME COMMENT '预计归还时间',
    passenger_count INT COMMENT '乘坐人数',
    remark VARCHAR(500) COMMENT '备注',
    status VARCHAR(20) DEFAULT '待审批' COMMENT '状态(待审批/已通过/已驳回/已完成/已取消)',
    vehicle_id BIGINT COMMENT '分配车辆ID',
    driver_id BIGINT COMMENT '分配驾驶员ID',
    approve_user_id BIGINT COMMENT '审批人ID',
    approve_user_name VARCHAR(50) COMMENT '审批人姓名',
    approve_time DATETIME COMMENT '审批时间',
    reject_reason VARCHAR(500) COMMENT '驳回原因',
    actual_end_time DATETIME COMMENT '实际归还时间',
    mileage DECIMAL(10,2) COMMENT '行驶里程(公里)',
    apply_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_apply_user_id (apply_user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用车申请表';

-- ========================================
-- 13. 维修保养记录表
-- ========================================
DROP TABLE IF EXISTS vehicle_repair;
CREATE TABLE vehicle_repair (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    plate_number VARCHAR(20) COMMENT '车牌号',
    repair_type VARCHAR(20) COMMENT '维修类型(日常保养/故障维修/事故维修)',
    description VARCHAR(500) COMMENT '维修项目描述',
    repair_date DATE COMMENT '送修日期',
    repair_shop VARCHAR(100) COMMENT '维修厂家',
    estimated_cost DECIMAL(12,2) COMMENT '预计费用',
    actual_cost DECIMAL(12,2) COMMENT '实际费用',
    estimated_finish_date DATE COMMENT '预计完成日期',
    actual_finish_date DATE COMMENT '实际完成日期',
    status VARCHAR(20) DEFAULT '维修中' COMMENT '状态(维修中/已完成)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_repair_type (repair_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修保养记录表';

-- ========================================
-- 14. 违章记录表
-- ========================================
DROP TABLE IF EXISTS vehicle_violation;
CREATE TABLE vehicle_violation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    plate_number VARCHAR(20) COMMENT '车牌号',
    driver_id BIGINT COMMENT '驾驶员ID',
    driver_name VARCHAR(50) COMMENT '驾驶员姓名',
    violation_time DATETIME COMMENT '违章时间',
    violation_place VARCHAR(200) COMMENT '违章地点',
    violation_type VARCHAR(50) COMMENT '违章类型(超速/闯红灯/违停/其他)',
    fine_amount DECIMAL(10,2) COMMENT '罚款金额',
    deduct_points INT COMMENT '扣分数',
    description VARCHAR(500) COMMENT '违章描述',
    status VARCHAR(20) DEFAULT '未处理' COMMENT '处理状态(未处理/已处理)',
    handle_time DATETIME COMMENT '处理时间',
    handle_user VARCHAR(50) COMMENT '处理人',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_driver_id (driver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违章记录表';

-- ========================================
-- 15. 保险记录表
-- ========================================
DROP TABLE IF EXISTS vehicle_insurance;
CREATE TABLE vehicle_insurance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    plate_number VARCHAR(20) COMMENT '车牌号',
    insurance_type VARCHAR(50) COMMENT '保险类型(交强险/商业险/第三者责任险)',
    insurance_company VARCHAR(100) COMMENT '保险公司',
    policy_number VARCHAR(50) COMMENT '保单号',
    premium DECIMAL(12,2) COMMENT '保费金额',
    start_date DATE COMMENT '生效日期',
    end_date DATE COMMENT '到期日期',
    status VARCHAR(20) DEFAULT '有效' COMMENT '状态(有效/已过期)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_vehicle_id (vehicle_id),
    INDEX idx_end_date (end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保险记录表';

-- ========================================
-- 16. 年检记录表
-- ========================================
DROP TABLE IF EXISTS vehicle_inspection;
CREATE TABLE vehicle_inspection (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    vehicle_id BIGINT NOT NULL COMMENT '车辆ID',
    plate_number VARCHAR(20) COMMENT '车牌号',
    inspection_date DATE COMMENT '年检日期',
    result VARCHAR(20) COMMENT '年检结果(合格/不合格)',
    next_inspection_date DATE COMMENT '下次年检日期',
    cost DECIMAL(10,2) COMMENT '年检费用',
    station VARCHAR(100) COMMENT '检测站名称',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_vehicle_id (vehicle_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='年检记录表';

-- ========================================
-- 初始化数据
-- ========================================

-- 插入角色数据
INSERT INTO sys_role (id, role_name, role_key, sort, status, remark) VALUES
(1, '系统管理员', 'admin', 1, 1, '系统管理员，拥有所有权限'),
(2, '车辆管理员', 'vehicle_admin', 2, 1, '负责车辆信息、驾驶员、维修保养、违章等管理'),
(3, '普通员工', 'employee', 3, 1, '普通员工，可提交用车申请');

-- 插入用户数据 密码均为 123456 (BCrypt加密)
INSERT INTO sys_user (id, username, password, real_name, phone, email, sex, status, dept) VALUES
(1, 'admin', '$2a$10$Ww6sghk6xZBbiUKIuL1Kx.cD0x6/mo5QVMKulgvyM5.pTg2ST3pt6', '系统管理员', '13800000001', 'admin@company.com', 1, 1, '信息技术部'),
(2, 'vehicleadmin', '$2a$10$Ww6sghk6xZBbiUKIuL1Kx.cD0x6/mo5QVMKulgvyM5.pTg2ST3pt6', '张建国', '13800000002', 'zjg@company.com', 1, 1, '车辆管理部'),
(3, 'zhangsan', '$2a$10$Ww6sghk6xZBbiUKIuL1Kx.cD0x6/mo5QVMKulgvyM5.pTg2ST3pt6', '张三', '13800000003', 'zhangsan@company.com', 1, 1, '市场部'),
(4, 'lisi', '$2a$10$Ww6sghk6xZBbiUKIuL1Kx.cD0x6/mo5QVMKulgvyM5.pTg2ST3pt6', '李四', '13800000004', 'lisi@company.com', 1, 1, '销售部'),
(5, 'wangwu', '$2a$10$Ww6sghk6xZBbiUKIuL1Kx.cD0x6/mo5QVMKulgvyM5.pTg2ST3pt6', '王五', '13800000005', 'wangwu@company.com', 2, 1, '财务部'),
(6, 'zhaoliu', '$2a$10$Ww6sghk6xZBbiUKIuL1Kx.cD0x6/mo5QVMKulgvyM5.pTg2ST3pt6', '赵六', '13800000006', 'zhaoliu@company.com', 1, 1, '行政部'),
(7, 'sunqi', '$2a$10$Ww6sghk6xZBbiUKIuL1Kx.cD0x6/mo5QVMKulgvyM5.pTg2ST3pt6', '孙七', '13800000007', 'sunqi@company.com', 2, 1, '人力资源部'),
(8, 'zhouba', '$2a$10$Ww6sghk6xZBbiUKIuL1Kx.cD0x6/mo5QVMKulgvyM5.pTg2ST3pt6', '周八', '13800000008', 'zhouba@company.com', 1, 1, '技术部');

-- 用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 2), (3, 3), (4, 3), (5, 3), (6, 3), (7, 3), (8, 3);

-- 插入菜单数据
INSERT INTO sys_menu (id, menu_name, parent_id, sort, path, component, menu_type, perms, icon, visible, status) VALUES
-- 一级：首页（直接页面）
(1,  '首页',       0,  1, '/dashboard',  'dashboard/index',  'C', 'dashboard:view',  'Odometer',  1, 1),
-- 一级：车辆管理（目录）
(2,  '车辆管理',   0,  2, '/vehicle-mgr', NULL,              'M', NULL,              'Van',       1, 1),
(21, '车辆信息',   2,  1, '/vehicle',    'vehicle/index',    'C', 'vehicle:list',    '',          1, 1),
(22, '驾驶员管理', 2,  2, '/driver',     'driver/index',     'C', 'driver:list',     '',          1, 1),
-- 一级：用车管理（目录）
(3,  '用车管理',   0,  3, '/apply-mgr',  NULL,               'M', NULL,              'DocumentChecked', 1, 1),
(31, '用车申请',   3,  1, '/apply',      'apply/index',      'C', 'apply:list',      '',          1, 1),
(32, '用车审批',   3,  2, '/approve',    'approve/index',    'C', 'apply:approve',   '',          1, 1),
-- 一级：运维管理（目录）
(4,  '运维管理',   0,  4, '/ops-mgr',    NULL,               'M', NULL,              'SetUp',     1, 1),
(41, '维修管理',   4,  1, '/repair',     'repair/index',     'C', 'repair:list',     '',          1, 1),
(42, '违章管理',   4,  2, '/violation',  'violation/index',  'C', 'violation:list',  '',          1, 1),
(43, '保险管理',   4,  3, '/insurance',  'insurance/index',  'C', 'insurance:list',  '',          1, 1),
(44, '年检管理',   4,  4, '/inspection', 'inspection/index', 'C', 'inspection:list', '',          1, 1),
-- 一级：系统管理（目录）
(5,  '系统管理',   0,  5, '/sys',        NULL,               'M', NULL,              'Setting',   1, 1),
(51, '用户管理',   5,  1, '/sys/user',   'sys/user/index',   'C', 'sys:user:list',   '',          1, 1),
(52, '角色管理',   5,  2, '/sys/role',   'sys/role/index',   'C', 'sys:role:list',   '',          1, 1),
(53, '菜单管理',   5,  3, '/sys/menu',   'sys/menu/index',   'C', 'sys:menu:list',   '',          0, 1),
(54, '字典管理',   5,  4, '/sys/dict',   'sys/dict/index',   'C', 'sys:dict:list',   '',          1, 1),
(55, '操作日志',   5,  5, '/sys/log',    'sys/log/index',    'C', 'sys:log:list',    '',          1, 1),
(56, '系统公告',   5,  6, '/sys/notice', 'sys/notice/index', 'C', 'sys:notice:list', '',          1, 1),
-- 隐藏菜单：个人中心
(99, '个人中心',   0, 99, '/profile',    'profile/index',    'C', 'profile:view',    'Avatar',    0, 1);

-- 角色菜单关联 - 管理员拥有所有菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,21),(1,22),(1,3),(1,31),(1,32),(1,4),(1,41),(1,42),(1,43),(1,44),
(1,5),(1,51),(1,52),(1,54),(1,55),(1,56),(1,99);

-- 车辆管理员：业务菜单全部 + 个人中心，无系统管理
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2,1),(2,2),(2,21),(2,22),(2,3),(2,31),(2,32),(2,4),(2,41),(2,42),(2,43),(2,44),(2,99);

-- 普通员工：首页 + 用车申请 + 个人中心
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3,1),(3,3),(3,31),(3,99);

-- 字典类型
INSERT INTO sys_dict_type (id, dict_name, dict_type, remark) VALUES
(1, '车辆类型', 'vehicle_type', '车辆类型字典'),
(2, '车辆状态', 'vehicle_status', '车辆状态字典'),
(3, '驾照类型', 'license_type', '驾照类型字典'),
(4, '驾驶员状态', 'driver_status', '驾驶员状态字典'),
(5, '申请状态', 'apply_status', '用车申请状态字典'),
(6, '维修类型', 'repair_type', '维修类型字典'),
(7, '违章类型', 'violation_type', '违章类型字典'),
(8, '保险类型', 'insurance_type', '保险类型字典'),
(9, '年检结果', 'inspection_result', '年检结果字典'),
(10, '性别', 'sys_sex', '性别字典'),
(11, '用户状态', 'sys_user_status', '用户状态'),
(12, '公告类型', 'notice_type', '公告类型');

-- 字典数据
INSERT INTO sys_dict_data (dict_type, dict_label, dict_value, sort) VALUES
('vehicle_type', '轿车', '轿车', 1),
('vehicle_type', 'SUV', 'SUV', 2),
('vehicle_type', '商务车', '商务车', 3),
('vehicle_type', '货车', '货车', 4),
('vehicle_status', '空闲', '空闲', 1),
('vehicle_status', '出车中', '出车中', 2),
('vehicle_status', '维修中', '维修中', 3),
('vehicle_status', '已报废', '已报废', 4),
('license_type', 'C1', 'C1', 1),
('license_type', 'C2', 'C2', 2),
('license_type', 'B1', 'B1', 3),
('license_type', 'B2', 'B2', 4),
('license_type', 'A1', 'A1', 5),
('license_type', 'A2', 'A2', 6),
('driver_status', '在岗', '在岗', 1),
('driver_status', '休假', '休假', 2),
('driver_status', '离职', '离职', 3),
('apply_status', '待审批', '待审批', 1),
('apply_status', '已通过', '已通过', 2),
('apply_status', '已驳回', '已驳回', 3),
('apply_status', '已完成', '已完成', 4),
('apply_status', '已取消', '已取消', 5),
('repair_type', '日常保养', '日常保养', 1),
('repair_type', '故障维修', '故障维修', 2),
('repair_type', '事故维修', '事故维修', 3),
('violation_type', '超速', '超速', 1),
('violation_type', '闯红灯', '闯红灯', 2),
('violation_type', '违停', '违停', 3),
('violation_type', '其他', '其他', 4),
('insurance_type', '交强险', '交强险', 1),
('insurance_type', '商业险', '商业险', 2),
('insurance_type', '第三者责任险', '第三者责任险', 3),
('inspection_result', '合格', '合格', 1),
('inspection_result', '不合格', '不合格', 2),
('sys_sex', '未知', '0', 1),
('sys_sex', '男', '1', 2),
('sys_sex', '女', '2', 3),
('sys_user_status', '正常', '1', 1),
('sys_user_status', '禁用', '0', 2),
('notice_type', '通知', '1', 1),
('notice_type', '公告', '2', 2);

-- 系统公告
INSERT INTO sys_notice (title, content, notice_type, status, publisher, publish_time) VALUES
('关于加强车辆管理的通知', '各部门：为规范公司车辆使用管理，提高车辆使用效率，现就加强车辆管理相关事项通知如下：一、所有用车需提前提交用车申请；二、车辆使用完毕后需及时归还；三、如有违章请主动上报。', 1, 1, '系统管理员', '2026-01-15 09:00:00'),
('春节期间车辆安排公告', '春节假期期间（2月14日-2月20日），公司车辆统一停放在公司停车场，如有特殊用车需求请提前联系车辆管理部。', 2, 1, '系统管理员', '2026-02-01 10:00:00'),
('新增车辆投入使用通知', '公司新购入3辆商务车，已完成上牌及保险办理，即日起投入日常使用，请各部门按需申请。', 1, 1, '张建国', '2026-02-20 14:00:00'),
('车辆年检提醒', '以下车辆即将到达年检期限，请相关人员及时安排年检：京A12345、京B67890。逾期未检将影响正常使用。', 1, 1, '张建国', '2026-03-01 08:30:00');

-- ========================================
-- 车辆测试数据(12辆)
-- ========================================
INSERT INTO vehicle (id, plate_number, brand, model, vehicle_type, color, seats, engine_number, frame_number, purchase_date, purchase_price, dept, status) VALUES
(1, '京A12345', '丰田', '凯美瑞', '轿车', '白色', 5, 'ENG20230001', 'FRM20230001', '2023-03-15', 189800.00, '行政部', '空闲'),
(2, '京A23456', '大众', '帕萨特', '轿车', '黑色', 5, 'ENG20230002', 'FRM20230002', '2023-05-20', 199800.00, '销售部', '空闲'),
(3, '京B67890', '别克', 'GL8', '商务车', '黑色', 7, 'ENG20230003', 'FRM20230003', '2023-06-10', 289000.00, '行政部', '出车中'),
(4, '京C11111', '丰田', '汉兰达', 'SUV', '白色', 7, 'ENG20230004', 'FRM20230004', '2023-08-01', 268800.00, '市场部', '空闲'),
(5, '京C22222', '本田', 'CR-V', 'SUV', '银色', 5, 'ENG20230005', 'FRM20230005', '2023-09-15', 218000.00, '技术部', '维修中'),
(6, '京D33333', '福特', '全顺', '货车', '白色', 3, 'ENG20230006', 'FRM20230006', '2022-12-20', 168000.00, '物流部', '空闲'),
(7, '京D44444', '奔驰', 'E300L', '轿车', '黑色', 5, 'ENG20240001', 'FRM20240001', '2024-01-10', 438000.00, '总经办', '空闲'),
(8, '京E55555', '宝马', 'X5', 'SUV', '深蓝色', 5, 'ENG20240002', 'FRM20240002', '2024-03-20', 608000.00, '总经办', '空闲'),
(9, '京E66666', '别克', 'GL8 ES', '商务车', '黑色', 7, 'ENG20240003', 'FRM20240003', '2024-05-15', 329000.00, '行政部', '空闲'),
(10, '京F77777', '大众', '迈腾', '轿车', '灰色', 5, 'ENG20240004', 'FRM20240004', '2024-06-28', 219800.00, '财务部', '空闲'),
(11, '京F88888', '五菱', '荣光', '货车', '银色', 2, 'ENG20200001', 'FRM20200001', '2020-04-10', 58000.00, '物流部', '已报废'),
(12, '京G99999', '丰田', '亚洲龙', '轿车', '珍珠白', 5, 'ENG20250001', 'FRM20250001', '2025-01-08', 209800.00, '人力资源部', '空闲');

-- ========================================
-- 驾驶员测试数据(8名)
-- ========================================
INSERT INTO driver (id, name, sex, phone, id_card, license_number, license_type, license_expire_date, entry_date, status) VALUES
(1, '刘大伟', 1, '13900000001', '110101199001011234', 'DL110101199001011234', 'A2', '2028-06-15', '2020-03-01', '在岗'),
(2, '陈志强', 1, '13900000002', '110101199205052345', 'DL110101199205052345', 'B2', '2027-09-20', '2021-06-15', '在岗'),
(3, '王建军', 1, '13900000003', '110101198812123456', 'DL110101198812123456', 'A1', '2028-03-10', '2019-01-10', '在岗'),
(4, '李小红', 2, '13900000004', '110101199503034567', 'DL110101199503034567', 'C1', '2027-12-25', '2022-08-20', '在岗'),
(5, '张伟', 1, '13900000005', '110101199108085678', 'DL110101199108085678', 'B1', '2028-01-18', '2020-11-05', '在岗'),
(6, '赵明', 1, '13900000006', '110101198706066789', 'DL110101198706066789', 'A2', '2027-07-30', '2018-04-12', '休假'),
(7, '孙丽', 2, '13900000007', '110101199404047890', 'DL110101199404047890', 'C1', '2029-02-14', '2023-03-08', '在岗'),
(8, '周强', 1, '13900000008', '110101199002028901', 'DL110101199002028901', 'B2', '2026-11-20', '2019-09-01', '离职');

-- ========================================
-- 用车申请测试数据(15条)
-- ========================================
INSERT INTO vehicle_apply (id, apply_user_id, apply_user_name, reason, departure, destination, start_time, expected_end_time, passenger_count, status, vehicle_id, driver_id, approve_user_id, approve_user_name, approve_time, actual_end_time, mileage, apply_time) VALUES
-- 2025-04
(1,  3, '张三', '参加季度合作洽谈', '公司总部', '朝阳区国贸中心', '2025-04-08 09:00:00', '2025-04-08 17:00:00', 3, '已完成', 1, 1, 2, '张建国', '2025-04-07 15:00:00', '2025-04-08 16:30:00', 45.5, '2025-04-07 14:00:00'),
(2,  4, '李四', '客户回访', '公司总部', '丰台区总部基地', '2025-04-15 08:30:00', '2025-04-15 16:00:00', 2, '已完成', 2, 2, 2, '张建国', '2025-04-14 10:00:00', '2025-04-15 15:30:00', 38.0, '2025-04-14 09:00:00'),
(3,  5, '王五', '税务申报', '公司总部', '海淀区税务局', '2025-04-22 09:00:00', '2025-04-22 14:00:00', 1, '已完成', 4, 4, 2, '张建国', '2025-04-21 16:00:00', '2025-04-22 13:30:00', 22.0, '2025-04-21 15:00:00'),
-- 2025-05
(4,  6, '赵六', '办公用品集中采购', '公司总部', '大兴区宜家', '2025-05-06 09:00:00', '2025-05-06 15:00:00', 2, '已完成', 3, 3, 2, '张建国', '2025-05-05 17:00:00', '2025-05-06 14:30:00', 55.0, '2025-05-05 16:00:00'),
(5,  3, '张三', '参加行业峰会', '公司总部', '国家会议中心', '2025-05-14 08:00:00', '2025-05-14 18:00:00', 4, '已完成', 7, 1, 2, '张建国', '2025-05-13 10:00:00', '2025-05-14 17:45:00', 62.3, '2025-05-13 09:00:00'),
-- 2025-06
(6,  4, '李四', '参加产品发布会', '公司总部', '望京SOHO', '2025-06-03 13:00:00', '2025-06-03 18:00:00', 3, '已完成', 9, 5, 2, '张建国', '2025-06-02 14:00:00', '2025-06-03 17:30:00', 38.5, '2025-06-02 13:00:00'),
(7,  7, '孙七', '部门团建活动', '公司总部', '怀柔区雁栖湖', '2025-06-15 07:00:00', '2025-06-15 20:00:00', 7, '已完成', 3, 3, 2, '张建国', '2025-06-14 09:00:00', '2025-06-15 19:30:00', 156.0, '2025-06-14 08:00:00'),
(8,  5, '王五', '银行对公业务', '公司总部', '西城区金融街', '2025-06-20 09:00:00', '2025-06-20 12:00:00', 1, '已完成', 4, 4, 2, '张建国', '2025-06-19 16:00:00', '2025-06-20 11:30:00', 18.0, '2025-06-19 15:00:00'),
(9,  8, '周八', '技术培训', '公司总部', '海淀区清华科技园', '2025-06-25 08:30:00', '2025-06-25 17:00:00', 3, '已完成', 10, 7, 2, '张建国', '2025-06-24 15:00:00', '2025-06-25 16:30:00', 32.0, '2025-06-24 14:00:00'),
-- 2025-07
(10, 3, '张三', '拜访重点客户', '公司总部', '朝阳区CBD', '2025-07-02 09:00:00', '2025-07-02 17:00:00', 2, '已完成', 1, 1, 2, '张建国', '2025-07-01 15:00:00', '2025-07-02 16:00:00', 30.0, '2025-07-01 14:00:00'),
(11, 6, '赵六', '接待外地客户', '首都机场T3', '公司总部', '2025-07-10 10:00:00', '2025-07-10 12:00:00', 5, '已完成', 3, 1, 2, '张建国', '2025-07-09 17:00:00', '2025-07-10 11:30:00', 42.0, '2025-07-09 16:00:00'),
(12, 4, '李四', '投标文件递送', '公司总部', '东城区政务中心', '2025-07-18 08:00:00', '2025-07-18 12:00:00', 2, '已完成', 2, 2, 2, '张建国', '2025-07-17 16:00:00', '2025-07-18 11:00:00', 25.0, '2025-07-17 15:00:00'),
(13, 7, '孙七', '仓库盘点', '公司总部', '通州区物流园', '2025-07-25 09:00:00', '2025-07-25 16:00:00', 4, '已完成', 9, 5, 2, '张建国', '2025-07-24 10:00:00', '2025-07-25 15:30:00', 48.0, '2025-07-24 09:00:00'),
-- 2025-08
(14, 5, '王五', '审计对接', '公司总部', '海淀区审计局', '2025-08-05 09:30:00', '2025-08-05 15:00:00', 2, '已完成', 4, 4, 2, '张建国', '2025-08-04 16:00:00', '2025-08-05 14:30:00', 35.0, '2025-08-04 15:00:00'),
(15, 3, '张三', '客户现场技术支持', '公司总部', '丰台区科技园', '2025-08-12 08:30:00', '2025-08-12 17:30:00', 2, '已完成', 7, 3, 2, '张建国', '2025-08-11 11:00:00', '2025-08-12 17:00:00', 58.0, '2025-08-11 10:00:00'),
(16, 8, '周八', '设备验收', '公司总部', '亦庄经济开发区', '2025-08-20 09:00:00', '2025-08-20 16:00:00', 3, '已完成', 10, 7, 2, '张建国', '2025-08-19 15:00:00', '2025-08-20 15:30:00', 40.0, '2025-08-19 14:00:00'),
-- 2025-09
(17, 4, '李四', '参加行业展览', '公司总部', '新国展中心', '2025-09-03 08:00:00', '2025-09-03 18:00:00', 4, '已完成', 2, 2, 2, '张建国', '2025-09-02 10:00:00', '2025-09-03 17:30:00', 55.0, '2025-09-02 09:00:00'),
(18, 6, '赵六', '行政事务办理', '公司总部', '西城区行政服务中心', '2025-09-10 09:00:00', '2025-09-10 14:00:00', 2, '已完成', 3, 1, 2, '张建国', '2025-09-09 17:00:00', '2025-09-10 13:30:00', 20.0, '2025-09-09 16:00:00'),
(19, 7, '孙七', '秋季团建', '公司总部', '密云区古北水镇', '2025-09-20 07:00:00', '2025-09-20 20:00:00', 8, '已完成', 3, 3, 2, '张建国', '2025-09-19 09:00:00', '2025-09-20 19:00:00', 180.0, '2025-09-19 08:00:00'),
(20, 3, '张三', '季度汇报', '公司总部', '亦庄经济开发区', '2025-09-25 08:00:00', '2025-09-25 12:00:00', 3, '已完成', 1, 1, 2, '张建国', '2025-09-24 16:00:00', '2025-09-25 11:30:00', 36.0, '2025-09-24 15:00:00'),
-- 2025-10
(21, 5, '王五', '税务稽查配合', '公司总部', '海淀区税务局', '2025-10-08 09:00:00', '2025-10-08 15:00:00', 2, '已完成', 4, 4, 2, '张建国', '2025-10-07 16:00:00', '2025-10-08 14:30:00', 22.0, '2025-10-07 15:00:00'),
(22, 4, '李四', '合同签约', '公司总部', '朝阳区国贸中心', '2025-10-15 10:00:00', '2025-10-15 15:00:00', 3, '已完成', 7, 3, 2, '张建国', '2025-10-14 10:00:00', '2025-10-15 14:30:00', 28.0, '2025-10-14 09:00:00'),
(23, 8, '周八', '物料采购', '公司总部', '中关村电子城', '2025-10-22 09:00:00', '2025-10-22 16:00:00', 2, '已完成', 10, 7, 2, '张建国', '2025-10-21 15:00:00', '2025-10-22 15:30:00', 28.0, '2025-10-21 14:00:00'),
-- 2025-11
(24, 3, '张三', '客户年度拜访', '公司总部', '丰台区总部基地', '2025-11-03 09:00:00', '2025-11-03 17:00:00', 2, '已完成', 1, 1, 2, '张建国', '2025-11-02 15:00:00', '2025-11-03 16:30:00', 42.0, '2025-11-02 14:00:00'),
(25, 6, '赵六', '接待集团领导', '首都机场T2', '公司总部', '2025-11-10 09:00:00', '2025-11-10 11:00:00', 4, '已完成', 3, 1, 2, '张建国', '2025-11-09 17:00:00', '2025-11-10 10:30:00', 45.0, '2025-11-09 16:00:00'),
(26, 7, '孙七', '员工体检组织', '公司总部', '朝阳区协和医院', '2025-11-18 07:30:00', '2025-11-18 12:00:00', 6, '已完成', 9, 5, 2, '张建国', '2025-11-17 09:00:00', '2025-11-18 11:30:00', 30.0, '2025-11-17 08:00:00'),
(27, 4, '李四', '年终项目验收', '公司总部', '通州区万达广场', '2025-11-25 10:00:00', '2025-11-25 16:00:00', 3, '已完成', 2, 2, 2, '张建国', '2025-11-24 10:00:00', '2025-11-25 15:30:00', 50.0, '2025-11-24 09:00:00'),
-- 2025-12
(28, 5, '王五', '年度财务决算', '公司总部', '西城区金融街', '2025-12-02 09:00:00', '2025-12-02 16:00:00', 2, '已完成', 4, 4, 2, '张建国', '2025-12-01 16:00:00', '2025-12-02 15:30:00', 18.0, '2025-12-01 15:00:00'),
(29, 3, '张三', '年度总结会议', '公司总部', '亦庄经济开发区', '2025-12-10 08:00:00', '2025-12-10 17:00:00', 4, '已完成', 1, 1, 2, '张建国', '2025-12-09 15:00:00', '2025-12-10 16:30:00', 36.0, '2025-12-09 14:00:00'),
(30, 8, '周八', '年末设备盘点', '公司总部', '大兴区仓库', '2025-12-18 09:00:00', '2025-12-18 16:00:00', 3, '已完成', 10, 7, 2, '张建国', '2025-12-17 15:00:00', '2025-12-18 15:00:00', 52.0, '2025-12-17 14:00:00'),
(31, 6, '赵六', '年终物资采购', '公司总部', '海淀区五道口', '2025-12-22 09:00:00', '2025-12-22 14:00:00', 2, '已完成', 3, 3, 2, '张建国', '2025-12-21 17:00:00', '2025-12-22 13:30:00', 26.0, '2025-12-21 16:00:00'),
(32, 7, '孙七', '年会场地踩点', '公司总部', '顺义区温都水城', '2025-12-28 10:00:00', '2025-12-28 16:00:00', 5, '已完成', 9, 5, 2, '张建国', '2025-12-27 09:00:00', '2025-12-28 15:30:00', 70.0, '2025-12-27 08:00:00'),
-- 2026-01
(33, 3, '张三', '新年客户拜访', '公司总部', '朝阳区国贸中心', '2026-01-06 09:00:00', '2026-01-06 17:00:00', 3, '已完成', 1, 1, 2, '张建国', '2026-01-05 15:00:00', '2026-01-06 16:30:00', 45.5, '2026-01-05 14:00:00'),
(34, 4, '李四', '参加行业年会', '公司总部', '国家会议中心', '2026-01-15 08:00:00', '2026-01-15 18:00:00', 4, '已完成', 2, 2, 2, '张建国', '2026-01-14 10:00:00', '2026-01-15 17:45:00', 62.3, '2026-01-14 09:00:00'),
(35, 5, '王五', '财务审计外出', '公司总部', '海淀区审计局', '2026-01-20 09:30:00', '2026-01-20 15:00:00', 2, '已完成', 4, 4, 2, '张建国', '2026-01-19 16:00:00', '2026-01-20 14:30:00', 35.0, '2026-01-19 15:00:00'),
-- 2026-02
(36, 3, '张三', '客户现场技术支持', '公司总部', '丰台区科技园', '2026-02-05 08:30:00', '2026-02-05 17:30:00', 2, '已完成', 7, 3, 2, '张建国', '2026-02-04 11:00:00', '2026-02-05 17:00:00', 58.0, '2026-02-04 10:00:00'),
(37, 6, '赵六', '接待来访领导', '首都机场T3', '公司总部', '2026-02-10 10:00:00', '2026-02-10 12:00:00', 5, '已完成', 3, 1, 2, '张建国', '2026-02-09 17:00:00', '2026-02-10 11:30:00', 42.0, '2026-02-09 16:00:00'),
(38, 4, '李四', '参加产品发布会', '公司总部', '望京SOHO', '2026-02-20 13:00:00', '2026-02-20 18:00:00', 3, '已完成', 9, 5, 2, '张建国', '2026-02-19 14:00:00', '2026-02-20 17:30:00', 38.5, '2026-02-19 13:00:00'),
(39, 7, '孙七', '春季团建活动', '公司总部', '怀柔区雁栖湖', '2026-02-25 07:00:00', '2026-02-25 20:00:00', 7, '已完成', 3, 3, 2, '张建国', '2026-02-24 09:00:00', '2026-02-25 19:30:00', 156.0, '2026-02-24 08:00:00'),
(40, 3, '张三', '参加投标会议', '公司总部', '东城区政务中心', '2026-02-15 08:00:00', '2026-02-15 12:00:00', 4, '已驳回', NULL, NULL, 2, '张建国', '2026-02-14 17:00:00', NULL, NULL, '2026-02-14 16:00:00'),
-- 2026-03
(41, 8, '周八', '设备采购外出', '公司总部', '中关村电子城', '2026-03-01 09:00:00', '2026-03-01 16:00:00', 2, '已完成', 10, 7, 2, '张建国', '2026-02-28 15:00:00', '2026-03-01 15:30:00', 28.0, '2026-02-28 14:00:00'),
(42, 3, '张三', '季度业务汇报', '公司总部', '亦庄经济开发区', '2026-03-05 08:00:00', '2026-03-05 12:00:00', 3, '已通过', 1, 1, 2, '张建国', '2026-03-04 16:00:00', NULL, NULL, '2026-03-04 15:00:00'),
(43, 5, '王五', '银行对账', '公司总部', '西城区金融街', '2026-03-07 09:00:00', '2026-03-07 14:00:00', 1, '待审批', NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-03-06 17:00:00'),
(44, 4, '李四', '客户拜访', '公司总部', '通州区万达广场', '2026-03-08 10:00:00', '2026-03-08 16:00:00', 2, '待审批', NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-03-07 08:00:00'),
(45, 6, '赵六', '行政物资采购', '公司总部', '大兴区宜家', '2026-03-10 09:00:00', '2026-03-10 15:00:00', 2, '待审批', NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-03-07 09:30:00'),
(46, 7, '孙七', '员工体检', '公司总部', '朝阳区协和医院', '2026-03-15 07:30:00', '2026-03-15 12:00:00', 6, '已取消', NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-03-06 10:00:00'),
(47, 8, '周八', '技术交流', '公司总部', '海淀区清华科技园', '2026-03-12 09:00:00', '2026-03-12 17:00:00', 3, '待审批', NULL, NULL, NULL, NULL, NULL, NULL, NULL, '2026-03-07 10:00:00');

-- ========================================
-- 维修保养测试数据(10条)
-- ========================================
INSERT INTO vehicle_repair (id, vehicle_id, plate_number, repair_type, description, repair_date, repair_shop, estimated_cost, actual_cost, estimated_finish_date, actual_finish_date, status) VALUES
(1, 1, '京A12345', '日常保养', '更换机油、机滤、空滤，检查刹车片', '2025-09-15', '丰田4S店（朝阳店）', 800.00, 750.00, '2025-09-15', '2025-09-15', '已完成'),
(2, 2, '京A23456', '故障维修', '空调压缩机故障更换', '2025-10-08', '大众4S店（海淀店）', 3500.00, 3200.00, '2025-10-10', '2025-10-09', '已完成'),
(3, 3, '京B67890', '日常保养', '5万公里大保养，更换变速箱油、火花塞', '2025-11-20', '别克4S店（丰台店）', 2800.00, 2650.00, '2025-11-21', '2025-11-21', '已完成'),
(4, 5, '京C22222', '事故维修', '追尾事故，更换前保险杠、修复引擎盖', '2026-02-25', '本田4S店（大兴店）', 8500.00, NULL, '2026-03-10', NULL, '维修中'),
(5, 6, '京D33333', '日常保养', '更换机油、检查轮胎、更换雨刮器', '2025-12-05', '福特4S店（通州店）', 600.00, 580.00, '2025-12-05', '2025-12-05', '已完成'),
(6, 7, '京D44444', '日常保养', 'A保养，更换机油机滤', '2026-01-18', '奔驰4S店（朝阳店）', 1500.00, 1500.00, '2026-01-18', '2026-01-18', '已完成'),
(7, 4, '京C11111', '故障维修', '电瓶亏电更换新电瓶', '2026-02-10', '丰田4S店（朝阳店）', 800.00, 750.00, '2026-02-10', '2026-02-10', '已完成'),
(8, 1, '京A12345', '日常保养', '更换刹车片、制动液', '2026-03-01', '丰田4S店（朝阳店）', 1200.00, 1150.00, '2026-03-01', '2026-03-01', '已完成'),
(9, 9, '京E66666', '日常保养', '3万公里保养，更换机油三滤', '2026-02-18', '别克4S店（丰台店）', 1000.00, 950.00, '2026-02-18', '2026-02-18', '已完成'),
(10, 8, '京E55555', '故障维修', '发动机异响检修', '2026-03-03', '宝马4S店（海淀店）', 5000.00, 4800.00, '2026-03-05', '2026-03-05', '已完成');

-- ========================================
-- 违章记录测试数据(10条)
-- ========================================
INSERT INTO vehicle_violation (id, vehicle_id, plate_number, driver_id, driver_name, violation_time, violation_place, violation_type, fine_amount, deduct_points, description, status, handle_time, handle_user) VALUES
(1, 1, '京A12345', 1, '刘大伟', '2025-08-15 14:30:00', '朝阳区建国路', '超速', 200.00, 3, '超速20%以内', '已处理', '2025-08-20 10:00:00', '张建国'),
(2, 2, '京A23456', 2, '陈志强', '2025-09-20 08:15:00', '海淀区中关村大街', '闯红灯', 200.00, 6, '闯红灯', '已处理', '2025-10-05 14:00:00', '张建国'),
(3, 3, '京B67890', 3, '王建军', '2025-10-12 11:00:00', '西城区金融街', '违停', 200.00, 0, '路边违章停车', '已处理', '2025-10-15 09:00:00', '张建国'),
(4, 4, '京C11111', 4, '李小红', '2025-11-08 16:45:00', '丰台区南三环', '超速', 200.00, 3, '超速20%以内', '已处理', '2025-11-15 11:00:00', '张建国'),
(5, 7, '京D44444', 3, '王建军', '2026-01-05 09:30:00', '东城区长安街', '违停', 200.00, 0, '禁停区域停车', '已处理', '2026-01-10 14:00:00', '张建国'),
(6, 1, '京A12345', 1, '刘大伟', '2026-02-12 15:20:00', '朝阳区三里屯', '违停', 100.00, 0, '人行道违停', '已处理', '2026-02-18 10:00:00', '张建国'),
(7, 9, '京E66666', 5, '张伟', '2026-02-20 10:10:00', '大兴区黄村镇', '超速', 400.00, 6, '超速20%-50%', '未处理', NULL, NULL),
(8, 2, '京A23456', 2, '陈志强', '2026-03-01 07:50:00', '海淀区西二旗', '闯红灯', 200.00, 6, '路口闯红灯', '未处理', NULL, NULL),
(9, 10, '京F77777', 7, '孙丽', '2026-03-03 13:40:00', '通州区梨园', '超速', 200.00, 3, '超速20%以内', '未处理', NULL, NULL),
(10, 4, '京C11111', 4, '李小红', '2026-03-05 17:00:00', '丰台区方庄', '其他', 100.00, 0, '未系安全带', '未处理', NULL, NULL);

-- ========================================
-- 保险记录测试数据(15条)
-- ========================================
INSERT INTO vehicle_insurance (id, vehicle_id, plate_number, insurance_type, insurance_company, policy_number, premium, start_date, end_date, status) VALUES
(1, 1, '京A12345', '交强险', '中国人保', 'PICC2025001', 950.00, '2025-03-15', '2026-03-14', '有效'),
(2, 1, '京A12345', '商业险', '中国人保', 'PICC2025002', 3500.00, '2025-03-15', '2026-03-14', '有效'),
(3, 2, '京A23456', '交强险', '中国平安', 'PING2025001', 950.00, '2025-05-20', '2026-05-19', '有效'),
(4, 2, '京A23456', '商业险', '中国平安', 'PING2025002', 3800.00, '2025-05-20', '2026-05-19', '有效'),
(5, 3, '京B67890', '交强险', '太平洋保险', 'CPIC2025001', 1100.00, '2025-06-10', '2026-06-09', '有效'),
(6, 3, '京B67890', '商业险', '太平洋保险', 'CPIC2025002', 5200.00, '2025-06-10', '2026-06-09', '有效'),
(7, 4, '京C11111', '交强险', '中国人寿', 'CLIC2025001', 950.00, '2025-08-01', '2026-07-31', '有效'),
(8, 4, '京C11111', '第三者责任险', '中国人寿', 'CLIC2025002', 1200.00, '2025-08-01', '2026-07-31', '有效'),
(9, 5, '京C22222', '交强险', '中国人保', 'PICC2025003', 950.00, '2025-09-15', '2026-09-14', '有效'),
(10, 6, '京D33333', '交强险', '中国平安', 'PING2025003', 1100.00, '2025-01-01', '2025-12-31', '已过期'),
(11, 7, '京D44444', '交强险', '太平洋保险', 'CPIC2026001', 950.00, '2026-01-10', '2027-01-09', '有效'),
(12, 7, '京D44444', '商业险', '太平洋保险', 'CPIC2026002', 8500.00, '2026-01-10', '2027-01-09', '有效'),
(13, 8, '京E55555', '交强险', '中国人保', 'PICC2026001', 950.00, '2026-03-20', '2027-03-19', '有效'),
(14, 8, '京E55555', '商业险', '中国人保', 'PICC2026002', 12000.00, '2026-03-20', '2027-03-19', '有效'),
(15, 12, '京G99999', '交强险', '中国平安', 'PING2026001', 950.00, '2025-01-08', '2026-01-07', '已过期');

-- ========================================
-- 年检记录测试数据(10条)
-- ========================================
INSERT INTO vehicle_inspection (id, vehicle_id, plate_number, inspection_date, result, next_inspection_date, cost, station, remark) VALUES
(1, 1, '京A12345', '2025-03-10', '合格', '2026-03-10', 300.00, '北京朝阳机动车检测场', '检测合格，各项指标正常'),
(2, 2, '京A23456', '2025-05-15', '合格', '2026-05-15', 300.00, '北京海淀机动车检测场', '检测合格'),
(3, 3, '京B67890', '2025-06-05', '合格', '2026-06-05', 300.00, '北京丰台机动车检测场', '检测合格'),
(4, 4, '京C11111', '2025-07-25', '合格', '2026-07-25', 300.00, '北京朝阳机动车检测场', '检测合格'),
(5, 5, '京C22222', '2025-09-10', '合格', '2026-09-10', 300.00, '北京大兴机动车检测场', '检测合格'),
(6, 6, '京D33333', '2025-01-05', '合格', '2026-01-05', 300.00, '北京通州机动车检测场', '检测合格'),
(7, 7, '京D44444', '2026-01-05', '合格', '2027-01-05', 300.00, '北京朝阳机动车检测场', '新车首次年检'),
(8, 8, '京E55555', '2026-03-15', '合格', '2027-03-15', 300.00, '北京海淀机动车检测场', '检测合格'),
(9, 11, '京F88888', '2024-04-01', '不合格', '2024-05-01', 300.00, '北京通州机动车检测场', '尾气排放超标，后续申请报废'),
(10, 12, '京G99999', '2025-12-20', '合格', '2026-12-20', 300.00, '北京朝阳机动车检测场', '新车首次年检，合格');

-- ========================================
-- 操作日志测试数据
-- ========================================
INSERT INTO sys_log (operator, operation_time, module, operation_type, content, ip) VALUES
('admin', '2026-03-01 08:30:00', '系统登录', '登录', '管理员登录系统', '192.168.1.100'),
('vehicleadmin', '2026-03-01 09:00:00', '系统登录', '登录', '车辆管理员登录系统', '192.168.1.101'),
('admin', '2026-03-01 09:15:00', '用户管理', '新增', '新增用户：周八', '192.168.1.100'),
('vehicleadmin', '2026-03-01 10:00:00', '车辆管理', '编辑', '修改车辆信息：京A12345', '192.168.1.101'),
('vehicleadmin', '2026-03-02 09:30:00', '维修管理', '新增', '新增维修记录：京C22222 事故维修', '192.168.1.101'),
('zhangsan', '2026-03-04 15:00:00', '用车申请', '新增', '提交用车申请：季度业务汇报', '192.168.1.102'),
('vehicleadmin', '2026-03-04 16:00:00', '用车审批', '审批', '审批通过用车申请，分配车辆京A12345', '192.168.1.101'),
('wangwu', '2026-03-06 17:00:00', '用车申请', '新增', '提交用车申请：银行对账', '192.168.1.103'),
('admin', '2026-03-07 08:00:00', '系统登录', '登录', '管理员登录系统', '192.168.1.100'),
('lisi', '2026-03-07 08:00:00', '用车申请', '新增', '提交用车申请：客户拜访', '192.168.1.104');
