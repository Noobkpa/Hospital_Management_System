package com.hospital.deptmodel;

import java.util.ArrayList;
import java.util.List;

/**
 * 医院管理类（实验要求 6-4）：用集合管理门诊 / 住院科室；方法均为静态方法。
 */
public final class Hospital {

    private static final List<OutpatientDept> OUTPATIENT_DEPTS = new ArrayList<>();
    private static final List<InpatientDept> INPATIENT_DEPTS = new ArrayList<>();

    private Hospital() {
    }

    /**
     * 按科室具体类型加入对应集合（门诊 → 门诊列表，住院 → 住院列表）。
     */
    public static void addDept(Dept dept) {
        if (dept == null) {
            return;
        }
        if (dept instanceof OutpatientDept) {
            OUTPATIENT_DEPTS.add((OutpatientDept) dept);
        } else if (dept instanceof InpatientDept) {
            INPATIENT_DEPTS.add((InpatientDept) dept);
        }
    }

    /**
     * 按科室类型与编号从对应集合中移除。
     *
     * @param type 门诊 或 住院（与 {@link Dept#getType()} 一致）
     * @param id   科室编号
     * @return 是否移除成功
     */
    public static boolean delDept(String type, int id) {
        if (type == null) {
            return false;
        }
        if ("门诊".equals(type)) {
            return OUTPATIENT_DEPTS.removeIf(d -> d.getId() == id);
        }
        if ("住院".equals(type)) {
            return INPATIENT_DEPTS.removeIf(d -> d.getId() == id);
        }
        return false;
    }

    /**
     * 控制台展示当前医院所有科室（门诊、住院分区打印）。
     */
    public static void showDept() {
        System.out.println("========== 当前医院科室（内存模型，与 Web 库表无关）==========");
        System.out.println("----- 门诊科室（共 " + OUTPATIENT_DEPTS.size() + " 个）-----");
        for (OutpatientDept d : OUTPATIENT_DEPTS) {
            System.out.println(d);
        }
        System.out.println("----- 住院科室（共 " + INPATIENT_DEPTS.size() + " 个）-----");
        for (InpatientDept d : INPATIENT_DEPTS) {
            System.out.println(d);
        }
        System.out.println("============================================================");
    }
}
