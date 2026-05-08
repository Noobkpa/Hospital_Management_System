package com.hospital.dao;

import com.hospital.entity.Department;

import java.util.List;

public interface DepartmentDao {
    Department findById(Integer id);

    List<Department> findAll();

    /**
     * 更新科室信息（按主键）。
     *
     * @return 影响行数
     */
    int update(Department department);

    /**
     * 统计除 {@code excludeId} 外，是否已有同名科室（用于唯一约束校验）。
     */
    int countByDeptNameExcludingId(String deptName, Integer excludeId);
}
