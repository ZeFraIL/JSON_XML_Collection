# Описание класса: AirportsJSON

## 1. Общая информация
*   **Имя класса:** `AirportsJSON`
*   **Тип:** Activity (`AppCompatActivity`)
*   **Назначение:** Загружает список аэропортов в формате JSON с `api.travelpayouts.com` в фоновом потоке, разбирает его в объекты `Airport`, выводит в `ListView`, а по клику показывает диалог с подробностями и кнопкой перехода на карту.
*   **Взаимодействие:** Запускается из `MainActivity`; использует модель `Airport` и системные карты (`geo:` / Google Maps).

## 2. Поля класса
| Имя | Тип | Назначение |
| :--- | :--- | :--- |
| `INFO_URL` | `String` | Адрес `https://api.travelpayouts.com/data/airports.json`. |
| `TIMEOUT_MS` / `MAP_ZOOM` | `int` | Таймаут 15 с и масштаб карты `10`. |
| `lv`, `bGo`, `pbAirport` | `ListView`, `Button`, `ProgressBar` | Элементы интерфейса. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Фоновая загрузка и возврат результатов в главный поток (взамен устаревшего `AsyncTask`). |

## 3. Основные методы
*   **`loadAirports()`**: Блокирует кнопку, показывает `pbAirport`, скачивает и парсит JSON в `executor`, обновляет `lv` через `mainHandler` с проверкой жизненного цикла.
*   **`fetchUrlContent()`**: Читает UTF-8 поток через `HttpURLConnection`, `BufferedReader` и `StringBuilder`.
*   **`parseAirports(String)`**: Извлекает `name`, `time_zone` и вложенный объект `coordinates` (`lat`, `lon`).
*   **`showAirportDetailsDialog(Airport)`**: Показывает часовой пояс и координаты в `AlertDialog` с кнопкой **Open on map**.
*   **`openAirportOnMap(Airport)`**: Открывает `geo:lat,lon?z=10&q=...` или веб-версию Google Maps при отсутствии картографического приложения.
*   **`onDestroy()`**: Останавливает `executor` и очищает очередь `mainHandler`.
