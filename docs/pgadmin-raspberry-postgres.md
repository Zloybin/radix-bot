# Подключение pgAdmin (Mac) к PostgreSQL в Docker на Raspberry Pi

Документация по доступу к БД Postgres, запущенной в контейнере на Raspberry Pi, из pgAdmin на Mac через SSH-туннель.

## Схема

```
pgAdmin (Mac) ══ SSH (порт 22) ══▶ Raspberry Pi ──▶ 127.0.0.1:5432 ──▶ контейнер postgres-demo
```

- Порт Postgres открыт **только на localhost Raspberry**, в локальную сеть он не виден.
- Приложение (Spring Boot) работает в контейнере на той же Raspberry и ходит в БД по внутренней сети Docker, мимо проброшенного порта.
- pgAdmin на Mac подключается через SSH-туннель, который сам открывает и закрывает.

## 1. Настройка на Raspberry

### 1.1. Папка для данных (bind mount)

```bash
sudo mkdir -p /srv/postgres/data
```

Папка в `/srv` это стандартное место данных сервисов. Если Pi грузится с SD-карты, лучше держать её на USB-SSD с файловой системой ext4 (NTFS/exFAT не подходят).

> Замок на этой папке в файловом менеджере нормален: она принадлежит пользователю `postgres` внутри контейнера (права `700`). Не меняй права через `chmod`/`chown`, иначе контейнер не запустится.

### 1.2. Правки в `docker-compose.yml`

Сервис `postgres`:

```yaml
    ports:
      - "127.0.0.1:5432:5432"        # доступ только с самой Raspberry
    volumes:
      - /srv/postgres/data:/var/lib/postgresql/data   # bind mount вместо named volume
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql:ro
```

В конце файла в секции `volumes:` удалить строку `pgdata:`.

`init.sql` выполняется только при **пустой** папке данных, то есть при первом запуске.

### 1.3. Подключение приложения к БД

В `.env` хост указывается по имени сервиса, а не `localhost`:

```env
POSTGRESQL_DB_URL=jdbc:postgresql://postgres:5432/<имя_БД>
```

### 1.4. Запуск

```bash
docker compose up -d --build
docker ps                          # postgres-demo: Up (healthy), 127.0.0.1:5432->5432/tcp
```

Если нужно пересоздать БД с нуля (данные будут удалены), **до** правки compose:

```bash
docker compose down -v
```

### 1.5. SSH на Raspberry

```bash
sudo systemctl enable --now ssh
whoami            # имя пользователя для SSH
hostname -I       # IP-адрес
hostname          # имя хоста (доступно как <имя>.local)
```

Если не помнишь пароль пользователя:

```bash
sudo passwd $(whoami)
```

## 2. Данные для подключения к БД

На Raspberry, в папке с `docker-compose.yml`:

```bash
grep POSTGRESQL_DB .env
```

Нужны значения `POSTGRESQL_DB_NAME`, `POSTGRESQL_DB_USER`, `POSTGRESQL_DB_PASSWORD`.

## 3. Настройка pgAdmin на Mac

### 3.1. Установка

```bash
brew install --cask pgadmin4
```

### 3.2. Доступ к локальной сети

*Системные настройки → Конфиденциальность и безопасность → Локальная сеть* → включить **pgAdmin 4**, затем перезапустить приложение.

### 3.3. Проверка SSH из терминала (необязательно)

```bash
ssh <пользователь>@raspberrypi.local
```

Если не заходит, проверь имя пользователя и пароль. Если `.local` не находится, используй IP-адрес.

### 3.4. Регистрация сервера

Правый клик по **Servers → Register → Server**.

| Вкладка | Поле | Значение |
|---|---|---|
| General | Name | `raspberry-postgres` (любое) |
| Connection | Host name/address | `127.0.0.1` |
| Connection | Port | `5432` |
| Connection | Maintenance database | `POSTGRESQL_DB_NAME` |
| Connection | Username | `POSTGRESQL_DB_USER` |
| Connection | Password | `POSTGRESQL_DB_PASSWORD` |
| SSH Tunnel | Use SSH tunneling | **Yes** |
| SSH Tunnel | Tunnel host | `raspberrypi.local` или IP |
| SSH Tunnel | Tunnel port | `22` |
| SSH Tunnel | Username | пользователь Raspberry (например `pi`) |
| SSH Tunnel | Authentication | Password |
| SSH Tunnel | Password | пароль пользователя Raspberry |

> Host `127.0.0.1` на вкладке Connection это адрес **с точки зрения Raspberry**, потому что соединение идёт через туннель.

При подключении pgAdmin запросит два пароля подряд: SSH-пользователя и пользователя БД. В обоих окнах можно включить *Save Password*.

### 3.5. Проверка

*Servers → raspberry-postgres → Databases → `<имя БД>` → Schemas → public → Tables*: должны быть таблицы из `init.sql`.

## 4. Устранение проблем

| Ошибка | Причина и решение |
|---|---|
| `Failed to create the SSH tunnel` | Неверный пароль, пользователь или хост SSH. Проверить вход командой `ssh` в терминале, попробовать IP вместо `.local`, очистить сохранённый пароль. |
| `Permission denied` в `ssh` | Неверное имя пользователя или пароль. Имя можно проверить командой `whoami` на Raspberry. |
| `Connection refused` на `127.0.0.1:5432` | Не включён *Use SSH tunneling* (pgAdmin идёт на порт самого Mac) или контейнер не запущен. Проверить `docker ps`. |
| `fe_sendauth: no password supplied` | Туннель работает, не введён пароль БД. Подключиться заново и ввести `POSTGRESQL_DB_PASSWORD`. |
| `password authentication failed` | Пароль не совпадает с БД. Сбросить: см. ниже. |
| Ошибка про `::1` | Использовать Host `127.0.0.1`, а не `localhost`. |

### Сброс пароля пользователя БД

```bash
docker exec -it postgres-demo psql -U <POSTGRESQL_DB_USER> -d <POSTGRESQL_DB_NAME> \
  -c "ALTER USER <POSTGRESQL_DB_USER> PASSWORD 'новый_пароль';"
```

Затем обновить пароль в `.env` и перезапустить приложение: `docker compose restart app`.

### Ручной туннель (запасной вариант)

Если встроенный туннель pgAdmin не работает:

```bash
ssh -N -L 5433:127.0.0.1:5432 <пользователь>@raspberrypi.local
```

В pgAdmin: Host `127.0.0.1`, Port `5433`, переключатель SSH Tunnel выключить. Окно терминала должно оставаться открытым.

## 5. Резервное копирование

Копировать лучше дамп БД, а не папку данных:

```bash
docker exec postgres-demo pg_dump -U <POSTGRESQL_DB_USER> <POSTGRESQL_DB_NAME> > backup.sql
```

Копировать папку `/srv/postgres/data` можно только после остановки контейнера:

```bash
docker compose stop postgres
sudo cp -a /srv/postgres/data /srv/postgres/data_backup
docker compose start postgres
```
