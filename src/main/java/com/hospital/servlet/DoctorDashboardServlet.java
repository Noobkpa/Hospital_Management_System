package com.hospital.servlet;

import com.hospital.dao.DepartmentDao;
import com.hospital.dao.RegistrationRecordDao;
import com.hospital.dao.impl.DepartmentDaoImpl;
import com.hospital.dao.impl.RegistrationRecordDaoImpl;
import com.hospital.dto.DoctorRegistrationRow;
import com.hospital.entity.Department;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * 医生工作台：默认仅展示登录医生所在科室的挂号记录；支持多维度筛选（就诊日、病人、单号、医生、时段、状态等）。
 */
@WebServlet(name = "DoctorDashboardServlet", urlPatterns = "/doctor/dashboard")
public class DoctorDashboardServlet extends HttpServlet {

    private final RegistrationRecordDao registrationRecordDao = new RegistrationRecordDaoImpl();
    private final DepartmentDao departmentDao = new DepartmentDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handle(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        handle(req, resp);
    }

    private void handle(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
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

        String visitDate = trim(req.getParameter("visitDate"));
        String patientName = trim(req.getParameter("patientName"));
        String registrationNo = trim(req.getParameter("registrationNo"));
        String doctorName = trim(req.getParameter("doctorName"));
        String period = trim(req.getParameter("period"));
        String status = trim(req.getParameter("status"));

        List<DoctorRegistrationRow> rows = registrationRecordDao.findByCondition(
                deptId, visitDate, patientName, registrationNo, doctorName, period, status);

        Department dept = departmentDao.findById(deptId);
        req.setAttribute("deptName", dept != null ? dept.getDeptName() : "—");
        req.setAttribute("deptId", deptId);
        req.setAttribute("rowCount", rows.size());
        req.setAttribute("registrationRows", rows);
        req.setAttribute("visitDateParam", visitDate);
        req.setAttribute("patientNameParam", patientName);
        req.setAttribute("registrationNoParam", registrationNo);
        req.setAttribute("doctorNameParam", doctorName);
        req.setAttribute("periodParam", period);
        req.setAttribute("statusParam", status);

        req.getRequestDispatcher("/WEB-INF/jsp/doctor_dashboard.jsp").forward(req, resp);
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
