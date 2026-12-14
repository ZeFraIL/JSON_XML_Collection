# Описание класса: MainActivity

## 1. Общая информация
*   **Имя класса:** `MainActivity`
*   **Тип:** Activity (`AppCompatActivity`)
*   **Назначение:** Точка входа и главное навигационное меню. Программно создаёт кнопки запуска для всех 6 демонстрационных экранов.
*   **Взаимодействие:** Запускает `AirportsJSON`, `EU_parlament_members`, `JSON_in_fragment`, `ExecutorExample`, `CityMapActivity` и `SynagoguesActivity`.

## 2. Поля класса
| Имя | Тип | Назначение |
| :--- | :--- | :--- |
| `names` | `String[]` | Подписи кнопок для 6 экранов приложения. |
| `classes` | `Class<?>[]` | Целевые классы `Activity`, соответствующие массиву `names`. |

## 3. Основные методы
*   **`onCreate(Bundle)`**: Подключает разметку `R.layout.activity_main` и вызывает `initComponents()`.
*   **`initComponents()`**: В цикле создаёт кнопки `Button` внутри `LLallButtons` с отступами в `dp` и назначает обработчик `startActivity(new Intent(...))`.
*   **`dpToPx(int)`**: Переводит `dp` в пиксели с учётом плотности экрана.

## 4. Интерфейс
Контейнер `LLallButtons` обёрнут в `ScrollView`, поэтому добавление нового экрана сводится к добавлению одной строки в `names` и `classes`.
