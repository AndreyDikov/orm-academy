package dev.academy.web;

import dev.academy.dto.Requests.*;
import dev.academy.dto.Views.*;
import dev.academy.service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AssignmentController {
    private final AssignmentService service;

    @PostMapping("/lessons/{lessonId}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskView create(@PathVariable Long lessonId, @Valid @RequestBody Task data) {
        return service.create(lessonId, data);
    }

    @GetMapping("/assignments/{id}")
    public TaskView assignment(@PathVariable Long id) {
        return service.assignment(id);
    }

    @PutMapping("/assignments/{id}")
    public TaskView edit(@PathVariable Long id, @Valid @RequestBody Task data) {
        return service.edit(id, data);
    }

    @DeleteMapping("/assignments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @RequestParam Long teacherId) {
        service.delete(id, teacherId);
    }

    @PostMapping("/assignments/{id}/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public Solution submit(@PathVariable Long id, @Valid @RequestBody Work data) {
        return service.submit(id, data);
    }

    @PatchMapping("/submissions/{id}/grade")
    public Solution grade(@PathVariable Long id, @Valid @RequestBody Grade data) {
        return service.grade(id, data);
    }

    @GetMapping("/assignments/{id}/submissions")
    public List<Solution> byAssignment(@PathVariable Long id) {
        return service.byAssignment(id);
    }

    @GetMapping("/users/{id}/submissions")
    public List<Solution> byStudent(@PathVariable Long id) {
        return service.byStudent(id);
    }
}
