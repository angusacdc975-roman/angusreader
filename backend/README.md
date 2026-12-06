# AngusReader — Spring Boot бекенд

Java-версія бекенду (раніше Node.js + Express + Mongoose). REST API **повністю сумісний** з наявним
React-фронтендом: ті самі URL, ті самі JSON-поля (`_id`, `comics/total/page/pages`, `{message}` для помилок).

**Стек:** Java 21 · Spring Boot 3.3 · Spring Web · Spring Data MongoDB · Spring Security (JWT, jjwt) ·
Bean Validation · Cloudinary · Lombok

## Архітектура (3 шари)

```
com.angusreader
├── controller/   ← HTTP: маршрути, валідація входу, статуси. Без бізнес-логіки
│   ├── AuthController      /api/auth/*
│   ├── ComicController     /api/comics/*
│   └── HealthController    /api/health
├── service/      ← Бізнес-логіка
│   ├── AuthService         реєстрація, логін, закладки
│   ├── ComicService        каталог, розділи, рейтинг, коментарі
│   └── FileStorageService  (інтерфейс) ← CloudinaryStorageService
├── repository/   ← Доступ до MongoDB
│   ├── UserRepository
│   └── ComicRepository  (+ ComicRepositoryCustom / ComicRepositoryImpl: пошук, пагінація, $inc/$push/$pull)
├── model/        ← Документи MongoDB: User, Comic, Chapter, Comment
├── dto/          ← Запити/відповіді API (records)
├── security/     ← JwtService, JwtAuthFilter, обробники 401/403
├── config/       ← SecurityConfig (CORS), MongoConfig, CloudinaryConfig, AppProperties
├── exception/    ← ApiException + GlobalExceptionHandler → {"message": "..."}
└── util/
```

Залежності спрямовані лише вниз: `controller → service → repository`. Контролери не працюють з
репозиторіями, а сервіси не знають про HTTP.

## Пагінація

`GET /api/comics?search=&genre=&status=&sort=-createdAt&page=1&limit=20`

| Параметр | Опис |
|----------|------|
| `page`   | номер сторінки, **з 1** (за замовчуванням 1) |
| `limit`  | розмір сторінки (за замовчуванням 20, максимум 100 — `app.pagination.*` в `application.yml`) |
| `sort`   | `-поле` = за спаданням. Дозволені: `title, createdAt, updatedAt, views, rating, ratingCount, year`; невідоме поле → `-createdAt` |

Відповідь: `{ "comics": [...], "total": 57, "page": 1, "pages": 3 }`.
Під капотом — `Pageable` / `PageRequest` / `PageImpl`; у списках не вантажаться `chapters.pages` і `comments`.

## Запуск

Потрібні JDK 21 та Maven.

```bash
cd backend
cp .env.example .env      # заповніть значення
mvn spring-boot:run       # або: mvn package && java -jar target/angusreader-backend-1.0.0.jar
```

Файл `.env` підхоплюється автоматично (`spring.config.import` в `application.yml`); змінні можна
також передати як звичайні змінні середовища (так і робіть на Render/Docker).

| Змінна | Призначення |
|--------|-------------|
| `MONGODB_URI` | рядок підключення (якщо в URI немає імені БД — використовується `test`, як і в Mongoose) |
| `JWT_SECRET` | секрет HS256, **мінімум 32 символи**. Той самий секрет → старі токени залишаються дійсними |
| `PORT` | порт, за замовчуванням 5000 |
| `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` | сховище зображень |
| `app.cors.allowed-origins` (необов'язково) | список origin через кому; за замовчуванням `*` |

Тести: `mvn test`.

## Сумісність з наявними даними

* Ті самі колекції (`users`, `comics`) і структура документів — міграція БД не потрібна.
* Паролі: bcrypt-хеші з `bcryptjs` перевіряються `BCryptPasswordEncoder` без змін.
* JWT: HS256, claim `id`, 7 днів — токени зі старого бекенду дійсні.

## Що змінилося відносно Node-версії

* **Додано `DELETE /api/comics/:id`** — фронтенд (Catalog, Admin, ComicDetail) його викликає, але в Express його не було.
  Також видаляє обкладинку та сторінки розділів з Cloudinary.
* Коментар підписується іменем з токена, а не з `username` у тілі запиту (не можна писати від чужого імені).
* Оновлення коміксу приймає лише відомі поля (раніше `req.body` записувався в документ як є).
* Рейтинг валідується (1–5); `views`, коментарі та рейтинг оновлюються атомарно (`$inc`/`$push`/`$pull`),
  тому перегляд більше не змінює `updatedAt`, і «Оновлені» сортуються за реальними змінами.
* Пошук екранує спецсимволи (`Pattern.quote`), а `slug` робиться унікальним (`name`, `name-2`, …).
* Логін нечутливий до регістру email; `/auth/login` та `/auth/register` повертають і `id`, і `_id`, плюс `bookmarks`.
* Раздача локальної папки `/uploads` прибрана — усі зображення живуть у Cloudinary.

## Фронтенд

Код React не змінювався. Для локальної розробки в `frontend/src/utils/api.js` вкажіть
`baseURL: 'http://localhost:5000/api'` (зараз там адреса Render).
