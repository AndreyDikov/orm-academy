package dev.academy.dto;

import dev.academy.entity.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class Views {
    private Views() {}

    public record PersonView(Long id, String name, String email, Role role) {}
    public record ProfileView(Long id, Long userId, String bio, String avatarUrl) {}
    public record Label(Long id, String name) {}
    public record CourseCard(Long id, String title, String description, Label teacher, Label category,
                             LocalDate startDate, List<Label> tags) {}
    public record CourseView(CourseCard course, List<ModuleView> modules) {}
    public record ModuleView(Long id, String title, int orderIndex, String description, List<LessonView> lessons, Label quiz) {}
    public record LessonView(Long id, String title, String content, String videoUrl, Instant scheduledAt, List<TaskView> assignments) {}
    public record TaskView(Long id, String title, String description, Instant dueDate, int maxScore) {}
    public record Registration(Long id, Label course, Label student, LocalDate enrollDate, EnrollmentStatus status) {}
    public record Solution(Long id, Label assignment, Label student, String content, Instant submittedAt, Integer score, String feedback) {}
    public record TestView(Long id, String title, List<QuestionView> questions) {}
    public record QuestionView(Long id, String text, QuestionType type, List<OptionView> options) {}
    public record OptionView(Long id, String text) {}
    public record Result(Long id, Label quiz, Label student, int score, Instant takenAt) {}
    public record Comment(Long id, Long courseId, Label student, int rating, String comment, Instant createdAt) {}
}
