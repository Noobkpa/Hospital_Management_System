package com.hospital.servlet;

import com.hospital.dao.DepartmentDao;
import com.hospital.dao.DoctorDao;
import com.hospital.dao.RegistrationRecordDao;
import com.hospital.dao.impl.DepartmentDaoImpl;
import com.hospital.dao.impl.DoctorDaoImpl;
import com.hospital.dao.impl.RegistrationRecordDaoImpl;
import com.hospital.dto.PatientRegistrationRow;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.entity.RegistrationRecord;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 病人挂号主页：加载科室列表、按科室分组的医生（供前端联动）、本人历史挂号记录。
 */
@WebServlet(name = "PatientDashboardServlet", urlPatterns = "/patient/dashboard")
public class PatientDashboardServlet extends HttpServlet {

    private final DepartmentDao departmentDao = new DepartmentDaoImpl();
    private final DoctorDao doctorDao = new DoctorDaoImpl();
    private final RegistrationRecordDao registrationRecordDao = new RegistrationRecordDaoImpl();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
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

        List<Department> departments = departmentDao.findAll();
        Map<Integer, List<Doctor>> doctorsByDept = new LinkedHashMap<>();
        for (Department d : departments) {
            doctorsByDept.put(d.getId(), doctorDao.findByDepartmentId(d.getId()));
        }

        List<RegistrationRecord> records = registrationRecordDao.findByPatientId(patientId);
        List<PatientRegistrationRow> rows = new ArrayList<>();
        for (RegistrationRecord r : records) {
            PatientRegistrationRow row = new PatientRegistrationRow();
            row.setRegistrationNo(r.getRegistrationNo());
            row.setVisitDate(r.getVisitDate());
            row.setPeriod(r.getPeriod());
            row.setSourceFee(r.getSourceFee());
            row.setStatus(r.getStatus());
            row.setCreateTime(r.getCreateTime());
            Doctor doc = doctorDao.findById(r.getDoctorId());
            row.setDoctorName(doc != null ? doc.getDoctorName() : "—");
            Department dep = departmentDao.findById(r.getDeptId());
            row.setDeptName(dep != null ? dep.getDeptName() : "—");
            rows.add(row);
        }

        req.setAttribute("departments", departments);
        req.setAttribute("doctorsByDept", doctorsByDept);
        req.setAttribute("registrationRows", rows);
        req.setAttribute("doctorsJson", buildDoctorsJson(departments, doctorsByDept));

        req.getRequestDispatcher("/WEB-INF/jsp/patient_dashboard.jsp").forward(req, resp);
    }

    /**
     * 生成按科室 ID 分组的医生 JSON，供页面下拉联动（避免 JSP 中复杂转义）。
     */
    private static String buildDoctorsJson(List<Department> departments, Map<Integer, List<Doctor>> doctorsByDept) {
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < departments.size(); i++) {
            Department d = departments.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append('"').append(d.getId()).append("\":[");
            List<Doctor> list = doctorsByDept.getOrDefault(d.getId(), new ArrayList<>());
            for (int j = 0; j < list.size(); j++) {
                Doctor doc = list.get(j);
                if (j > 0) {
                    sb.append(',');
                }
                sb.append("{\"id\":").append(doc.getId())
                        .append(",\"name\":\"").append(jsonEscape(doc.getDoctorName())).append('"')
                        .append(",\"fee\":").append(doc.getRegFee() != null ? doc.getRegFee().toPlainString() : "0")
                        .append('}');
            }
            sb.append(']');
        }
        sb.append('}');
        return sb.toString();
    }

    private static String jsonEscape(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", " ")
                .replace("\n", " ")
                .replace("\t", " ");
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
