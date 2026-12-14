# Описание класса: SynagoguesActivity

## 1. Общая информация
*   **Имя класса:** `SynagoguesActivity`
*   **Тип:** Activity (`AppCompatActivity`)
*   **Назначение:** Отображает список из 270 синагог Беэр-Шевы с переключателем формата (**JSON / XML / GeoJSON**), счётчиком времени парсинга, живым фильтром и нижней шторкой (`BottomSheetDialog`), которая закрывается по клику по шторке и содержит полные сведения, встроенную офлайн мини-карту `SynagogueMiniMapView` и кнопку открытия в Google Maps.
*   **Взаимодействие:** Запускается из `MainActivity`; объединяет `SynagogueParsers`, `Synagogue` и `SynagogueMiniMapView`.

## 2. Основные поля и элементы интерфейса
| Имя | Тип | Назначение |
| :--- | :--- | :--- |
| `toggleFormatGroup` | `MaterialButtonToggleGroup` | Переключение между `JSON`, `XML` и `GeoJSON`. |
| `tvStatus`, `tvParserNote` | `TextView` | Статистика (всего/показано/формат/мс) и техническая подсказка о текущем парсере. |
| `etFilter`, `btnClearFilter` | `EditText`, `Button` | Живая фильтрация по названию, улице или району. |
| `lvSynagogues` | `ListView` | Список названий синагог. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Фоновый парсинг и параллельная предзагрузка дорожной сети. |

## 3. Основные методы
*   **`loadSynagogues(Format)`**: Запускает выбранный парсер в фоне, сортирует по алфавиту, замеряет время и безопасно обновляет список (защита от гонок через `loadRequestId`).
*   **`preloadRoadNetworkAsync()`**: Параллельно загружает `R.raw.roads` для мини-карты.
*   **`showSynagogueBottomSheet(Synagogue)`**: Открывает развёрнутый `BottomSheetDialog` с карточкой, мини-картой, закрытием по клику по шторке и кнопкой **Open on map**.
*   **`openInGoogleMaps(double, double, String)`**: Открывает `geo:` URI (зум 16) с резервной веб-ссылкой Google Maps.
*   **`onDestroy()`**: Закрывает активную шторку, останавливает `executor` и очищает `mainHandler`.
