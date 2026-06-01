# Информационная система анализа клиентской базы интернет-магазина

Веб-приложение для накопления клиентских данных, импорта CSV, расчета описательной статистики, сегментации аудитории и визуализации структуры клиентской базы.

## Состав проекта

- `backend` - Java 21, Gradle, Spring Boot REST API, Spring Security, Lombok, PostgreSQL, Liquibase.
- `frontend` - Vue 3, Vite, TypeScript, ECharts.
- `docker-compose.yml` - запуск PostgreSQL, backend и frontend одной командой.
- `sample-data/customers.csv` - демонстрационный набор данных для импорта.
- `docs/TECH_STACK.md` - обоснование выбранного стека и паттерна проектирования.

## Быстрый запуск через Docker

```bash
docker compose up --build
```

После запуска:

- Web UI: http://localhost:8088
- REST API: http://localhost:8080/api
- PostgreSQL: `localhost:5432`, БД `customer_analytics`, пользователь `customer_app`, пароль `customer_app`

Учетные данные оператора по умолчанию:

- логин: `operator`
- пароль: `operator123`

Их можно заменить переменными окружения `APP_SECURITY_USERNAME` и `APP_SECURITY_PASSWORD`.

## Локальный запуск для разработки

Backend:

```bash
cd backend
gradle bootRun
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

Для frontend в dev-режиме запросы `/api` проксируются на `http://localhost:8080`.

## CSV импорт

Поддерживаются колонки:

```csv
age,gender,region,registrationDate,ordersCount,averageCheck,lastOrderDate,monthlyOrdersStdDev
```

Пример значений:

```csv
29,FEMALE,Москва,2024-02-14,8,5300.50,2024-05-18,0.25
34,MALE,Санкт-Петербург,2023-11-03,3,2890.00,2024-01-12,0.40
```

Пол можно передавать как `MALE/FEMALE/OTHER`, `M/F/O`, `м/ж`, `мужской/женский`.
Поля `lastOrderDate` и `monthlyOrdersStdDev` используются для RFM и XYZ анализа. Если их нет в CSV, backend подставит дату регистрации и `0`.

## Реализованные возможности

- ручной ввод и редактирование клиентов;
- импорт структурированных CSV-данных с валидацией строк;
- защищенный REST API через Spring Security HTTP Basic;
- сокращение boilerplate-кода через Lombok;
- хранение в PostgreSQL;
- миграции схемы БД через Liquibase formatted SQL changelog;
- фильтрация по полу, возрасту, региону, дате регистрации, числу заказов и среднему чеку;
- расчет абсолютных и относительных частот;
- ABC, XYZ, RFM анализ клиентской базы;
- совместная ABC/XYZ матрица из девяти групп клиентов;
- расчет долей групп клиентов;
- среднее, медиана, мода, минимум и максимум по возрасту, числу заказов и среднему чеку;
- распределения по полу, регионам, возрастным группам, числу заказов и месяцам регистрации;
- сегментация по выбранному критерию;
- визуализация столбчатыми, круговыми и линейными диаграммами;
- географическая карта распределения клиентов по регионам;
- сравнение сегментов в интерфейсе.
