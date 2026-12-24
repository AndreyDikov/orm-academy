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
public class AssignmentService {
    private final LessonRepository lessons;
    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final Access access;

    public TaskView assignment(Long id) {
        return Mapper.task(get(assignments, id, "задание"));
    }

    @Transactional
    public TaskView create(Long lessonId, Task input) {
        Assignment assignment = new Assignment();
        assignment.setLesson(get(lessons, lessonId, "урок"));
        return write(assignment, input);
    }

    @Transactional
    public TaskView edit(Long id, Task input) {
        Assignment assignment = get(assignments, id, "задание");
        if (submissions.existsByAssignmentIdAndScoreGreaterThan(id, input.maxScore())) {
            throw conflict("Максимум ниже уже выставленной оценки");
        }
        return write(assignment, input);
    }

    private TaskView write(Assignment assignment, Task input) {
        access.owner(courseOf(assignment), input.teacherId());
        assignment.setTitle(input.title().strip());
        assignment.setDescription(input.description());
        assignment.setMaxScore(input.maxScore());
        assignment.setDueDate(input.dueDate());
        return Mapper.task(assignments.save(assignment));
    }

    @Transactional
    public void delete(Long id, Long teacherId) {
        Assignment assignment = get(assignments, id, "задание");
        access.owner(courseOf(assignment), teacherId);
        assignments.delete(assignment);
    }

    @Transactional
    public Solution submit(Long id, Work input) {
        Assignment assignment = get(assignments, id, "задание");
        User student = access.member(courseOf(assignment), input.studentId(), true);
        if (submissions.existsByAssignmentIdAndStudentId(id, input.studentId())) {
            throw conflict("Решение уже отправлено");
        }
        Submission submission = new Submission();
        if (assignment.getDueDate() != null && submission.getSubmittedAt().isAfter(assignment.getDueDate())) {
            throw conflict("Срок сдачи истёк");
        }
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setContent(input.content());
        return Mapper.solution(submissions.save(submission));
    }

    @Transactional
    public Solution grade(Long id, Grade input) {
        Submission submission = get(submissions, id, "решение");
        Assignment assignment = submission.getAssignment();
        access.owner(courseOf(assignment), input.teacherId());
        if (input.score() < 0 || input.score() > assignment.getMaxScore()) {
            throw invalid("Оценка должна быть от 0 до " + assignment.getMaxScore());
        }
        submission.setScore(input.score());
        submission.setFeedback(input.feedback());
        return Mapper.solution(submission);
    }

    public List<Solution> byAssignment(Long id) {
        get(assignments, id, "задание");
        return submissions.findByAssignmentIdOrderById(id).stream().map(Mapper::solution).toList();
    }

    public List<Solution> byStudent(Long id) {
        access.requireRole(id, Role.STUDENT);
        return submissions.findByStudentIdOrderById(id).stream().map(Mapper::solution).toList();
    }

    private Course courseOf(Assignment assignment) {
        return assignment.getLesson().getModule().getCourse();
    }
}
