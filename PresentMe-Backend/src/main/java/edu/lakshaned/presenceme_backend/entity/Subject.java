package edu.lakshaned.presenceme_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "SUBJECT")
public class Subject {

    @Id
    @Column(name = "subject_code", length = 20)
    private String subjectCode;

    @Column(name = "subject_name", length = 100, nullable = false)
    private String subjectName;

    @Column(name = "academic_year", length = 9, nullable = false)
    private String academicYear;

    @JdbcTypeCode(SqlTypes.TINYINT)
    @Column(name = "semester_no", nullable = false)
    private Short semesterNo;

    @Column(name = "lecturer_code", length = 30, nullable = false)
    private String lecturerCode;

    @Column(name = "credits", precision = 3, scale = 1)
    private BigDecimal credits;


    // Getters and Setters

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public Short getSemesterNo() {
        return semesterNo;
    }

    public void setSemesterNo(Short semesterNo) {
        this.semesterNo = semesterNo;
    }

    public String getLecturerCode() {
        return lecturerCode;
    }

    public void setLecturerCode(String lecturerCode) {
        this.lecturerCode = lecturerCode;
    }

    public BigDecimal getCredits() {
        return credits;
    }

    public void setCredits(BigDecimal credits) {
        this.credits = credits;
    }
}