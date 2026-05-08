package com.hospital.dao.impl;

import com.hospital.dao.PatientDao;
import com.hospital.entity.Patient;
import com.hospital.util.PasswordUtil;
import com.hospital.utils.DBUtil;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class PatientDaoImpl implements PatientDao {

    private static final String BASE_SELECT =
            "SELECT id, patient_name, username, password_hash, gender, id_card, phone, birthday, create_time FROM patient ";

    @Override
    public Patient findById(Integer id) {
        String sql = BASE_SELECT + "WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return buildPatient(rs);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("按ID查询病人失败", e);
        }
        return null;
    }

    @Override
    public Patient findByIdCard(String idCard) {
        String sql = BASE_SELECT + "WHERE id_card = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idCard);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return buildPatient(rs);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("按身份证查询病人失败", e);
        }
        return null;
    }

    @Override
    public Patient findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        String sql = BASE_SELECT + "WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return buildPatient(rs);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("按用户名查询病人失败", e);
        }
        return null;
    }

    @Override
    public Patient login(String username, String password) {
        Patient patient = findByUsername(username);
        if (patient == null || patient.getPasswordHash() == null || patient.getPasswordHash().isEmpty()) {
            return null;
        }
        if (!PasswordUtil.matches(password, patient.getPasswordHash())) {
            return null;
        }
        return patient;
    }

    @Override
    public int save(Patient patient) {
        String sql = "INSERT INTO patient(patient_name, username, password_hash, gender, id_card, phone, birthday) VALUES(?,?,?,?,?,?,?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, patient.getPatientName());
            if (patient.getUsername() != null) {
                ps.setString(2, patient.getUsername());
            } else {
                ps.setNull(2, java.sql.Types.VARCHAR);
            }
            if (patient.getPasswordHash() != null) {
                ps.setString(3, patient.getPasswordHash());
            } else {
                ps.setNull(3, java.sql.Types.VARCHAR);
            }
            ps.setString(4, patient.getGender());
            ps.setString(5, patient.getIdCard());
            ps.setString(6, patient.getPhone());
            if (patient.getBirthday() != null) {
                ps.setDate(7, Date.valueOf(patient.getBirthday()));
            } else {
                ps.setNull(7, java.sql.Types.DATE);
            }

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
            throw new RuntimeException("新增病人失败", e);
        }
    }

    @Override
    public int register(Patient patient) {
        if (patient.getUsername() == null || patient.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (patient.getPassword() == null || patient.getPassword().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (findByUsername(patient.getUsername().trim()) != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        patient.setPasswordHash(PasswordUtil.hash(patient.getPassword()));
        return save(patient);
    }

    private Patient buildPatient(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setPatientName(rs.getString("patient_name"));
        p.setUsername(rs.getString("username"));
        p.setPasswordHash(rs.getString("password_hash"));
        p.setGender(rs.getString("gender"));
        p.setIdCard(rs.getString("id_card"));
        p.setPhone(rs.getString("phone"));
        if (rs.getDate("birthday") != null) {
            p.setBirthday(rs.getDate("birthday").toLocalDate());
        }
        if (rs.getTimestamp("create_time") != null) {
            p.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
        }
        return p;
    }
}
