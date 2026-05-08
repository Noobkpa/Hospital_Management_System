package com.hospital.deptmodel;

/**
 * 住院部门类（实验要求 6-3）：在部门基础上追加病区。
 */
public class InpatientDept extends Dept {

    /** 病区 */
    private String ward;

    public InpatientDept() {
        super();
    }

    /**
     * 编号、名称、类型、病区为参数的构造函数。
     */
    public InpatientDept(int id, String name, String type, String ward) {
        super(id, name, type);
        this.ward = ward;
    }

    public String getWard() {
        return ward;
    }

    public void setWard(String ward) {
        this.ward = ward;
    }

    @Override
    public String toString() {
        return "InpatientDept{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", description='" + description + '\'' +
                ", ward='" + ward + '\'' +
                '}';
    }
}
