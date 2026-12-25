package com.certed.trainerbackend.dto;

import com.certed.trainerbackend.entity.DepartmentStatus;

public class DepartmentRequest {

    private String departmentName;
    private String description;
    private String remark;
    private DepartmentStatus status;

    public DepartmentRequest() {
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public DepartmentStatus getStatus() {
        return status;
    }

    public void setStatus(DepartmentStatus status) {
        this.status = status;
    }
}