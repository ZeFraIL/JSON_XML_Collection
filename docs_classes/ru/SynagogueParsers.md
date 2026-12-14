# Описание класса: SynagogueParsers

## 1. Общая информация
*   **Имя класса:** `SynagogueParsers`
*   **Тип:** Утилитарный класс (`final`)
*   **Назначение:** Реализует три независимых парсера муниципальных файлов (`res/raw/synagogues1.json`, `synagogues2.xml`, `synagogues3.geojson`), выдающих идентичный список из 270 объектов `Synagogue`, с наглядной обработкой дефектов реальных выгрузок.
*   **Взаимодействие:** Используется в `SynagoguesActivity`; покрыт тестами `SynagogueUnitTest` и `SynagogueParsersInstrumentedTest`.

## 2. Поддерживаемые форматы (`SynagogueParsers.Format`)
*   **`JSON`** (`parseJson(InputStream)`): DOM-парсинг массива через `org.json.JSONArray` / `JSONObject`; невалидные `"inf"` преобразуются в `Double.NaN`.
*   **`XML`** (`parseXml(InputStream)`): Парсинг через `XmlPullParser` после санитаризации в `sanitizeMunicipalXml(String)`, удаляющей дублирующиеся заголовки `<?xml version="1.0" encoding="UTF-8"?>` перед каждым `<item>`.
*   **`GEOJSON`** (`parseGeoJson(InputStream)`): Потоковый разбор `FeatureCollection` через `android.util.JsonReader` с `setLenient(true)` для безопасного чтения неэкранированного `Infinity`.

## 3. Основные методы
*   **`parse(Resources, Format)`**: Выбирает соответствующий `raw`-ресурс и запускает нужный парсер.
*   **`sanitizeMunicipalXml(String)`**: Очищает встроенные XML-декларации и добавляет один корректный заголовок.
*   **`parseCoordinate(String)`**: Безопасно разбирает координату, отсеивая `inf`, `Infinity` и пустые значения.
