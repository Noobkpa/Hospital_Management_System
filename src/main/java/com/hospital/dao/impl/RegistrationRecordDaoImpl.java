package com.hospital.dao.impl;

import com.hospital.dao.RegistrationRecordDao;
import com.hospital.dto.DoctorRegistrationRow;
import com.hospital.entity.RegistrationRecord;
import com.hospital.service.RegistrationFeeCalculator;
import com.hospital.utils.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RegistrationRecordDaoImpl implements RegistrationRecordDao {

    @Override
    public int save(RegistrationRecord record) {
        String sql = "INSERT INTO registration_record(" +
                "registration_no, patient_id, doctor_id, dept_id, visit_date, period, source_fee, status, remark" +
                ") VALUES(?,?,?,?,?,?,?,?,?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, record.getRegistrationNo());
            ps.setInt(2, record.getPatientId());
            ps.setInt(3, record.getDoctorId());
            ps.setInt(4, record.getDeptId());
            ps.setDate(5, Date.valueOf(record.getVisitDate()));
            ps.setString(6, record.getPeriod());
            ps.setBigDecimal(7, record.getSourceFee());
            ps.setString(8, record.getStatus());
            ps.setString(9, record.getRemark());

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
            throw new RuntimeException("新增挂号记录失败", e);
        }
    }

    @Override
    public List<RegistrationRecord> findByDoctorId(Integer doctorId) {
        String sql = "SELECT id, registration_no, patient_id, doctor_id, dept_id, visit_date, period, source_fee, status, remark, create_time " +
                "FROM registration_record WHERE doctor_id = ? ORDER BY create_time DESC";

        List<RegistrationRecord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(buildRecord(rs));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("按医生查询挂号记录失败", e);
        }
        return list;
    }

    @Override
    public List<RegistrationRecord> findByPatientId(Integer patientId) {
        String sql = "SELECT id, registration_no, patient_id, doctor_id, dept_id, visit_date, period, source_fee, status, remark, create_time " +
                "FROM registration_record WHERE patient_id = ? ORDER BY create_time DESC";

        List<RegistrationRecord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(buildRecord(rs));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("按病人查询挂号记录失败", e);
        }
        return list;
    }

    @Override
    public List<RegistrationRecord> findByVisitDate(LocalDate visitDate) {
        String sql = "SELECT id, registration_no, patient_id, doctor_id, dept_id, visit_date, period, source_fee, status, remark, create_time " +
                "FROM registration_record WHERE visit_date = ? ORDER BY create_time DESC";

        List<RegistrationRecord> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(visitDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(buildRecord(rs));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("按就诊日期查询挂号记录失败", e);
        }
        return list;
    }

    @Override
    public Map<String, Integer> countByDepartmentOnDate(LocalDate visitDate) {
        String sql = "SELECT d.dept_name, COUNT(rr.id) AS total " +
                "FROM registration_record rr " +
                "JOIN department d ON rr.dept_id = d.id " +
                "WHERE rr.visit_date = ? " +
                "GROUP BY d.dept_name " +
                "ORDER BY total DESC";

        Map<String, Integer> result = new LinkedHashMap<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(visitDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("dept_name"), rs.getInt("total"));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("按日期统计科室挂号量失败", e);
        }
        return result;
    }

    @Override
    public List<DoctorRegistrationRow> findByCondition(Integer deptId, String visitDate, String patientName,
                                                       String registrationNo, String doctorName, String period,
                                                       String status) {
        if (deptId == null) {
            throw new IllegalArgumentException("deptId 不能为空");
        }
        StringBuilder sql = new StringBuilder(
                "SELECT rr.id, rr.registration_no, rr.visit_date, rr.period, rr.source_fee, rr.status, rr.create_time, "
                        + "p.patient_name AS patient_name, d.doctor_name AS doctor_name "
                        + "FROM registration_record rr "
                        + "INNER JOIN patient p ON rr.patient_id = p.id "
                        + "INNER JOIN doctor d ON rr.doctor_id = d.id "
                        + "WHERE rr.dept_id = ? ");
        List<Object> params = new ArrayList<>();
        params.add(deptId);

        LocalDate parsedDate = null;
        if (visitDate != null && !visitDate.trim().isEmpty()) {
            try {
                parsedDate = LocalDate.parse(visitDate.trim());
            } catch (DateTimeParseException ignored) {
                parsedDate = null;
            }
        }
        if (parsedDate != null) {
            sql.append(" AND rr.visit_date = ? ");
            params.add(Date.valueOf(parsedDate));
        }

        if (patientName != null && !patientName.trim().isEmpty()) {
            sql.append(" AND p.patient_name LIKE ? ESCAPE '!' ");
            params.add("%" + escapeLikeForMysql(patientName.trim()) + "%");
        }

        if (registrationNo != null && !registrationNo.trim().isEmpty()) {
            sql.append(" AND rr.registration_no LIKE ? ESCAPE '!' ");
            params.add("%" + escapeLikeForMysql(registrationNo.trim()) + "%");
        }

        if (doctorName != null && !doctorName.trim().isEmpty()) {
            sql.append(" AND d.doctor_name LIKE ? ESCAPE '!' ");
            params.add("%" + escapeLikeForMysql(doctorName.trim()) + "%");
        }

        if (period != null && !period.trim().isEmpty()) {
            String p = period.trim();
            // 与前端选项一致，并兼容尚未迁移的旧库 AM/PM
            if (RegistrationFeeCalculator.SLOT_MORNING.equals(p)) {
                sql.append(" AND (TRIM(rr.period) = ? OR TRIM(rr.period) = ?) ");
                params.add(RegistrationFeeCalculator.SLOT_MORNING);
                params.add("AM");
            } else if (RegistrationFeeCalculator.SLOT_AFTERNOON.equals(p)) {
                sql.append(" AND (TRIM(rr.period) = ? OR TRIM(rr.period) = ?) ");
                params.add(RegistrationFeeCalculator.SLOT_AFTERNOON);
                params.add("PM");
            } else {
                sql.append(" AND TRIM(rr.period) = ? ");
                params.add(p);
            }
        }

        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND UPPER(TRIM(rr.status)) = UPPER(?) ");
            params.add(status.trim());
        }

        sql.append(" ORDER BY rr.create_time DESC ");

        List<DoctorRegistrationRow> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer) {
                    ps.setInt(i + 1, (Integer) p);
                } else if (p instanceof Date) {
                    ps.setDate(i + 1, (Date) p);
                } else {
                    ps.setString(i + 1, p.toString());
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(buildDoctorRow(rs));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("多条件查询挂号记录失败", e);
        }
        return list;
    }

    private static DoctorRegistrationRow buildDoctorRow(ResultSet rs) throws SQLException {
        DoctorRegistrationRow row = new DoctorRegistrationRow();
        row.setId(rs.getInt("id"));
        row.setRegistrationNo(rs.getString("registration_no"));
        row.setPatientName(rs.getString("patient_name"));
        row.setDoctorName(rs.getString("doctor_name"));
        if (rs.getDate("visit_date") != null) {
            row.setVisitDate(rs.getDate("visit_date").toLocalDate());
        }
        row.setPeriod(rs.getString("period"));
        row.setSourceFee(rs.getBigDecimal("source_fee"));
        row.setStatus(rs.getString("status"));
        if (rs.getTimestamp("create_time") != null) {
            row.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        }
        return row;
    }

    /**
     * 转义 LIKE 中的 %、_，并指定 ESCAPE '!'，避免用户输入破坏模糊匹配语义。
     */
    private static String escapeLikeForMysql(String raw) {
        return raw.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    private RegistrationRecord buildRecord(ResultSet rs) throws SQLException {
        RegistrationRecord r = new RegistrationRecord();
        r.setId(rs.getInt("id"));
        r.setRegistrationNo(rs.getString("registration_no"));
        r.setPatientId(rs.getInt("patient_id"));
        r.setDoctorId(rs.getInt("doctor_id"));
        r.setDeptId(rs.getInt("dept_id"));
        if (rs.getDate("visit_date") != null) {
            r.setVisitDate(rs.getDate("visit_date").toLocalDate());
        }
        r.setPeriod(rs.getString("period"));
        r.setSourceFee(rs.getBigDecimal("source_fee"));
        r.setStatus(rs.getString("status"));
        r.setRemark(rs.getString("remark"));
        if (rs.getTimestamp("create_time") != null) {
            r.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        }
        return r;
    }
}
