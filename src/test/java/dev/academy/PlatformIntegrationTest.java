package dev.academy;

import com.fasterxml.jackson.databind.*;
import dev.academy.dto.Requests.*;
import dev.academy.entity.*;
import dev.academy.repository.*;
import dev.academy.service.*;
import org.hibernate.Hibernate;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.*;
import java.util.*;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Sql(statements = "TRUNCATE users, categories, tags RESTART IDENTITY CASCADE")
class PlatformIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:18");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", db::getJdbcUrl);
        registry.add("spring.datasource.username", db::getUsername);
        registry.add("spring.datasource.password", db::getPassword);
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate jdbc;
    @Autowired DirectoryService directory;
    @Autowired CatalogService catalog;
    @Autowired EnrollmentService registrations;
    @Autowired AssignmentService assignments;
    @Autowired CourseRepository courses;
    @Autowired CourseModuleRepository modules;
    @Autowired EnrollmentRepository enrollments;
    @Autowired TagRepository tags;
    @Autowired LessonRepository lessons;

    Long teacher, student, course, module, lesson, task, category, tag;

    @BeforeEach
    void seed() {
        teacher = directory.saveUser(null, new Person("Teacher", "t@example.org", Role.TEACHER)).id();
        student = directory.saveUser(null, new Person("Student", "s@example.org", Role.STUDENT)).id();
        category = directory.saveCategory(null, new Name("Backend")).id();
        tag = directory.saveTag(null, new Name("Java")).id();
        course = catalog.saveCourse(null, new CourseData("ORM", null, teacher, category, null, Set.of(tag))).id();
        module = catalog.addModule(course, new ModuleData("Mapping", 1, null)).id();
        lesson = catalog.addLesson(module, new LessonData("Entities", "Persistence", null, null)).id();
        task = assignments.create(lesson, new Task(teacher, "Book", "Map a book", null, 10)).id();
    }

    ResultActions call(MockHttpServletRequestBuilder request, Object data) throws Exception {
        return mvc.perform(request.contentType("application/json").content(json.writeValueAsBytes(data)));
    }

    JsonNode created(String url, Object data) throws Exception {
        byte[] response = call(post(url), data).andExpect(status().isCreated()).andReturn().getResponse().getContentAsByteArray();
        return json.readTree(response);
    }

    @Test
    void createsAllTablesIncludingJoinTable() {
        List<String> names = jdbc.queryForList("select tablename from pg_tables where schemaname = 'public'", String.class);
        assertThat(names).containsExactlyInAnyOrder("users", "profiles", "categories", "courses", "modules", "lessons",
                "assignments", "submissions", "quizzes", "questions", "answer_options", "quiz_submissions",
                "enrollments", "course_reviews", "tags", "course_tag");
        assertThat(jdbc.queryForObject("select count(*) from course_tag", Integer.class)).isEqualTo(1);
    }

    @Test
    void lazyCollectionFailsAfterSessionCloses() {
        Course detached = courses.findById(course).orElseThrow();
        assertThat(Hibernate.isInitialized(detached.getModules())).isFalse();
        assertThatThrownBy(() -> detached.getModules().size()).isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void joinFetchMakesDetachedCollectionReadable() {
        Course detached = courses.findWithModulesById(course).orElseThrow();
        assertThat(Hibernate.isInitialized(detached.getModules())).isTrue();
        assertThat(detached.getModules()).extracting(CourseModule::getId).containsExactly(module);
    }

    @Test
    void cascadePersistSavesNewModule() {
        Course root = courses.findWithModulesById(course).orElseThrow();
        CourseModule next = new CourseModule();
        next.setTitle("Transactions");
        next.setCourse(root);
        next.setOrderIndex(2);
        root.getModules().add(next);
        courses.saveAndFlush(root);
        assertThat(catalog.course(course).modules()).hasSize(2);
    }

    @Test
    void readAndUpdateCourseTree() throws Exception {
        var other = directory.saveUser(null, new Person("New", "new@example.org", Role.TEACHER));
        call(put("/api/courses/" + course), new CourseData("JPA", "Updated", other.id(), category, null, Set.of()))
                .andExpect(status().isOk());
        mvc.perform(get("/api/courses/" + course)).andExpect(status().isOk())
                .andExpect(jsonPath("$.course.description").value("Updated"))
                .andExpect(jsonPath("$.course.teacher.id").value(other.id()))
                .andExpect(jsonPath("$.course.tags").isEmpty())
                .andExpect(jsonPath("$.modules[0].lessons[0].assignments[0].id").value(task));
    }

    @Test
    void cascadeDeleteLeavesSharedReferencesIntact() throws Exception {
        mvc.perform(delete("/api/courses/" + course)).andExpect(status().isNoContent());
        assertThat(modules.count()).isZero();
        assertThat(lessons.count()).isZero();
        assertThat(tags.count()).isOne();
        assertThat(directory.users()).hasSize(2);
        mvc.perform(get("/api/courses/" + course)).andExpect(status().isNotFound());
    }

    @Test
    void activeEnrollmentProtectsCourseAndRollsBackCascade() throws Exception {
        registrations.enroll(course, student);
        mvc.perform(delete("/api/courses/" + course)).andExpect(status().isConflict());
        assertThat(catalog.lesson(lesson).assignments()).hasSize(1);
    }

    @Test
    void enrollmentIsUniqueAndVisibleFromBothSides() throws Exception {
        String path = "/api/courses/" + course + "/enrollments/" + student;
        mvc.perform(post(path)).andExpect(status().isCreated());
        mvc.perform(post(path)).andExpect(status().isConflict());
        mvc.perform(get("/api/courses/" + course + "/students")).andExpect(jsonPath("$[0].student.id").value(student));
        mvc.perform(get("/api/users/" + student + "/courses")).andExpect(jsonPath("$[0].course.id").value(course));
        mvc.perform(delete(path)).andExpect(status().isNoContent());
        assertThat(enrollments.count()).isZero();
    }

    @Test
    void databaseRejectsDuplicateEnrollmentEvenWithoutServiceCheck() {
        registrations.enroll(course, student);
        Enrollment duplicate = new Enrollment();
        duplicate.setCourse(courses.findById(course).orElseThrow());
        duplicate.setStudent(enrollments.findAll().getFirst().getStudent());
        assertThatThrownBy(() -> enrollments.saveAndFlush(duplicate)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void roleAndMembershipAreChecked() throws Exception {
        mvc.perform(post("/api/courses/" + course + "/enrollments/" + teacher)).andExpect(status().isForbidden());
        call(post("/api/assignments/" + task + "/submit"), new Work(student, "Answer")).andExpect(status().isForbidden());
        call(post("/api/courses"), new CourseData("JPA", null, student, category, null, null))
                .andExpect(status().isForbidden());
    }

    @Test
    void profileIsUpdatedAndDeletedTogetherWithUser() throws Exception {
        String url = "/api/users/" + student;
        call(put(url + "/profile"), new Details("Bio", null)).andExpect(status().isOk());
        call(put(url + "/profile"), new Details("New", null)).andExpect(status().isOk());
        assertThat(directory.profile(student).bio()).isEqualTo("New");
        mvc.perform(delete(url)).andExpect(status().isNoContent());
        mvc.perform(get(url + "/profile")).andExpect(status().isNotFound());
    }

    @Test
    void invalidEmailAndDuplicateAreRejected() throws Exception {
        call(post("/api/users"), new Person("", "invalid", Role.STUDENT))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.detail").exists());
        call(post("/api/users"), new Person("Student", "S@example.org", Role.STUDENT)).andExpect(status().isConflict());
    }

    @Test
    void submitOnceThenGradeAndReadFromBothSides() throws Exception {
        registrations.enroll(course, student);
        String url = "/api/assignments/" + task;
        Work work = new Work(student, "My solution");
        long id = created(url + "/submit", work).get("id").asLong();
        call(post(url + "/submit"), work).andExpect(status().isConflict());
        String grade = "/api/submissions/" + id + "/grade";
        call(patch(grade), new Grade(student, 8, null)).andExpect(status().isForbidden());
        call(patch(grade), new Grade(teacher, 11, null)).andExpect(status().isBadRequest());
        call(patch(grade), new Grade(teacher, 8, "Good")).andExpect(status().isOk());
        mvc.perform(get(url + "/submissions")).andExpect(jsonPath("$[0].score").value(8));
        mvc.perform(get("/api/users/" + student + "/submissions")).andExpect(jsonPath("$[0].feedback").value("Good"));
    }

    @Test
    void assignmentDeadlineIsEnforced() throws Exception {
        registrations.enroll(course, student);
        assignments.edit(task, new Task(teacher, "Late", "Past deadline", java.time.Instant.EPOCH, 5));
        call(post("/api/assignments/" + task + "/submit"), new Work(student, "Late")).andExpect(status().isConflict());
    }

    @Test
    void completedStudentCanReviewButCannotSubmit() throws Exception {
        registrations.enroll(course, student);
        registrations.changeStatus(course, student, new Status(EnrollmentStatus.COMPLETED));
        call(post("/api/assignments/" + task + "/submit"), new Work(student, "Done")).andExpect(status().isForbidden());
        String path = "/api/courses/" + course + "/reviews";
        call(post(path), new Review(student, 6, "Great")).andExpect(status().isBadRequest());
        created(path, new Review(student, 5, "Great"));
        mvc.perform(get(path)).andExpect(jsonPath("$[0].rating").value(5));
    }

    TestData testData() {
        return new TestData(teacher, "Exam", List.of(
                new Item("Identifier?", QuestionType.SINGLE_CHOICE, List.of(new Option("Id", true), new Option("Column", false))),
                new Item("Collections?", QuestionType.MULTIPLE_CHOICE, List.of(new Option("List", true),
                        new Option("Set", true), new Option("Long", false)))));
    }

    @Test
    void quizHidesKeysChecksOwnershipAndPersistsPercentage() throws Exception {
        registrations.enroll(course, student);
        JsonNode quiz = created("/api/modules/" + module + "/quiz", testData());
        String path = "/api/quizzes/" + quiz.get("id").asLong();
        assertThat(quiz.toString()).doesNotContain("correct");
        var first = quiz.at("/questions/0");
        var second = quiz.at("/questions/1");
        long a = first.at("/options/0/id").asLong();
        long b = second.at("/options/0/id").asLong();
        long c = second.at("/options/1/id").asLong();
        Answer one = new Answer(first.get("id").asLong(), Set.of(a));
        long q = second.get("id").asLong();
        call(post(path + "/attempts"), new Attempt(student, List.of(one, new Answer(q, Set.of(a)))))
                .andExpect(status().isBadRequest());
        assertThat(created(path + "/attempts", new Attempt(student, List.of(one, new Answer(q, Set.of(b)))))
                .get("score").asInt()).isEqualTo(50);
        created(path + "/attempts", new Attempt(student, List.of(one, new Answer(q, Set.of(b, c)))));
        mvc.perform(get(path + "/results")).andExpect(jsonPath("$[1].score").value(100));
        mvc.perform(get("/api/users/" + student + "/results")).andExpect(jsonPath("$.length()").value(2));
        call(put(path), testData()).andExpect(status().isConflict());
    }

    @Test
    void quizCanBeReplacedAndDeletedBeforeFirstAttempt() throws Exception {
        JsonNode quiz = created("/api/modules/" + module + "/quiz", testData());
        String path = "/api/quizzes/" + quiz.get("id").asLong();
        call(put(path), testData()).andExpect(status().isOk()).andExpect(jsonPath("$.questions[0].id").isNumber());
        mvc.perform(delete(path + "?teacherId=" + teacher)).andExpect(status().isNoContent());
        mvc.perform(get(path)).andExpect(status().isNotFound());
    }
}
