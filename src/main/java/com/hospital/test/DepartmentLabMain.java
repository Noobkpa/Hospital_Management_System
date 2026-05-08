package com.hospital.test;

import com.hospital.deptmodel.Hospital;
import com.hospital.deptmodel.InpatientDept;
import com.hospital.deptmodel.OutpatientDept;

/**
 * 实验要求 7：在 main 中演示抽象部门体系与 {@link Hospital} 静态管理。
 * <p>
 * 运行方式（项目根目录）：
 * <pre>
 *   mvn -q exec:java -Dexec.mainClass=com.hospital.test.DepartmentLabMain
 * </pre>
 * 或在 IDE 中直接运行本类。
 * <p>
 * 说明：本演示为内存对象模型，与 MySQL 中 {@code department} 表及挂号业务无冲突。
 */
public final class DepartmentLabMain {

    private DepartmentLabMain() {
    }

    public static void main(String[] args) {
        System.out.println("===== 实验 6/7：科室部门抽象类 + Hospital 静态管理演示 =====\n");

        // 1) 创建若干门诊与住院部门对象实例
        OutpatientDept op1 = new OutpatientDept(101, "内科门诊", "门诊", "门诊楼 2F");
        op1.setDescription("常见病诊疗");
        OutpatientDept op2 = new OutpatientDept(102, "外科门诊", "门诊", "门诊楼 3F");
        op2.setDescription("换药与复查");

        InpatientDept ip1 = new InpatientDept(201, "心内科住院", "住院", "A 病区 3 层");
        ip1.setDescription("心血管住院观察");
        InpatientDept ip2 = new InpatientDept(202, "骨科住院", "住院", "B 病区 5 层");
        ip2.setDescription("术后康复");

        System.out.println("【步骤 1】已创建门诊科室 2 个、住院科室 2 个（尚未加入医院集合）。\n");

        // 2) 按照科室类型将科室添加到医院对应部门集合中
        Hospital.addDept(op1);
        Hospital.addDept(op2);
        Hospital.addDept(ip1);
        Hospital.addDept(ip2);
        System.out.println("【步骤 2】已按类型将科室加入 Hospital 对应集合。\n");

        // 3) 按照科室类型以及科室 id 在医院对应部门集合中移除指定部门
        boolean r1 = Hospital.delDept("门诊", 102);
        boolean r2 = Hospital.delDept("住院", 201);
        System.out.println("【步骤 3】按类型与 id 移除：门诊 id=102 → " + (r1 ? "成功" : "失败")
                + "；住院 id=201 → " + (r2 ? "成功" : "失败"));
        System.out.println();

        // 4) 展示医院当前所有部门
        System.out.println("【步骤 4】展示医院当前所有部门：");
        Hospital.showDept();

        System.out.println("演示结束。");
    }
}
