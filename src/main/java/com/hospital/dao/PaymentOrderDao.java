package com.hospital.dao;

import com.hospital.entity.PaymentOrder;

public interface PaymentOrderDao {
    int save(PaymentOrder order);

    PaymentOrder findByOutTradeNo(String outTradeNo);

    int markPaid(String outTradeNo, String tradeNo, Integer registrationRecordId);

    int markFailed(String outTradeNo, String tradeNo);
}
