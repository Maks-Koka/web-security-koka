# Web-application security: лабораторні роботи

**Студент:** Кока Максим Сергійович
**Університет:** ЧНУ ім. Юрія Федьковича
**Стек:** Java 21, Spring Boot 3.5, Spring Security, MongoDB, JWT (jjwt 0.12)

Застосунок: REST API бібліотеки (`/api/v1/books`). Кожна лабораторна лежить в окремій гілці:

| Завдання | Гілка | Що зроблено | Файл із запитами |
|---|---|---|---|
| Task 1–2 | `step-1-web-app` | CRUD книжок + MongoDB | `src/test/http/crud.http` |
| Task 3 | `step-2-basic-auth` | Basic-авторизація на всіх запитах (koka / koka123) | `src/test/http/basic-authorization.http` |
| Task 4 | `step-3-csrf-audit` | CSRF, аудит (createdBy, lastModifiedBy, дати, version) | `src/test/http/csrf-audit.http` |
| Task 5 | `step-4-multi-user` | 3 користувачі, обмеження за ролями у filter chain | `src/test/http/multi-user.http` |
| Task 6 | `step-5-annotations` | `@PreAuthorize` на маршрутах | `src/test/http/annotations.http` |
| Task 7 | `step-6-junit` | 10 JUnit-тестів доступу | `src/test/java/.../AccessTests.java` |
| Task 8 | `step-7-jwt` | Видача JWT `POST /auth/authenticate` | Postman → папка *Task 8* |
| Task 9 | `master` | Доступ до маршрутів з JWT для різних ролей | Postman → папка *Task 9* (10 запитів) |
| Task 10 | `master` | Аудит-нотатки з JWT `GET /api/v1/books/audit` | Postman → папка *Task 10* (5 запитів) |

## Ролі

| Роль | Права |
|---|---|
| USER | читати книжки |
| ADMIN | читати, створювати, змінювати |
| SUPERADMIN | усе, разом із видаленням |

Користувачі у Task 5–7 (Basic): `user/user`, `admin/admin`, `superadmin/superadmin`.
Користувачі у Task 8–10 (JWT, зберігаються в MongoDB): `user@chnu.edu.ua/user`, `admin@chnu.edu.ua/admin`, `superadmin@chnu.edu.ua/superadmin`.

## Запуск

```powershell
docker compose up -d          # MongoDB на 27017 (якщо Mongo вже запущена, цей крок можна пропустити)
./mvnw spring-boot:run        # застосунок на http://localhost:8080
./mvnw test                   # Task 7: 10 тестів доступу (база не потрібна)
```

Якщо порт 8080 зайнятий: `./mvnw spring-boot:run "-Dspring-boot.run.arguments=--server.port=8085"`, і в Postman зміни змінну `baseUrl`.

## Postman (Task 8–10)

1. Import → `postman/web-security-koka.postman_collection.json`.
2. Запусти три запити з папки *Task 8*. Токени збережуться в змінних колекції автоматично.
3. Task 8: скопіюй `token` з відповіді, встав на https://jwt.io і зроби скріншот розібраного payload (`sub`, `fullName`, `authorities`, `iat`, `exp`).
4. Task 9: виконай 10 запитів, зроби 10 скріншотів і поклади їх у `screenshots/task9/`.
5. Task 10: виконай 5 запитів і зроби 5 скріншотів (для Moodle та `screenshots/task10/`).
