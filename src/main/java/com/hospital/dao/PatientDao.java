package com.hospital.dao;

import com.hospital.entity.Patient;

public interface PatientDao {
    Patient findById(Integer id);

    Patient findByIdCard(String idCard);

    Patient findByUsername(String username);

    /**
     * 登录校验：用户名 + 明文密码。
     */
    Patient login(String username, String password);

    /**
     * 新增病人（控制台挂号等场景，可不填 username/password）。
     */
    int save(Patient patient);

    /**
     * 病人注册：要求 {@link Patient#getUsername()}、{@link Patient#getPassword()} 明文非空，
     * 内部写入 password_hash。
     */
    int register(Patient patient);
}
