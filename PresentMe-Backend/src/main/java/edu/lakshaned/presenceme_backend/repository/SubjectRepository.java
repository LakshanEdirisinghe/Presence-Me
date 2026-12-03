package edu.lakshaned.presenceme_backend.repository;

import edu.lakshaned.presenceme_backend.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, String> {

    @Query("SELECT DISTINCT s.academicYear FROM Subject s WHERE s.lecturerCode = :lecturerCode ORDER BY s.academicYear")
    List<String> findDistinctAcademicYearsByLecturerCode(
            @Param("lecturerCode") String lecturerCode
    );

    @Query("SELECT DISTINCT s.semesterNo FROM Subject s " +
            "WHERE s.lecturerCode = :lecturerCode " +
            "AND s.academicYear = :academicYear " +
            "ORDER BY s.semesterNo")
    List<Short> findDistinctSemestersByLecturerCodeAndAcademicYear(
            @Param("lecturerCode") String lecturerCode,
            @Param("academicYear") String academicYear
    );

    @Query(value = """
    SELECT DISTINCT s.*
    FROM SUBJECT s
    INNER JOIN SUBJECT_OF_DEGREE sod
        ON s.subject_code = sod.subject_code
    WHERE s.lecturer_code = :lecturerCode
      AND s.academic_year = :academicYear
      AND s.semester_no = :semesterNo
      AND sod.degree_code = :degreeCode
    ORDER BY s.subject_name
    """, nativeQuery = true)
    List<Subject> findSubjectsForQr(
            @Param("lecturerCode") String lecturerCode,
            @Param("academicYear") String academicYear,
            @Param("semesterNo") Short semesterNo,
            @Param("degreeCode") String degreeCode
    );

    boolean existsBySubjectCodeAndLecturerCode(
            String subjectCode,
            String lecturerCode
    );
}