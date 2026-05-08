package com.hospital.dao.impl;

import com.hospital.dao.DepartmentDao;
import com.hospital.entity.Department;
import com.hospital.utils.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDaoImpl implements DepartmentDao {

    @Override
    public Department findById(Integer id) {
        String sql = "SELECT id, dept_name, location, phone, create_time FROM department WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Department d = new Department();
                    d.setId(rs.getInt("id"));
                    d.setDeptName(rs.getString("dept_name"));
                    d.setLocation(rs.getString("location"));
                    d.setPhone(rs.getString("phone"));
                    if (rs.getTimestamp("create_time") != null) {
                        d.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
                    }
                    return d;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("查询科室失败", e);
        }
        return null;
    }

    @Override
    public List<Department> findAll() {
        String sql = "SELECT id, dept_name, location, phone, create_time FROM department ORDER BY id";
        List<Department> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Department d = new Department();
                d.setId(rs.getInt("id"));
                d.setDeptName(rs.getString("dept_name"));
                d.setLocation(rs.getString("location"));
                d.setPhone(rs.getString("phone"));
                if (rs.getTimestamp("create_time") != null) {
                    d.setCreateTime(rs.getTimestamp("create_time").toLocalDateTime());
                }
                list.add(d);
            }
        } catch (Exception e) {
            throw new RuntimeException("查询科室列表失败", e);
        }
        return list;
    }

    @Override
    public int update(Department department) {
        if (department == null || department.getId() == null) {
            return 0;
        }
        String sql = "UPDATE department SET dept_name = ?, location = ?, phone = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, department.getDeptName());
            ps.setString(2, department.getLocation());
            ps.setString(3, department.getPhone());
            ps.setInt(4, department.getId());
            return ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("更新科室失败", e);
        }
    }

    @Override
    public int countByDeptNameExcludingId(String deptName, Integer excludeId) {
        if (deptName == null || deptName.trim().isEmpty() || excludeId == null) {
            return 0;
        }
        String sql = "SELECT COUNT(*) FROM department WHERE dept_name = ? AND id <> ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, deptName.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("校验科室名称失败", e);
        }
        return 0;
    }
}
