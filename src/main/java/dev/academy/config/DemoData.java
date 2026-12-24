package dev.academy.config;

import dev.academy.dto.Requests.*;
import dev.academy.entity.Role;
import dev.academy.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.List;
import java.util.Set;
import static dev.academy.entity.QuestionType.*;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "academy.demo", havingValue = "true")
public class DemoData implements ApplicationRunner {
    private final DirectoryService directory;
    private final CatalogService catalog;
    private final EnrollmentService registrations;
    private final AssignmentService assignments;
    private final QuizService quizzes;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!directory.users().isEmpty() || !catalog.courses().isEmpty()
                || !directory.categories().isEmpty() || !directory.tags().isEmpty()) return;
        var teacher = directory.saveUser(null, new Person("Мария Орлова", "teacher@example.org", Role.TEACHER));
        var student = directory.saveUser(null, new Person("Алиса Белова", "alice@example.org", Role.STUDENT));
        var author = directory.saveUser(null, new Person("Иван Волков", "ivan@example.org", Role.STUDENT));
        directory.saveProfile(teacher.id(), new Details("Преподаватель Java и баз данных", null));
        var category = directory.saveCategory(null, new Name("Базы данных"));
        var java = directory.saveTag(null, new Name("Java"));
        var jpa = directory.saveTag(null, new Name("JPA"));
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        Instant start = today.atTime(12, 0).toInstant(ZoneOffset.UTC);
        var course = catalog.saveCourse(null, new CourseData("Основы Hibernate",
                "Свяжите Java-объекты с таблицами PostgreSQL и научитесь управлять загрузкой данных.",
                teacher.id(), category.id(), today, Set.of(java.id(), jpa.id())));
        var first = catalog.addModule(course.id(), new ModuleData("Сущности и связи", 1, null));
        var lesson = catalog.addLesson(first.id(), new LessonData("Первая сущность",
                "Аннотация @Entity описывает класс, экземпляры которого хранит JPA. Поле с @Id задаёт идентификатор. "
                + "Стратегия IDENTITY позволяет базе назначить его при вставке строки.", null, start));
        catalog.addLesson(first.id(), new LessonData("Владелец связи",
                "У многих уроков может быть один модуль. В Lesson поле module с @ManyToOne хранит ссылку на модуль. "
                + "В CourseModule обратная коллекция указывает mappedBy = \"module\". Обновляйте обе стороны связи.", null, start.plusSeconds(86400)));
        var second = catalog.addModule(course.id(), new ModuleData("Загрузка данных", 2, null));
        var lazy = catalog.addLesson(second.id(), new LessonData("Ленивая загрузка",
                "Обращение к неинициализированной коллекции после закрытия сессии приводит к LazyInitializationException. "
                + "Соберите DTO в транзакции или заранее загрузите коллекцию через LEFT JOIN FETCH.", null, start.plusSeconds(172800)));
        var task = assignments.create(lesson.id(), new Task(teacher.id(), "Опишите сущность книги",
                "Напишите класс Book с автоматически генерируемым id и обязательным полем title.", start.plusSeconds(604800), 10));
        assignments.create(lazy.id(), new Task(teacher.id(), "Загрузите модули курса",
                "Напишите JPQL-запрос, который вернёт курс вместе с модулями, даже если их нет.", start.plusSeconds(864000), 10));
        var quiz = quizzes.create(first.id(), new TestData(teacher.id(), "Связи в JPA", List.of(
                new Item("Какая аннотация указывает идентификатор?", SINGLE_CHOICE,
                        List.of(new Option("@Id", true), new Option("@Table", false), new Option("@JoinColumn", false))),
                new Item("Какие аннотации обозначают связи с коллекцией?", MULTIPLE_CHOICE,
                        List.of(new Option("@OneToMany", true), new Option("@OneToOne", false), new Option("@ManyToMany", true))))));
        registrations.enroll(course.id(), student.id());
        registrations.enroll(course.id(), author.id());
        var solution = assignments.submit(task.id(), new Work(author.id(),
                "@Entity class Book { @Id @GeneratedValue Long id; @Column(nullable=false) String title; }"));
        assignments.grade(solution.id(), new Grade(teacher.id(), 9, "Добавьте защищённый конструктор без параметров."));
        var q = quiz.questions();
        quizzes.take(quiz.id(), new Attempt(author.id(), List.of(
                new Answer(q.get(0).id(), Set.of(q.get(0).options().get(0).id())),
                new Answer(q.get(1).id(), Set.of(q.get(1).options().get(0).id(), q.get(1).options().get(2).id())))));
        registrations.review(course.id(), new Review(author.id(), 5, "Разобрался, на какой стороне хранится внешний ключ."));
        log.info("Demo course {} created", course.id());
    }
}
