package dev.academy.web;

import dev.academy.dto.Requests.*;
import dev.academy.dto.Views.*;
import dev.academy.service.CatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogController {
    private final CatalogService service;

    @GetMapping("/courses")
    public List<CourseCard> courses() {
        return service.courses();
    }

    @GetMapping("/courses/{id}")
    public CourseView course(@PathVariable Long id) {
        return service.course(id);
    }

    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseCard createCourse(@Valid @RequestBody CourseData data) {
        return service.saveCourse(null, data);
    }

    @PutMapping("/courses/{id}")
    public CourseCard saveCourse(@PathVariable Long id, @Valid @RequestBody CourseData data) {
        return service.saveCourse(id, data);
    }

    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourse(@PathVariable Long id) {
        service.deleteCourse(id);
    }

    @PostMapping("/courses/{courseId}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleView addModule(@PathVariable Long courseId, @Valid @RequestBody ModuleData data) {
        return service.addModule(courseId, data);
    }

    @GetMapping("/modules/{id}")
    public ModuleView module(@PathVariable Long id) {
        return service.module(id);
    }

    @PutMapping("/modules/{id}")
    public ModuleView editModule(@PathVariable Long id, @Valid @RequestBody ModuleData data) {
        return service.editModule(id, data);
    }

    @DeleteMapping("/modules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModule(@PathVariable Long id) {
        service.deleteModule(id);
    }

    @PostMapping("/modules/{moduleId}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonView addLesson(@PathVariable Long moduleId, @Valid @RequestBody LessonData data) {
        return service.addLesson(moduleId, data);
    }

    @GetMapping("/lessons/{id}")
    public LessonView lesson(@PathVariable Long id) {
        return service.lesson(id);
    }

    @PutMapping("/lessons/{id}")
    public LessonView editLesson(@PathVariable Long id, @Valid @RequestBody LessonData data) {
        return service.editLesson(id, data);
    }

    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLesson(@PathVariable Long id) {
        service.deleteLesson(id);
    }
}
