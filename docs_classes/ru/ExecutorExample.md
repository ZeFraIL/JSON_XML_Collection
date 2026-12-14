# Описание класса: ExecutorExample

## 1. Общая информация
*   **Имя класса:** `ExecutorExample`
*   **Тип:** Activity (`AppCompatActivity`)
*   **Назначение:** Демонстрирует загрузку `constants.json` (физические константы Phylator) с помощью `ExecutorService` + `Handler`, отображение списка с HTML-индексами (`c₀`, `Gₙ`, `× 10⁸`) через собственный `ArrayAdapter` с паттерном `ViewHolder`, подсчёт элементов и просмотр исходного JSON.
*   **Взаимодействие:** Запускается из `MainActivity`; использует `PhysicsConstant` и макет строки `item_physics_constant.xml`.

## 2. Поля класса
| Имя | Тип | Назначение |
| :--- | :--- | :--- |
| `CONSTANTS_URL` | `String` | `https://raw.githubusercontent.com/Phylator/data/master/constants.json`. |
| `lvConstants`, `tvExecutor`, `svRawJson`, `pbExecutor` | UI-компоненты | Список констант, сворачиваемая панель JSON, прогресс-бар. |
| `bExecutor`, `bViewSize`, `bToggleJson` | `Button` | Кнопки загрузки, вывода количества записей и показа/скрытия JSON. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Управление фоновым потоком и обновлением UI. |

## 3. Основные методы и вложенные классы
*   **`startParse()` / `fetchUrlContent()` / `parseConstants(String)`**: Скачивание и парсинг констант, включая немецкое название `locals.de.name`.
*   **`showConstantDetailsDialog(PhysicsConstant)`**: Отображает полную карточку константы с HTML-форматированием.
*   **`ConstantsAdapter` и `ViewHolder`**: Переиспользует строки списка и отображает формулы через `HtmlCompat.fromHtml`.
*   **`onDestroy()`**: Освобождает `executor` и `mainHandler`.
