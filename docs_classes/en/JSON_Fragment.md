# Class Description: JSON_Fragment

## 1. General Information
*   **Class Name:** `JSON_Fragment`
*   **Type:** Fragment (`androidx.fragment.app.Fragment`)
*   **Purpose:** Fetches `categories.json` (Phylator physics categories) inside a Fragment, displays category names in a `ListView`, shows English & German descriptions in an `AlertDialog` on click, and provides a toggleable raw JSON preview panel.
*   **Interaction:** Hosted by `JSON_in_fragment`; creates `PhysicsCategory` models.

## 2. Fields
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `INFO_URL` | `String` | `https://raw.githubusercontent.com/Phylator/data/master/categories.json`. |
| `lvCategories`, `tvRawJson`, `svRawJson`, `pbFragment`, `bToggleJson` | UI Views | Category list, collapsible monospace JSON panel, progress bar, toggle button. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Background download/parsing and main-thread UI updates. |
| `isRawJsonVisible` | `boolean` | Tracks whether the raw JSON panel is expanded. |

## 3. Key Methods
*   **`onCreateView(...)`**: Inflates `R.layout.fragment_j_s_o_n_`, wires toggle button and list click listener, and triggers `loadData()`.
*   **`loadData()` / `fetchUrlContent()` / `parseCategories(String)`**: Downloads JSON off the main thread, parses `name`, `description`, and nested `locals.de`, and guards UI updates with `isAdded() && getContext() != null`.
*   **`showCategoryDialog(PhysicsCategory)`**: Displays English description and German translation (`locals.de`).
*   **`toggleRawJson()`**: Shows/hides the raw JSON `ScrollView`.
*   **`onDestroyView()`**: Shuts down `executor` and clears `mainHandler` callbacks to prevent Fragment view leaks.
