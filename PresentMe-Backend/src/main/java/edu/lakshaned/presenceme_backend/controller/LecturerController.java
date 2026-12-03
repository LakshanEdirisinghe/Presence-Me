package edu.lakshaned.presenceme_backend.controller;

import edu.lakshaned.presenceme_backend.entity.Lecturer;
import edu.lakshaned.presenceme_backend.repository.LecturerRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import edu.lakshaned.presenceme_backend.dto.CreateQrRequest;
import edu.lakshaned.presenceme_backend.dto.CreateQrResponse;
import edu.lakshaned.presenceme_backend.service.AttendanceSessionService;
import jakarta.validation.Valid;

import java.util.List;
import edu.lakshaned.presenceme_backend.repository.DegreeRepository;
import edu.lakshaned.presenceme_backend.repository.SubjectRepository;

import edu.lakshaned.presenceme_backend.entity.Batch;
import edu.lakshaned.presenceme_backend.repository.BatchRepository;

@RestController
@RequestMapping("/api/lecturers")
public class LecturerController {

    private final AttendanceSessionService attendanceSessionService;
    private final DegreeRepository degreeRepository;
    private final LecturerRepository lecturerRepository;

    private final SubjectRepository subjectRepository;
    private final BatchRepository batchRepository;

    public LecturerController(
            LecturerRepository lecturerRepository,
            BatchRepository batchRepository,
            SubjectRepository subjectRepository,
            DegreeRepository degreeRepository,
            AttendanceSessionService attendanceSessionService
    ) {
        this.lecturerRepository = lecturerRepository;
        this.batchRepository = batchRepository;
        this.subjectRepository = subjectRepository;
        this.degreeRepository = degreeRepository;
        this.attendanceSessionService = attendanceSessionService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentLecturer(Authentication authentication) {

        String userId = authentication.getName();

        return lecturerRepository.findById(userId)
                .map(lecturer -> ResponseEntity.ok(lecturer))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/me/batches")
    public ResponseEntity<List<Batch>> getBatches() {

        List<Batch> batches = batchRepository.findAll();

        return ResponseEntity.ok(batches);
    }

    @GetMapping("/me/academic-years")
    public ResponseEntity<List<String>> getAcademicYears(
            Authentication authentication
    ) {

        String userId = authentication.getName();

        Lecturer lecturer = lecturerRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));

        List<String> academicYears =
                subjectRepository.findDistinctAcademicYearsByLecturerCode(
                        lecturer.getLecturerCode()
                );

        return ResponseEntity.ok(academicYears);
    }

    @GetMapping("/me/semesters")
    public ResponseEntity<List<Short>> getSemesters(
            @RequestParam String academicYear,
            Authentication authentication
    ) {
        String userId = authentication.getName();

        Lecturer lecturer = lecturerRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));

        List<Short> semesters =
                subjectRepository.findDistinctSemestersByLecturerCodeAndAcademicYear(
                        lecturer.getLecturerCode(),
                        academicYear
                );

        return ResponseEntity.ok(semesters);
    }

    @GetMapping("/me/degrees")
    public ResponseEntity<?> getDegrees(Authentication authentication) {

        String userId = authentication.getName();

        Lecturer lecturer = lecturerRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));

        return ResponseEntity.ok(
                degreeRepository.findDegreesByLecturerCode(
                        lecturer.getLecturerCode()
                )
        );
    }

    @GetMapping("/me/subjects")
    public ResponseEntity<?> getSubjects(
            @RequestParam String academicYear,
            @RequestParam Short semesterNo,
            @RequestParam String degreeCode,
            Authentication authentication
    ) {

        String userId = authentication.getName();

        Lecturer lecturer = lecturerRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Lecturer not found"));

        return ResponseEntity.ok(
                subjectRepository.findSubjectsForQr(
                        lecturer.getLecturerCode(),
                        academicYear,
                        semesterNo,
                        degreeCode
                )
        );
    }

    @PostMapping("/me/qr-sessions")
    public ResponseEntity<CreateQrResponse> createQrSession(
            @Valid @RequestBody CreateQrRequest request,
            Authentication authentication
    ) {

        CreateQrResponse response =
                attendanceSessionService.createSession(
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(response);
    }

}