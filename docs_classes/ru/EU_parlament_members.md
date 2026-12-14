# Описание класса: EU_parlament_members

## 1. Общая информация
*   **Имя класса:** `EU_parlament_members`
*   **Тип:** Activity (`AppCompatActivity`)
*   **Назначение:** Загружает официальный XML-список депутатов Европарламента, парсит его через `XmlPullParser`, выводит список на экран и открывает официальную страницу выбранного депутата в **Chrome Custom Tabs**.
*   **Взаимодействие:** Запускается из `MainActivity`; использует `Member` и `androidx.browser.customtabs.CustomTabsIntent`.

## 2. Поля класса
| Имя | Тип | Назначение |
| :--- | :--- | :--- |
| `MEMBERS_URL` | `String` | `https://www.europarl.europa.eu/meps/en/full-list/xml`. |
| `PROFILE_BASE_URL` | `String` | `https://www.europarl.europa.eu/meps/en/`. |
| `lvMembers`, `bMembers`, `pbMembers` | `ListView`, `Button`, `ProgressBar` | Элементы интерфейса. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Фоновая сеть/парсинг и безопасное обновление UI. |

## 3. Основные методы
*   **`startParse()`**: Запускает `fetchAndParseMembers()` в фоне и передаёт список в `lvMembers`.
*   **`fetchAndParseMembers()`**: Устанавливает HTTP-заголовок `Accept: application/xml, text/xml` (чтобы сервер отдал XML, а не JSON) и передаёт поток в `parseXml(InputStream)`.
*   **`parseXml(InputStream)`**: Разбирает теги `<mep>`, `<id>`, `<fullName>`, `<country>`, `<politicalGroup>`, `<nationalPoliticalGroup>`.
*   **`openMemberProfile(Member)`**: Открывает `PROFILE_BASE_URL + id` через Chrome Custom Tabs (`#3F51B5`), с резервным переходом в системный браузер.
*   **`onDestroy()`**: Завершает `executor` и очищает `mainHandler`.
