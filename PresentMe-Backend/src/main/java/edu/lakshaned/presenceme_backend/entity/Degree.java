package edu.lakshaned.presenceme_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "DEGREE")
public class Degree {

    @Id
    @Column(name = "degree_code", length = 20)
    private String degreeCode;

    @Column(name = "degree_name", length = 100, nullable = false)
    private String degreeName;

    @Column(name = "department_code", length = 20, nullable = false)
    private String departmentCode;

    public String getDegreeCode() {
        return degreeCode;
    }

    public void setDegreeCode(String degreeCode) {
        this.degreeCode = degreeCode;
    }

    public String getDegreeName() {
        return degreeName;
    }

    public void setDegreeName(String degreeName) {
        this.degreeName = degreeName;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }
}