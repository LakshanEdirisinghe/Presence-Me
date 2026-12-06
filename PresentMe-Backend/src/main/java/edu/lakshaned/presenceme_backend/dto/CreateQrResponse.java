package edu.lakshaned.presenceme_backend.dto;

import java.time.LocalDateTime;

public class CreateQrResponse {

    private Long sessionId;
    private String qrToken;
    private String subjectCode;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private String sessionStatus;

    public CreateQrResponse(
            Long sessionId,
            String qrToken,
            String subjectCode,
            LocalDateTime createdAt,
            LocalDateTime expiresAt,
            String sessionStatus
    ) {
        this.sessionId = sessionId;
        this.qrToken = qrToken;
        this.subjectCode = subjectCode;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.sessionStatus = sessionStatus;
    }

    public Long getSessionId() {
        return sessionId;
    }

    public String getQrToken() {
        return qrToken;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public String getSessionStatus() {
        return sessionStatus;
    }
}