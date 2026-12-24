package dev.academy.repository;

import dev.academy.entity.QuizSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    List<QuizSubmission> findByQuizIdOrderById(Long quizId);
    List<QuizSubmission> findByStudentIdOrderById(Long studentId);
    boolean existsByQuizId(Long quizId);
}
