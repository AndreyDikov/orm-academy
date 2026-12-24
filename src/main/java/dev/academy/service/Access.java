package dev.academy.service;

import dev.academy.entity.*;
import dev.academy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import static dev.academy.service.DomainException.*;
import static dev.academy.service.Records.get;

@Component
@RequiredArgsConstructor
class Access {
    private final UserRepository users;
    private final EnrollmentRepository enrollments;

    User requireRole(Long id, Role role) {
        User user = get(users, id, "пользователь");
        if (user.getRole() != role) throw forbidden("Требуется роль " + role);
        return user;
    }

    void owner(Course course, Long teacherId) {
        if (!course.getTeacher().getId().equals(teacherId)) {
            throw forbidden("Только преподаватель этого курса может выполнить действие");
        }
    }

    Enrollment registration(Long courseId, Long studentId) {
        return enrollments.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> missing("запись на курс"));
    }

    User member(Course course, Long studentId, boolean activeOnly) {
        User student = requireRole(studentId, Role.STUDENT);
        Enrollment e = enrollments.findByCourseIdAndStudentId(course.getId(), studentId)
                .orElseThrow(() -> forbidden("Сначала запишитесь на курс"));
        if (activeOnly && e.getStatus() != EnrollmentStatus.ACTIVE) {
            throw forbidden("Курс уже завершён");
        }
        return student;
    }
}
