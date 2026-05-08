package com.hospital.servlet;

import com.hospital.dao.DoctorDao;
import com.hospital.dao.RegistrationRecordDao;
import com.hospital.dao.impl.DoctorDaoImpl;
import com.hospital.dao.impl.RegistrationRecordDaoImpl;
import com.hospital.entity.Doctor;
import com.hospital.entity.RegistrationRecord;
import com.hospital.service.RegistrationFeeCalculator;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;

/**
 * 提交挂号：表单字段 deptId、doctorId、visitDate、period（具体时间档，如 08:00-12:00 / 14:00-17:30）。
 * <p>
 * <b>费用计算</b>：调用 {@link RegistrationFeeCalculator#calculateFinalFee(java.math.BigDecimal, String)}，
 * 规则见该类 JavaDoc（上午档=基础费，下午档=基础费×0.8）。
 */
@WebServlet(name = "SubmitRegistrationServlet", urlPatterns = "/patient/register-submit")
public class SubmitRegistrationServlet extends HttpServlet {

    private final DoctorDao doctorDao = new DoctorDaoImpl();
    private final RegistrationRecordDao registrationRecordDao = new RegistrationRecordDaoImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !"patient".equals(session.getAttribute(LoginServlet.SESSION_ROLE))) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        Integer patientId = parseIntegerId(session.getAttribute(LoginServlet.SESSION_PATIENT_ID));
        if (patientId == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String deptIdStr = trim(req.getParameter("deptId"));
        String doctorIdStr = trim(req.getParameter("doctorId"));
        String visitDateStr = trim(req.getParameter("visitDate"));
        String period = trim(req.getParameter("period"));

        if (deptIdStr.isEmpty() || doctorIdStr.isEmpty() || visitDateStr.isEmpty() || period.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard?err=missing");
            return;
        }

        int deptId;
        int doctorId;
        try {
            deptId = Integer.parseInt(deptIdStr);
            doctorId = Integer.parseInt(doctorIdStr);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard?err=invalid");
            return;
        }

        String normalizedPeriod = RegistrationFeeCalculator.normalizePeriod(period);
        if (normalizedPeriod == null) {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard?err=period");
            return;
        }
        period = normalizedPeriod;

        LocalDate visitDate;
        try {
            visitDate = LocalDate.parse(visitDateStr);
        } catch (DateTimeParseException e) {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard?err=date");
            return;
        }

        Doctor doctor = doctorDao.findById(doctorId);
        if (doctor == null || doctor.getDeptId() == null || !doctor.getDeptId().equals(deptId)) {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard?err=doctor");
            return;
        }

        BigDecimal baseFee = doctor.getRegFee() != null ? doctor.getRegFee() : BigDecimal.ZERO;
        // 【费用计算调用点】最终 source_fee 由 RegistrationFeeCalculator 按时段规则得出
        BigDecimal sourceFee = RegistrationFeeCalculator.calculateFinalFee(baseFee, period);

        RegistrationRecord record = new RegistrationRecord();
        record.setRegistrationNo("REG" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        record.setPatientId(patientId);
        record.setDoctorId(doctorId);
        record.setDeptId(deptId);
        record.setVisitDate(visitDate);
        record.setPeriod(period);
        record.setSourceFee(sourceFee);
        record.setStatus("REGISTERED");
        record.setRemark("Web挂号;基础费=" + baseFee + ";时段=" + period);

        try {
            registrationRecordDao.save(record);
        } catch (RuntimeException e) {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard?err=save");
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/patient/dashboard?ok=1");
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static Integer parseIntegerId(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Integer) {
            return (Integer) raw;
        }
        if (raw instanceof Number) {
            return ((Number) raw).intValue();
        }
        try {
            return Integer.parseInt(raw.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
