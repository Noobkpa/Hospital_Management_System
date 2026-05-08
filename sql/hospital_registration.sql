-- 门诊挂号系统：建库建表 + 初始数据（含登录字段 username / password_hash）
-- 在 MySQL 客户端中整段执行即可。重复执行：依赖 INSERT IGNORE 与条件建索引，一般不会报错。
-- 若数据库已由旧版脚本建过且表结构不含登录字段，请先执行 upgrade_login_fields.sql，或删库后重新执行本脚本。
-- 种子账号默认明文密码均为：password（BCrypt 哈希见下方 @pwd）

CREATE DATABASE IF NOT EXISTS hospital_registration_HHB
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

USE hospital_registration_HHB;

-- ---------- department ----------
CREATE TABLE IF NOT EXISTS department (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '科室ID',
    dept_name VARCHAR(50) NOT NULL COMMENT '科室名称',
    location VARCHAR(100) DEFAULT NULL COMMENT '科室位置',
    phone VARCHAR(20) DEFAULT NULL COMMENT '科室电话',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_department_dept_name (dept_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门诊科室表';

-- ---------- doctor（含登录字段）----------
CREATE TABLE IF NOT EXISTS doctor (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '医生ID',
    doctor_name VARCHAR(50) NOT NULL COMMENT '医生姓名',
    username VARCHAR(50) DEFAULT NULL COMMENT '登录用户名',
    password_hash VARCHAR(255) DEFAULT NULL COMMENT '密码哈希（BCrypt 等）',
    gender VARCHAR(10) NOT NULL COMMENT '性别',
    title VARCHAR(50) DEFAULT NULL COMMENT '职称',
    dept_id INT NOT NULL COMMENT '所属科室ID',
    specialty VARCHAR(200) DEFAULT NULL COMMENT '擅长方向',
    reg_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '挂号费',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT fk_doctor_department
        FOREIGN KEY (dept_id) REFERENCES department (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    UNIQUE KEY uk_doctor_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医生表';

-- ---------- patient（含登录字段）----------
CREATE TABLE IF NOT EXISTS patient (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '病人ID',
    patient_name VARCHAR(50) NOT NULL COMMENT '病人姓名',
    username VARCHAR(50) DEFAULT NULL COMMENT '登录用户名',
    password_hash VARCHAR(255) DEFAULT NULL COMMENT '密码哈希（BCrypt 等）',
    gender VARCHAR(10) NOT NULL COMMENT '性别',
    id_card VARCHAR(18) NOT NULL COMMENT '身份证号',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    birthday DATE DEFAULT NULL COMMENT '出生日期',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_patient_id_card (id_card),
    UNIQUE KEY uk_patient_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='病人表';

-- ---------- registration_record ----------
CREATE TABLE IF NOT EXISTS registration_record (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '挂号记录ID',
    registration_no VARCHAR(32) NOT NULL COMMENT '挂号单号',
    patient_id INT NOT NULL COMMENT '病人ID',
    doctor_id INT NOT NULL COMMENT '医生ID',
    dept_id INT NOT NULL COMMENT '挂号科室ID',
    visit_date DATE NOT NULL COMMENT '就诊日期',
    period VARCHAR(50) NOT NULL COMMENT '就诊时段，如 08:00-12:00、14:00-17:30',
    source_fee DECIMAL(10,2) NOT NULL COMMENT '实收挂号费',
    status VARCHAR(20) NOT NULL DEFAULT 'REGISTERED' COMMENT '状态',
    remark VARCHAR(200) DEFAULT NULL COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '挂号时间',
    CONSTRAINT fk_reg_patient
        FOREIGN KEY (patient_id) REFERENCES patient (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_reg_doctor
        FOREIGN KEY (doctor_id) REFERENCES doctor (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_reg_department
        FOREIGN KEY (dept_id) REFERENCES department (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    UNIQUE KEY uk_registration_no (registration_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='挂号记录表';

-- 普通索引（不存在则创建，避免重复执行报错）
SET @db := DATABASE();

SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.statistics
     WHERE table_schema = @db AND table_name = 'doctor' AND index_name = 'idx_doctor_dept_id') = 0,
    'CREATE INDEX idx_doctor_dept_id ON doctor (dept_id)',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.statistics
     WHERE table_schema = @db AND table_name = 'registration_record' AND index_name = 'idx_reg_doctor_id') = 0,
    'CREATE INDEX idx_reg_doctor_id ON registration_record (doctor_id)',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.statistics
     WHERE table_schema = @db AND table_name = 'registration_record' AND index_name = 'idx_reg_dept_id') = 0,
    'CREATE INDEX idx_reg_dept_id ON registration_record (dept_id)',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.statistics
     WHERE table_schema = @db AND table_name = 'registration_record' AND index_name = 'idx_reg_visit_date') = 0,
    'CREATE INDEX idx_reg_visit_date ON registration_record (visit_date)',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- BCrypt("password")，常见于 Spring / Laravel 演示数据（明文 password）
SET @pwd := '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi';

INSERT IGNORE INTO department (dept_name, location, phone) VALUES
('内科', '门诊楼2F', '010-8001001'),
('外科', '门诊楼3F', '010-8001002'),
('儿科', '门诊楼1F', '010-8001003');

INSERT IGNORE INTO doctor (doctor_name, username, password_hash, gender, title, dept_id, specialty, reg_fee) VALUES
('张明', 'doctor_zhangming', @pwd, '男', '主任医师', 1, '高血压、糖尿病', 30.00),
('李娜', 'doctor_lina', @pwd, '女', '副主任医师', 2, '胃肠外科', 25.00),
('王强', 'doctor_wangqiang', @pwd, '男', '主治医师', 3, '儿童呼吸系统疾病', 20.00);

INSERT IGNORE INTO patient (patient_name, username, password_hash, gender, id_card, phone, birthday) VALUES
('赵一', 'patient_zhaoyi', @pwd, '男', '110101199001015678', '13800001111', '1990-01-01'),
('钱二', 'patient_qianer', @pwd, '女', '110101199502028765', '13800002222', '1995-02-02'),
('孙三', 'patient_sunsan', @pwd, '男', '110101198803037654', '13800003333', '1988-03-03');
