package dev.academy.web;

import dev.academy.dto.Requests.*;
import dev.academy.dto.Views.*;
import dev.academy.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuizController {
    private final QuizService service;

    @PostMapping("/modules/{moduleId}/quiz")
    @ResponseStatus(HttpStatus.CREATED)
    public TestView create(@PathVariable Long moduleId, @Valid @RequestBody TestData data) {
        return service.create(moduleId, data);
    }

    @GetMapping("/quizzes/{id}")
    public TestView quiz(@PathVariable Long id) {
        return service.quiz(id);
    }

    @PutMapping("/quizzes/{id}")
    public TestView edit(@PathVariable Long id, @Valid @RequestBody TestData data) {
        return service.edit(id, data);
    }

    @DeleteMapping("/quizzes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @RequestParam Long teacherId) {
        service.delete(id, teacherId);
    }

    @PostMapping("/quizzes/{id}/attempts")
    @ResponseStatus(HttpStatus.CREATED)
    public Result take(@PathVariable Long id, @Valid @RequestBody Attempt data) {
        return service.take(id, data);
    }

    @GetMapping("/quizzes/{id}/results")
    public List<Result> byQuiz(@PathVariable Long id) {
        return service.byQuiz(id);
    }

    @GetMapping("/users/{id}/results")
    public List<Result> byStudent(@PathVariable Long id) {
        return service.byStudent(id);
    }
}
