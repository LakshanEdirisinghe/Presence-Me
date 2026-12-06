package edu.lakshaned.presenceme_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class CreateQrRequest {

    @NotBlank
    private String subjectCode;

    @NotBlank
    private String studentListCode;

    @NotNull
    private LocalTime lectureStartTime;

    @NotNull
    private LocalTime lectureEndTime;

    @NotNull
    private LocalDateTime expiresAt;

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getStudentListCode() {
        return studentListCode;
    }

    public void setStudentListCode(String studentListCode) {
        this.studentListCode = studentListCode;
    }

    public LocalTime getLectureStartTime() {
        return lectureStartTime;
    }

    public void setLectureStartTime(LocalTime lectureStartTime) {
        this.lectureStartTime = lectureStartTime;
    }

    public LocalTime getLectureEndTime() {
        return lectureEndTime;
    }

    public void setLectureEndTime(LocalTime lectureEndTime) {
        this.lectureEndTime = lectureEndTime;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}