package dev.academy.web;

import dev.academy.dto.Requests.*;
import dev.academy.dto.Views.*;
import dev.academy.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService service;

    @PostMapping("/courses/{courseId}/enrollments/{studentId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Registration enroll(@PathVariable Long courseId, @PathVariable Long studentId) {
        return service.enroll(courseId, studentId);
    }

    @PatchMapping("/courses/{courseId}/enrollments/{studentId}")
    public Registration changeStatus(@PathVariable Long courseId, @PathVariable Long studentId, @Valid @RequestBody Status data) {
        return service.changeStatus(courseId, studentId, data);
    }

    @DeleteMapping("/courses/{courseId}/enrollments/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsubscribe(@PathVariable Long courseId, @PathVariable Long studentId) {
        service.unsubscribe(courseId, studentId);
    }

    @GetMapping("/courses/{courseId}/students")
    public List<Registration> students(@PathVariable Long courseId) {
        return service.students(courseId);
    }

    @GetMapping("/users/{studentId}/courses")
    public List<Registration> courses(@PathVariable Long studentId) {
        return service.courses(studentId);
    }

    @GetMapping("/courses/{courseId}/reviews")
    public List<Comment> reviews(@PathVariable Long courseId) {
        return service.reviews(courseId);
    }

    @PostMapping("/courses/{courseId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public Comment review(@PathVariable Long courseId, @Valid @RequestBody Review data) {
        return service.review(courseId, data);
    }

    @PutMapping("/reviews/{id}")
    public Comment editReview(@PathVariable Long id, @Valid @RequestBody Review data) {
        return service.editReview(id, data);
    }

    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable Long id) {
        service.deleteReview(id);
    }
}
