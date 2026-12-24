package dev.academy.service;

import dev.academy.dto.Views.*;
import dev.academy.entity.*;
import java.util.Comparator;

final class Mapper {
    private Mapper() {}

    static PersonView person(User u) {
        return new PersonView(u.getId(), u.getName(), u.getEmail(), u.getRole());
    }

    static ProfileView profile(Profile p) {
        return new ProfileView(p.getId(), p.getUser().getId(), p.getBio(), p.getAvatarUrl());
    }

    static Label user(User u) {
        return new Label(u.getId(), u.getName());
    }

    static Label tag(Tag t) {
        return new Label(t.getId(), t.getName());
    }

    static Label category(Category c) {
        return new Label(c.getId(), c.getName());
    }

    static CourseCard card(Course c) {
        var tags = c.getTags().stream().map(Mapper::tag).sorted(Comparator.comparing(Label::name)).toList();
        return new CourseCard(c.getId(), c.getTitle(), c.getDescription(), user(c.getTeacher()),
                category(c.getCategory()), c.getStartDate(), tags);
    }

    static CourseView course(Course c) {
        return new CourseView(card(c), c.getModules().stream().map(Mapper::module).toList());
    }

    static ModuleView module(CourseModule m) {
        Quiz quiz = m.getQuiz();
        return new ModuleView(m.getId(), m.getTitle(), m.getOrderIndex(), m.getDescription(),
                m.getLessons().stream().map(Mapper::lesson).toList(),
                quiz == null ? null : new Label(quiz.getId(), quiz.getTitle()));
    }

    static LessonView lesson(Lesson l) {
        return new LessonView(l.getId(), l.getTitle(), l.getContent(), l.getVideoUrl(), l.getScheduledAt(),
                l.getAssignments().stream().map(Mapper::task).toList());
    }

    static TaskView task(Assignment a) {
        return new TaskView(a.getId(), a.getTitle(), a.getDescription(), a.getDueDate(), a.getMaxScore());
    }

    static Registration registration(Enrollment e) {
        Course c = e.getCourse();
        return new Registration(e.getId(), new Label(c.getId(), c.getTitle()), user(e.getStudent()),
                e.getEnrollDate(), e.getStatus());
    }

    static Solution solution(Submission s) {
        Assignment a = s.getAssignment();
        return new Solution(s.getId(), new Label(a.getId(), a.getTitle()), user(s.getStudent()),
                s.getContent(), s.getSubmittedAt(), s.getScore(), s.getFeedback());
    }

    static TestView quiz(Quiz q) {
        return new TestView(q.getId(), q.getTitle(), q.getQuestions().stream().map(Mapper::question).toList());
    }

    private static QuestionView question(Question q) {
        return new QuestionView(q.getId(), q.getText(), q.getType(), q.getOptions().stream()
                .map(o -> new OptionView(o.getId(), o.getText())).toList());
    }

    static Result result(QuizSubmission s) {
        Quiz q = s.getQuiz();
        return new Result(s.getId(), new Label(q.getId(), q.getTitle()), user(s.getStudent()), s.getScore(), s.getTakenAt());
    }

    static Comment review(CourseReview r) {
        return new Comment(r.getId(), r.getCourse().getId(), user(r.getStudent()), r.getRating(), r.getComment(), r.getCreatedAt());
    }
}
