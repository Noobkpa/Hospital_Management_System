package com.hospital.servlet;

import com.hospital.dao.DepartmentDao;
import com.hospital.dao.impl.DepartmentDaoImpl;
import com.hospital.entity.Department;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 医生维护<strong>本人所属科室</strong>的基础信息（科室名称、位置、电话）。
 * 仅允许更新 Session 中 {@link LoginServlet#SESSION_DEPT_ID} 对应的科室，防止越权。
 */
@WebServlet(name = "DoctorDepartmentServlet", urlPatterns = "/doctor/department")
public class DoctorDepartmentServlet extends HttpServlet {

    private static final int MAX_NAME = 50;
    private static final int MAX_LOC = 100;
    private static final int MAX_PHONE = 20;

    private final DepartmentDao departmentDao = new DepartmentDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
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
        Department dept = departmentDao.findById(deptId);
        if (dept == null) {
            resp.sendRedirect(req.getContextPath() + "/doctor/dashboard?err=dept");
            return;
        }
        req.setAttribute("department", dept);
        req.getRequestDispatcher("/WEB-INF/jsp/doctor_department.jsp").forward(req, resp);
    }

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

        String deptName = trim(req.getParameter("deptName"));
        String location = trimToNull(req.getParameter("location"));
        String phone = trimToNull(req.getParameter("phone"));

        if (deptName.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/doctor/department?err=name");
            return;
        }
        if (deptName.length() > MAX_NAME) {
            resp.sendRedirect(req.getContextPath() + "/doctor/department?err=len");
            return;
        }
        if (location != null && location.length() > MAX_LOC) {
            resp.sendRedirect(req.getContextPath() + "/doctor/department?err=len");
            return;
        }
        if (phone != null && phone.length() > MAX_PHONE) {
            resp.sendRedirect(req.getContextPath() + "/doctor/department?err=len");
            return;
        }

        if (departmentDao.countByDeptNameExcludingId(deptName, deptId) > 0) {
            resp.sendRedirect(req.getContextPath() + "/doctor/department?err=duplicate");
            return;
        }

        Department dept = departmentDao.findById(deptId);
        if (dept == null) {
            resp.sendRedirect(req.getContextPath() + "/doctor/dashboard?err=dept");
            return;
        }
        dept.setDeptName(deptName);
        dept.setLocation(location);
        dept.setPhone(phone);

        try {
            int n = departmentDao.update(dept);
            if (n == 0) {
                resp.sendRedirect(req.getContextPath() + "/doctor/department?err=save");
                return;
            }
        } catch (RuntimeException e) {
            resp.sendRedirect(req.getContextPath() + "/doctor/department?err=save");
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/doctor/department?ok=1");
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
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
