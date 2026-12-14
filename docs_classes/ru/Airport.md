# Описание класса: Airport

## 1. Общая информация
*   **Имя класса:** `Airport`
*   **Тип:** Модель данных (POJO)
*   **Назначение:** Хранит данные об одном аэропорте, загруженном из `airports.json`.
*   **Взаимодействие:** Создаётся и отображается в `AirportsJSON`.

## 2. Поля класса
| Имя | Тип | Назначение |
| :--- | :--- | :--- |
| `airportName` | `String` | Название аэропорта. |
| `airportTimeZone` | `String` | Часовой пояс IANA (например, `Asia/Jerusalem`). |
| `airportLocationLat` | `String` | Географическая широта. |
| `airportLocationLon` | `String` | Географическая долгота. |

## 3. Основные методы
*   Конструктор `Airport(String, String, String, String)` и геттеры/сеттеры для всех полей.
*   **`toString()`**: Возвращает `"<airportName>\n<airportTimeZone>"` для отображения в `ArrayAdapter`.
