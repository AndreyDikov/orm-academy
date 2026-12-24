package dev.academy.repository;

import dev.academy.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
    List<Submission> findByAssignmentIdOrderById(Long assignmentId);
    List<Submission> findByStudentIdOrderById(Long studentId);
    boolean existsByAssignmentIdAndScoreGreaterThan(Long assignmentId, int score);
}
