-- 将 registration_record.period 从短码 AM/PM 扩展为具体时间档字符串（已有库执行一次即可）
-- 执行前请备份。可与 upgrade_login_fields.sql 独立执行。

USE hospital_registration_HHB;

ALTER TABLE registration_record
    MODIFY COLUMN period VARCHAR(50) NOT NULL COMMENT '就诊时段，如 08:00-12:00、14:00-17:30';

UPDATE registration_record SET period = '08:00-12:00' WHERE period = 'AM';
UPDATE registration_record SET period = '14:00-17:30' WHERE period = 'PM';
