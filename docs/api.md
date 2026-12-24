# REST API

Базовый адрес `http://127.0.0.1:8080/api`. Тела запросов и ответов используют JSON в UTF-8. Для записи укажите `Content-Type: application/json`. Значения в фигурных скобках заменяются числовыми идентификаторами. При создании сервер выдаёт `id`. Получить их можно и из списков, например через `GET /api/users`.

[Автоматический пример на PowerShell](walkthrough.ps1) создаёт пользователей, курс, задание и тест. [Контракты запросов](../src/main/java/dev/academy/dto/Requests.java) и [формы ответов](../src/main/java/dev/academy/dto/Views.java) находятся в пакете dto.

## Пользователи и справочники

| Метод | Путь | Тело | Действие |
|---|---|---|---|
| GET | `/users` | — | Все пользователи |
| GET | `/users/{id}` | — | Карточка пользователя |
| POST | `/users` | `Person` | Создать пользователя |
| PUT | `/users/{id}` | `Person` | Изменить имя и email с сохранением роли |
| DELETE | `/users/{id}` | — | Удалить пользователя и его профиль |
| GET | `/users/{id}/profile` | — | Профиль пользователя |
| PUT | `/users/{id}/profile` | `Details` | Создать или обновить профиль |
| DELETE | `/users/{id}/profile` | — | Удалить профиль |
| GET | `/categories` | — | Список категорий |
| POST | `/categories` | `Name` | Создать категорию |
| PUT | `/categories/{id}` | `Name` | Переименовать категорию |
| DELETE | `/categories/{id}` | — | Удалить свободную категорию |
| GET | `/tags` | — | Список тегов |
| POST | `/tags` | `Name` | Создать тег |
| PUT | `/tags/{id}` | `Name` | Переименовать тег |
| DELETE | `/tags/{id}` | — | Удалить свободный тег |

## Курсы и материалы

| Метод | Путь | Тело | Действие |
|---|---|---|---|
| GET | `/courses` | — | Карточки курсов с тегами |
| GET | `/courses/{id}` | — | Карточка и дерево модулей, уроков, заданий и ссылок на тесты |
| POST | `/courses` | `CourseData` | Создать курс |
| PUT | `/courses/{id}` | `CourseData` | Заменить поля и набор тегов, можно сменить преподавателя |
| DELETE | `/courses/{id}` | — | Удалить курс без записей и результатов |
| POST | `/courses/{courseId}/modules` | `ModuleData` | Добавить модуль |
| GET | `/modules/{id}` | — | Модуль с уроками |
| PUT | `/modules/{id}` | `ModuleData` | Обновить модуль |
| DELETE | `/modules/{id}` | — | Удалить модуль |
| POST | `/modules/{moduleId}/lessons` | `LessonData` | Добавить урок |
| GET | `/lessons/{id}` | — | Урок с заданиями |
| PUT | `/lessons/{id}` | `LessonData` | Изменить материал или дату |
| DELETE | `/lessons/{id}` | — | Удалить урок |

## Запись и отзывы

| Метод | Путь | Тело | Действие |
|---|---|---|---|
| POST | `/courses/{courseId}/enrollments/{studentId}` | — | Записать студента |
| PATCH | `/courses/{courseId}/enrollments/{studentId}` | `Status` | Завершить курс или вернуть активный статус |
| DELETE | `/courses/{courseId}/enrollments/{studentId}` | — | Отписаться |
| GET | `/courses/{courseId}/students` | — | Записи со студентами курса |
| GET | `/users/{studentId}/courses` | — | Записи с курсами студента |
| GET | `/courses/{courseId}/reviews` | — | Отзывы о курсе |
| POST | `/courses/{courseId}/reviews` | `Review` | Оставить отзыв |
| PUT | `/reviews/{id}` | `Review` | Обновить отзыв от имени автора |
| DELETE | `/reviews/{id}` | — | Удалить отзыв |

## Задания и решения

| Метод | Путь | Тело | Действие |
|---|---|---|---|
| POST | `/lessons/{lessonId}/assignments` | `Task` | Создать задание |
| GET | `/assignments/{id}` | — | Получить задание |
| PUT | `/assignments/{id}` | `Task` | Изменить задание |
| DELETE | `/assignments/{id}?teacherId={teacherId}` | — | Удалить задание без решений |
| POST | `/assignments/{id}/submit` | `Work` | Сдать решение один раз |
| PATCH | `/submissions/{id}/grade` | `Grade` | Поставить или изменить оценку |
| GET | `/assignments/{id}/submissions` | — | Решения по заданию |
| GET | `/users/{id}/submissions` | — | Работы и оценки студента |

## Тесты

| Метод | Путь | Тело | Действие |
|---|---|---|---|
| POST | `/modules/{moduleId}/quiz` | `TestData` | Создать тест вместе с вопросами и ответами |
| GET | `/quizzes/{id}` | — | Тест без признаков правильности |
| PUT | `/quizzes/{id}` | `TestData` | Заменить тест до первой попытки |
| DELETE | `/quizzes/{id}?teacherId={teacherId}` | — | Удалить тест без попыток |
| POST | `/quizzes/{id}/attempts` | `Attempt` | Проверить и сохранить попытку |
| GET | `/quizzes/{id}/results` | — | Результаты по тесту |
| GET | `/users/{id}/results` | — | Все результаты студента |

## Форматы тела

Знак `?` означает необязательное поле. Для PUT передаются все обязательные поля. Время занятия и дедлайн задаются в ISO 8601 с часовым поясом, например `2027-03-10T12:00:00Z`. Дата начала курса задаётся в формате `2027-03-10`. Примеры с идентификаторами предполагают, что соответствующие объекты уже существуют.

| Тело | Поля |
|---|---|
| Person | name, email, role со значением STUDENT, TEACHER или ADMIN |
| Details | bio?, avatarUrl? |
| Name | name |
| CourseData | title, description?, teacherId, categoryId, startDate?, tagIds? (массив) |
| ModuleData | title, orderIndex от 1, description? |
| LessonData | title, content, videoUrl?, scheduledAt? |
| Status | status со значением ACTIVE или COMPLETED |
| Review | studentId, rating от 1 до 5, comment? |
| Task | teacherId, title, description, dueDate?, maxScore от 1 |
| Work | studentId, content |
| Grade | teacherId, score от 0 до maxScore, feedback? |
| TestData | teacherId, title, questions (от 1 до 100 вопросов) |
| Attempt | studentId, answers (по одному ответу на каждый вопрос) |

### Создание курса

`POST /api/courses`

```json
{
  "title": "Java Persistence",
  "teacherId": 1,
  "categoryId": 1,
  "tagIds": [1, 2],
  "description": "Практика работы с JPA",
  "startDate": "2027-03-10"
}
```

### Домашняя работа

| Запрос | Пример тела |
|---|---|
| POST /api/lessons/1/assignments | `{"teacherId":1,"title":"Book","description":"Опишите сущность","maxScore":10}` |
| POST /api/assignments/1/submit | `{"studentId":2,"content":"@Entity class Book { @Id Long id; }"}` |
| PATCH /api/submissions/1/grade | `{"teacherId":1,"score":8,"feedback":"Добавьте название"}` |

### Создание и прохождение теста

`POST /api/modules/2/quiz`

```json
{
  "teacherId": 1,
  "title": "Коллекции",
  "questions": [{
    "text": "Какие интерфейсы представляют коллекции?",
    "type": "MULTIPLE_CHOICE",
    "options": [
      {"text": "List", "correct": true},
      {"text": "Set", "correct": true},
      {"text": "Runnable", "correct": false}
    ]
  }]
}
```

У вопроса от 2 до 20 вариантов. Для SINGLE_CHOICE нужен один правильный ответ, для MULTIPLE_CHOICE хотя бы один. Тексты вариантов в вопросе должны различаться. В ответе сервера найдите идентификаторы теста, вопросов и вариантов. В примере ниже они условные.

`POST /api/quizzes/2/attempts`

```json
{"studentId": 2, "answers": [{"questionId": 3, "optionIds": [6, 7]}]}
```

Ответ засчитывается при точном совпадении множеств. Итог равен проценту правильных ответов с округлением до целого. Пересдача создаёт новую попытку. Хранятся балл и время прохождения, без истории отдельных выбранных вариантов.

## Статусы и ошибки

| HTTP | Смысл |
|---|---|
| 200 | Чтение или изменение |
| 201 | Создание, запись на курс, сдача решения или теста |
| 204 | Удаление без тела ответа |
| 400 | Неверное тело, пропущенный вопрос, лишний вариант или оценка вне диапазона |
| 403 | Не подходит роль, преподаватель другого курса, студент без активной записи |
| 404 | Запрошенного объекта нет |
| 409 | Дубликат, истёкший дедлайн, связанная запись или запрещённое изменение |

Пример повторной записи на курс, HTTP 409, `application/problem+json`

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Студент уже записан на курс",
  "instance": "/api/courses/1/enrollments/2"
}
```
