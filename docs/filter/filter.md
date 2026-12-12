# Фильтрация задач: классы и методы

Краткое описание классов Telegram-бота (Spring Boot, Spring Data JPA, Caffeine, Postgres) · 9 декабря 2026

## Общая схема

Пользователь настраивает фильтр кнопками, изменения копятся в черновике (Caffeine, ключ `chatId`). Кнопка «Применить» сохраняет черновик в БД. Поиск строит `Specification` из фильтра и возвращает страницу задач.

## TaskFilter (record)

**Задача:** неизменяемое состояние фильтра. Один и тот же объект используется в кэше, при конвертации в сущность и в `Specification`.

**Поля:** `classNumbers`, `sections`, `taskLevels`, `titles` (все `Set`), `excludeCompleted` (boolean). Пустой набор означает «без ограничения по этому критерию».

**Методы:**

- `empty()` — пустой фильтр (все наборы пустые, `excludeCompleted = false`).
- `toggleClass(int)`, `toggleSection(Section)`, `toggleLevel(TaskLevel)`, `toggleTitle(String)` — если значение есть в наборе, убирают его, если нет, добавляют. Возвращают **новый** объект, старый не меняется.
- `withExcludeCompleted(boolean)` — возвращает копию с новым значением флага.
- `toggled(set, value)` — приватный общий помощник для четырёх `toggle`-методов.

## FilterDraftService

**Задача:** хранить черновик фильтра, пока пользователь его настраивает. Использует Caffeine: запись живёт 15 минут после последнего обращения, максимум 10 000 записей.

**Методы:**

- `get(chatId)` — вернуть черновик или пустой фильтр, если его нет.
- `update(chatId, UnaryOperator<TaskFilter>)` — атомарно изменить черновик через `compute`. Лямбда получает текущий фильтр и возвращает новый. Результат возвращается вызывающему коду для перерисовки клавиатуры.
- `put(chatId, filter)` — задать черновик целиком, например при загрузке сохранённого фильтра.
- `discard(chatId)` — удалить черновик (после «Применить» или отмены).

## CacheConfig (по желанию)

**Задача:** объявить `Cache<Long, TaskFilter>` как Spring-бин, чтобы настройки кэша (TTL, размер) жили в конфигурации, а не внутри сервиса.

## UserFilterEntity

**Задача:** хранить применённый фильтр пользователя в БД.

- Связь 1:1 с пользователем через `@OneToOne` и `@MapsId`: первичный ключ фильтра равен `id` пользователя.
- Поля: `classNumbers`, `sections`, `taskLevels`, `titles` (через `@ElementCollection`, каждая в своей таблице) и `excludeCompleted` (колонка `exclude_completed`).
- Коллекции загружаются лениво (`LAZY`), чтобы Hibernate не строил один запрос с произведением размеров четырёх наборов.
- Таблицы: `user_filter`, `user_filter_class_numbers`, `user_filter_sections`, `user_filter_task_levels`, `user_filter_titles`.

## UserFilterRepository

`JpaRepository<UserFilterEntity, Long>`. Поиск по `findById(userId)`.

## UserFilterService (имя условное)

**Задача:** перевод между доменным `TaskFilter` и сущностью `UserFilterEntity`.

- `load(userId)` — прочитать сохранённый фильтр (в транзакции, чтобы инициализировались ленивые коллекции) или вернуть пустой.
- `save(userId, filter)` — найти или создать сущность, заменить содержимое наборов и флаг, сохранить.
- `replace(target, source)` — приватный помощник: очистить набор и заполнить новыми значениями.

## TaskSpec

**Задача:** построить условие `WHERE` для `PhysicsTask` из фильтра.

- `by(filter, userId)` возвращает `Specification<PhysicsTask>`. Критерии соединяются через `AND`, значения внутри одного критерия через `OR` (`IN`). Пустые наборы условий не добавляют.
  - `classNumbers`, `sections`, `taskLevels`: условие `IN`.
  - `titles`: поиск по подстроке без учёта регистра, слова связаны через `OR`.
  - `excludeCompleted`: подзапрос `NOT EXISTS` к `Result` для данного пользователя. Задача считается пройденной, если для неё есть запись в `results`.
- `escapeLike(s)` — экранирует `\`, `%` и `_` в пользовательском вводе, чтобы он не работал как шаблон `LIKE`.

## PhysicsTaskRepository

`JpaRepository<PhysicsTask, Long>` плюс `JpaSpecificationExecutor<PhysicsTask>`. Второй интерфейс даёт метод `findAll(spec, pageable)`.

## Сервис поиска задач (имя условное)

**Задача:** выдать страницу задач под фильтром.

- `findTasks(userId, filter, page)` — собирает `PageRequest.of(page, PAGE_SIZE, Sort.by("classNumber", "section", "id"))` и вызывает `findAll(TaskSpec.by(filter, userId), pageable)`. Сортировка по `id` в конце делает порядок детерминированным. Возвращает `Page<PhysicsTask>`.

## Существующие сущности

- `PhysicsTask` — задача из задачника.
- `Result` — результат пользователя по задаче (таблица `results`: `result`, `userAnswer`, `dueDate`, связи `physicsTask` и `user`). Отдельного типа для пройденных задач нет.
- `User` — пользователь бота.

## Сценарий в боте

1. Нажатие кнопки фильтра приходит как `callback_data`. Обработчик вызывает `FilterDraftService.update(chatId, f -> f.toggleSection(...))` и перерисовывает клавиатуру.
2. Кнопка «Применить»: `UserFilterService.save(userId, draft)`, затем `discard(chatId)`, показ первой страницы (`page = 0`).
3. Листание: номер страницы лежит в `callback_data` (`page:N`). Кнопки «Назад» и «Вперёд» рисуются по `hasPrevious()` и `hasNext()`.
4. Открытие настроек: `put(chatId, UserFilterService.load(userId))`, чтобы начать с сохранённого фильтра.

## Что проверить

- Имена полей `PhysicsTask` в `TaskSpec` (`classNumber`, `section`, `taskLevel`, `title`).
- Что значит «пройдена»: любая запись в `results` или только `result = true`.
- Как должен работать поиск по `titles`: подстрока или точное совпадение.
- Значение `spring.jpa.hibernate.ddl-auto`: создаст ли Hibernate таблицы сам или нужны миграции.
- Индекс `results (user_id, task)` для быстрого подзапроса.
