# ORM Academy

[![Verify](https://github.com/AndreyDikov/orm-academy/actions/workflows/verify.yml/badge.svg)](https://github.com/AndreyDikov/orm-academy/actions/workflows/verify.yml)

Учебная платформа для курса по Hibernate. Преподаватель через REST API создаёт программу, назначает занятия, выдаёт задания и оценивает решения. Студент в браузере читает материалы, сдаёт работы и проходит тесты. Данные и результаты сохраняются в PostgreSQL.

**Java 21 · Spring Boot 3.5.16 · Spring Data JPA · Hibernate · PostgreSQL 18 · Maven Wrapper**

[Схема и связи](docs/model.md) · [Справочник REST API](docs/api.md) · [Сценарий проверки](docs/walkthrough.ps1) · [Результаты CI](https://github.com/AndreyDikov/orm-academy/actions)

## Запуск через Docker Compose

Нужны Git и Docker с Compose v2 и поддержкой Linux-контейнеров. Java, Maven и PostgreSQL установятся внутри образов. При первой сборке нужен доступ к Docker Hub и Maven Central.

```sh
git clone https://github.com/AndreyDikov/orm-academy.git
cd orm-academy
```

Создайте локальный файл `.env` с паролем **один раз** в корне проекта. Повторно используйте этот файл вместе с созданным томом базы. Git игнорирует `.env`.

**PowerShell**

```powershell
if (!(Test-Path .env)) { "DB_PASSWORD=$([guid]::NewGuid().ToString('N'))" | Set-Content -Encoding ascii .env }
docker compose up --build -d
```

**Linux и macOS**

```sh
test -f .env || (umask 077 && printf 'DB_PASSWORD=%s\n' "$(openssl rand -hex 24)" > .env)
docker compose up --build -d
```

Откройте **[кабинет студента](http://127.0.0.1:8080/)** после сообщения `Demo course 1 created` в `docker compose logs app` при первом запуске. [Список курсов в JSON](http://127.0.0.1:8080/api/courses) доступен на том же порту. Если порт занят, добавьте строку `APP_PORT=8090` в `.env` и откройте приложение на порту 8090.

Остановка командой `docker compose down` сохраняет данные. Для следующего запуска достаточно `docker compose up -d`. База доступна только внутри сети Compose, приложение привязано к локальному адресу.

## Что попробовать

При первом старте на пустой базе профиль dev добавляет курс «Основы Hibernate», два модуля, три урока с расписанием, две практические работы, тест, преподавателя, двух студентов, отзыв и примеры оценивания. Оба студента уже записаны.

1. Выберите Алису Белову и откройте «Первая сущность». Отправьте решение. Оно появится со статусом «На проверке». Вторую работу на это задание API отклонит с кодом 409.
2. Перейдите к тесту «Связи в JPA». Во втором вопросе можно отметить несколько пунктов. После отправки появится процент и история попыток.
3. Переключитесь на Ивана Волкова. У него есть оценка 9 из 10, комментарий преподавателя и результат теста. Проверьте отписку и повторную запись.
4. Для проверки обеих ролей выполните из корня проекта в PowerShell команду ниже. Сценарий добавляет новый курс и пользователей с уникальными адресами электронной почты. Данные остаются в БД. Ожидаемые результаты — 10 баллов и 100%.

```powershell
./docs/walkthrough.ps1
```

Для другого порта укажите `-BaseUrl http://127.0.0.1:8090/api`. [Справочник API](docs/api.md) описывает все 53 операции, форматы JSON и ответы при ошибках.

**Границы деморежима.** Учетные записи переключаются без паролей. Сервис сверяет переданные идентификаторы с ролями, преподавателем курса и записями студентов. Удостоверения личности, разграничения административного доступа и закрытия чужих данных нет. Используйте локально с учебными данными. Для публикации работающего сервиса в интернете потребуется добавить аутентификацию и авторизацию. В публичном репозитории размещены исходники.

## Запуск с собственной PostgreSQL

Потребуются JDK 21, переменная `JAVA_HOME` и запущенный сервер PostgreSQL. В отдельной базе пользователь приложения должен иметь право создавать таблицы. Для новой базы выполните в psql от администратора следующие команды.

```sql
CREATE ROLE academy LOGIN;
\password academy
CREATE DATABASE academy OWNER academy;
```

Задайте параметры в окружении процесса. Maven Wrapper загружает Maven 3.9.11 и зависимости из `pom.xml` автоматически. Файл `.env` читает Compose, для прямого запуска Java переменные задаются в терминале.

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/academy"
$env:DB_USER = "academy"
$env:DB_PASSWORD = (Get-Credential -UserName academy -Message "PostgreSQL").GetNetworkCredential().Password
./mvnw.cmd spring-boot:run
```

В Bash задайте те же переменные через `export` и выполните `./mvnw spring-boot:run`.

| Параметр | Назначение |
|---|---|
| SPRING_PROFILES_ACTIVE | По умолчанию dev, тесты активируют test |
| DB_URL, DB_USER, DB_PASSWORD | JDBC URL, пользователь и пароль PostgreSQL |
| DEMO_DATA | В dev по умолчанию true. Значение false отключает первичное заполнение |
| DDL_MODE | В dev используется update, в базовой конфигурации validate. Тестовый профиль использует create-drop только с отдельным контейнером |
| PORT, BIND_ADDRESS | Для запуска Java по умолчанию 8080 и 127.0.0.1 |
| APP_PORT | Порт на хосте в Compose, по умолчанию 8080 |

## Архитектура

Исходный пакет [dev.academy](src/main/java/dev/academy) разделён по слоям.

| Пакет | Назначение |
|---|---|
| entity | 15 сущностей с ключами, связями и ограничениями уникальности |
| repository | 15 интерфейсов JpaRepository, выборки по студенту, курсу, заданию и тесту |
| service | DirectoryService управляет пользователями и справочниками, CatalogService отвечает за программу, EnrollmentService за записи и отзывы, AssignmentService за работы, QuizService за тесты |
| dto | Контракты запросов с Bean Validation и проекции ответов без ссылок на Hibernate-прокси |
| web | Контроллеры REST и единый обработчик ошибок с ProblemDetail |
| config | Транзакционное заполнение пустой базы демонстрационными данными |
| resources/static | Студенческий интерфейс на HTML, CSS и JavaScript без отдельной сборки |

Связи загружаются лениво. Курс с модулями извлекается через `JOIN FETCH`, DTO формируются в транзакции. [Модель данных](docs/model.md) поясняет каскады, защиту истории и воспроизведение LazyInitializationException.

## Тестирование

Понадобятся JDK 21 и работающий Docker. Запускать Compose или создавать тестовую базу заранее не нужно. Testcontainers поднимает отдельную PostgreSQL 18 со случайным портом. Интеграционные тесты очищают только эту базу перед каждым сценарием.

| Проверка | PowerShell | Linux / macOS |
|---|---|---|
| Все тесты и сборка JAR | `./mvnw.cmd clean verify` | `./mvnw clean verify` |
| Только расчёт баллов, без Docker | `./mvnw.cmd "-Dtest=QuizScoringTest" test` | `./mvnw -Dtest=QuizScoringTest test` |

- [17 интеграционных тестов](src/test/java/dev/academy/PlatformIntegrationTest.java) проверяют 16 таблиц, CRUD, каскады, откат удаления, LAZY и JOIN FETCH, профиль, уникальность, роли, дедлайн, оценивание, отзывы и результаты.
- [7 модульных тестов](src/test/java/dev/academy/service/QuizScoringTest.java) проверяют ключи, дубли, одиночный и множественный выбор и округление.
- В негативных сценариях PostgreSQL намеренно отклоняет вставку дубля и удаление связанного курса. В журнале возможны сообщения SQLState 23505 и 23503. Итог смотрите в сводке Maven и `target/surefire-reports`.

Итог локального прогона на JDK 21 и PostgreSQL 18

```text
Tests run: 24, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

[GitHub Actions](.github/workflows/verify.yml) при push и pull request проверяет синтаксис JavaScript и пробелы в изменениях, запускает Maven, собирает Docker-образ, поднимает Compose, проверяет демоданные и API, затем сохраняет JAR в артефактах сборки.
