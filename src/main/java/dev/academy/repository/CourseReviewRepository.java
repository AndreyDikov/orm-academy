package dev.academy.repository;

import dev.academy.entity.CourseReview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
    List<CourseReview> findByCourseIdOrderById(Long courseId);
}
