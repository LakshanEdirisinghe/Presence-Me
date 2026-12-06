package edu.lakshaned.presenceme_backend.repository;

import edu.lakshaned.presenceme_backend.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, String> {

    @Query(value = """
            SELECT DISTINCT student_list_code
            FROM STUDENT
            WHERE batch_ID = :batchId
              AND degree_code = :degreeCode
            """, nativeQuery = true)
    List<String> findStudentListCodes(
            @Param("batchId") String batchId,
            @Param("degreeCode") String degreeCode
    );
}