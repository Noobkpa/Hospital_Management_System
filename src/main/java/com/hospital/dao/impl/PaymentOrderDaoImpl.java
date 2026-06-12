package com.hospital.dao.impl;

import com.hospital.dao.PaymentOrderDao;
import com.hospital.entity.PaymentOrder;
import com.hospital.utils.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PaymentOrderDaoImpl implements PaymentOrderDao {

    @Override
    public int save(PaymentOrder order) {
        String sql = "INSERT INTO payment_order(out_trade_no, patient_id, doctor_id, dept_id, visit_date, period, total_amount, status) "
                + "VALUES(?,?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getOutTradeNo());
            ps.setInt(2, order.getPatientId());
            ps.setInt(3, order.getDoctorId());
            ps.setInt(4, order.getDeptId());
            ps.setDate(5, Date.valueOf(order.getVisitDate()));
            ps.setString(6, order.getPeriod());
            ps.setBigDecimal(7, order.getTotalAmount());
            ps.setString(8, order.getStatus());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
            return 0;
        } catch (Exception e) {
            throw new RuntimeException("新增支付订单失败", e);
        }
    }

    @Override
    public PaymentOrder findByOutTradeNo(String outTradeNo) {
        if (outTradeNo == null || outTradeNo.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT id, out_trade_no, patient_id, doctor_id, dept_id, visit_date, period, total_amount, "
                + "status, trade_no, registration_record_id, create_time, update_time "
                + "FROM payment_order WHERE out_trade_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, outTradeNo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return buildOrder(rs);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("查询支付订单失败", e);
        }
        return null;
    }

    @Override
    public int markPaid(String outTradeNo, String tradeNo, Integer registrationRecordId) {
        String sql = "UPDATE payment_order SET status = ?, trade_no = ?, registration_record_id = ? WHERE out_trade_no = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PaymentOrder.STATUS_PAID);
            ps.setString(2, tradeNo);
            if (registrationRecordId == null) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, registrationRecordId);
            }
            ps.setString(4, outTradeNo);
            return ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("更新支付成功状态失败", e);
        }
    }

    @Override
    public int markFailed(String outTradeNo, String tradeNo) {
        String sql = "UPDATE payment_order SET status = ?, trade_no = ? WHERE out_trade_no = ? AND status <> ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PaymentOrder.STATUS_FAILED);
            ps.setString(2, tradeNo);
            ps.setString(3, outTradeNo);
            ps.setString(4, PaymentOrder.STATUS_PAID);
            return ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("更新支付失败状态失败", e);
        }
    }

    private PaymentOrder buildOrder(ResultSet rs) throws SQLException {
        PaymentOrder order = new PaymentOrder();
        order.setId(rs.getInt("id"));
        order.setOutTradeNo(rs.getString("out_trade_no"));
        order.setPatientId(rs.getInt("patient_id"));
        order.setDoctorId(rs.getInt("doctor_id"));
        order.setDeptId(rs.getInt("dept_id"));
        if (rs.getDate("visit_date") != null) {
            order.setVisitDate(rs.getDate("visit_date").toLocalDate());
        }
        order.setPeriod(rs.getString("period"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setTradeNo(rs.getString("trade_no"));
        int registrationRecordId = rs.getInt("registration_record_id");
        if (!rs.wasNull()) {
            order.setRegistrationRecordId(registrationRecordId);
        }
        if (rs.getTimestamp("create_time") != null) {
            order.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        }
        if (rs.getTimestamp("update_time") != null) {
            order.setUpdateTime(rs.getTimestamp("update_time").toLocalDateTime());
        }
        return order;
    }
}
