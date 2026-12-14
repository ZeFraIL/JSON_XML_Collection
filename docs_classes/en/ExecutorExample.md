# Class Description: ExecutorExample

## 1. General Information
*   **Class Name:** `ExecutorExample`
*   **Type:** Activity (`AppCompatActivity`)
*   **Purpose:** Demonstrates `ExecutorService` + `Handler` background JSON fetching using Phylator's `constants.json`, rendering physical constants with HTML subscripts/superscripts (`c₀`, `Gₙ`, `× 10⁸`) in a custom `ViewHolder` `ArrayAdapter`.
*   **Interaction:** Launched from `MainActivity`; uses `PhysicsConstant` and `R.layout.item_physics_constant`.

## 2. Fields
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `CONSTANTS_URL` | `String` | `https://raw.githubusercontent.com/Phylator/data/master/constants.json`. |
| `lvConstants`, `tvExecutor`, `svRawJson`, `pbExecutor` | UI Views | Constants list, collapsible raw JSON viewer, and loading indicator. |
| `bExecutor`, `bViewSize`, `bToggleJson` | `Button` | Load data, show item count toast, and toggle raw JSON visibility. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Background execution and UI-thread posting. |
| `constants` | `List<PhysicsConstant>` | Parsed constants backing the adapter. |

## 3. Key Methods & Inner Classes
*   **`startParse()` / `fetchUrlContent()` / `parseConstants(String)`**: Downloads and parses constants including nested `locals.de.name`.
*   **`showConstantDetailsDialog(PhysicsConstant)`**: Displays formatted HTML details (value, unit, category, pack, German name) in an `AlertDialog`.
*   **`showItemsCount()`**: Shows loaded item count in a `Toast`.
*   **`ConstantsAdapter` + `ViewHolder`**: Efficiently recycles `item_physics_constant` rows and renders HTML formulas via `HtmlCompat.fromHtml`.
*   **`onDestroy()`**: Cleans up `executor` and `mainHandler`.
