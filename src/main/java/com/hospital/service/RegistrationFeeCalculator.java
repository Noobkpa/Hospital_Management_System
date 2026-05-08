package com.hospital.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 挂号实收费用计算（业务规则集中在此类，便于实验说明与向老师讲解）。
 */
public final class RegistrationFeeCalculator {

    /** 上午门诊时间段（写入 registration_record.period） */
    public static final String SLOT_MORNING = "08:00-12:00";
    /** 下午门诊时间段（写入 registration_record.period） */
    public static final String SLOT_AFTERNOON = "14:00-17:30";

    /** 下午时段相对基础费的折扣系数（演示：下午 8 折） */
    private static final BigDecimal PM_DISCOUNT = new BigDecimal("0.80");

    private RegistrationFeeCalculator() {
    }

    /**
     * 将前端或旧版 {@code AM}/{@code PM} 规范为库中存储的时间段字符串。
     *
     * @return 合法则返回 {@link #SLOT_MORNING} 或 {@link #SLOT_AFTERNOON}，否则 {@code null}
     */
    public static String normalizePeriod(String raw) {
        if (raw == null) {
            return null;
        }
        String p = raw.trim();
        if (p.isEmpty()) {
            return null;
        }
        if (SLOT_MORNING.equals(p)) {
            return SLOT_MORNING;
        }
        if (SLOT_AFTERNOON.equals(p)) {
            return SLOT_AFTERNOON;
        }
        if ("AM".equalsIgnoreCase(p)) {
            return SLOT_MORNING;
        }
        if ("PM".equalsIgnoreCase(p)) {
            return SLOT_AFTERNOON;
        }
        return null;
    }

    /**
     * 是否为「下午档」：下午时间段、旧版 PM，或以 14: 开头的时段串（兼容历史数据）。
     */
    public static boolean isAfternoonSlot(String period) {
        if (period == null) {
            return false;
        }
        String p = period.trim();
        if (SLOT_AFTERNOON.equals(p) || "PM".equalsIgnoreCase(p)) {
            return true;
        }
        return p.startsWith("14:");
    }

    /**
     * <p><b>【费用计算规则】</b></p>
     * <ul>
     *   <li><b>上午档</b>（如 {@link #SLOT_MORNING} 或 AM）：实收 = 医生基础 {@code reg_fee}。</li>
     *   <li><b>下午档</b>（如 {@link #SLOT_AFTERNOON} 或 PM）：实收 = 基础费 × 0.80，保留 2 位小数。</li>
     *   <li>其他时段值按上午计费（防御性处理）。</li>
     * </ul>
     *
     * @param baseRegFee 医生基础挂号费（来自 {@code doctor.reg_fee}，不可为 null）
     * @param period       就诊时段（时间段字符串或旧版 AM/PM）
     * @return 写入 {@code registration_record.source_fee} 的最终金额
     */
    public static BigDecimal calculateFinalFee(BigDecimal baseRegFee, String period) {
        if (baseRegFee == null) {
            baseRegFee = BigDecimal.ZERO;
        }
        BigDecimal base = baseRegFee.setScale(2, RoundingMode.HALF_UP);
        if (isAfternoonSlot(period)) {
            return base.multiply(PM_DISCOUNT).setScale(2, RoundingMode.HALF_UP);
        }
        return base;
    }
}
