# Описание класса: CityMapView

## 1. Общая информация
*   **Имя класса:** `CityMapView`
*   **Тип:** Кастомный `View`
*   **Назначение:** Отрисовывает ~189 тыс. географических точек Беэр-Шевы в offscreen `Bitmap` (`1600 × height`) с поправкой проекции `cos(avgLat)`, обеспечивая плавный zoom/pan через `Matrix`, подсветку результатов поиска, автофокус и поиск ближайшего дерева.
*   **Взаимодействие:** Используется в `CityMapActivity`; передаёт события долгого нажатия через `OnMapLongPressListener`.

## 2. Ключевые вложенные типы
*   **`MapData`**: Компактный контейнер массивов `float[]` (`roadLats`, `roadLons`, `treeLats`, `treeLons`), `short[]` (`treeNeighborhoodIds`, `treeSpeciesIds`, `treeStreetIds`), словарей строк и географических границ.
*   **`NearestTree`**: Информация о ближайшем дереве (порода, улица, район, широта, долгота).
*   **`OnMapLongPressListener`**: Слушатель долгого нажатия `(lat, lon, NearestTree)`.

## 3. Основные методы
*   **`setMapData(MapData)`**: Проецирует координаты в пространство `Bitmap` (`precomputeBitmapGeometry()`) и строит изображение карты.
*   **`setFilterOptions(boolean showRoads, boolean showTrees, int highlightedNeighborhoodId, String searchQuery)`**: Быстро фильтрует деревья через таблицы `boolean[]`, подсвечивает совпавшие золотистым цветом (`#FFB300`) и возвращает число совпадений.
*   **`zoomToHighlighted()`**: Автоматически центрирует и масштабирует карту по охватывающему прямоугольнику найденных деревьев.
*   **`findNearestTree(float bx, float by)`**: Ищет ближайшее дерево в радиусе `NEAREST_TREE_MAX_BITMAP_DIST` (28 px в координатах битмапа).
*   **`onTouchEvent(MotionEvent)` / `resetZoom()` / `release()`**: Жесты pinch-to-zoom, перетаскивание, двойной тап для сброса и освобождение `Bitmap`.
