package com.hospital.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class RegistrationRecord {
    private Integer id;
    private String registrationNo;
    private Integer patientId;
    private Integer doctorId;
    private Integer deptId;
    private LocalDate visitDate;
    private String period;
    private BigDecimal sourceFee;
    private String status;
    private String remark;
    private LocalDateTime createTime;

    public RegistrationRecord() {
    }

    public RegistrationRecord(Integer id, String registrationNo, Integer patientId, Integer doctorId, Integer deptId,
                              LocalDate visitDate, String period, BigDecimal sourceFee, String status,
                              String remark, LocalDateTime createTime) {
        this.id = id;
        this.registrationNo = registrationNo;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.deptId = deptId;
        this.visitDate = visitDate;
        this.period = period;
        this.sourceFee = sourceFee;
        this.status = status;
        this.remark = remark;
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRegistrationNo() {
        return registrationNo;
    }

    public void setRegistrationNo(String registrationNo) {
        this.registrationNo = registrationNo;
    }

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public Integer getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Integer doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getDeptId() {
        return deptId;
    }

    public void setDeptId(Integer deptId) {
        this.deptId = deptId;
    }

    public LocalDate getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(LocalDate visitDate) {
        this.visitDate = visitDate;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public BigDecimal getSourceFee() {
        return sourceFee;
    }

    public void setSourceFee(BigDecimal sourceFee) {
        this.sourceFee = sourceFee;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "RegistrationRecord{" +
                "id=" + id +
                ", registrationNo='" + registrationNo + '\'' +
                ", patientId=" + patientId +
                ", doctorId=" + doctorId +
                ", deptId=" + deptId +
                ", visitDate=" + visitDate +
                ", period='" + period + '\'' +
                ", sourceFee=" + sourceFee +
                ", status='" + status + '\'' +
                ", remark='" + remark + '\'' +
                ", createTime=" + createTime +
                '}';
    }
}
