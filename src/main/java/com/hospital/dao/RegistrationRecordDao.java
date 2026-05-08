package com.hospital.dao;

import com.hospital.dto.DoctorRegistrationRow;
import com.hospital.entity.RegistrationRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface RegistrationRecordDao {
    int save(RegistrationRecord record);

    List<RegistrationRecord> findByDoctorId(Integer doctorId);

    List<RegistrationRecord> findByPatientId(Integer patientId);

    List<RegistrationRecord> findByVisitDate(LocalDate visitDate);

    Map<String, Integer> countByDepartmentOnDate(LocalDate visitDate);

    /**
     * 本科室挂号记录多条件查询（动态 SQL）。
     * <ul>
     *   <li>{@code deptId}：强制条件，仅返回该科室记录。</li>
     *   <li>{@code visitDate}：可选；合法 yyyy-MM-dd 时按就诊日精确匹配。</li>
     *   <li>{@code patientName}：可选；模糊匹配病人姓名。</li>
     *   <li>{@code registrationNo}：可选；模糊匹配挂号单号。</li>
     *   <li>{@code doctorName}：可选；模糊匹配接诊医生姓名。</li>
     *   <li>{@code period}：可选；与 {@code registration_record.period} 精确一致（如时段档）。</li>
     *   <li>{@code status}：可选；与 {@code registration_record.status} 精确一致。</li>
     * </ul>
     */
    List<DoctorRegistrationRow> findByCondition(Integer deptId, String visitDate, String patientName,
                                                String registrationNo, String doctorName, String period, String status);
}
