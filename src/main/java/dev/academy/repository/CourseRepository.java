package dev.academy.repository;

import dev.academy.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    @EntityGraph(attributePaths = {"teacher", "category", "tags"})
    List<Course> findAllByOrderById();

    @Query("select distinct c from Course c left join fetch c.modules where c.id = :id")
    Optional<Course> findWithModulesById(Long id);
}
