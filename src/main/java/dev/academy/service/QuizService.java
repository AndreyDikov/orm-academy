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
public class QuizService {
    private final QuizRepository quizzes;
    private final CourseModuleRepository modules;
    private final QuizSubmissionRepository results;
    private final Access access;

    public TestView quiz(Long id) {
        return Mapper.quiz(get(quizzes, id, "тест"));
    }

    @Transactional
    public TestView create(Long moduleId, TestData data) {
        CourseModule module = get(modules, moduleId, "модуль");
        access.owner(module.getCourse(), data.teacherId());
        if (quizzes.findByModuleId(moduleId).isPresent()) throw conflict("В модуле уже есть тест");
        Quiz quiz = new Quiz();
        quiz.setModule(module);
        module.setQuiz(quiz);
        return write(quiz, data);
    }

    @Transactional
    public TestView edit(Long id, TestData data) {
        Quiz quiz = editable(id, data.teacherId());
        quiz.getQuestions().clear();
        return write(quiz, data);
    }

    @Transactional
    public void delete(Long id, Long teacherId) {
        Quiz quiz = editable(id, teacherId);
        quiz.getModule().setQuiz(null);
        quizzes.delete(quiz);
    }

    private Quiz editable(Long id, Long teacherId) {
        Quiz quiz = get(quizzes, id, "тест");
        access.owner(quiz.getModule().getCourse(), teacherId);
        if (results.existsByQuizId(id)) throw conflict("Нельзя менять тест с сохранёнными результатами");
        return quiz;
    }

    private TestView write(Quiz quiz, TestData data) {
        quiz.setTitle(data.title().strip());
        for (Item item : data.questions()) {
            QuizScoring.validate(item);
            Question question = new Question();
            question.setQuiz(quiz);
            question.setText(item.text());
            question.setType(item.type());
            quiz.getQuestions().add(question);
            for (Option input : item.options()) {
                AnswerOption option = new AnswerOption();
                option.setQuestion(question);
                option.setText(input.text());
                option.setCorrect(input.correct());
                question.getOptions().add(option);
            }
        }
        return Mapper.quiz(quizzes.saveAndFlush(quiz));
    }

    @Transactional
    public Result take(Long id, Attempt data) {
        Quiz quiz = get(quizzes, id, "тест");
        User student = access.member(quiz.getModule().getCourse(), data.studentId(), true);
        QuizSubmission submission = new QuizSubmission();
        submission.setQuiz(quiz);
        submission.setStudent(student);
        submission.setScore(QuizScoring.score(quiz.getQuestions(), data.answers()));
        return Mapper.result(results.save(submission));
    }

    public List<Result> byQuiz(Long id) {
        get(quizzes, id, "тест");
        return results.findByQuizIdOrderById(id).stream().map(Mapper::result).toList();
    }

    public List<Result> byStudent(Long id) {
        access.requireRole(id, Role.STUDENT);
        return results.findByStudentIdOrderById(id).stream().map(Mapper::result).toList();
    }
}
