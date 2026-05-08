package com.hospital.deptmodel;

/**
 * 门诊部门类（实验要求 6-2）：在部门基础上追加地址。
 */
public class OutpatientDept extends Dept {

    private String address;

    public OutpatientDept() {
        super();
    }

    /**
     * 编号、名称、类型、地址为参数的构造函数。
     */
    public OutpatientDept(int id, String name, String type, String address) {
        super(id, name, type);
        this.address = address;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return "OutpatientDept{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", description='" + description + '\'' +
                ", address='" + address + '\'' +
                '}';
    }
}
