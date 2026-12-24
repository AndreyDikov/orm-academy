package dev.academy.repository;

import dev.academy.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByCourseIdAndStudentId(Long courseId, Long studentId);

    @EntityGraph(attributePaths = "student")
    List<Enrollment> findByCourseIdOrderById(Long courseId);

    @EntityGraph(attributePaths = "course")
    List<Enrollment> findByStudentIdOrderById(Long studentId);
}
