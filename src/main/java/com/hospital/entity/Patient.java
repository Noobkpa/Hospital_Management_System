package com.hospital.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Patient {
    private Integer id;
    private String patientName;
    private String username;
    /** 对应列 password_hash */
    private String passwordHash;
    /** 明文口令（不入库），与表单 name="password" 对应 */
    private String password;
    private String gender;
    private String idCard;
    private String phone;
    private LocalDate birthday;
    private LocalDateTime createTime;

    public Patient() {
    }

    public Patient(Integer id, String patientName, String username, String passwordHash, String gender, String idCard,
                   String phone, LocalDate birthday, LocalDateTime createTime) {
        this.id = id;
        this.patientName = patientName;
        this.username = username;
        this.passwordHash = passwordHash;
        this.gender = gender;
        this.idCard = idCard;
        this.phone = phone;
        this.birthday = birthday;
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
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

    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Patient{" +
                "id=" + id +
                ", patientName='" + patientName + '\'' +
                ", username='" + username + '\'' +
                ", gender='" + gender + '\'' +
                ", idCard='" + idCard + '\'' +
                ", phone='" + phone + '\'' +
                ", birthday=" + birthday +
                ", createTime=" + createTime +
                '}';
    }
}
