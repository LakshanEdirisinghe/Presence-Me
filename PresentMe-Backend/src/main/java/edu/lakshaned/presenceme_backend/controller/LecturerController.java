package edu.lakshaned.presenceme_backend.controller;

import edu.lakshaned.presenceme_backend.entity.Lecturer;
import edu.lakshaned.presenceme_backend.repository.LecturerRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import edu.lakshaned.presenceme_backend.entity.Batch;
import edu.lakshaned.presenceme_backend.repository.BatchRepository;

@RestController
@RequestMapping("/api/lecturers")
public class LecturerController {

    private final LecturerRepository lecturerRepository;
    private final BatchRepository batchRepository;

    public LecturerController(
            LecturerRepository lecturerRepository,
            BatchRepository batchRepository
    ) {
        this.lecturerRepository = lecturerRepository;
        this.batchRepository = batchRepository;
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

}