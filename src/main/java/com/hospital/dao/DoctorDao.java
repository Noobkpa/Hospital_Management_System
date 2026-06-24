package com.hospital.dao;

import com.hospital.entity.Doctor;

import java.util.List;

public interface DoctorDao {
    Doctor findById(Integer id);

    List<Doctor> findByDepartmentId(Integer deptId);

    List<Doctor> findByDepartmentIdWithEmail(Integer deptId);

    /**
     * 按登录名查询（不含口令校验）。
     */
    Doctor findByUsername(String username);

    /**
     * 登录校验：用户名 + 明文密码，成功返回实体，失败返回 null。
     */
    Doctor login(String username, String password);
}
