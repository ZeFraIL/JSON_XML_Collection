# Описание класса: JSON_Fragment

## 1. Общая информация
*   **Имя класса:** `JSON_Fragment`
*   **Тип:** Fragment (`androidx.fragment.app.Fragment`)
*   **Назначение:** Загружает `categories.json` (разделы физики из проекта Phylator) внутри фрагмента, выводит список категорий, по клику показывает диалог с английским и немецким описаниями (`locals.de`) и позволяет разворачивать исходный JSON.
*   **Взаимодействие:** Размещается внутри `JSON_in_fragment`; использует модель `PhysicsCategory`.

## 2. Поля класса
| Имя | Тип | Назначение |
| :--- | :--- | :--- |
| `INFO_URL` | `String` | `https://raw.githubusercontent.com/Phylator/data/master/categories.json`. |
| `lvCategories`, `tvRawJson`, `svRawJson`, `pbFragment`, `bToggleJson` | UI-компоненты | Список категорий, скрываемая панель исходного JSON, индикатор загрузки и кнопка переключения. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Фоновая загрузка и возврат в UI-поток. |
| `isRawJsonVisible` | `boolean` | Состояние видимости панели сырого JSON. |

## 3. Основные методы
*   **`onCreateView(...)`**: Надувает `fragment_j_s_o_n_`, настраивает клики и запускает `loadData()`.
*   **`loadData()` / `fetchUrlContent()` / `parseCategories(String)`**: Скачивает и парсит категории, проверяя `isAdded() && getContext() != null` перед обновлением UI.
*   **`showCategoryDialog(PhysicsCategory)`**: Выводит английское и немецкое описания в `AlertDialog`.
*   **`toggleRawJson()`**: Показывает или скрывает исходный JSON.
*   **`onDestroyView()`**: Останавливает `executor` и очищает `mainHandler`.
