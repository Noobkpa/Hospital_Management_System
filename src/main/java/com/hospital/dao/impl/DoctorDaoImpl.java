package com.hospital.dao.impl;

import com.hospital.dao.DoctorDao;
import com.hospital.entity.Doctor;
import com.hospital.util.PasswordUtil;
import com.hospital.utils.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DoctorDaoImpl implements DoctorDao {

    private static final String BASE_SELECT =
            "SELECT id, doctor_name, username, password_hash, gender, title, dept_id, specialty, email, reg_fee, create_time FROM doctor ";

    @Override
    public Doctor findById(Integer id) {
        String sql = BASE_SELECT + "WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return buildDoctor(rs);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("查询医生失败", e);
        }
        return null;
    }

    @Override
    public List<Doctor> findByDepartmentId(Integer deptId) {
        String sql = BASE_SELECT + "WHERE dept_id = ?";
        List<Doctor> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(buildDoctor(rs));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("按科室查询医生失败", e);
        }
        return list;
    }

    @Override
    public List<Doctor> findByDepartmentIdWithEmail(Integer deptId) {
        String sql = BASE_SELECT + "WHERE dept_id = ? AND email IS NOT NULL AND TRIM(email) <> ''";
        List<Doctor> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(buildDoctor(rs));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("查询科室医生邮箱失败", e);
        }
        return list;
    }

    @Override
    public Doctor findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        String sql = BASE_SELECT + "WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return buildDoctor(rs);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("按用户名查询医生失败", e);
        }
        return null;
    }

    @Override
    public Doctor login(String username, String password) {
        Doctor doctor = findByUsername(username);
        if (doctor == null || doctor.getPasswordHash() == null || doctor.getPasswordHash().isEmpty()) {
            return null;
        }
        if (!PasswordUtil.matches(password, doctor.getPasswordHash())) {
            return null;
        }
        return doctor;
    }

    private Doctor buildDoctor(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setId(rs.getInt("id"));
        doctor.setDoctorName(rs.getString("doctor_name"));
        doctor.setUsername(rs.getString("username"));
        doctor.setPasswordHash(rs.getString("password_hash"));
        doctor.setGender(rs.getString("gender"));
        doctor.setTitle(rs.getString("title"));
        doctor.setDeptId(rs.getInt("dept_id"));
        doctor.setSpecialty(rs.getString("specialty"));
        doctor.setEmail(readOptionalString(rs, "email"));
        doctor.setRegFee(rs.getBigDecimal("reg_fee"));
        if (rs.getTimestamp("create_time") != null) {
            doctor.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        }
        return doctor;
    }

    private static String readOptionalString(ResultSet rs, String column) {
        try {
            return rs.getString(column);
        } catch (SQLException ignored) {
            return null;
        }
    }
}
