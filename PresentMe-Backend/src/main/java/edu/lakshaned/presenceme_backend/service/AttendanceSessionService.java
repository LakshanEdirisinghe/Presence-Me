package edu.lakshaned.presenceme_backend.service;

import edu.lakshaned.presenceme_backend.dto.CreateQrRequest;
import edu.lakshaned.presenceme_backend.dto.CreateQrResponse;
import edu.lakshaned.presenceme_backend.entity.AttendanceSession;
import edu.lakshaned.presenceme_backend.entity.Lecturer;
import edu.lakshaned.presenceme_backend.repository.AttendanceSessionRepository;
import edu.lakshaned.presenceme_backend.repository.LecturerRepository;
import edu.lakshaned.presenceme_backend.repository.SubjectRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import jakarta.persistence.EntityManager;

@Service
public class AttendanceSessionService {
    private final EntityManager entityManager;
    private final AttendanceSessionRepository sessionRepository;
    private final LecturerRepository lecturerRepository;
    private final SubjectRepository subjectRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public AttendanceSessionService(
            AttendanceSessionRepository sessionRepository,
            LecturerRepository lecturerRepository,
            SubjectRepository subjectRepository,
            EntityManager entityManager
    ) {
        this.sessionRepository = sessionRepository;
        this.lecturerRepository = lecturerRepository;
        this.subjectRepository = subjectRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public CreateQrResponse createSession(
            String userId,
            CreateQrRequest request
    ) {

        // 1. Find authenticated lecturer
        Lecturer lecturer = lecturerRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("Lecturer not found"));

        // 2. Validate subject belongs to lecturer
        boolean validSubject = subjectRepository.existsBySubjectCodeAndLecturerCode(
                request.getSubjectCode(),
                lecturer.getLecturerCode()
        );

        if (!validSubject) {
            throw new IllegalArgumentException(
                    "Invalid subject for this lecturer"
            );
        }

        // 3. Validate lecture times
        if (!request.getLectureStartTime()
                .isBefore(request.getLectureEndTime())) {
            throw new IllegalArgumentException(
                    "Lecture end time must be after start time"
            );
        }

        // 4. Validate QR expiry
        if (!request.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "QR expiry must be in the future"
            );
        }

        // 5. Generate unique QR token (64 characters)
        String qrToken;

        do {
            byte[] tokenBytes = new byte[48];
            secureRandom.nextBytes(tokenBytes);

            qrToken = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(tokenBytes);

        } while (sessionRepository.findByQrToken(qrToken).isPresent());

        // 6. Create attendance session
        AttendanceSession session = new AttendanceSession();

        session.setLecturerCode(lecturer.getLecturerCode());
        session.setSubjectCode(request.getSubjectCode());
        session.setStudentListCode(request.getStudentListCode());
        session.setLectureStartTime(request.getLectureStartTime());
        session.setLectureEndTime(request.getLectureEndTime());
        session.setQrToken(qrToken);
        session.setExpiresAt(request.getExpiresAt());
        session.setSessionStatus(
                AttendanceSession.SessionStatus.ACTIVE
        );

        // 7. Save session
        AttendanceSession savedSession = sessionRepository.saveAndFlush(session);

        entityManager.refresh(savedSession);

        // 8. Return response
        return new CreateQrResponse(
                savedSession.getSessionId(),
                savedSession.getQrToken(),
                savedSession.getSubjectCode(),
                savedSession.getCreatedAt(),
                savedSession.getExpiresAt(),
                savedSession.getSessionStatus().name()
        );
    }
}