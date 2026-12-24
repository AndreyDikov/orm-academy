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
public class CatalogService {
    private final CourseRepository courses;
    private final CategoryRepository categories;
    private final TagRepository tags;
    private final CourseModuleRepository modules;
    private final LessonRepository lessons;
    private final Access access;

    public List<CourseCard> courses() {
        return courses.findAllByOrderById().stream().map(Mapper::card).toList();
    }

    public CourseView course(Long id) {
        return Mapper.course(courses.findWithModulesById(id).orElseThrow(() -> missing("курс")));
    }

    @Transactional
    public CourseCard saveCourse(Long id, CourseData data) {
        Course course = id == null ? new Course() : get(courses, id, "курс");
        course.setTitle(data.title().strip());
        course.setDescription(data.description());
        course.setStartDate(data.startDate());
        course.setTeacher(access.requireRole(data.teacherId(), Role.TEACHER));
        course.setCategory(get(categories, data.categoryId(), "категория"));
        course.getTags().clear();
        if (data.tagIds() != null) {
            var selected = tags.findAllById(data.tagIds());
            if (selected.size() != data.tagIds().size()) throw missing("тег");
            course.getTags().addAll(selected);
        }
        return Mapper.card(courses.save(course));
    }

    @Transactional
    public void deleteCourse(Long id) {
        remove(courses, id, "курс");
    }

    public ModuleView module(Long id) {
        return Mapper.module(get(modules, id, "модуль"));
    }

    @Transactional
    public ModuleView addModule(Long courseId, ModuleData data) {
        CourseModule module = new CourseModule();
        module.setCourse(get(courses, courseId, "курс"));
        return writeModule(module, data);
    }

    @Transactional
    public ModuleView editModule(Long id, ModuleData data) {
        return writeModule(get(modules, id, "модуль"), data);
    }

    private ModuleView writeModule(CourseModule module, ModuleData data) {
        module.setTitle(data.title().strip());
        module.setOrderIndex(data.orderIndex());
        module.setDescription(data.description());
        return Mapper.module(modules.save(module));
    }

    @Transactional
    public void deleteModule(Long id) {
        remove(modules, id, "модуль");
    }

    public LessonView lesson(Long id) {
        return Mapper.lesson(get(lessons, id, "урок"));
    }

    @Transactional
    public LessonView addLesson(Long moduleId, LessonData data) {
        Lesson lesson = new Lesson();
        lesson.setModule(get(modules, moduleId, "модуль"));
        return writeLesson(lesson, data);
    }

    @Transactional
    public LessonView editLesson(Long id, LessonData data) {
        return writeLesson(get(lessons, id, "урок"), data);
    }

    private LessonView writeLesson(Lesson lesson, LessonData data) {
        lesson.setTitle(data.title().strip());
        lesson.setContent(data.content());
        lesson.setVideoUrl(data.videoUrl());
        lesson.setScheduledAt(data.scheduledAt());
        return Mapper.lesson(lessons.save(lesson));
    }

    @Transactional
    public void deleteLesson(Long id) {
        remove(lessons, id, "урок");
    }
}
