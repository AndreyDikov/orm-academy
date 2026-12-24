# Модель данных

15 сущностей соответствуют 15 таблицам с первичным ключом `bigint identity`. Таблица `course_tag` хранит пары ключей курса и тега. Класс модуля называется `CourseModule`, чтобы его было легко отличить от `java.lang.Module`.

```mermaid
erDiagram
    users ||--o| profiles : "профиль"
    users ||--o{ courses : "преподаёт"
    categories ||--o{ courses : "группирует"
    courses ||--o{ course_tag : "курс"
    tags ||--o{ course_tag : "метка"
    users ||--o{ enrollments : "учится"
    courses ||--o{ enrollments : "записи"
    courses ||--o{ course_reviews : "отзывы"
    users ||--o{ course_reviews : "пишет"
    courses ||--o{ modules : "разделы"
    modules ||--o{ lessons : "уроки"
    lessons ||--o{ assignments : "практика"
    assignments ||--o{ submissions : "решения"
    users ||--o{ submissions : "сдаёт"
    modules ||--o| quizzes : "тест"
    quizzes ||--|{ questions : "вопросы"
    questions ||--|{ answer_options : "варианты"
    quizzes ||--o{ quiz_submissions : "попытки"
    users ||--o{ quiz_submissions : "проходит"
```

| Сущность | Ключевые поля помимо id | Правило |
|---|---|---|
| User | name, email, role | Email уникален, сервис приводит его к нижнему регистру |
| Profile | user_id, bio, avatar_url | Не более одного профиля на пользователя |
| Category | name | Уникальное название |
| Tag | name | Общие теги через `@ManyToMany` |
| Course | category_id, teacher_id, title, description, start_date | Преподаватель с ролью TEACHER |
| Enrollment | course_id, student_id, enroll_date, status | Одна запись студента на курс |
| CourseModule | course_id, title, description, order_index | Номер уникален в пределах курса |
| Lesson | module_id, title, content, video_url, scheduled_at | Время занятия хранится как Instant |
| Assignment | lesson_id, title, description, due_date, max_score | Положительный максимум |
| Submission | assignment_id, student_id, content, submitted_at, score, feedback | Одно решение, до проверки оценка равна null |
| Quiz | module_id, title | Не более одного теста на модуль |
| Question | quiz_id, text, type | Один или несколько вариантов выбора |
| AnswerOption | question_id, text, correct | Правильность скрыта в ответе REST |
| QuizSubmission | quiz_id, student_id, taken_at, score | Отдельная попытка с результатом 0–100 |
| CourseReview | course_id, student_id, rating, comment, created_at | Одна оценка 1–5 на студента и курс |

## Транзакции и ленивая загрузка

1. Репозиторий `CourseRepository.findById` возвращает курс без инициализации коллекции модулей. Интеграционный тест `lazyCollectionFailsAfterSessionCloses` выходит из транзакции репозитория и проверяет, что вызов `getModules().size()` вызывает `LazyInitializationException`.
2. В `findWithModulesById` запрос с `left join fetch` загружает модули, включая случай курса с пустой программой. Тест `joinFetchMakesDetachedCollectionReadable` читает их после закрытия сессии.
3. В API сервис собирает DTO внутри `@Transactional(readOnly = true)`. Контроллеры возвращают обычные записи Java. Сериализация не открывает дополнительных сессий, `open-in-view=false`.
4. Список карточек использует `@EntityGraph` для преподавателя, категории и тегов. Детальная страница читает вложенные коллекции в транзакции с пакетной загрузкой до 32 объектов. Несколько списков не соединяются одним декартовым произведением. На обратной стороне необязательной связи один к одному Hibernate может сделать дополнительный запрос для проверки наличия теста.

## Изменения и удаление

Курс владеет модулями, модуль владеет уроками и тестом, урок владеет заданиями. Для этих связей и вложенных вопросов с вариантами включены каскады и удаление сирот. Ссылки на общие теги удаляются вместе с курсом, сами теги сохраняются. Преподаватель и категория также остаются.

Внешние ключи защищают записи студентов, отзывы, решения и попытки от каскадной потери. При конфликте транзакция откатывается, клиент получает HTTP 409. Отписка удаляет только Enrollment. После повторной записи сохраняется история, включая ограничение на повторную отправку работы. Выставленный балл нельзя сделать недействительным уменьшением максимума. Тест с попытками нельзя заменить или удалить через API.

Уникальные ограничения в PostgreSQL защищают данные и при параллельных вставках. Конфликты изменения одной записи двумя преподавателями отдельно не версионируются.
