# GymBro

GymBro - это REST API для поиска партнёров по тренировкам. Пользователи
заполняют анкеты, выбирают виды спорта и залы, просматривают ленту и ставят лайки.
Взаимный лайк создаёт мэтч, как в Тиндере.

Система разделена на микросервисы (см. «Микросервисы» и «Запуск» ниже).
Общий Swagger UI через gateway: http://localhost:8080/swagger-ui.html

## Акторы

| Актор | Описание |
|-------|----------|
| **User** | Пользователь, который ищет напарника для занятий спортом |
| **Trainer** | Тренер, набирающий группы для тренировок (требуется подтверждённый сертификат) |
| **Admin** | Администратор, модерирующий пользователей, залы, тренировки и сертификаты |

### User

```mermaid
%%{init: {"theme": "base", "themeVariables": {"primaryColor": "transparent", "primaryBorderColor": "#333", "primaryTextColor": "#333", "lineColor": "#333", "background": "transparent", "edgeLabelBackground": "#ffffff"}, "flowchart": {"curve": "basis", "nodeSpacing": 30, "rankSpacing": 70}}}%%
flowchart LR
    classDef uc fill:none,stroke:#333,color:#333
    classDef actor fill:none,stroke:none,color:#333

    user["🧍<br/>User"]:::actor

    register(["Зарегистрироваться"]):::uc
    editProfile(["Редактировать профиль"]):::uc
    feed(["Листать ленту анкет"]):::uc
    eventSearch(["Поиск партнёра на событие"]):::uc
    matches(["Просмотр мэтчей"]):::uc

    profileData(["Имя, возраст, виды спорта,<br/>залы с абонементом"]):::uc
    gymRequest(["Создать заявку на добавление зала"]):::uc
    like(["Ставить лайк"]):::uc
    complaint(["Создать жалобу"]):::uc
    chooseEvent(["Выбрать из предложенных"]):::uc
    proposeEvent(["Предложить своё"]):::uc
    chat(["Создать чат с мэтчем"]):::uc

    user --- register
    user --- editProfile
    user --- feed
    user --- eventSearch
    user --- matches

    register -. "«include»" .-> profileData
    editProfile -. "«extend»" .-> profileData
    editProfile -. "«extend»" .-> gymRequest
    feed -. "«extend»" .-> like
    feed -. "«extend»" .-> complaint
    eventSearch -. "«extend»" .-> chooseEvent
    eventSearch -. "«extend»" .-> proposeEvent
    matches -. "«extend»" .-> chat
```

### Admin

```mermaid
%%{init: {"theme": "base", "themeVariables": {"primaryColor": "transparent", "primaryBorderColor": "#333", "primaryTextColor": "#333", "lineColor": "#333", "background": "transparent", "edgeLabelBackground": "#ffffff"}, "flowchart": {"curve": "basis", "nodeSpacing": 30, "rankSpacing": 70}}}%%
flowchart LR
    classDef uc fill:none,stroke:#333,color:#333
    classDef actor fill:none,stroke:none,color:#333

    admin["🧍<br/>Admin"]:::actor

    ban(["Бан пользователя"]):::uc
    reviewComplaints(["Разбор жалоб"]):::uc
    verifyGym(["Верификация заявок на добавление зала"]):::uc
    deleteSpam(["Удаление спам-тренировок"]):::uc
    verifyCert(["Верифицировать сертификат тренера"]):::uc

    admin --- ban
    admin --- verifyGym
    admin --- deleteSpam
    admin --- verifyCert

    ban -. "«include»" .-> reviewComplaints
```

### Trainer

```mermaid
%%{init: {"theme": "base", "themeVariables": {"primaryColor": "transparent", "primaryBorderColor": "#333", "primaryTextColor": "#333", "lineColor": "#333", "background": "transparent", "edgeLabelBackground": "#ffffff"}, "flowchart": {"curve": "basis", "nodeSpacing": 30, "rankSpacing": 70}}}%%
flowchart LR
    classDef uc fill:none,stroke:#333,color:#333
    classDef actor fill:none,stroke:none,color:#333

    trainer["🧍<br/>Trainer"]:::actor

    group(["Набирать группу для тренировок"]):::uc
    attachCert(["Приложить сертификат"]):::uc
    hourlyRate(["Указать цену часа занятия"]):::uc

    trainer --- group
    trainer --- attachCert
    trainer --- hourlyRate
```



## Микросервисы

С лабораторной работы №2 система разделена на микросервисы. Клиент обращается только
к gateway на порту 8080. Сервисы находят друг друга через Eureka, а настройки берут
из Config Server.

```mermaid
flowchart LR
    client(["Клиент / Swagger"]) --> gateway

    subgraph infra["Инфраструктура"]
        config["config-server :8888<br/>config-repo/"]
        eureka["eureka-server :8761"]
    end

    gateway["gateway :8080"] -->|"/api/v1/users"| identity
    gateway -->|"/api/v1/sports, gyms, gym-requests"| catalog
    gateway -->|"/api/v1/profiles"| profile
    gateway -->|"/api/v1/feed, likes, matches"| matching
    gateway -->|"/api/v1/notifications"| notification
    gateway -->|"/api/v1/files"| files

    identity["identity-service :8082<br/>WebFlux + JPA"] --- identityDb[("identity-db")]
    catalog["catalog-service :8083<br/>WebFlux + R2DBC"] --- catalogDb[("catalog-db")]
    profile["profile-service :8084<br/>MVC + JPA"] --- profileDb[("profile-db")]
    matching["matching-service :8085<br/>MVC + JPA"] --- matchingDb[("matching-db")]
    notification["notification-service :8086<br/>MVC + JPA"] --- notificationDb[("notification-db")]
    files["file-service :8087<br/>MVC + JPA"] --- fileDb[("file-db")]
    files --- minio[("MinIO")]
    kafka[("Kafka, 3 брокера")]
    matching -->|"match-events"| kafka
    identity -->|"certificate-events"| kafka
    catalog -->|"gym-request-events"| kafka
    files -->|"file-events"| kafka
    kafka --> notification

    catalog -. Feign .-> identity
    profile -. Feign .-> identity
    profile -. Feign .-> catalog
    matching -. Feign .-> identity
    matching -. Feign .-> profile
```

| Сервис | Что делает | Стек | Порт |
|---|---|---|---|
| `config-server` | Отдаёт настройки из папки `config-repo/` (режим `native`): общий `application.yml` и `<сервис>/application-dev.yml` для профиля `dev` | Spring Cloud Config | 8888 |
| `eureka-server` | Реестр сервисов | Spring Cloud Netflix Eureka | 8761 |
| `gateway` | Единственный вход: маршруты `lb://<сервис>`, Circuit Breaker на каждый сервис, общий Swagger | Spring Cloud Gateway (WebFlux) | 8080 |
| `identity-service` | Учётные записи, роли, статусы, вход и выдача JWT, сертификаты тренеров; мягкое удаление | **Reactor + Spring Data JPA** | 8082 |
| `catalog-service` | Виды спорта, залы, заявки на залы | **Reactor + R2DBC** | 8083 |
| `profile-service` | Анкеты, виды спорта с уровнем и залы в анкете, подбор кандидатов в ленту | Spring MVC + JPA | 8084 |
| `matching-service` | Лента, лайки, мэтчи | Spring MVC + JPA | 8085 |
| `notification-service` | Уведомления о мэтчах и решениях по сертификатам и заявкам на залы | Spring MVC + JPA + Kafka | 8086 |
| `file-service` | Загрузка, получение и удаление файлов; метаданные в PostgreSQL, содержимое в MinIO | Spring MVC + JPA + MinIO + Kafka | 8087 |

### Как сервисы общаются

- У каждого сервиса **своя база** в своём контейнере PostgreSQL и свой changelog Liquibase.
  Внешних ключей между базами нет: соседние сущности хранятся как обычные идентификаторы.
  Поэтому пользователь удаляется мягко (флаг `deleted`), а связанные данные удаляются
  потребителями события `UserDeleted`.
- Соседей вызывают через **Feign**, клиенты лежат в пакете `<сосед>.client`. Сервис-владелец
  отдаёт данные через внутренние эндпоинты `/internal/v1/...`. Gateway их наружу не
  пропускает, в Swagger их тоже нет. Ответы — записи `XxxSnapshot`, а не сущности.
- `RemoteCalls` переводит ответы соседа в исключения: 4xx становятся доменными
  исключениями (404 → «не найдено»), а 5xx, таймауты и открытый автомат —
  503 «Сервис временно недоступен».
- `identity-service` отправляет `UserStateChanged` после регистрации, изменения пользователя
  или роли и `UserDeleted` после удаления. `catalog-service` отправляет `CatalogItemChanged`
  при создании/изменении спорта или зала и `CatalogItemDeleted` при удалении. Сервисы анкет
  и мэтчей держат полученные снимки в памяти. При отсутствии снимка они один раз запрашивают
  данные через Feign; после перезапуска кэш вновь наполняется через Feign и новые события.
  Проверка текущих прав остаётся синхронной. Для каталога допускается небольшая
  задержка между изменением и обновлением снимка; событие удаления также очищает ссылки в анкетах.
- Лента matching → profile остаётся синхронной из-за фильтрации и пагинации по анкетам.
  Уведомления и очистка связанных данных идут через Kafka.
- События `MatchCreated`, `CertificateReviewed` и `GymRequestReviewed` также уходят в Kafka.
  `notification-service` сохраняет уведомления в своей базе;
  уникальная пара `(event_id, recipient_id)` защищает от повторной доставки. Топики имеют
  три партиции, три реплики и `min.insync.replicas=2`; ошибки чтения после повторов уходят в DLT.
  При `UserDeleted` profile-service удаляет анкету, matching-service — лайки и мэтчи,
  file-service — объекты пользователя и их метаданные. Повторная доставка безопасна.
  При удалении спорта или зала profile-service убирает соответствующие ссылки из анкет.
  Кэш не является постоянной репликой БД. Пока нет transactional outbox: если брокер недоступен
  сразу после коммита базы, событие может быть потеряно. Эти ограничения нужно устранить
  перед использованием вне учебного стенда. Текущий кэш рассчитан на один экземпляр
  каждого сервиса в docker-compose; для нескольких экземпляров нужна отдельная подписка
  каждого экземпляра или постоянная реплика в БД.

### Уведомления

`GET /api/v1/notifications/me?page=0&size=20` возвращает уведомления текущего пользователя
и общее число в `X-Total-Count`. `POST /api/v1/notifications/{id}/read` отмечает собственное
уведомление прочитанным; чужой `id` возвращает 404. `GET /api/v1/notifications/stream` открывает
SSE-поток для текущего пользователя. Все три маршрута требуют Bearer JWT.

### Файлы

`POST /api/v1/files` принимает `multipart/form-data`: поле `file` и параметр `purpose`
(`CERTIFICATE`, `PROFILE` или `OTHER`). Ответ `201` содержит UUID файла, его метаданные
и заголовок `Location`. Допустимы JPEG, PNG и PDF до 10 МиБ; для `PROFILE` — только
изображения. Сервис сверяет заявленный MIME с сигнатурой файла.

`GET /api/v1/files/{id}/meta` возвращает метаданные, `GET /api/v1/files/{id}` скачивает
файл, `DELETE /api/v1/files/{id}` удаляет его. Доступ есть владельцу и администратору;
все запросы требуют Bearer JWT. Объекты хранятся в отдельном бакете MinIO, метаданные —
в `file-db`. После загрузки и удаления публикуются `FileUploaded` и `FileDeleted`
в топик `file-events`. При удалении пользователя файлы очищаются по событию `UserDeleted`.

Чтобы приложить сертификат, сначала загрузите файл с `purpose=CERTIFICATE`, затем передайте
его `id` в поле `fileId` запроса `POST /api/v1/certificates`. Identity проверяет через
file-service, что файл доступен владельцу и имеет нужное назначение. Ранее сохранённые
сертификаты со ссылкой `fileUrl` продолжают читаться, но новые заявки требуют `fileId`.
Удаление уже прикреплённого файла пока не блокируется: UUID останется в сертификате,
поэтому такой файл нельзя удалять до завершения проверки.
Запись в PostgreSQL, удаление объекта в MinIO и публикация в Kafka
пока не объединены в одну надёжную транзакцию: при частичном сбое потребуется очистка
или повтор операции.

### Circuit Breaker (Resilience4j)

- **На Feign-клиентах.** Автомат размыкается, если из последних 10 вызовов соседа
  (минимум 5) половина закончилась сбоем. Через 10 секунд он пропускает 2 пробных запроса.
  Ответы 4xx сбоем не считаются. Таймаут Feign — 3 с.
- **Недоступный сосед — всегда 503.** Если profile-service недоступен, fallback клиента ленты
  не подменяет ответ пустой страницей, а отвечает 503 «Сервис анкет временно недоступен»:
  иначе пустую ленту нельзя было бы отличить от сбоя. Так же 503 с понятным текстом отвечаем,
  если недоступны identity или catalog. Ответы соседа 4xx (например, «нет анкеты») пробрасываются как есть.
- **В gateway.** У каждого маршрута свой автомат. Если сервис не отвечает или его нет
  в Eureka, gateway сразу отдаёт 503 из `/fallback/<сервис>`, а остальные сервисы
  продолжают работать.

### Reactor

- **catalog-service — Reactor + R2DBC.** Весь путь от контроллера до базы неблокирующий
  (`Mono`/`Flux`, `R2dbcRepository`). Liquibase умеет только JDBC, поэтому миграции идут
  отдельным подключением при старте. Блокирующий Feign-вызов в identity вынесен на
  `Schedulers.boundedElastic()`.
- **identity-service — Reactor + Spring Data JPA.** Контроллеры и сценарии возвращают `Mono`,
  а каждое обращение к JPA-репозиторию выполняется через `BlockingJpa`: `TransactionTemplate`
  внутри `Mono.fromCallable(...).subscribeOn(Schedulers.boundedElastic())`. Так блокирующий
  JDBC не занимает потоки event loop.
- В обоих сервисах текущий пользователь (субъект JWT) берётся из `ReactiveSecurityContextHolder`
  в контексте Reactor, а не из потока запроса.

### Слои внутри сервиса

- `web` отвечает за HTTP-методы, пути, входную валидацию и статусы ответа.
- `dto` описывает запросы и ответы. Entity напрямую в HTTP не отдаётся;
  например, пароль отсутствует в `UserResponse`.
- `api` — интерфейсы сценариев для контроллеров и контракты (`XxxDirectory`, `XxxSnapshot`) для соседей.
- `application`/`service` выполняет сценарии, проверяет права и задаёт границы транзакций.
- `domain` хранит бизнес-инварианты без зависимостей от Spring и JPA.
- `model` и `repository` содержат сущности и Spring Data репозитории прежней структуры;
  сценарии обращаются к ним через порты и адаптеры хранения.
- `client` — Feign-клиенты соседних сервисов.
- `shared` (своя копия в каждом сервисе) — ошибки, текущий пользователь, пагинация, OpenAPI.

В identity-, catalog-, profile- и matching-service доменные объекты отделены от сущностей
JPA/R2DBC. Сценарии работают через порты хранения, а адаптеры преобразуют объекты домена
в записи базы и обратно. В matching-service порты входа и выхода находятся в `application`,
JPA-сущности — в `adapter.out.persistence`. ArchUnit проверяет отсутствие зависимостей
домена от Spring и сценариев от репозиториев и адаптеров хранения.

## Авторизация и роли

### Как получить токен

Пользователей создаёт только администратор (супервайзер), самостоятельной регистрации нет.
Первый администратор создаётся миграцией: `admin@gymbro.local` / `admin12345`.

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
     -H 'Content-Type: application/json' \
     -d '{"email":"admin@gymbro.local","password":"admin12345"}'
# {"accessToken":"eyJ...","tokenType":"Bearer","expiresIn":3600}
```

Токен передаётся в заголовке `Authorization: Bearer <accessToken>`, в Swagger — кнопка Authorize.
Это JWT, подписанный HS256 общим секретом `JWT_SECRET_BASE64`: `sub` — id пользователя,
`role` — роль, `iss` — `gymbro-identity`, срок жизни — 1 час. Заголовок `X-User-Id`
больше не работает.

### Кто проверяет токен

- Токен выдаёт только identity-service. Проверяет его **каждый сервис сам**: Spring Security
  в режиме resource server с тем же секретом. Gateway просто передаёт заголовок дальше, поэтому
  прямой запрос к сервису в обход gateway тоже требует токен.
- Без токена доступны: вход, чтение справочника видов спорта и залов, `/internal/**`
  (межсервисные вызовы, наружу через gateway не маршрутизируются), health и Swagger.
- Отказы Spring Security приходят тем же ProblemDetail, что и остальные ошибки:
  401 с `WWW-Authenticate: Bearer` — нет токена, токен истёк, подпись или issuer чужие;
  403 — не хватает прав.

### Пароли

Пароли хранятся только как хэш BCrypt (миграция `03-password-hashes.yaml` перехэшировала
старые записи). Ни один ответ API, где участвует пользователь, пароль не содержит:
`UserResponse`, токен и снимки для соседних сервисов его не включают.

### Роли

Роль хранится в `users.role` и попадает в токен при входе.

| Действие | USER | TRAINER | ADMIN |
|---|:---:|:---:|:---:|
| Своя анкета, лента, лайки, мэтчи, заявка на зал | ✓ | ✓ | ✓ |
| Приложить сертификат тренера | ✓ | ✓ | — |
| Указать цену часа занятия | — | ✓ | — |
| Читать, менять, удалять свою учётную запись | ✓ | ✓ | ✓ |
| Создавать пользователей, видеть их список, назначать роли USER/ADMIN | — | — | ✓ |
| Читать, менять, удалять чужую учётную запись | — | — | ✓ |
| Менять справочник видов спорта и залов | — | — | ✓ |
| Рассматривать заявки на залы | — | — | ✓ |
| Верифицировать сертификаты тренеров | — | — | ✓ |

Права проверяются на двух уровнях. Грубо — по роли из токена в фильтре Spring Security
(`hasRole`). Точно — в сервисе по актуальной роли и статусу из identity. Поэтому
заблокированный или разжалованный пользователь теряет права сразу, даже со старым токеном,
а новые права после повышения появляются, когда пользователь войдёт заново.

### Как стать тренером

1. Пользователь загружает сертификат или диплом через `POST /api/v1/files` с
   `purpose=CERTIFICATE`, затем вызывает `POST /api/v1/certificates` с `sportId` и UUID
   загруженного файла в `fileId`. Сертификат получает статус PENDING; по одному
   виду спорта на проверке может быть только один сертификат. Свои сертификаты —
   `GET /api/v1/certificates/me`.
2. Администратор видит очередь `GET /api/v1/certificates?status=PENDING` (общее количество —
   в `X-Total-Count`) и одобряет (`POST /api/v1/certificates/{id}/approve`) или отклоняет
   (`.../reject`) сертификат.
3. При одобрении пользователь получает роль TRAINER (транзакция №3). Напрямую назначить
   TRAINER нельзя — только через одобренный сертификат; снять роль можно, назначив USER.
4. Тренер указывает цену часа: `PUT /api/v1/profiles/me/hourly-rate` с `{"hourlyRate": 1500}`
   (рубли, от 1 до 100 000; `null` убирает цену).
5. В анкете (`GET /api/v1/profiles/{userId}`) и в карточке ленты тренер выделен блоком
   `"trainer": {"certificateVerified": true, "hourlyRate": 1500}`. У остальных блока нет.
   Если identity временно недоступен, анкета и лента отвечают 503: признак тренера
   нельзя проверить, а молча скрыть его значило бы выдать сбой за ответ.

Сценарий «Набирать группу для тренировок» в проект пока не входит.

## Запуск

Нужен Docker. Из корня проекта:

```bash
docker compose up --build -d
```

Первая сборка занимает несколько минут: собираются образы сервисов, зависимости кешируются
между сборками. Compose сам соблюдает порядок запуска: базы → config-server и eureka →
сервисы → gateway. Примерно через 30 секунд после старта сервисы находят друг друга
через Eureka.

| Что | Адрес |
|---|---|
| Общий Swagger (переключатель сервисов справа сверху) | http://localhost:8080/swagger-ui.html |
| Eureka (зарегистрированные сервисы) | http://localhost:8761 |
| Базы identity / catalog / profile / matching / notification / file | `localhost:5434` / `5435` / `5436` / `5437` / `5438` / `5439` |
| MinIO API / консоль | `localhost:9000` / `localhost:9001` |

Все настройки окружения лежат в `.env` в корне проекта (в git его нет). Перед первым запуском
скопируйте шаблон `.env.example` в `.env` и впишите ключ подписи токенов `JWT_SECRET_BASE64`:
без него compose не стартует. Ключ можно сгенерировать командой `openssl rand -base64 32`.
Как получить токен — в разделе «Авторизация и роли».

Тот же `.env` читают сервисы, запущенные из IDE (конфигурации в `.run/`): identity, catalog,
profile и matching подключают его через `spring.config.import: optional:file:.env[.properties]`.
Поэтому секрет, логины, пароли и порты баз берутся из одного места и в Docker, и в IDE.
В Docker-образ `.env` не попадает, там значения передаёт docker-compose.

Проверка Circuit Breaker: `docker compose stop profile-service`. Лента
(`GET /api/v1/feed`) ответит 503 «Сервис анкет временно недоступен» из fallback matching,
а `GET /api/v1/profiles/{id}` — 503 из fallback gateway. После `docker compose start profile-service`
всё восстанавливается.

Остановить стек: `docker compose down`. Остановить и стереть базы: `docker compose down -v`.

Тесты (нужен Docker для Testcontainers) и проверка покрытия не ниже 70% в каждом модуле:

```bash
./gradlew check
```

Проверки `profile-service` запускают Kafka-контейнер и проверяют доставку событий в локальные
снимки. Проверка `file-service` запускает MinIO-контейнер и читает загруженный объект обратно.

## Схема БД

Ниже логическая схема всей предметной области. Физически таблицы разнесены по базам
сервисов: `users` и `certificates` лежат в identity-db, `sports`, `gyms` и `gym_requests` — в catalog-db,
`user_profiles`, `user_sports` и `user_gyms` — в profile-db, а `likes` и `matches` — в matching-db.
Связи между таблицами разных баз — это обычные идентификаторы без внешних ключей, их целостность
проверяет код через вызовы соседнего сервиса. Внешние ключи остались только внутри одной базы.

```mermaid
erDiagram
    users ||--o| user_profiles : "имеет анкету"
    users ||--o{ gym_requests : "подаёт author_id"
    users o|--o{ gym_requests : "рассматривает reviewed_by"
    gyms o|--o{ gym_requests : "создан по заявке gym_id"
    user_profiles ||--o{ user_sports : "выбирает"
    sports ||--o{ user_sports : "вид спорта"
    user_profiles ||--o{ user_gyms : "выбирает"
    gyms ||--o{ user_gyms : "зал"
    users ||--o{ likes : "отправитель from_user_id"
    users ||--o{ likes : "получатель to_user_id"
    users ||--o{ matches : "участник user1_id"
    users ||--o{ matches : "участник user2_id"
    users ||--o{ certificates : "прикладывает trainer_id"
    users o|--o{ certificates : "проверяет reviewed_by"
    sports ||--o{ certificates : "вид спорта"

    users {
        bigint id PK
        varchar email UK
        varchar password
        varchar role
        varchar status
        timestamp created_at
    }
    user_profiles {
        bigint id PK
        bigint user_id FK,UK
        varchar name
        date birth_date
        text about
        integer hourly_rate "цена часа, только у тренера"
        timestamp updated_at
    }
    sports {
        bigint id PK
        varchar name UK
    }
    gyms {
        bigint id PK
        varchar name
        varchar city
        varchar address
    }
    gym_requests {
        bigint id PK
        bigint author_id FK
        varchar name
        varchar city
        varchar address
        varchar status
        bigint reviewed_by FK
        bigint gym_id FK
        timestamp created_at
    }
    user_sports {
        bigint id PK
        bigint profile_id FK
        bigint sport_id FK
        varchar level
    }
    user_gyms {
        bigint id PK
        bigint profile_id FK
        bigint gym_id FK
    }
    likes {
        bigint id PK
        bigint from_user_id FK
        bigint to_user_id FK
        timestamp created_at
    }
    matches {
        bigint id PK
        bigint user1_id FK
        bigint user2_id FK
        timestamp created_at
    }
    certificates {
        bigint id PK
        bigint trainer_id FK
        bigint sport_id FK
        varchar file_url "только старые записи"
        uuid file_id "новые записи"
        varchar status "PENDING | APPROVED | REJECTED"
        bigint reviewed_by FK
        timestamp created_at
    }
```

Типы связей:

- One-to-Many / Many-to-One: пользователь и его заявки на залы (`gym_requests.author_id`), пользователь и лайки (`likes.from_user_id`, `likes.to_user_id`), пользователь и его сертификаты (`certificates.trainer_id`).
- Many-to-Many: анкеты и залы через `user_gyms`.
- Many-to-Many с дополнительным полем: анкеты и виды спорта через `user_sports.level`.
- Дополнительно One-to-One: учётная запись и необязательная анкета.

## Эндпоинты

Префикс всех путей — `/api/v1`. 
Эндпоинты см в Swagger: http://localhost:8080/swagger-ui.html

### Пагинация

Для всех HTTP-списков: `page=0` по умолчанию, `size=20`, максимум 50. Завышенный
size урезается до 50. В MVC-сервисах это делают свойства `spring.data.web.pageable` из
`config-repo/application.yml`, в WebFlux-сервисах — `WebFluxConfiguration`.

## Транзакции

### №1: одобрение заявки на зал

`GymRequestService.approve` в catalog-service — реактивная транзакция R2DBC
(`TransactionalOperator`):

1. До транзакции проверяет активного администратора: это вызов identity, и он не должен
   держать подключение к базе.
2. Блокирует строку заявки (`SELECT ... FOR UPDATE`) и проверяет статус PENDING.
3. Проверяет отсутствие зала по городу и адресу.
4. Создаёт зал.
5. Сохраняет APPROVED, reviewedBy и gymId в заявке.

Если сохранение решения падает, INSERT зала откатывается, иначе мог бы остаться
зал с незакрытой заявкой.

### №2: лайк и взаимное совпадение

`MatchingService.like` в matching-service выполняется под `@Transactional`:

1. Определяет отправителя и проверяет получателя, запрещает лайк самому себе.
2. Получает транзакционную advisory-блокировку PostgreSQL для пары пользователей.
3. Проверяет отсутствие повторного лайка и сохраняет его.
4. Ищет встречный лайк; если он есть, находит или создаёт Match.

Без согласования два встречных запроса могли бы оба не увидеть ещё не
зафиксированный встречный лайк, и совпадение не появилось бы. Одна транзакция
обеспечивает атомарность лайка и совпадения.

### №3: одобрение сертификата тренера

`CertificateService.approve` в identity-service — транзакция JPA через `BlockingJpa`
(`TransactionTemplate` на `boundedElastic`):

1. До транзакции проверяет активного администратора.
2. Блокирует строку сертификата (`SELECT ... FOR UPDATE`) и проверяет статус PENDING.
3. Проверяет, что автор не заблокирован и не удалён.
4. Сохраняет APPROVED и reviewedBy в сертификате и меняет роль автора USER → TRAINER.

Роль не должна смениться без одобренного сертификата, а одобренный сертификат — остаться
без роли. Блокировка не даёт двум администраторам рассмотреть один сертификат одновременно.

### Обновления профиля

Изменение полей и коллекций анкеты также транзакционно. Для существующего профиля
перед изменением берётся блокировка строки. 

## Ошибки

Общий `ApiExceptionHandler` возвращает ProblemDetail (`status`, `title`, `detail`).
Для ошибок полей добавляется `errors`. Статусы: 400 — некорректные данные;
401 — нет действительного Bearer-токена или пользователь из токена не найден;
403 — недостаточно прав для роли или пользователь заблокирован; 404 — объект не найден; 409 — дубликат или конфликт состояния;
500 — неожиданная внутренняя ошибка; 503 — соседний сервис недоступен (ответ сервиса
или fallback gateway). 

