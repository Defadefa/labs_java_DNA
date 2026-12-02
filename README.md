# Chess Club

Лабораторная работа №1, дисциплина «Программирование кроссплатформенных приложений»:
сервис шахматного клуба на Java. Система хранит пользователей клуба с разными ролями,
турниры и сыгранные партии, считает турнирную таблицу (в том числе в несколько потоков)
и ведёт очередь заявок на вступление в клуб.
(клиент-серверное приложение на Spring с базой данных PostgreSQL).

## Технологии

- Java 17
- Spring Boot 4.1.2
- Maven
- Lombok
- JUnit 5 (`spring-boot-starter-test`)
- SLF4J (логирование в многопоточном расчёте)
- CI: запуск unit-тестов при каждом push и Merge/Pull Request

## Структура проекта

Базовый пакет: `org.chessclub`

| Пакет / класс | Назначение |
|---|---|
| `ChessClubApplication` | Точка входа Spring Boot приложения |
| `ChessClubDemo` | Демонстрация работы: создание пользователей, поиск, турнир, партии, турнирная таблица, многопоточный расчёт |
| `enums` | `UserRole` (`ADMIN`, `MANAGER`, `MEMBER`), `GameResult` (`WHITE_WIN`, `BLACK_WIN`, `DRAW`), `TournamentStatus` (`PLANNED`, `IN_PROGRESS`, `FINISHED`) |
| `model` | Доменные классы (см. ниже) |
| `repository` | Хранение объектов в памяти: обобщённый интерфейс `Repository<T, ID>` и реализации `InMemoryUserRepository`, `InMemoryTournamentRepository` |
| `service` | Бизнес-логика: `StandingsService`, `MembershipQueueService` |
| `concurrent` | Многопоточность: `ParallelStandingsCalculator`, `NamedThreadFactory` |
| `util` | Вспомогательные классы (пока пуст) |

### Модель (`model`)

- `User` — абстрактный базовый класс пользователя (id, имя, email, роль). Проверяет, что имя не пустое, а email содержит `@`. Содержит абстрактный метод `describePermissions()`.
- `AdminUser`, `ManagerUser`, `MemberUser` — наследники `User` для ролей `ADMIN`, `MANAGER`, `MEMBER`; каждый по-своему описывает права. `ManagerUser` дополнительно хранит специализацию, `MemberUser` — рейтинг, дату вступления и признак активного членства.
- `Game` — партия между двумя участниками (белые, чёрные, результат, дата). Нельзя создать партию с `null` или игрока с самим собой.
- `Tournament` — турнир: название, дата, статус, множество участников и список партий. Партию можно добавить, только если оба игрока — участники турнира.

### Репозитории (`repository`)

`Repository<T, ID>` задаёт операции: `add`, `findById`, `findAll`, `remove`, `count`.

- `InMemoryUserRepository` — хранит пользователей; дополнительно поиск по роли (`findByRole`) и по части имени без учёта регистра (`findByNameContains`). Добавление пользователя с существующим id запрещено.
- `InMemoryTournamentRepository` — хранит турниры; дополнительно поиск по статусу (`findByStatus`).

### Сервисы (`service`)

- `StandingsService` — подсчёт очков игрока в турнире (победа — 1, ничья — 0,5), построение таблицы (сортировка по очкам, при равенстве — по рейтингу) и её форматированный вывод.
- `MembershipQueueService` — очередь заявок на вступление: подать заявку (`submit`), одобрить следующую (`approveNext`), посмотреть следующую (`peekNext`), количество ожидающих (`pendingCount`).

### Многопоточность (`concurrent`)

- `ParallelStandingsCalculator` — считает очки всех участников турнира параллельно в пуле потоков (`ExecutorService`, заданное число потоков). В лог выводится, какой поток обработал какого игрока. Результат — `Map<Long, Double>` (id игрока → очки).
- `NamedThreadFactory` — фабрика потоков, которая даёт потокам имена вида `standings-worker-1`, `standings-worker-2`, …

### Использованные структуры данных

| Структура | Где используется |
|---|---|
| `LinkedHashMap` | репозитории (хранение по id с сохранением порядка добавления), турнирная таблица |
| `LinkedHashSet` | участники турнира (без дубликатов, порядок сохраняется) |
| `ArrayList` | партии турнира, результаты поиска |
| `ArrayDeque` (`Queue`) | очередь заявок на вступление |
| `ConcurrentHashMap` | результаты параллельного расчёта |

## Принципы

- каждый класс решает одну задачу (принцип единственной ответственности);
- хранение данных отделено от логики: интерфейс `Repository` и сервисы;
- роли пользователей реализованы через enum `UserRole` и иерархию `User` → `AdminUser` / `ManagerUser` / `MemberUser`;
- явные типы вместо `var`.

## Тесты

Каталог `src/test/java/org/chessclub`:

| Тест | Что проверяет |
|---|---|
| `model/UserHierarchyTest` | иерархию пользователей и роли |
| `model/TournamentTest` | участников и партии турнира |
| `repository/UserRepositoryTest` | добавление, запрет дубликатов id, поиск по id / роли / имени, удаление |
| `service/StandingsServiceTest` | очки за победу белых / чёрных и за ничью, сортировку таблицы по очкам, разрешение ничьей по рейтингу, форматированный вывод |
| `service/MembershipQueueServiceTest` | обработку заявок в порядке поступления (FIFO), пустую очередь, запрет пустой заявки, счётчик ожидающих |
| `concurrent/ParallelStandingsCalculatorTest` | параллельный результат совпадает с последовательным; имена потоков |
| `ChessClubApplicationTests` | загрузку контекста Spring (`@SpringBootTest`) |

## Запуск

Требуется JDK 17 и Maven (или встроенный wrapper).

```bash
# сборка и запуск unit-тестов
./mvnw verify          # Windows: mvnw.cmd verify
```

Демонстрацию можно запустить из IntelliJ IDEA: метод `main` в классе `org.chessclub.ChessClubDemo`.

## CI

При каждом push и Merge/Pull Request автоматически запускается `mvn verify`
(GitLab: `.gitlab-ci.yml`, GitHub: `.github/workflows/ci.yml`).

## Ветки

Работа ведётся в ветке `lab1`, изменения отправляются через открытый Merge/Pull Request
в основную ветку.

## Лабораторная работа №2 — PostgreSQL + JPA + REST + Swagger

Лаб 1 не изменена. Лаб 2 добавлена рядом в ветке `lab2`:

- `entity/` — JPA-сущности `ClubUserEntity`, `TournamentEntity`, `GameEntity`
  (таблицы `club_users`, `tournaments`, `games`, `tournament_participants`, см. `schema.sql`);
- `dto/` — `ClubUserDto`, `TournamentDto`, `GameDto`, `StandingsEntryDto` (валидация + `@Schema` для Swagger);
- `repository/jpa/` — `ClubUserJpaRepository`, `TournamentJpaRepository`, `GameJpaRepository`
  (CRUD + фильтры `findByRole`, `findByFullNameContainingIgnoreCase`, `findByEmail`,
  `findByStatus`, `findByNameContainingIgnoreCase`, `findByTournamentId`, `findByResult`);
- `service/` — `ClubUserService`, `TournamentService`, `GameService`
  (CRUD + фильтры + турнирная таблица), `StandingsAsyncService` (`@Async("standingsExecutor")`
  — многопоточный расчёт таблицы лаб 2);
- `controller/` — `ClubUserController` (`/api/users`), `TournamentController`
  (`/api/tournaments`, включая `/standings` и `/standings/parallel`), `GameController`
  (`/api/games`) — REST CRUD + фильтры query-параметрами, аннотации `@Tag/@Operation/@ApiResponses`;
- `config/` — `OpenApiConfig` (Swagger), `AsyncConfig` (пул `standings-async-`).

PostgreSQL (локальный, без Docker): `localhost:5433/chessclub`
(пользователь `postgres`, пароль `111111`, база `chessclub` уже создана).
Настройки — `src/main/resources/application.properties`.
`spring.jpa.hibernate.ddl-auto=update` сам создаёт таблицы из сущностей,
чертёж схемы для PgAdmin — `schema.sql` в корне.

Запуск (одинаковый для лаб 2, 3, 4 — только ветка меняется):
```powershell
git checkout lab2   # или lab3 / lab4
.\mvnw.cmd clean spring-boot:run
```

Swagger: `http://localhost:8080/swagger-ui.html`, OpenAPI JSON: `/v3/api-docs`.

- лаб 2: открытый доступ, CRUD + фильтры (`?role=`, `?status=`, `/by-email`);
- лаб 3: те же запросы, но ошибки в формате `message + hint + path`
  (`GET /api/users/999999` → 404, дубль email → 409, пустое имя → 400);
- лаб 4: нажать Authorize в Swagger, войти
  `admin/admin123` (всё можно), `manager/manager123` (создавать, но не удалять),
  `member/member123` (только читать). Без логина — 401, мало прав — 403.

Тесты (`@SpringBootTest`, Mockito, без обращения к боевой БД, H2 в `src/test`):
`service/ClubUserServiceTest`, `service/TournamentServiceTest`,
`controller/ClubUserControllerTest`, `controller/TournamentControllerTest` —
всего 51 тест (`mvn test` — BUILD SUCCESS).

## Лабораторная работа №3 — Обработка исключений

Лаб 1 и лаб 2 не изменены по логике. Лаб 3 добавлена в ветке `lab3`:

- `exception/` — собственные исключения:
  - `ResourceNotFoundException` (404, наследуется от `NoSuchElementException`);
  - `EmailAlreadyExistsException` (409 Conflict, наследуется от `IllegalArgumentException`);
  - `InvalidDataException` (400, бизнес-валидация сервисов);
  - `ErrorResponse` — единый формат тела ошибки (`status`, `error`, `message`, `hint`, `path`, `timestamp`);
  - `GlobalExceptionHandler` (`@RestControllerAdvice`) — ОТДЕЛЬНЫЙ `@ExceptionHandler` на каждый тип:
    отдельно 404, отдельно 409, отдельно 400 (бизнес), отдельно 400 (валидация `@Valid`),
    отдельно fallback на `NoSuchElementException`/`IllegalArgumentException` и отдельно 500.
    У каждой ошибки есть подробное описание и подсказка, как исправить.
- `service/` — `ClubUserService`, `TournamentService`, `GameService` переведены
  с общих `IllegalArgumentException`/`NoSuchElementException` на новые типы.
- `controller/` — в `@ApiResponses` добавлены коды 409/500, чтобы в Swagger были описаны все ответы.
- Тесты: `controller/ExceptionHandlerTest` (MockMvc + `setControllerAdvice`, без реальной БД):
  404 с `hint`/`path`, 409 для дубля email, 400 для невалидных данных.

Проверка: `mvn test` — BUILD SUCCESS, всего 54 теста.

## Лабораторная работа №4 — Spring Security + роли + логирование

Лаб 1–3 не изменены по логике. Лаб 4 добавлена в ветке `lab4`:

- `config/SecurityConfig` — Spring Security, вход по HTTP Basic:
  - пользователи `admin/admin123` (роль ADMIN), `manager/manager123` (MANAGER), `member/member123` (MEMBER);
  - URL-правила: `GET /api/**` — любой вошедший, `POST/PUT /api/**` — MANAGER и ADMIN,
    `DELETE /api/**` — только ADMIN; Swagger (`/swagger-ui/**`, `/v3/api-docs/**`) открыт без логина;
  - те же правила продублированы аннотациями `@PreAuthorize` на методах контроллеров
    (`@EnableMethodSecurity`).
- `exception/GlobalExceptionHandler` — добавлены 401 (нет логина, подсказка с логинами)
  и 403 (не хватает роли, подсказка какие роли что могут); все ошибки пишутся в лог
  (`warn` для 4xx, `error` для 500).
- Логирование (SLF4J + Logback): `src/main/resources/logback-spring.xml` —
  вывод в консоль и в файл `logs/chessclub.log` (ротация по дням, 14 дней);
  логи в `ClubUserService` (создание/обновление/удаление), `TournamentService`,
  `GameService`. Папка `logs/` добавлена в `.gitignore`.
- Тесты: `controller/ApiSecurityTest` (`@SpringBootTest`, H2, без боевой БД):
  без логина — 401, MEMBER читает но не удаляет (403),
  MANAGER создаёт (201) но не удаляет (403), ADMIN удаляет (404 от сервиса).

Демо: в Swagger нажать Authorize, ввести `admin/admin123` и выполнять запросы;
повторить с `member/member123` на DELETE — будет 403. Лог смотреть в консоли
и в `logs/chessclub.log`.

Проверка: `mvn test` — BUILD SUCCESS, всего 58 тестов.
