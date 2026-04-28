package com.app.model;

import java.sql.Timestamp;

public class Employee {
    private long id;
    private String employee_no;
    private String name;
    private String dept_code;
    private String group_name;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String factory_code;
    // Constructor kosong
    public Employee() {}

    // Constructor lengkap
    public Employee(long id, String employee_no, String name, String dept_code, String group_name, Timestamp createdAt, Timestamp updatedAt) {
        this.id = id;
        this.employee_no = employee_no;
        this.name = name;
        this.dept_code = dept_code;
        this.group_name = group_name;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.factory_code = factory_code;
    }

    // Getter & Setter
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getEmployeeNo() { return employee_no; }
    public void setEmployeeNo(String employee_no) { this.employee_no = employee_no; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDeptCode() { return dept_code; }
    public void setDeptCode(String dept_code) { this.dept_code = dept_code; }
    public String getGroupName() { return group_name; }
    public void setGroupName(String group_name) { this.group_name = group_name; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    public String getFactoryCode() { return factory_code; }
    public void setFactoryCode(String factory_code) { this.factory_code = factory_code; }
}