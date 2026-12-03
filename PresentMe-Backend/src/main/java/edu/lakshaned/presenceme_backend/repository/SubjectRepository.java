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
}