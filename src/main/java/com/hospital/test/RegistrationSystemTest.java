package com.hospital.test;

import com.hospital.dao.DepartmentDao;
import com.hospital.dao.DoctorDao;
import com.hospital.dao.PatientDao;
import com.hospital.dao.RegistrationRecordDao;
import com.hospital.dao.impl.DepartmentDaoImpl;
import com.hospital.dao.impl.DoctorDaoImpl;
import com.hospital.dao.impl.PatientDaoImpl;
import com.hospital.dao.impl.RegistrationRecordDaoImpl;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.entity.RegistrationRecord;
import com.hospital.service.RegistrationFeeCalculator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

/**
 * 门诊挂号系统测试类（不含登录）
 * 通过控制台菜单模拟流程图中的病人挂号、医生查询、退出与关闭系统流程。
 */
public class RegistrationSystemTest {

    private static final DepartmentDao DEPARTMENT_DAO = new DepartmentDaoImpl();
    private static final DoctorDao DOCTOR_DAO = new DoctorDaoImpl();
    private static final PatientDao PATIENT_DAO = new PatientDaoImpl();
    private static final RegistrationRecordDao RECORD_DAO = new RegistrationRecordDaoImpl();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        System.out.println("===== 门诊挂号系统（无登录版）=====");
        System.out.println("提示：运行前请先执行 sql/hospital_registration.sql 并配置 DBUtil，数据库名为 hospital_registration_HHB。");
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMainMenu();
                int choice = readInt(scanner, "请选择角色：");
                switch (choice) {
                    case 1:
                        runPatientFlow(scanner);
                        break;
                    case 2:
                        runDoctorFlow(scanner);
                        break;
                    case 0:
                        running = false;
                        System.out.println("系统已关闭。");
                        break;
                    default:
                        System.out.println("无效输入，请重新选择。");
                        break;
                }
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("\n===== 主菜单 =====");
        System.out.println("1. 病人挂号");
        System.out.println("2. 医生查询");
        System.out.println("0. 关闭系统");
    }

    private static void runPatientFlow(Scanner scanner) {
        boolean continueRegistration = true;
        while (continueRegistration) {
            System.out.println("\n----- 病人挂号 -----");
            RegistrationRecord record = buildRegistrationRecord(scanner);
            if (record == null) {
                System.out.println("本次挂号未完成，返回病人流程。");
            } else {
                int newRegId = RECORD_DAO.save(record);
                System.out.println("挂号成功，registrationRecordId = " + newRegId);
            }
            continueRegistration = readYesOrNo(scanner, "是否继续挂号？(Y/N)：");
        }
        System.out.println("已退出病人流程，返回主菜单。");
    }

    private static RegistrationRecord buildRegistrationRecord(Scanner scanner) {
        List<Department> departments = DEPARTMENT_DAO.findAll();
        if (departments.isEmpty()) {
            System.out.println("暂无科室数据，请先初始化 department 表。");
            return null;
        }

        System.out.println("可选科室：");
        for (Department d : departments) {
            System.out.printf("科室ID=%d, 名称=%s%n", d.getId(), d.getDeptName());
        }
        int deptId = readInt(scanner, "请输入科室ID：");

        List<Doctor> doctors = DOCTOR_DAO.findByDepartmentId(deptId);
        if (doctors.isEmpty()) {
            System.out.println("该科室暂无医生，请重新选择科室。");
            return null;
        }
        System.out.println("可选医生：");
        for (Doctor doctor : doctors) {
            System.out.printf("医生ID=%d, 姓名=%s, 职称=%s, 挂号费=%s%n",
                    doctor.getId(), doctor.getDoctorName(), doctor.getTitle(), doctor.getRegFee());
        }
        int doctorId = readInt(scanner, "请输入医生ID：");
        Doctor selectedDoctor = DOCTOR_DAO.findById(doctorId);
        if (selectedDoctor == null || !deptIdEquals(selectedDoctor.getDeptId(), deptId)) {
            System.out.println("医生ID无效或与科室不匹配。");
            return null;
        }

        Patient patient = preparePatient(scanner);
        if (patient == null) {
            return null;
        }

        LocalDate visitDate = readDate(scanner, "请输入就诊日期(yyyy-MM-dd，直接回车为今天)：", true);
        String period = readPeriod(scanner);

        RegistrationRecord record = new RegistrationRecord();
        record.setRegistrationNo("REG" + UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        record.setPatientId(patient.getId());
        record.setDoctorId(selectedDoctor.getId());
        record.setDeptId(selectedDoctor.getDeptId());
        record.setVisitDate(visitDate);
        record.setPeriod(period);
        record.setSourceFee(selectedDoctor.getRegFee() != null ? selectedDoctor.getRegFee() : new BigDecimal("20.00"));
        record.setStatus("REGISTERED");
        record.setRemark("控制台挂号流程测试");
        return record;
    }

    private static Patient preparePatient(Scanner scanner) {
        String idCard = readNonBlank(scanner, "请输入病人身份证号：");
        Patient patient = PATIENT_DAO.findByIdCard(idCard);
        if (patient != null) {
            System.out.println("复用已有病人：" + patient.getPatientName() + "（ID=" + patient.getId() + "）");
            return patient;
        }

        System.out.println("病人不存在，开始新增病人信息。");
        patient = new Patient();
        patient.setPatientName(readNonBlank(scanner, "请输入病人姓名："));
        patient.setGender(readGender(scanner));
        patient.setIdCard(idCard);
        patient.setPhone(readNonBlank(scanner, "请输入联系电话："));
        patient.setBirthday(readDate(scanner, "请输入出生日期(yyyy-MM-dd)：", false));

        int patientId = PATIENT_DAO.save(patient);
        patient.setId(patientId);
        System.out.println("新增病人成功，patientId = " + patientId);
        return patient;
    }

    private static void runDoctorFlow(Scanner scanner) {
        boolean inDoctorFlow = true;
        while (inDoctorFlow) {
            System.out.println("\n----- 医生查询 -----");
            System.out.println("1. 按医生查询病人挂号列表");
            System.out.println("2. 按就诊日期查询挂号记录");
            System.out.println("3. 按指定日期统计各科室挂号量");
            System.out.println("0. 退出医生查询");
            int choice = readInt(scanner, "请选择操作：");

            switch (choice) {
                case 1:
                    queryByDoctor(scanner);
                    break;
                case 2:
                    queryByVisitDate(scanner);
                    break;
                case 3:
                    statisticByDepartmentOnDate(scanner);
                    break;
                case 0:
                    inDoctorFlow = false;
                    System.out.println("已退出医生流程，返回主菜单。");
                    break;
                default:
                    System.out.println("无效输入，请重新选择。");
                    break;
            }
        }
    }

    private static void queryByDoctor(Scanner scanner) {
        int doctorId = readInt(scanner, "请输入医生ID：");
        List<RegistrationRecord> records = RECORD_DAO.findByDoctorId(doctorId);
        if (records.isEmpty()) {
            System.out.println("该医生暂无挂号记录。");
            return;
        }

        System.out.println("\n查询结果（按医生）：");
        printRecordList(records);
    }

    private static void queryByVisitDate(Scanner scanner) {
        LocalDate date = readDate(scanner, "请输入就诊日期(yyyy-MM-dd)：", false);
        List<RegistrationRecord> records = RECORD_DAO.findByVisitDate(date);
        if (records.isEmpty()) {
            System.out.println("该日期暂无挂号记录。");
            return;
        }

        System.out.println("\n查询结果（按就诊日期）：");
        printRecordList(records);
    }

    private static void statisticByDepartmentOnDate(Scanner scanner) {
        LocalDate date = readDate(scanner, "请输入统计日期(yyyy-MM-dd)：", false);
        Map<String, Integer> statMap = RECORD_DAO.countByDepartmentOnDate(date);
        if (statMap.isEmpty()) {
            System.out.println("该日期暂无统计数据。");
        } else {
            System.out.println("\n统计结果（按日期+科室）：");
            statMap.forEach((deptName, total) -> System.out.println("科室：" + deptName + "，挂号数：" + total));
        }
    }

    private static void printRecordList(List<RegistrationRecord> records) {
        Map<Integer, Patient> patientCache = new HashMap<>();
        Map<Integer, Doctor> doctorCache = new HashMap<>();
        for (RegistrationRecord record : records) {
            Patient patient = patientCache.computeIfAbsent(record.getPatientId(), PATIENT_DAO::findById);
            Doctor doctor = doctorCache.computeIfAbsent(record.getDoctorId(), DOCTOR_DAO::findById);
            String patientName = patient != null ? patient.getPatientName() : ("未知病人(ID=" + record.getPatientId() + ")");
            String doctorName = doctor != null ? doctor.getDoctorName() : ("未知医生(ID=" + record.getDoctorId() + ")");

            System.out.printf(
                    "挂号单号=%s, 病人=%s, 医生=%s, 科室ID=%d, 就诊日=%s, 时段=%s, 费用=%s, 状态=%s%n",
                    record.getRegistrationNo(),
                    patientName,
                    doctorName,
                    record.getDeptId(),
                    record.getVisitDate(),
                    record.getPeriod(),
                    record.getSourceFee(),
                    record.getStatus()
            );
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("请输入整数。");
            }
        }
    }

    private static String readNonBlank(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("输入不能为空。");
        }
    }

    private static String readGender(Scanner scanner) {
        while (true) {
            String gender = readNonBlank(scanner, "请输入性别（男/女，或 1/2，或 M/F）：");
            String normalized = gender.trim().toUpperCase();
            if ("\u7537".equals(gender) || "1".equals(normalized) || "M".equals(normalized)) {
                return "\u7537";
            }
            if ("\u5973".equals(gender) || "2".equals(normalized) || "F".equals(normalized)) {
                return "\u5973";
            }
            System.out.println("性别输入无效，请输入：男/女、1/2 或 M/F。");
        }
    }

    private static String readPeriod(Scanner scanner) {
        while (true) {
            String period = readNonBlank(scanner,
                    "请输入就诊时段（1=上午 08:00-12:00，2=下午 14:00-17:30；或 AM/PM、上午/下午）：");
            String normalized = RegistrationFeeCalculator.normalizePeriod(period);
            if (normalized != null) {
                return normalized;
            }
            String t = period.trim();
            String u = t.toUpperCase();
            if ("1".equals(t) || "A".equals(u)) {
                return RegistrationFeeCalculator.SLOT_MORNING;
            }
            if ("2".equals(t) || "P".equals(u)) {
                return RegistrationFeeCalculator.SLOT_AFTERNOON;
            }
            if ("\u4E0A\u5348".equals(t) || "\u65E9\u4E0A".equals(t) || "\u4E0A\u5348\u53F7".equals(t)) {
                return RegistrationFeeCalculator.SLOT_MORNING;
            }
            if ("\u4E0B\u5348".equals(t) || "\u665A\u4E0A".equals(t) || "\u4E0B\u5348\u53F7".equals(t)) {
                return RegistrationFeeCalculator.SLOT_AFTERNOON;
            }
            System.out.println("时段输入无效，请使用 1/2、AM/PM、上午/下午，或直接输入 08:00-12:00 / 14:00-17:30。");
        }
    }

    private static LocalDate readDate(Scanner scanner, String prompt, boolean allowBlankUseToday) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (allowBlankUseToday && input.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(input, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("日期格式错误，请按 yyyy-MM-dd 输入。");
            }
        }
    }

    private static boolean readYesOrNo(Scanner scanner, String prompt) {
        while (true) {
            String input = readNonBlank(scanner, prompt).toUpperCase();
            if ("Y".equals(input)) {
                return true;
            }
            if ("N".equals(input)) {
                return false;
            }
            System.out.println("请输入 Y 或 N。");
        }
    }

    private static boolean deptIdEquals(Integer deptId1, Integer deptId2) {
        return deptId1 != null && deptId1.equals(deptId2);
    }
}
