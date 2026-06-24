package com.hospital.service;

import com.hospital.dao.DepartmentDao;
import com.hospital.dao.DoctorDao;
import com.hospital.dao.PatientDao;
import com.hospital.dao.impl.DepartmentDaoImpl;
import com.hospital.dao.impl.DoctorDaoImpl;
import com.hospital.dao.impl.PatientDaoImpl;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.entity.RegistrationRecord;

import java.util.List;

public class RegistrationNotificationService {
    private final DoctorDao doctorDao;
    private final PatientDao patientDao;
    private final DepartmentDao departmentDao;
    private final MailService mailService;

    public RegistrationNotificationService() {
        this(new DoctorDaoImpl(), new PatientDaoImpl(), new DepartmentDaoImpl(), new MailService());
    }

    public RegistrationNotificationService(DoctorDao doctorDao, PatientDao patientDao, DepartmentDao departmentDao,
                                           MailService mailService) {
        this.doctorDao = doctorDao;
        this.patientDao = patientDao;
        this.departmentDao = departmentDao;
        this.mailService = mailService;
    }

    public void notifyDepartmentDoctors(RegistrationRecord record) {
        if (!mailService.isReady()) {
            System.err.println("[mail] SMTP is not configured; skip registration notification.");
            return;
        }
        List<Doctor> doctors = doctorDao.findByDepartmentIdWithEmail(record.getDeptId());
        if (doctors.isEmpty()) {
            System.err.println("[mail] No doctor email configured for deptId=" + record.getDeptId());
            return;
        }
        Patient patient = patientDao.findById(record.getPatientId());
        Department department = departmentDao.findById(record.getDeptId());
        String patientName = patient != null ? patient.getPatientName() : "患者ID " + record.getPatientId();
        String deptName = department != null ? department.getDeptName() : "科室ID " + record.getDeptId();
        String subject = "新的门诊挂号通知 - " + deptName;
        String content = "医生您好：\n\n"
                + "本科室收到一条新的挂号记录。\n"
                + "挂号单号：" + record.getRegistrationNo() + "\n"
                + "患者姓名：" + patientName + "\n"
                + "科室：" + deptName + "\n"
                + "就诊日期：" + record.getVisitDate() + "\n"
                + "就诊时段：" + record.getPeriod() + "\n"
                + "挂号费用：" + record.getSourceFee() + "\n\n"
                + "请登录医生工作台查看详情。";

        for (Doctor doctor : doctors) {
            try {
                mailService.send(doctor.getEmail(), subject, content);
            } catch (RuntimeException e) {
                System.err.println("[mail] Send notification failed: doctorId=" + doctor.getId()
                        + ", email=" + doctor.getEmail() + ", error=" + e.getMessage());
            }
        }
    }
}
