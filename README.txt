МОБИЛЬНОЕ ПРИЛОЖЕНИЕ «СКЛАД СЦБ» (Android, Kotlin)
==================================================

Назначение: приложение для электромехаников Брянск-Унечской дистанции СЦБ.
Позволяет посмотреть остатки материалов на складе, подать заявку на материал,
изменить или отменить свою новую заявку и посмотреть состояние своих заявок.

Стек технологий
---------------
- Язык: Kotlin 1.9.24
- Среда: Android Studio, Gradle 8.7, Android Gradle Plugin 8.5.2
- SDK: minSdk 26 (Android 8.0), targetSdk 34 (Android 14)
- Архитектура: MVVM (Activity -> ViewModel -> Repository -> Room DAO)
- Библиотеки: Room (база данных SQLite), ViewModel и LiveData, Kotlin Flow и корутины,
  RecyclerView, ConstraintLayout, Material Components (TextInputLayout, Snackbar)
- Навигация между экранами: Intent-переходы

Структура проекта (app/src/main/java/ru/sklad/scb)
---------------------------------------------------
SkladApp.kt                 класс приложения, создаёт базу данных и репозиторий
Session.kt                  пользователь, выполнивший вход
data/Entities.kt            сущности Room: User, Material, Receipt, Issue, Request
data/SkladDao.kt            DAO — запросы к базе данных
data/AppDatabase.kt         класс базы данных (RoomDatabase)
data/SkladRepository.kt     репозиторий — доступ ViewModel к данным
data/SeedData.kt            начальные данные (заполняются при первом запуске)
util/Validator.kt           проверка вводимых данных
util/PasswordHasher.kt      хеширование паролей SHA-256
util/Format.kt              вывод чисел и дат
util/StockFilter.kt         поиск по остаткам
ui/login                    экран входа (LoginActivity + LoginViewModel)
ui/main                     главный экран (MainActivity + MainViewModel)
ui/stock                    остатки на складе (StockActivity + StockViewModel + StockAdapter)
ui/request                  новая заявка / изменение заявки (RequestEditActivity + RequestEditViewModel)
ui/requests                 мои заявки (MyRequestsActivity + MyRequestsViewModel + RequestAdapter)

Как запустить
-------------
1. Распаковать архив. Android Studio -> File -> Open -> папка SkladSCBMobile.
2. Дождаться окончания синхронизации Gradle (первый раз скачиваются компоненты, нужен интернет).
3. Device Manager -> Create Device (любой телефон, Android 8.0 или выше)
   или подключить телефон по USB с включённой отладкой.
4. Нажать Run (зелёный треугольник).

Вход (только электромеханики):
   meh1 / meh123 — Кузьмин А. С.
   meh2 / meh123 — Новиков Д. А.
   meh3 / meh123 — Фролов С. Н.
Логины admin и sklad в мобильное приложение не пускают — они для десктопной программы.

Тесты
-----
app/src/test         — модульные тесты JUnit (запускаются без эмулятора):
                       ValidatorTest, PasswordHasherTest, StockFilterTest
app/src/androidTest  — инструментальные тесты (нужен запущенный эмулятор):
                       SkladDaoTest       — Room на базе в памяти: вставка, изменение, удаление, расчёт остатка
                       LoginActivityTest  — Espresso: успешный вход, неверный пароль, пустой логин
                       RequestFlowTest    — сквозной тест: вход -> заявка -> выход -> вход
Запуск: правой кнопкой по папке test или androidTest -> Run 'Tests in ...'.

Если Android Studio предложит обновить Gradle или Android Gradle Plugin — можно согласиться.
