package dev.academy.service;

import dev.academy.dto.Requests.*;
import dev.academy.dto.Views.*;
import dev.academy.entity.*;
import dev.academy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static dev.academy.service.DomainException.*;
import static dev.academy.service.Records.*;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollments;
    private final CourseRepository courses;
    private final CourseReviewRepository reviews;
    private final Access access;

    @Transactional
    public Registration enroll(Long courseId, Long studentId) {
        Course course = get(courses, courseId, "курс");
        User student = access.requireRole(studentId, Role.STUDENT);
        if (enrollments.findByCourseIdAndStudentId(courseId, studentId).isPresent()) {
            throw conflict("Студент уже записан на курс");
        }
        Enrollment e = new Enrollment();
        e.setStudent(student);
        e.setCourse(course);
        return Mapper.registration(enrollments.save(e));
    }

    @Transactional
    public Registration changeStatus(Long courseId, Long studentId, Status data) {
        Enrollment e = access.registration(courseId, studentId);
        e.setStatus(data.status());
        return Mapper.registration(e);
    }

    @Transactional
    public void unsubscribe(Long courseId, Long studentId) {
        enrollments.delete(access.registration(courseId, studentId));
    }

    public List<Registration> students(Long courseId) {
        get(courses, courseId, "курс");
        return enrollments.findByCourseIdOrderById(courseId).stream().map(Mapper::registration).toList();
    }

    public List<Registration> courses(Long studentId) {
        access.requireRole(studentId, Role.STUDENT);
        return enrollments.findByStudentIdOrderById(studentId).stream().map(Mapper::registration).toList();
    }

    public List<Comment> reviews(Long courseId) {
        get(courses, courseId, "курс");
        return reviews.findByCourseIdOrderById(courseId).stream().map(Mapper::review).toList();
    }

    @Transactional
    public Comment review(Long courseId, Review data) {
        Course course = get(courses, courseId, "курс");
        CourseReview review = new CourseReview();
        review.setCourse(course);
        review.setStudent(access.member(course, data.studentId(), false));
        review.setRating(data.rating());
        review.setComment(data.comment());
        return Mapper.review(reviews.save(review));
    }

    @Transactional
    public Comment editReview(Long id, Review data) {
        CourseReview review = get(reviews, id, "отзыв");
        if (!review.getStudent().getId().equals(data.studentId())) throw forbidden("Другой автор отзыва");
        review.setRating(data.rating());
        review.setComment(data.comment());
        return Mapper.review(review);
    }

    @Transactional
    public void deleteReview(Long id) {
        remove(reviews, id, "отзыв");
    }
}
