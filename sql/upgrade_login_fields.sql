-- 为已有库（旧版无登录字段）补充 doctor / patient 的登录列与唯一索引
-- 可重复执行：通过 information_schema 判断，已存在则跳过。
-- 执行前请备份。执行后请为已有行补 username/password_hash（见文末示例）。

USE hospital_registration_HHB;

SET @db := DATABASE();

-- ---------- doctor：username ----------
SET @sql := (
    SELECT IF(
        (SELECT COUNT(*) FROM information_schema.COLUMNS
         WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'doctor' AND COLUMN_NAME = 'username') = 0,
        'ALTER TABLE doctor ADD COLUMN username VARCHAR(50) NULL COMMENT ''登录用户名'' AFTER doctor_name',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ---------- doctor：password_hash ----------
SET @sql := (
    SELECT IF(
        (SELECT COUNT(*) FROM information_schema.COLUMNS
         WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'doctor' AND COLUMN_NAME = 'password_hash') = 0,
        'ALTER TABLE doctor ADD COLUMN password_hash VARCHAR(255) NULL COMMENT ''密码哈希'' AFTER username',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql := (
    SELECT IF(
        (SELECT COUNT(*) FROM information_schema.statistics
         WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'doctor' AND INDEX_NAME = 'uk_doctor_username') = 0,
        'ALTER TABLE doctor ADD UNIQUE INDEX uk_doctor_username (username)',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ---------- patient：username ----------
SET @sql := (
    SELECT IF(
        (SELECT COUNT(*) FROM information_schema.COLUMNS
         WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'patient' AND COLUMN_NAME = 'username') = 0,
        'ALTER TABLE patient ADD COLUMN username VARCHAR(50) NULL COMMENT ''登录用户名'' AFTER patient_name',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ---------- patient：password_hash ----------
SET @sql := (
    SELECT IF(
        (SELECT COUNT(*) FROM information_schema.COLUMNS
         WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'patient' AND COLUMN_NAME = 'password_hash') = 0,
        'ALTER TABLE patient ADD COLUMN password_hash VARCHAR(255) NULL COMMENT ''密码哈希'' AFTER username',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql := (
    SELECT IF(
        (SELECT COUNT(*) FROM information_schema.statistics
         WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'patient' AND INDEX_NAME = 'uk_patient_username') = 0,
        'ALTER TABLE patient ADD UNIQUE INDEX uk_patient_username (username)',
        'SELECT 1'
    )
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 已有数据：为 NULL 的 username 生成占位账号（请按需修改前缀），密码请自行替换为 BCrypt 哈希
-- UPDATE doctor SET username = CONCAT('doctor_', id) WHERE username IS NULL OR username = '';
-- UPDATE patient SET username = CONCAT('patient_', id) WHERE username IS NULL OR username = '';
-- SET @pwd := '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi';  -- 明文 password
-- UPDATE doctor SET password_hash = @pwd WHERE password_hash IS NULL OR password_hash = '';
-- UPDATE patient SET password_hash = @pwd WHERE password_hash IS NULL OR password_hash = '';
