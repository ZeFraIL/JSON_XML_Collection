# 📱 Документация Android-приложения (УРОВЕНЬ 10/10)

---

## 🧾 Общая информация
**Название проекта:**  
JSON_XML_Collection  
**Автор(ы):**  
Зеев Фрайман (Zeev Fraiman)  
**Последнее обновление:**  
Декабрь 2026  
**Язык:**  
Java 11  
**Среда разработки:**  
Android Studio  
**Версия Android (minSdk / compileSdk / targetSdk):**  
26 / 37 / 37  

---

## 🎯 Цель проекта
*   **Какую задачу решает приложение:**  
    Наглядно демонстрирует современные способы загрузки, потокового чтения, очистки, парсинга и визуализации **сетевых** и **локальных офлайн-данных (`res/raw`)** в форматах **JSON, XML и GeoJSON** под Android.
*   **Почему эта задача важна:**  
    Работа с реальными API и крупными открытыми муниципальными датасетами требует неблокирующей многопоточности (`ExecutorService`), экономичного потокового парсинга (`JsonReader`), защиты от «кривых» выгрузок (повторяющиеся XML-заголовки, `Infinity` без кавычек) и удобного представления данных (списки с `ViewHolder`, собственная 2D-карта на `Canvas`, шторка `BottomSheetDialog`, Chrome Custom Tabs).
*   **Целевая аудитория:**  
    Студенты и Android-разработчики, изучающие практический парсинг JSON, XML и GeoJSON на Java без тяжёлых сторонних библиотек.

---

## 📌 Требования к приложению
### Функциональные требования
*   **Аэропорты (удалённый JSON):** загрузка списка аэропортов с `api.travelpayouts.com`, отображение в `ListView`, диалог с часовым поясом и координатами и переход на карту (`geo:` / Google Maps).
*   **Депутаты Европарламента (удалённый XML):** загрузка XML-реестра с заголовком `Accept: application/xml`, парсинг через `XmlPullParser` и открытие официальной страницы депутата через Chrome Custom Tabs.
*   **Категории физики во фрагменте (удалённый JSON):** загрузка `categories.json` внутри `JSON_Fragment`, просмотр описания и немецкого перевода в диалоге, а также сворачиваемая панель исходного JSON.
*   **Физические константы (удалённый JSON):** загрузка `constants.json` через `ExecutorService`, кастомный `ArrayAdapter` с паттерном `ViewHolder` и HTML-индексами (`c₀`, `Gₙ`), счётчик записей, диалог подробностей и просмотр исходного JSON.
*   **Офлайн 2D-карта Беэр-Шевы (крупный локальный JSON):** потоковый разбор `res/raw/roads.json` (129 098 точек) и `res/raw/trees.json` (59 571 точка) через `JsonReader`, интерактивная ГИС-карта (`CityMapView`) с масштабированием, перемещением, слоями, фильтром по районам, живым поиском по породе дерева и улице (`AutoCompleteTextView`) с подсветкой и автофокусом, а также инспекцией ближайшего дерева по долгому нажатию.
*   **Синагоги Беэр-Шевы (локальный JSON / XML / GeoJSON):** переключение на лету между тремя парсерами одного и того же набора из 270 записей (`JSONArray`, `XmlPullParser` с очисткой заголовков и `JsonReader.setLenient(true)` для GeoJSON), живая фильтрация списка и нижняя шторка (`BottomSheetDialog`) с полной карточкой, встроенной офлайн мини-картой (`SynagogueMiniMapView`), закрытием по клику по шторке и кнопкой Google Maps.

### Нефункциональные требования
*   **Производительность:** вся сеть, потоковый парсинг многомегабайтных файлов и рендеринг вынесены из UI-потока. Для ГИС-данных применяются примитивные массивы (`float[]`, `short[]`) и кэширование в offscreen `Bitmap`.
*   **Безопасность жизненного цикла:** проверки `!isFinishing() && !isDestroyed()` и `Fragment.isAdded()`, освобождение `ExecutorService` и `Handler` в `onDestroy()` / `onDestroyView()`.
*   **Надёжность:** таймауты HTTP (`15 с`), проверка конечности координат (`Double.isFinite`), автоматическая очистка проблемных выгрузок и резервные `Intent`-переходы.

---

## 🧠 Общая архитектура
*   **Выбранный подход:**  
    Activity-Centric MVC с выделенными парсерами и кастомными `View`-компонентами.
*   **Почему выбран именно он:**  
    Учебный формат проекта выигрывает от наглядности: каждый экран изолирует конкретный инженерный приём (сетевой JSON, сетевой XML, Fragment, `ViewHolder`, офлайн ГИС-карта, сравнение трёх форматов + `BottomSheet`).
*   **Основные компоненты системы (16 классов):**
    *   **Навигация:** `MainActivity`
    *   **Экран 1 (сетевой JSON):** `AirportsJSON`, `Airport`
    *   **Экран 2 (сетевой XML):** `EU_parlament_members`, `Member`
    *   **Экран 3 (JSON во фрагменте):** `JSON_in_fragment`, `JSON_Fragment`, `PhysicsCategory`
    *   **Экран 4 (`ExecutorService` + `ViewHolder`):** `ExecutorExample`, `PhysicsConstant`
    *   **Экран 5 (офлайн 2D ГИС-карта):** `CityMapActivity`, `CityMapView`
    *   **Экран 6 (JSON / XML / GeoJSON + BottomSheet мини-карта):** `SynagoguesActivity`, `Synagogue`, `SynagogueParsers`, `SynagogueMiniMapView`

---

## 🧩 UML-диаграмма
**Взаимодействие классов:**
```text
[MainActivity]
 ├──> [AirportsJSON] ─────────> [Airport]
 ├──> [EU_parlament_members] ─> [Member] + Chrome Custom Tabs
 ├──> [JSON_in_fragment] ─────> [JSON_Fragment] ──> [PhysicsCategory]
 ├──> [ExecutorExample] ──────> [PhysicsConstant]
 ├──> [CityMapActivity] ──────> [CityMapView] (res/raw/roads.json, trees.json)
 └──> [SynagoguesActivity] ───> [SynagogueParsers] ──> [Synagogue]
                          └───> [SynagogueMiniMapView] (BottomSheetDialog + roads.json)
```

---

## 🧩 Подробное описание классов
Детальные описания всех 16 классов вынесены в [`docs_classes/ru/`](../docs_classes/ru/):
*   [`MainActivity`](../docs_classes/ru/MainActivity.md) — динамическое главное меню для всех 6 экранов.
*   [`AirportsJSON`](../docs_classes/ru/AirportsJSON.md) и [`Airport`](../docs_classes/ru/Airport.md) — сетевой JSON на `ExecutorService`, диалог подробностей и переход на карту.
*   [`EU_parlament_members`](../docs_classes/ru/EU_parlament_members.md) и [`Member`](../docs_classes/ru/Member.md) — сетевой XML (`XmlPullParser`) с заголовком `Accept` и профилями в Chrome Custom Tabs.
*   [`JSON_in_fragment`](../docs_classes/ru/JSON_in_fragment.md), [`JSON_Fragment`](../docs_classes/ru/JSON_Fragment.md) и [`PhysicsCategory`](../docs_classes/ru/PhysicsCategory.md) — парсинг JSON внутри фрагмента, переводы и панель исходного JSON.
*   [`ExecutorExample`](../docs_classes/ru/ExecutorExample.md) и [`PhysicsConstant`](../docs_classes/ru/PhysicsConstant.md) — `ExecutorService` + `ViewHolder`-адаптер с HTML-формулами.
*   [`CityMapActivity`](../docs_classes/ru/CityMapActivity.md) и [`CityMapView`](../docs_classes/ru/CityMapView.md) — потоковый `JsonReader` и интерактивная офлайн-карта Беэр-Шевы с поиском, подсветкой и инспекцией деревьев.
*   [`SynagoguesActivity`](../docs_classes/ru/SynagoguesActivity.md), [`Synagogue`](../docs_classes/ru/Synagogue.md), [`SynagogueParsers`](../docs_classes/ru/SynagogueParsers.md) и [`SynagogueMiniMapView`](../docs_classes/ru/SynagogueMiniMapView.md) — сравнение парсеров JSON / XML / GeoJSON, фильтр списка и шторка с офлайн мини-картой.

---

## 🔄 Диаграмма работы приложения
1.  Пользователь открывает `MainActivity` и выбирает один из 6 экранов.
2.  Экран (или фрагмент) запускает фоновую задачу в `ExecutorService`.
3.  Данные считываются по HTTPS (`HttpURLConnection`) либо локально из `res/raw` (`InputStream` / `JsonReader`).
4.  Парсер преобразует JSON, XML или GeoJSON в типизированные модели или компактные массивы координат.
5.  Через `Handler(Looper.getMainLooper())` результат безопасно передаётся в UI для обновления списка, карты, диалога или нижней шторки.

---

## 🎨 UI/UX анализ
*   **Принципы:**
    *   **Чистота списков:** подробности раскрываются по клику (`AlertDialog`, Chrome Custom Tabs, `BottomSheetDialog`), а «сырой» JSON скрывается по кнопке.
    *   **ГИС-читаемость:** тёмная палитра карт (`#121826`), контрастная дорожная сеть (`#64B5F6`), золотистая подсветка найденных объектов (`#FFB300`).
    *   **Интерактивность:** pinch-to-zoom, перетаскивание, двойной тап для сброса, долгое нажатие для инспекции точки, закрытие шторки по клику.

---

## ⚙️ Работа с потоками
*   **Используются:** `ExecutorService` (`newSingleThreadExecutor` / `newFixedThreadPool(2)`) и `Handler(Looper.getMainLooper())`.
*   **Модернизация:** устаревший `AsyncTask` и блокирующий `Thread.join()` полностью удалены.
*   **Предотвращение проблем:**
    *   **ANR:** сетевые запросы и разбор многомегабайтных файлов никогда не выполняются в главном потоке.
    *   **Утечки памяти:** `executor.shutdownNow()` и `mainHandler.removeCallbacksAndMessages(null)` при закрытии экрана.

---

## 💾 Работа с данными
*   **Модели в памяти:** `Airport`, `Member`, `PhysicsCategory`, `PhysicsConstant`, `Synagogue`.
*   **Компактные ГИС-буферы:** интернирование повторяющихся строк через `StringPool` в `short[]` и хранение ~189 тыс. координат в `float[]`.
*   **Локальные файлы (`app/src/main/res/raw/`):**
    *   `roads.json` (129 098 точек дорог)
    *   `trees.json` (59 571 точка деревьев: 23 района, 130 пород, 670 улиц)
    *   `synagogues1.json`, `synagogues2.xml`, `synagogues3.geojson` (270 синагог Беэр-Шевы в трёх форматах)

---

## 🌐 Работа с сетью и внешними компонентами
*   **HTTP:** `HttpURLConnection` с таймаутами 15 секунд, проверкой кода ответа, UTF-8 `BufferedReader` и заголовком `Accept: application/xml, text/xml`.
*   **Chrome Custom Tabs:** `androidx.browser:browser:1.10.0` для открытия страниц Европарламента с актуальным хранилищем TLS-сертификатов Chrome.
*   **Карты:** `Intent` с `geo:` URI и резервным переходом в веб-версию Google Maps.

---

## 🔐 Безопасность
*   **Чувствительные данные:** отсутствуют (используются только открытые публичные датасеты).
*   **Защита транспорта:** HTTPS для всех сетевых запросов; Chrome Custom Tabs устраняет проблемы со старыми корневыми сертификатами системного WebView.

---

## 🧪 Тестирование
*   **Локальные JVM-тесты (`app/src/test/`):**
    *   `ExampleUnitTest` — базовая проверка JUnit.
    *   `SynagogueUnitTest` — проверка резервных имён, фильтрации `inf`/`Infinity`, очистки дублирующихся XML-заголовков и поиска.
*   **Инструментальные тесты (`app/src/androidTest/`):**
    *   `ExampleInstrumentedTest` — проверка контекста пакета.
    *   `SynagogueParsersInstrumentedTest` — запускается на устройстве и подтверждает, что `synagogues1.json`, `synagogues2.xml` и `synagogues3.geojson` дают абсолютно идентичные 270 записей (269 с валидными координатами и 1 с `inf`).

---

## 🐞 Обработка ошибок
*   **Предусмотренные ошибки:** таймауты сети, коды ошибок HTTP, некорректные XML-заголовки, неэкранированный `Infinity` в GeoJSON, отсутствующие координаты, отсутствие карт или браузера.
*   **Реакция:** понятные сообщения в UI (`Toast` / строка статуса), логирование `Log.e`, автоматическая санитаризация входных потоков и безопасные fallback-переходы.

---

## 📊 Самооценка проекта
| Критерий | Оценка (1–10) |
| :--- | :--- |
| Архитектура | 9 |
| Код и многопоточность | 9.5 |
| UI/UX и визуализация | 9 |
| Надёжность и тесты | 9 |
| **Общий уровень** | **9.1** |

---

## 🏁 Вывод
*   **Что получилось лучше всего:** проект вырос из набора базовых примеров в полноценную коллекцию из 6 экранов, охватывающую сетевой JSON/XML, фрагменты, потоковую обработку крупных ГИС-файлов на `Canvas` и сравнение трёх форматов (`JSON` / `XML` / `GeoJSON`) с интерактивной шторкой и офлайн мини-картой.
*   **Освоенные навыки:** DOM и потоковый парсинг JSON (`JSONArray`, `JsonReader`), `XmlPullParser`, очистка реальных «грязных» данных, `ExecutorService`, кастомная 2D-графика Android, Material 3 (`BottomSheetDialog`, `MaterialButtonToggleGroup`), Chrome Custom Tabs и автоматическое тестирование.

---

## 📎 Приложения
*   [Исходный код](../app/src/main/java/zeev/fraiman/json_xml_collection/)
*   [Документация классов (RU)](../docs_classes/ru/)
