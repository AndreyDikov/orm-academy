package dev.academy.dto;

import dev.academy.entity.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public final class Requests {
    private Requests() {}

    public record Person(@NotBlank @Size(max = 255) String name,
                         @NotBlank @Email @Size(max = 255) String email, @NotNull Role role) {}
    public record Details(@Size(max = 5000) String bio, @Size(max = 2048) @org.hibernate.validator.constraints.URL String avatarUrl) {}
    public record Name(@NotBlank @Size(max = 255) String name) {}
    public record CourseData(@NotBlank @Size(max = 255) String title, @Size(max = 10000) String description,
                             @NotNull @Positive Long teacherId, @NotNull @Positive Long categoryId,
                             LocalDate startDate, Set<@NotNull @Positive Long> tagIds) {}
    public record ModuleData(@NotBlank @Size(max = 255) String title, @Positive int orderIndex,
                             @Size(max = 10000) String description) {}
    public record LessonData(@NotBlank @Size(max = 255) String title, @NotBlank @Size(max = 100000) String content,
                             @Size(max = 2048) @org.hibernate.validator.constraints.URL String videoUrl, Instant scheduledAt) {}
    public record Task(@NotNull @Positive Long teacherId, @NotBlank @Size(max = 255) String title,
                       @NotBlank @Size(max = 20000) String description, Instant dueDate, @Positive int maxScore) {}
    public record Work(@NotNull @Positive Long studentId, @NotBlank @Size(max = 50000) String content) {}
    public record Grade(@NotNull @Positive Long teacherId, @NotNull @PositiveOrZero Integer score,
                        @Size(max = 5000) String feedback) {}
    public record Option(@NotBlank @Size(max = 2000) String text, @NotNull Boolean correct) {}
    public record Item(@NotBlank @Size(max = 5000) String text, @NotNull QuestionType type,
                       @Size(min = 2, max = 20) @NotNull List<@NotNull @Valid Option> options) {}
    public record TestData(@NotNull @Positive Long teacherId, @NotBlank @Size(max = 255) String title,
                           @NotEmpty @Size(max = 100) List<@NotNull @Valid Item> questions) {}
    public record Answer(@NotNull @Positive Long questionId,
                         @NotEmpty Set<@NotNull @Positive Long> optionIds) {}
    public record Attempt(@NotNull @Positive Long studentId,
                          @NotEmpty @Size(max = 100) List<@NotNull @Valid Answer> answers) {}
    public record Review(@NotNull @Positive Long studentId, @Min(1) @Max(5) int rating, @Size(max = 5000) String comment) {}
    public record Status(@NotNull EnrollmentStatus status) {}
}
