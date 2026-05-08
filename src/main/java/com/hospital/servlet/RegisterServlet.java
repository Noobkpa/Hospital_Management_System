package com.hospital.servlet;

import com.hospital.dao.PatientDao;
import com.hospital.dao.impl.PatientDaoImpl;
import com.hospital.entity.Patient;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * 病人注册。参数：username、password、patientName、gender、idCard、phone、birthday（yyyy-MM-dd）。
 */
@WebServlet(name = "RegisterServlet", urlPatterns = "/register")
public class RegisterServlet extends HttpServlet {

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final PatientDao patientDao = new PatientDaoImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String password = req.getParameter("password");
        String patientName = trim(req.getParameter("patientName"));
        String gender = trim(req.getParameter("gender"));
        String idCard = trim(req.getParameter("idCard"));
        String phone = trim(req.getParameter("phone"));
        String birthdayStr = trim(req.getParameter("birthday"));

        if (username.isEmpty() || password == null || password.isEmpty()
                || patientName.isEmpty() || gender.isEmpty() || idCard.isEmpty()) {
            req.setAttribute("error", "请完整填写必填项（用户名、密码、姓名、性别、身份证）。");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        LocalDate birthday = null;
        if (!birthdayStr.isEmpty()) {
            try {
                birthday = LocalDate.parse(birthdayStr, DF);
            } catch (DateTimeParseException e) {
                req.setAttribute("error", "出生日期格式应为 yyyy-MM-dd。");
                req.getRequestDispatcher("/register.jsp").forward(req, resp);
                return;
            }
        }

        if (patientDao.findByIdCard(idCard) != null) {
            req.setAttribute("error", "该身份证号已注册。");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        Patient p = new Patient();
        p.setUsername(username);
        p.setPassword(password);
        p.setPatientName(patientName);
        p.setGender(gender);
        p.setIdCard(idCard);
        p.setPhone(phone.isEmpty() ? null : phone);
        p.setBirthday(birthday);

        try {
            patientDao.register(p);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        } catch (RuntimeException e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            String msg = cause.getMessage();
            if (msg != null && msg.contains("Duplicate")) {
                req.setAttribute("error", "用户名或身份证已存在。");
            } else {
                req.setAttribute("error", "注册失败，请稍后重试。");
            }
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/login.jsp?msg=registered");
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
