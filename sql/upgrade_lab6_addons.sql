USE hospital_registration_HHB;

SET @db := DATABASE();

SET @sql := IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema = @db AND table_name = 'doctor' AND column_name = 'email') = 0,
    'ALTER TABLE doctor ADD COLUMN email VARCHAR(100) DEFAULT NULL COMMENT ''医生邮箱'' AFTER specialty',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE doctor SET email = 'huanghhb0727@gmail.com' WHERE username = 'doctor_zhangming';
UPDATE doctor SET email = 'huanghhb0727@gmail.com' WHERE username = 'doctor_lina';
UPDATE doctor SET email = 'huanghhb0727@gmail.com' WHERE username = 'doctor_wangqiang';

CREATE TABLE IF NOT EXISTS payment_order (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '支付订单ID',
    out_trade_no VARCHAR(64) NOT NULL COMMENT '商户订单号',
    patient_id INT NOT NULL COMMENT '病人ID',
    doctor_id INT NOT NULL COMMENT '医生ID',
    dept_id INT NOT NULL COMMENT '科室ID',
    visit_date DATE NOT NULL COMMENT '就诊日期',
    period VARCHAR(50) NOT NULL COMMENT '就诊时段',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    status VARCHAR(20) NOT NULL DEFAULT 'INIT' COMMENT '支付状态',
    trade_no VARCHAR(64) DEFAULT NULL COMMENT '支付宝交易号',
    registration_record_id INT DEFAULT NULL COMMENT '关联挂号记录ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_payment_order_out_trade_no (out_trade_no),
    KEY idx_payment_order_patient_id (patient_id),
    KEY idx_payment_order_status (status),
    CONSTRAINT fk_payment_patient FOREIGN KEY (patient_id) REFERENCES patient (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_payment_doctor FOREIGN KEY (doctor_id) REFERENCES doctor (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_payment_department FOREIGN KEY (dept_id) REFERENCES department (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_payment_registration FOREIGN KEY (registration_record_id) REFERENCES registration_record (id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付宝沙箱支付订单表';
