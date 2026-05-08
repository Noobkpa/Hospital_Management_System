package com.hospital.deptmodel;

/**
 * 抽象部门类（实验要求 6-1）：编号、名称、类型、描述。
 */
public abstract class Dept {

    protected int id;
    protected String name;
    /** 门诊 / 住院 */
    protected String type;
    protected String description;

    public Dept() {
    }

    /**
     * 以上述前三个属性为参数的构造函数（描述可后续通过 setter 设置）。
     */
    public Dept(int id, String name, String type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
