package edu.lakshaned.presenceme_backend.repository;

import edu.lakshaned.presenceme_backend.entity.Degree;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DegreeRepository extends JpaRepository<Degree, String> {

    @Query(value = """
        SELECT DISTINCT d.*
        FROM DEGREE d
        INNER JOIN SUBJECT_OF_DEGREE sod
            ON d.degree_code = sod.degree_code
        INNER JOIN SUBJECT s
            ON sod.subject_code = s.subject_code
        WHERE s.lecturer_code = :lecturerCode
        ORDER BY d.degree_name
        """, nativeQuery = true)
    List<Degree> findDegreesByLecturerCode(
            @Param("lecturerCode") String lecturerCode
    );
}