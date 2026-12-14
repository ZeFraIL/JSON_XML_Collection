# Описание класса: JSON_in_fragment

## 1. Общая информация
*   **Имя класса:** `JSON_in_fragment`
*   **Тип:** Activity (`AppCompatActivity`)
*   **Назначение:** Хост-экран, демонстрирующий динамическую подстановку `JSON_Fragment` в контейнер `FrameLayout` (`R.id.FL_ForAirports`) через `FragmentTransaction`.
*   **Взаимодействие:** Запускается из `MainActivity`; управляет `JSON_Fragment`.

## 2. Основные методы
*   **`onCreate(Bundle)`**: Подключает `R.layout.activity_json_in_fragment` и по нажатию кнопки `bAirports` ("Load categories") заменяет содержимое `FL_ForAirports` новым экземпляром `JSON_Fragment`.
