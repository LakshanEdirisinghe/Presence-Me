package edu.lakshaned.presenceme_backend.repository;

import edu.lakshaned.presenceme_backend.entity.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttendanceSessionRepository
        extends JpaRepository<AttendanceSession, Long> {

    Optional<AttendanceSession> findByQrToken(String qrToken);

    List<AttendanceSession> findByLecturerCodeOrderByCreatedAtDesc(
            String lecturerCode
    );
}