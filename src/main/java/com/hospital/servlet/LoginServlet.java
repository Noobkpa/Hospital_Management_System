package com.hospital.servlet;

import com.hospital.dao.DoctorDao;
import com.hospital.dao.PatientDao;
import com.hospital.dao.impl.DoctorDaoImpl;
import com.hospital.dao.impl.PatientDaoImpl;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录：参数 username、password、role（patient | doctor）。
 * 成功：session 存 username、role；病人另存 patientId → /patient/dashboard；医生另存 deptId、doctorId → /doctor/dashboard。
 */
@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    public static final String SESSION_USERNAME = "username";
    public static final String SESSION_ROLE = "role";
    /** 当前登录病人主键，仅 role=patient 时存在 */
    public static final String SESSION_PATIENT_ID = "patientId";
    /** 当前登录医生所属科室，仅 role=doctor 时存在 */
    public static final String SESSION_DEPT_ID = "deptId";
    /** 当前登录医生主键，仅 role=doctor 时存在 */
    public static final String SESSION_DOCTOR_ID = "doctorId";

    private final DoctorDao doctorDao = new DoctorDaoImpl();
    private final PatientDao patientDao = new PatientDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute(SESSION_USERNAME) != null) {
            if ("patient".equals(session.getAttribute(SESSION_ROLE))) {
                resp.sendRedirect(req.getContextPath() + "/patient/dashboard");
            } else if ("doctor".equals(session.getAttribute(SESSION_ROLE))) {
                resp.sendRedirect(req.getContextPath() + "/doctor/dashboard");
            } else {
                resp.sendRedirect(req.getContextPath() + "/index");
            }
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String password = req.getParameter("password");
        String role = trim(req.getParameter("role"));

        if (username.isEmpty() || password == null || password.isEmpty() || role.isEmpty()) {
            req.setAttribute("error", "请输入用户名、密码并选择身份。");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(true);

        if ("doctor".equalsIgnoreCase(role)) {
            Doctor doctor = doctorDao.login(username, password);
            if (doctor == null) {
                req.setAttribute("error", "医生用户名或密码错误。");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }
            if (doctor.getDeptId() == null) {
                req.setAttribute("error", "该医生账号未绑定科室，无法登录工作台，请联系管理员。");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }
            session.removeAttribute(SESSION_PATIENT_ID);
            session.setAttribute(SESSION_USERNAME, doctor.getUsername());
            session.setAttribute(SESSION_ROLE, "doctor");
            session.setAttribute(SESSION_DEPT_ID, doctor.getDeptId());
            session.setAttribute(SESSION_DOCTOR_ID, doctor.getId());
            session.setAttribute("displayName", doctor.getDoctorName());
        } else if ("patient".equalsIgnoreCase(role)) {
            Patient patient = patientDao.login(username, password);
            if (patient == null) {
                req.setAttribute("error", "病人用户名或密码错误。");
                req.getRequestDispatcher("/login.jsp").forward(req, resp);
                return;
            }
            session.removeAttribute(SESSION_DEPT_ID);
            session.removeAttribute(SESSION_DOCTOR_ID);
            session.setAttribute(SESSION_USERNAME, patient.getUsername());
            session.setAttribute(SESSION_ROLE, "patient");
            session.setAttribute(SESSION_PATIENT_ID, patient.getId());
            session.setAttribute("displayName", patient.getPatientName());
        } else {
            req.setAttribute("error", "身份类型无效。");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        if ("patient".equalsIgnoreCase(role)) {
            resp.sendRedirect(req.getContextPath() + "/patient/dashboard");
        } else if ("doctor".equalsIgnoreCase(role)) {
            resp.sendRedirect(req.getContextPath() + "/doctor/dashboard");
        } else {
            resp.sendRedirect(req.getContextPath() + "/index");
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
