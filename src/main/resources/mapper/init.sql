-- 单位额度管理系统数据库初始化脚本

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS quota_management
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE quota_management;

-- 用户表
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(加密)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT DEFAULT 1 COMMENT '状态(1:启用 0:禁用)',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by BIGINT COMMENT '创建人ID',
    updated_by BIGINT COMMENT '更新人ID',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记(0:未删除 1:已删除)',
    INDEX idx_username (username),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 单位表
DROP TABLE IF EXISTS organizations;
CREATE TABLE organizations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '单位ID',
    name VARCHAR(100) NOT NULL COMMENT '单位名称',
    org_key VARCHAR(11) UNIQUE NOT NULL COMMENT '单位唯一标识',
    description TEXT COMMENT '单位描述',
    balance INT DEFAULT 0 COMMENT '当前余额',
    total_quota INT DEFAULT 0 COMMENT '总额度',
    status TINYINT DEFAULT 1 COMMENT '状态(1:启用 0:禁用)',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by BIGINT COMMENT '创建人ID',
    updated_by BIGINT COMMENT '更新人ID',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标记(0:未删除 1:已删除)',
    version INT DEFAULT 1 COMMENT '版本号(乐观锁)',
    INDEX idx_org_key (org_key),
    INDEX idx_name (name),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='单位表';

-- 余额操作记录表
DROP TABLE IF EXISTS balance_operations;
CREATE TABLE balance_operations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '操作记录ID',
    org_id BIGINT NOT NULL COMMENT '单位ID',
    org_key VARCHAR(11) NOT NULL COMMENT '单位Key',
    operation_type ENUM('INCREASE', 'DECREASE') NOT NULL COMMENT '操作类型',
    amount INT NOT NULL COMMENT '操作金额',
    balance_before INT NOT NULL COMMENT '操作前余额',
    balance_after INT NOT NULL COMMENT '操作后余额',
    remark VARCHAR(500) COMMENT '备注',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    operator_name VARCHAR(50) NOT NULL COMMENT '操作人姓名',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_org_id (org_id),
    INDEX idx_org_key (org_key),
    INDEX idx_operator_id (operator_id),
    INDEX idx_operation_type (operation_type),
    INDEX idx_created_time (created_time),
    FOREIGN KEY (org_id) REFERENCES organizations(id),
    FOREIGN KEY (operator_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='余额操作记录表';

-- 系统操作日志表
DROP TABLE IF EXISTS operation_logs;
CREATE TABLE operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    module VARCHAR(50) NOT NULL COMMENT '模块名称',
    operation VARCHAR(50) NOT NULL COMMENT '操作名称',
    method VARCHAR(10) NOT NULL COMMENT '请求方法',
    request_url VARCHAR(500) NOT NULL COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_data TEXT COMMENT '响应数据',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    execution_time BIGINT COMMENT '执行时间(毫秒)',
    status TINYINT NOT NULL COMMENT '状态(1:成功 0:失败)',
    error_message TEXT COMMENT '错误信息',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_operator_id (operator_id),
    INDEX idx_module (module),
    INDEX idx_operation (operation),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time),
    FOREIGN KEY (operator_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统操作日志表';

-- API请求记录表
DROP TABLE IF EXISTS api_request_logs;
CREATE TABLE api_request_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    org_key VARCHAR(11) NOT NULL COMMENT '单位Key',
    api_path VARCHAR(200) NOT NULL COMMENT 'API路径',
    request_method VARCHAR(10) NOT NULL COMMENT '请求方法',
    request_data TEXT COMMENT '请求数据',
    response_data TEXT COMMENT '响应数据',
    signature VARCHAR(32) COMMENT '请求签名',
    nonce VARCHAR(50) COMMENT '防重放nonce',
    timestamp BIGINT COMMENT '时间戳',
    ip_address VARCHAR(50) COMMENT '客户端IP',
    execution_time BIGINT COMMENT '执行时间(毫秒)',
    status TINYINT NOT NULL COMMENT '状态(1:成功 0:失败)',
    error_message TEXT COMMENT '错误信息',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_org_key (org_key),
    INDEX idx_api_path (api_path),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='API请求记录表';

-- 防重放攻击nonce表
DROP TABLE IF EXISTS nonces;
CREATE TABLE nonces (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    nonce VARCHAR(50) UNIQUE NOT NULL COMMENT '唯一标识',
    expire_time DATETIME NOT NULL COMMENT '过期时间',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_nonce (nonce),
    INDEX idx_expire_time (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='防重放攻击nonce表';

-- 插入默认管理员用户
-- 密码: admin123 (BCrypt加密后的值)
INSERT INTO users (username, password, real_name, email, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', '系统管理员', 'admin@quota.com', 1);

-- 插入示例单位数据
INSERT INTO organizations (name, org_key, description, balance, total_quota, status, created_by) VALUES
('示例单位A', 'KEYABC123', '这是示例单位A的描述', 1000, 2000, 1, 1),
('示例单位B', 'KEYDEF456', '这是示例单位B的描述', 500, 1500, 1, 1);

-- 插入示例余额操作记录
INSERT INTO balance_operations (org_id, org_key, operation_type, amount, balance_before, balance_after, remark, operator_id, operator_name) VALUES
(1, 'KEYABC123', 'INCREASE', 1000, 0, 1000, '初始余额', 1, '系统管理员'),
(2, 'KEYDEF456', 'INCREASE', 500, 0, 500, '初始余额', 1, '系统管理员');