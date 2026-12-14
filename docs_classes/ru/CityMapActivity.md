# Описание класса: CityMapActivity

## 1. Общая информация
*   **Имя класса:** `CityMapActivity`
*   **Тип:** Activity (`AppCompatActivity`)
*   **Назначение:** Офлайн 2D ГИС-карта Беэр-Шевы на основе локальных муниципальных JSON-файлов `res/raw/roads.json` (129 098 точек) и `res/raw/trees.json` (59 571 точка).
*   **Взаимодействие:** Запускается из `MainActivity`; передаёт компактную структуру `CityMapView.MapData` в `CityMapView` и открывает выбранную точку в Google Maps.

## 2. Элементы управления и поля
| Имя | Тип | Назначение |
| :--- | :--- | :--- |
| `cityMapView` | `CityMapView` | Интерактивная 2D-карта на `Canvas`. |
| `cbRoads`, `cbTrees` | `CheckBox` | Переключатели слоёв дорог и деревьев. |
| `spNeighborhood` | `Spinner` | Фильтр по 23 районам города. |
| `etTreeSearch`, `bClearSearch`, `bFocusMatch`, `tvMatchCount` | Поиск | Живой поиск с автодополнением по 130 породам деревьев и 670 улицам, очистка, фокус на совпадениях и счётчик. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Фоновый потоковый парсинг и обновление UI. |

## 3. Основные методы и вспомогательные классы
*   **`parseRawCityFiles()`**: Потоково читает `R.raw.roads` и `R.raw.trees` через `JsonReader` + `BufferedReader` (64 КБ), вычисляет суммарную длину дорог (`Shape_Leng`), границы карты и интернирует строки.
*   **`applyFilterOptions()`**: Передаёт состояние слоёв, район и поисковый запрос в `CityMapView` и обновляет `tvMatchCount` / `bFocusMatch`.
*   **`showSelectedPointDialog(...)` / `openPointOnMap(...)`**: По долгому нажатию показывает ближайшую запись о дереве (порода, улица, район, координаты) и кнопку открытия на карте.
*   **Внутренние классы:** `StringPool` (интернирование строк в `short` и сортировка по частоте), `FloatArray`, `ShortArray`, `NeighborhoodOption`, `LoadedCityData`.
