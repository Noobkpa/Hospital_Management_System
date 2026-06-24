package com.hospital.servlet;

import com.hospital.dao.RegistrationRecordDao;
import com.hospital.dao.impl.RegistrationRecordDaoImpl;
import com.hospital.dto.DoctorRegistrationRow;
import com.hospital.service.ExcelExportService;

import javax.servlet.ServletOutputStream;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet(name = "DoctorExportServlet", urlPatterns = "/doctor/export")
public class DoctorExportServlet extends HttpServlet {
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final RegistrationRecordDao registrationRecordDao = new RegistrationRecordDaoImpl();
    private final ExcelExportService excelExportService = new ExcelExportService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !"doctor".equals(session.getAttribute(LoginServlet.SESSION_ROLE))) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        Integer deptId = parseIntegerId(session.getAttribute(LoginServlet.SESSION_DEPT_ID));
        if (deptId == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        List<DoctorRegistrationRow> rows = registrationRecordDao.findByCondition(
                deptId,
                trim(req.getParameter("visitDate")),
                trim(req.getParameter("patientName")),
                trim(req.getParameter("registrationNo")),
                trim(req.getParameter("doctorName")),
                trim(req.getParameter("period")),
                trim(req.getParameter("status"))
        );

        String filename = "registration-report-" + FILE_TIME.format(LocalDateTime.now()) + ".xlsx";
        String encoded = URLEncoder.encode(filename, StandardCharsets.UTF_8.name()).replace("+", "%20");
        resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"; filename*=UTF-8''" + encoded);
        try (ServletOutputStream out = resp.getOutputStream()) {
            excelExportService.writeRegistrationReport(rows, out);
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static Integer parseIntegerId(Object raw) {
        if (raw == null) {
            return null;
        }
        try {
            return Integer.parseInt(raw.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
