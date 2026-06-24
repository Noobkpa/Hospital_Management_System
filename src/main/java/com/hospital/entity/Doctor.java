package com.hospital.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Doctor {
    private Integer id;
    private String doctorName;
    /** 登录用户名，对应列 username */
    private String username;
    /** 对应列 password_hash，仅存 BCrypt 哈希 */
    private String passwordHash;
    /**
     * 明文口令（不入库）。登录/修改密码时由页面或 Service 设置，
     * 与实验要求中的「password」表单项对应；入库请使用 passwordHash。
     */
    private String password;
    private String gender;
    private String title;
    private Integer deptId;
    private String specialty;
    private String email;
    private BigDecimal regFee;
    private LocalDateTime createTime;

    public Doctor() {
    }

    public Doctor(Integer id, String doctorName, String username, String passwordHash, String gender, String title,
                  Integer deptId, String specialty, String email, BigDecimal regFee, LocalDateTime createTime) {
        this.id = id;
        this.doctorName = doctorName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.gender = gender;
        this.title = title;
        this.deptId = deptId;
        this.specialty = specialty;
        this.email = email;
        this.regFee = regFee;
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getDeptId() {
        return deptId;
    }

    public void setDeptId(Integer deptId) {
        this.deptId = deptId;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getRegFee() {
        return regFee;
    }

    public void setRegFee(BigDecimal regFee) {
        this.regFee = regFee;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Doctor{" +
                "id=" + id +
                ", doctorName='" + doctorName + '\'' +
                ", username='" + username + '\'' +
                ", gender='" + gender + '\'' +
                ", title='" + title + '\'' +
                ", deptId=" + deptId +
                ", specialty='" + specialty + '\'' +
                ", email='" + email + '\'' +
                ", regFee=" + regFee +
                ", createTime=" + createTime +
                '}';
    }
}
