package com.hospital.service;

import com.hospital.dao.PaymentOrderDao;
import com.hospital.dao.RegistrationRecordDao;
import com.hospital.dao.impl.PaymentOrderDaoImpl;
import com.hospital.dao.impl.RegistrationRecordDaoImpl;
import com.hospital.entity.PaymentOrder;
import com.hospital.entity.RegistrationRecord;

import java.util.UUID;

public class PaymentCompletionService {
    private final PaymentOrderDao paymentOrderDao;
    private final RegistrationRecordDao registrationRecordDao;
    private final RegistrationNotificationService notificationService;

    public PaymentCompletionService() {
        this(new PaymentOrderDaoImpl(), new RegistrationRecordDaoImpl(), new RegistrationNotificationService());
    }

    public PaymentCompletionService(PaymentOrderDao paymentOrderDao, RegistrationRecordDao registrationRecordDao,
                                    RegistrationNotificationService notificationService) {
        this.paymentOrderDao = paymentOrderDao;
        this.registrationRecordDao = registrationRecordDao;
        this.notificationService = notificationService;
    }

    public PaymentOrder completePaidOrder(String outTradeNo, String tradeNo) {
        PaymentOrder order = paymentOrderDao.findByOutTradeNo(outTradeNo);
        if (order == null) {
            return null;
        }
        if (order.getRegistrationRecordId() != null) {
            if (!PaymentOrder.STATUS_PAID.equals(order.getStatus())) {
                paymentOrderDao.markPaid(outTradeNo, tradeNo, order.getRegistrationRecordId());
            }
            return paymentOrderDao.findByOutTradeNo(outTradeNo);
        }

        RegistrationRecord record = new RegistrationRecord();
        record.setRegistrationNo("REG" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        record.setPatientId(order.getPatientId());
        record.setDoctorId(order.getDoctorId());
        record.setDeptId(order.getDeptId());
        record.setVisitDate(order.getVisitDate());
        record.setPeriod(order.getPeriod());
        record.setSourceFee(order.getTotalAmount());
        record.setStatus("REGISTERED");
        record.setRemark("支付宝沙箱支付成功;订单号=" + outTradeNo);

        int registrationRecordId = registrationRecordDao.save(record);
        paymentOrderDao.markPaid(outTradeNo, tradeNo, registrationRecordId);
        record.setId(registrationRecordId);
        notificationService.notifyDepartmentDoctors(record);
        return paymentOrderDao.findByOutTradeNo(outTradeNo);
    }

    public void markFailed(String outTradeNo, String tradeNo) {
        paymentOrderDao.markFailed(outTradeNo, tradeNo);
    }
}
